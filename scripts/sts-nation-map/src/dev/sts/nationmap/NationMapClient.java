package dev.sts.nationmap;

import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;
import xaero.map.MapProcessor;
import xaero.map.WorldMapSession;
import xaero.map.region.MapBlock;
import xaero.map.region.MapRegion;
import xaero.map.region.MapTile;
import xaero.map.region.MapTileChunk;
import xaero.map.region.MapUpdateFastConfig;

/** Client side: uploads the tiles Xaero writes and puts the received ones into Xaero's map the way its MapWriter does. */
public final class NationMapClient {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int SURFACE = Integer.MAX_VALUE;
    private static final long FRAME_BUDGET_NANOS = 3_000_000;

    /** Received tiles, grouped by map tile chunk (4x4 chunks), because the picture is rebuilt per group. */
    private record Group(int x, int z, List<NationMap.Tile> tiles) {}

    private static final Map<Long, Integer> KNOWN = new HashMap<>(); // chunk -> hash of the last tile sent or received
    private static final ArrayDeque<Group> TODO = new ArrayDeque<>();
    private static NationMap.Batch current;
    /** Batches that are on the map but maybe not on the disk yet: Xaero saves a region about once a minute. */
    private record Unsaved(NationMap.Batch batch, long time, Set<MapRegion> regions) {}
    private static final ArrayDeque<Unsaved> UNSAVED = new ArrayDeque<>();
    private static final Set<MapRegion> TOUCHED = new HashSet<>();
    public static long uploaded, applied, skipped, failed, applyNanos, worstNanos;

