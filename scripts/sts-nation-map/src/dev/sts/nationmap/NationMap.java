package dev.sts.nationmap;

import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server side of the nation map (test version: kept in memory, overworld only).
 * A client uploads each 16x16 map tile its Xaero map writes. The server keeps the newest copy per nation (FTB party)
 * and gives every tile a rising number. Each member has a cursor: tiles after it are sent in small batches, and the
 * cursor moves when the client has saved them. So live sharing and catching up after a break are the same path,
 * and a player of another nation is never sent anything.
 */
@Mod(NationMap.MODID)
public class NationMap {
    public static final String MODID = "sts_nation_map";
    static final int MAX_TILE_BYTES = 16384, BATCH_TILES = 64, BATCH_BYTES = 200_000, SEND_EVERY_TICKS = 5, RESEND_TICKS = 1200;

    record Tile(int x, int z, byte[] data) {
        static Tile read(FriendlyByteBuf b) { return new Tile(b.readVarInt(), b.readVarInt(), b.readByteArray(MAX_TILE_BYTES)); }
        void write(FriendlyByteBuf b) { b.writeVarInt(x).writeVarInt(z); b.writeByteArray(data); }
    }

    public record Upload(Tile tile) implements CustomPacketPayload {
        static final Type<Upload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "upload"));
        static final StreamCodec<RegistryFriendlyByteBuf, Upload> CODEC = StreamCodec.of((b, p) -> p.tile.write(b), b -> new Upload(Tile.read(b)));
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

    private record Stored(long seq, UUID author, Tile tile) {}

    private static class Shared {
        long lastSeq = 0;
        final Map<Long, Stored> byChunk = new HashMap<>();
        final TreeMap<Long, Stored> bySeq = new TreeMap<>();
        /** What a member has on the disk, and what was put on the map in this session (lost if the game crashes). */
        final Map<UUID, Long> cursors = new HashMap<>(), shown = new HashMap<>();
    }

    private static final Map<UUID, Shared> NATIONS = new HashMap<>();
    /** Player -> tick of the batch that is not confirmed yet. */
    private static final Map<UUID, Integer> WAITING = new HashMap<>();
    /** Player -> tiles sent, bytes sent, tiles received, bytes received. */
    private static final Map<String, long[]> STATS = new TreeMap<>();

    public NationMap(IEventBus modBus) {
        modBus.addListener(NationMap::register);
        NeoForge.EVENT_BUS.addListener(NationMap::tick);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            WAITING.remove(e.getEntity().getUUID());
            NATIONS.values().forEach(s -> s.shown.remove(e.getEntity().getUUID()));
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> { NATIONS.clear(); WAITING.clear(); });
        if (FMLEnvironment.dist == Dist.CLIENT) NationMapClient.init();
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToServer(Upload.TYPE, Upload.CODEC, NationMap::onUpload);
        r.playToServer(Ack.TYPE, Ack.CODEC, NationMap::onAck);
        r.playToClient(Batch.TYPE, Batch.CODEC, (p, c) -> NationMapClient.receive(p));
    }

    /** The nation is the FTB party that Warring Nations keeps for it. Null for a player without one. */
    private static UUID nationOf(UUID player) {
        return FTBTeamsAPI.api().getManager().getTeamForPlayerID(player).filter(t -> t.isPartyTeam()).map(t -> t.getId()).orElse(null);
    }

    private static void onUpload(Upload p, IPayloadContext c) {
        if (c.player().level().dimension() != Level.OVERWORLD) return;
        UUID player = c.player().getUUID(), nation = nationOf(player);
        if (nation == null) return;
        Shared s = NATIONS.computeIfAbsent(nation, k -> new Shared());
        long key = (long) p.tile.x << 32 | p.tile.z & 0xFFFFFFFFL;
        Stored old = s.byChunk.get(key);
        if (old != null && Arrays.equals(old.tile.data, p.tile.data)) return;
        if (old != null) s.bySeq.remove(old.seq);
        Stored now = new Stored(++s.lastSeq, player, p.tile);
        s.byChunk.put(key, now);
        s.bySeq.put(now.seq, now);
        stat(c.player().getGameProfile().getName(), 2, p.tile.data.length);
    }

    private static void onAck(Ack p, IPayloadContext c) {
        UUID player = c.player().getUUID();
        if (!p.saved) WAITING.remove(player);
        Shared s = NATIONS.get(p.nation);
        if (s != null && p.nation.equals(nationOf(player)) && p.upTo <= s.lastSeq) (p.saved ? s.cursors : s.shown).merge(player, p.upTo, Math::max);
    }

    private static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int now = server.getTickCount();
        if (now % SEND_EVERY_TICKS != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            Integer since = WAITING.get(id);
            if (since != null && now - since < RESEND_TICKS || player.level().dimension() != Level.OVERWORLD) continue;
            UUID nation = nationOf(id);
            Shared s = nation == null ? null : NATIONS.get(nation);
            if (s == null) continue;
            long upTo = Math.max(s.cursors.getOrDefault(id, 0L), s.shown.getOrDefault(id, 0L));
            int bytes = 0;
            List<Tile> tiles = new ArrayList<>();
            for (Stored t : s.bySeq.tailMap(upTo, false).values()) {
                if (tiles.size() >= BATCH_TILES || bytes > BATCH_BYTES) break;
                upTo = t.seq;
                if (t.author.equals(id)) continue;
                tiles.add(t.tile);
                bytes += t.tile.data.length;
            }
            if (tiles.isEmpty()) {
                if (upTo > 0) s.shown.put(id, upTo);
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
        NATIONS.forEach((n, s) -> b.append("nation ").append(n).append(" tiles=").append(s.byChunk.size())
            .append(" bytes=").append(s.byChunk.values().stream().mapToLong(t -> t.tile.data.length).sum())
            .append(" lastSeq=").append(s.lastSeq).append(" saved=").append(s.cursors.values()).append(" shown=").append(s.shown.values()).append('\n'));
        STATS.forEach((n, s) -> b.append(n).append(" sentTo=").append(s[0]).append(" tiles/").append(s[1])
            .append(" B, uploaded=").append(s[2]).append(" tiles/").append(s[3]).append(" B\n"));
        return b.toString();
    }
}
