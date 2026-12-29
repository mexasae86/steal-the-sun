package dev.sts.nationmap;

import com.mojang.logging.LogUtils;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;

/**
 * Server side of the nation map (surface of the overworld only).
 * A client uploads each 16x16 map tile its Xaero map writes. The server keeps the newest copy per nation (FTB party)
 * and gives every tile a rising number. Each member has a cursor: tiles after it are sent in small batches, and the
 * cursor moves when the client has saved them. So live sharing and catching up after a break are the same path,
 * and a player of another nation is never sent anything.
 */
@Mod(NationMap.MODID)
public class NationMap {
    public static final String MODID = "sts_nation_map";
    static final int MAX_TILE_BYTES = 16384, BATCH_TILES = 64, BATCH_BYTES = 200_000, SEND_EVERY_TICKS = 5, RESEND_TICKS = 1200,
        SAVE_EVERY_TICKS = 600, UPLOADS_PER_SECOND = 200, UPLOAD_BURST = 2000;

    record Tile(int x, int z, byte[] data) {
        static Tile read(FriendlyByteBuf b) { return new Tile(b.readVarInt(), b.readVarInt(), b.readByteArray(MAX_TILE_BYTES)); }
        void write(FriendlyByteBuf b) { b.writeVarInt(x).writeVarInt(z); b.writeByteArray(data); }
    }