    static void init() {
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre e) -> frame());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { KNOWN.clear(); TODO.clear(); UNSAVED.clear(); TOUCHED.clear(); current = null; });
    }

    /** Called right after Xaero's MapWriter finished a tile from a loaded chunk. */
    public static void written(MapTile tile) {
        if (tile.getWrittenCaveStart() != SURFACE) return;
        MapProcessor map = WorldMapSession.getCurrentSession().getMapProcessor();
        if (map.getWorld().dimension() != Level.OVERWORLD) return;
        byte[] data = TileCodec.write(tile, map.worldBiomeRegistry);
        Integer old = KNOWN.put(key(tile.getChunkX(), tile.getChunkZ()), Arrays.hashCode(data));
        if (old != null && old == Arrays.hashCode(data) || data.length > NationMap.MAX_TILE_BYTES) return;
        uploaded++;
        PacketDistributor.sendToServer(new NationMap.Upload(new NationMap.Tile(tile.getChunkX(), tile.getChunkZ(), data)));
    }

    static void receive(NationMap.Batch batch) {
        Map<Long, Group> groups = new LinkedHashMap<>();
        for (NationMap.Tile t : batch.tiles())
            groups.computeIfAbsent(key(t.x() >> 2, t.z() >> 2), k -> new Group(t.x() >> 2, t.z() >> 2, new ArrayList<>())).tiles.add(t);
        TODO.clear();
        TODO.addAll(groups.values());
        current = batch;
    }

    private static void frame() {
        reportSaved();
        if (current == null) return;
        WorldMapSession session = WorldMapSession.getCurrentSession();
        if (session == null || !session.isUsable()) return;
        MapProcessor map = session.getMapProcessor();
        long start = System.nanoTime();
        synchronized (map.renderThreadPauseSync) {
            // те же условия, что в MapWriter.onRender
            if (map.isWritingPaused() || map.isWaitingForWorldUpdate() || !map.getMapSaveLoad().isRegionDetectionComplete()
                || !map.isCurrentMultiworldWritable() || map.getWorld() == null || map.isCurrentMapLocked() || map.getMapWorld().isCacheOnlyMode()
                || map.getWorld() != Minecraft.getInstance().level || map.getWorld().dimension() != Level.OVERWORLD
                || map.getMapWorld().getCurrentDimensionId() != Level.OVERWORLD) return;
            for (int n = TODO.size(); n > 0 && System.nanoTime() - start < FRAME_BUDGET_NANOS; n--) {
                Group g = TODO.poll();
                try {
                    if (!apply(map, g)) TODO.add(g); // регион карты еще грузится с диска
                } catch (Exception e) {
                    failed += g.tiles.size();
                    LOG.error("[sts_nation_map] cannot apply map tiles at {} {}", g.x, g.z, e);
                }
            }
        }
        long took = System.nanoTime() - start;
        applyNanos += took;
        worstNanos = Math.max(worstNanos, took);
        if (TODO.isEmpty()) {
            PacketDistributor.sendToServer(new NationMap.Ack(current.nation(), current.upTo(), false));
            UNSAVED.add(new Unsaved(current, System.currentTimeMillis(), new HashSet<>(TOUCHED)));
            TOUCHED.clear();
            current = null;
        }
    }

    private static void reportSaved() {
        WorldMapSession session = UNSAVED.isEmpty() ? null : WorldMapSession.getCurrentSession();
        if (session == null || !session.isUsable()) return;
        var files = session.getMapProcessor().getMapSaveLoad();
        Unsaved first = UNSAVED.peek();
        for (MapRegion r : first.regions)
            if (r.getLastSaveTime() <= first.time || files.beingSaved(r.getDim(), r.getRegionX(), r.getRegionZ())) return;
        UNSAVED.poll();
        PacketDistributor.sendToServer(new NationMap.Ack(first.batch.nation(), first.batch.upTo(), true));
    }

    private static boolean apply(MapProcessor map, Group g) throws Exception {
        MapRegion region = map.getLeafMapRegion(SURFACE, g.x >> 3, g.z >> 3, true);
        synchronized (region.writerThreadPauseSync) {
            if (region.isWritingPaused()) return false;
            int lx = g.x & 7, lz = g.z & 7;
            MapTileChunk chunk;
            boolean created = false;
            synchronized (region) {
                if (region.getLoadState() != 2) {
                    if (region.isResting() && region.canRequestReload_unsynced()) {
                        region.setBeingWritten(true);
                        map.getMapSaveLoad().requestLoad(region, "nation map");
                    }
                    return false;
                }
                region.registerVisit();
                if (!region.isResting()) return false;
                region.setBeingWritten(true);
                chunk = region.getChunk(lx, lz);
                if (chunk == null) {
                    region.setChunk(lx, lz, chunk = new MapTileChunk(region, g.x, g.z));
                    chunk.setLoadState((byte) 2);
                    region.setAllCachePrepared(false);
                    created = true;
                }
            }
            if (chunk.getLoadState() != 2 || chunk.getLeafTexture().shouldDownloadFromPBO()) return false;
            MapUpdateFastConfig config = new MapUpdateFastConfig(map);
            var shapes = map.getBlockStateShortShapeCache();
            MapTileChunk up = chunk.getNeighbourTileChunk(0, -1, map, false), upLeft = chunk.getNeighbourTileChunk(-1, -1, map, false),
                left = chunk.getNeighbourTileChunk(-1, 0, map, false);
            Set<MapTileChunk> redraw = new HashSet<>();
            for (NationMap.Tile t : g.tiles) {
                int tx = t.x() & 3, tz = t.z() & 3;
                MapTile tile = chunk.getTile(tx, tz);
                KNOWN.put(key(t.x(), t.z()), Arrays.hashCode(t.data()));
                if (tile != null && tile.isLoaded() && map.getWorld().getChunk(t.x(), t.z(), ChunkStatus.FULL, false) != null) {
                    skipped++; // этот чанк игрок сам видит прямо сейчас
                    continue;
                }
                MapBlock[][] blocks = TileCodec.read(t.data(), map.worldBiomeRegistry);
                if (tile == null) tile = map.getTilePool().get(map.getCurrentDimension(), t.x(), t.z());
                for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
                    MapBlock block = blocks[x][z];
                    if (block.getOverlays() != null) block.getOverlays().replaceAll(map.getOverlayManager()::getOriginal);
                    block.fixHeightType(x, z, tile, chunk, up, upLeft, left, block.getEffectiveHeight(shapes, config), true, shapes, config);
                    tile.setBlock(x, z, block);
                }
                tile.setWorldInterpretationVersion(1);
                tile.setWrittenCave(SURFACE, map.getCaveModeDepthConfig());
                chunk.setTile(tx, tz, tile, shapes, map);
                tile.setWrittenOnce(true);
                tile.setLoaded(true);
                redraw.add(chunk);
                TOUCHED.add(region);
                refreshSlopes(region, t.x(), t.z(), redraw);
                applied++;
            }
            if (created) {
                if (chunk.includeInSave()) chunk.setHasHadTerrain();
                map.getMapRegionHighlightsPreparer().prepare(region, lx, lz, false);
            }
            for (MapTileChunk c : redraw) {
                c.updateBuffers(map, map.getWorldBlockTintProvider(), map.getOverlayManager(), false, shapes, config);
                c.setChanged(false);
            }
        }
        return true;
    }

    /** The first pixels of the tiles to the south and east are shaded by the height of this tile. */
    private static void refreshSlopes(MapRegion region, int x, int z, Set<MapTileChunk> redraw) {
        for (int[] d : new int[][] {{0, 1}, {1, 0}, {1, 1}}) {
            int nx = x + d[0], nz = z + d[1];
            if (nx >> 5 != x >> 5 || nz >> 5 != z >> 5) continue; // другой регион, Xaero тоже его не трогает
            MapTileChunk c = region.getChunk(nx >> 2 & 7, nz >> 2 & 7);
            MapTile n = c == null || c.getLoadState() != 2 ? null : c.getTile(nx & 3, nz & 3);
            if (n == null || !n.isLoaded()) continue;
            for (int i = 0; i < (d[0] + d[1] == 2 ? 1 : 16); i++) n.getBlock(d[0] == 1 ? 0 : i, d[1] == 1 ? 0 : i).setSlopeUnknown(true);
            redraw.add(c);
        }
    }

    private static long key(int x, int z) { return (long) x << 32 | z & 0xFFFFFFFFL; }

    /** For tests. */
    public static String report() {
        return "uploaded=" + uploaded + " applied=" + applied + " skipped=" + skipped + " failed=" + failed + " waiting=" + TODO.size() + " unsaved=" + UNSAVED.size()
            + " applyMs=" + applyNanos / 1_000_000 + " worstFrameMs=" + worstNanos / 1_000_000;
    }
}