    /** old = explored before the player joined the nation. */
    public record Upload(Tile tile, boolean old) implements CustomPacketPayload {
        static final Type<Upload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "upload"));
        static final StreamCodec<RegistryFriendlyByteBuf, Upload> CODEC = StreamCodec.of((b, p) -> {
            p.tile.write(b);
            b.writeBoolean(p.old);
        }, b -> new Upload(Tile.read(b), b.readBoolean()));
        @Override public Type<Upload> type() { return TYPE; }
    }

    public record Batch(UUID nation, long upTo, List<Tile> tiles) implements CustomPacketPayload {
        static final Type<Batch> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "batch"));
        static final StreamCodec<RegistryFriendlyByteBuf, Batch> CODEC = StreamCodec.of((b, p) -> {
            b.writeUUID(p.nation);
            b.writeVarLong(p.upTo);
            b.writeCollection(p.tiles, (o, t) -> t.write(o));
        }, b -> new Batch(b.readUUID(), b.readVarLong(), b.readList(Tile::read)));
        @Override public Type<Batch> type() { return TYPE; }
    }

    /** saved = false: the batch is on the map, send the next one. saved = true: it is also on the disk, never send it again. */
    public record Ack(UUID nation, long upTo, boolean saved) implements CustomPacketPayload {
        static final Type<Ack> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "ack"));
        static final StreamCodec<RegistryFriendlyByteBuf, Ack> CODEC = StreamCodec.of((b, p) -> b.writeUUID(p.nation).writeVarLong(p.upTo).writeBoolean(p.saved),
            b -> new Ack(b.readUUID(), b.readVarLong(), b.readBoolean()));
        @Override public Type<Ack> type() { return TYPE; }
    }

    /** Sent when a player logs in and when their nation changes. wantOld: also upload what you explored before. */
    public record State(boolean inNation, boolean wantOld) implements CustomPacketPayload {
        static final Type<State> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "state"));
        static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.of((b, p) -> b.writeBoolean(p.inNation).writeBoolean(p.wantOld),
            b -> new State(b.readBoolean(), b.readBoolean()));
        @Override public Type<State> type() { return TYPE; }
    }

    /** Xaero is ready to take tiles. mapId is kept in its map folder, so a deleted or new folder has another one. */
    public record Ready(UUID mapId) implements CustomPacketPayload {
        static final Type<Ready> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "ready"));
        static final StreamCodec<RegistryFriendlyByteBuf, Ready> CODEC = StreamCodec.of((b, p) -> b.writeUUID(p.mapId), b -> new Ready(b.readUUID()));
        @Override public Type<Ready> type() { return TYPE; }
    }

    /** The client has uploaded everything it explored before. */
    public record OldDone() implements CustomPacketPayload {
        static final Type<OldDone> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "old_done"));
        static final StreamCodec<RegistryFriendlyByteBuf, OldDone> CODEC = StreamCodec.unit(new OldDone());
        @Override public Type<OldDone> type() { return TYPE; }
    }

    private static final Logger LOG = LogUtils.getLogger();
    private static final Map<UUID, SharedMap> NATIONS = new HashMap<>();
    /**
     * Players who already gave their first nation the map they had. Only the first nation gets it: a map on the
     * player's computer also holds what the old nation shared, and that must not go to the next one.
     */
    private static final Set<UUID> GAVE_OLD = new HashSet<>();
    /** Online player -> the nation the client was told about. */
    private static final Map<UUID, Optional<UUID>> TOLD = new HashMap<>();
    private static final Map<UUID, UUID> MAP_IDS = new HashMap<>();
    private static final Map<UUID, int[]> UPLOADS_LEFT = new HashMap<>();
    private static Path folder;
    /** Player -> tick of the batch that is not confirmed yet. */
    private static final Map<UUID, Integer> WAITING = new HashMap<>();
    /** Player -> tiles sent, bytes sent, tiles received, bytes received. */
    private static final Map<String, long[]> STATS = new TreeMap<>();

    public NationMap(IEventBus modBus) {
        modBus.addListener(NationMap::register);
        NeoForge.EVENT_BUS.addListener(NationMap::tick);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> forget(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent e) -> open(e.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> close());
        if (FMLEnvironment.dist == Dist.CLIENT) NationMapClient.init();
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToServer(Upload.TYPE, Upload.CODEC, NationMap::onUpload);
        r.playToServer(Ack.TYPE, Ack.CODEC, NationMap::onAck);
        r.playToServer(Ready.TYPE, Ready.CODEC, (p, c) -> {
            forgetProgress(c.player().getUUID());
            MAP_IDS.put(c.player().getUUID(), p.mapId);
        });
        r.playToServer(OldDone.TYPE, OldDone.CODEC, NationMap::onOldDone);
        r.playToClient(State.TYPE, State.CODEC, (p, c) -> NationMapClient.state(p));
        r.playToClient(Batch.TYPE, Batch.CODEC, (p, c) -> NationMapClient.receive(p));
    }

    /** The nation is the FTB party that Warring Nations keeps for it. Null for a player without one. */
    private static UUID nationOf(UUID player) {
        return FTBTeamsAPI.api().getManager().getTeamForPlayerID(player).filter(t -> t.isPartyTeam()).map(t -> t.getId()).orElse(null);
    }

    private static void open(MinecraftServer server) {
        folder = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(MODID);
        try {
            Files.createDirectories(folder);
            Path file = folder.resolve("gave_old.txt");
            if (Files.exists(file)) for (String line : Files.readAllLines(file)) GAVE_OLD.add(UUID.fromString(line));
        } catch (IOException | IllegalArgumentException e) {
            LOG.error("[sts_nation_map] cannot read {}", folder, e);
        }
    }

    private static void close() {
        NATIONS.values().forEach(SharedMap::save);
        NATIONS.clear();
        GAVE_OLD.clear();
        TOLD.clear();
        WAITING.clear();
        UPLOADS_LEFT.clear();
        MAP_IDS.clear();
    }

    private static void forget(UUID player) {
        TOLD.remove(player);
        UPLOADS_LEFT.remove(player);
        MAP_IDS.remove(player);
        forgetProgress(player);
    }

    private static void forgetProgress(UUID player) {
        WAITING.remove(player);
        NATIONS.values().forEach(s -> s.endSession(player));
    }

    private static SharedMap mapOf(UUID nation) { return NATIONS.computeIfAbsent(nation, id -> new SharedMap(folder, id)); }

    private static void onUpload(Upload p, IPayloadContext c) {
        // Наш клиент шлет до 100 кусков в секунду, поэтому лимит задевает только чужой код
        int[] left = UPLOADS_LEFT.computeIfAbsent(c.player().getUUID(), k -> new int[] {UPLOAD_BURST});
        if (left[0] <= 0 || c.player().level().dimension() != Level.OVERWORLD
            || !c.player().level().getWorldBorder().isWithinBounds(new ChunkPos(p.tile.x, p.tile.z))) return;
        left[0]--;
        UUID player = c.player().getUUID(), nation = nationOf(player);
        if (nation != null && mapOf(nation).add(player, p.tile, p.old)) stat(c.player().getGameProfile().getName(), 2, p.tile.data.length);
    }

    private static void onAck(Ack p, IPayloadContext c) {
        UUID player = c.player().getUUID();
        if (!p.saved) WAITING.remove(player);
        UUID mapId = MAP_IDS.get(player);
        if (mapId != null && p.nation.equals(nationOf(player))) mapOf(p.nation).confirm(player, mapId, p.upTo, p.saved);
    }

    private static void onOldDone(OldDone p, IPayloadContext c) {
        UUID player = c.player().getUUID();
        if (nationOf(player) == null || !GAVE_OLD.add(player)) return;
        try {
            Files.write(folder.resolve("gave_old.txt"), GAVE_OLD.stream().map(UUID::toString).toList());
        } catch (IOException e) {
            LOG.error("[sts_nation_map] cannot save the player list", e);
        }
    }

    private static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int now = server.getTickCount();
        if (now % 20 == 0) UPLOADS_LEFT.values().forEach(left -> left[0] = Math.min(UPLOAD_BURST, left[0] + UPLOADS_PER_SECOND));
        if (now % SAVE_EVERY_TICKS == 0) NATIONS.values().forEach(SharedMap::save);
        if (now % SEND_EVERY_TICKS != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID(), nation = nationOf(id);
            Optional<UUID> told = Optional.ofNullable(nation);
            if (!told.equals(TOLD.put(id, told))) {
                WAITING.remove(id);
                PacketDistributor.sendToPlayer(player, new State(nation != null, nation != null && !GAVE_OLD.contains(id)));
            }
            Integer since = WAITING.get(id);
            if (since != null && now - since < RESEND_TICKS || player.level().dimension() != Level.OVERWORLD) continue;
            UUID mapId = MAP_IDS.get(id);
            if (nation == null || mapId == null) continue;
            SharedMap s = mapOf(nation);
            long upTo = s.position(id, mapId);
            int bytes = 0;
            List<Tile> tiles = new ArrayList<>();
            for (SharedMap.Stored t : s.after(upTo)) {
                if (tiles.size() >= BATCH_TILES || bytes > BATCH_BYTES) break;
                upTo = t.seq();
                if (t.author().equals(id)) continue;
                tiles.add(t.tile());
                bytes += t.tile().data.length;
            }
            if (tiles.isEmpty()) {
                s.confirm(id, mapId, upTo, false);
                continue;
            }
            for (Tile t : tiles) stat(player.getGameProfile().getName(), 0, t.data.length);
            WAITING.put(id, now);
            PacketDistributor.sendToPlayer(player, new Batch(nation, upTo, tiles));
        }
    }

    private static void stat(String name, int at, int bytes) {
        long[] s = STATS.computeIfAbsent(name, k -> new long[4]);
        s[at]++;
        s[at + 1] += bytes;
    }

    /** For tests: who was sent and who uploaded how much. */
    public static String report() {
        StringBuilder b = new StringBuilder();
        NATIONS.forEach((n, s) -> b.append("nation ").append(n).append(' ').append(s).append('\n'));
        b.append("gaveOld=").append(GAVE_OLD.size()).append('\n');
        STATS.forEach((n, s) -> b.append(n).append(" sentTo=").append(s[0]).append(" tiles/").append(s[1])
            .append(" B, uploaded=").append(s[2]).append(" tiles/").append(s[3]).append(" B\n"));
        return b.toString();
    }
}
