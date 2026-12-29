package dev.sts.nationmap;

import com.mojang.logging.LogUtils;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import org.slf4j.Logger;

/**
 * The shared map of one nation. In memory it holds the newest copy of every tile; on the disk it is a log
 * (nation.tiles) that new tiles are added to, so a save never rewrites the whole map, plus a small list of how far
 * each member is (nation.members).
 */
final class SharedMap {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int FORMAT = 0x53544D31;

    record Stored(long seq, UUID author, NationMap.Tile tile) {}

    /** mapId names the map folder on the player's computer: after a reinstall it is a new one and everything is sent again. */
    private record Progress(UUID mapId, long upTo) {}

    private final Path tilesFile, membersFile;
    private final Map<Long, Stored> byChunk = new HashMap<>();
    private final TreeMap<Long, Stored> bySeq = new TreeMap<>();
    /** What a member has on the disk, and what was put on the map in this session (lost if the game crashes). */
    private final Map<UUID, Progress> saved = new HashMap<>();
    private final Map<UUID, Long> shown = new HashMap<>();
    private final List<Stored> toWrite = new ArrayList<>();
    private long lastSeq;
    private boolean rewrite, membersChanged;

    SharedMap(Path folder, UUID nation) {
        tilesFile = folder.resolve(nation + ".tiles");
        membersFile = folder.resolve(nation + ".members");
        load();
    }

    /** Old tiles come from a map explored before joining, so they never replace what the nation already has. */
    boolean add(UUID author, NationMap.Tile tile, boolean old) {
        Stored now = byChunk.get(key(tile));
        if (now != null && (old || Arrays.equals(now.tile.data(), tile.data()))) return false;
        Stored s = new Stored(lastSeq + 1, author, tile);
        put(s);
        toWrite.add(s);
        return true;
    }

    private void put(Stored s) {
        Stored before = byChunk.put(key(s.tile), s);
        if (before != null) bySeq.remove(before.seq);
        bySeq.put(s.seq, s);
        lastSeq = Math.max(lastSeq, s.seq);
    }

    Iterable<Stored> after(long seq) { return bySeq.tailMap(seq, false).values(); }

    long position(UUID player, UUID mapId) {
        Progress p = saved.get(player);
        return Math.max(p != null && p.mapId.equals(mapId) ? p.upTo : 0, shown.getOrDefault(player, 0L));
    }

    void confirm(UUID player, UUID mapId, long upTo, boolean onDisk) {
        if (upTo > lastSeq) return;
        if (onDisk) {
            saved.merge(player, new Progress(mapId, upTo), (a, b) -> a.mapId.equals(b.mapId) && a.upTo > b.upTo ? a : b);
            membersChanged = true;
        } else shown.merge(player, upTo, Math::max);
    }

    void endSession(UUID player) { shown.remove(player); }

    void save() {
        try {
            if (rewrite) {
                Path tmp = tilesFile.resolveSibling(tilesFile.getFileName() + ".tmp");
                try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))) {
                    out.writeInt(FORMAT);
                    for (Stored s : bySeq.values()) write(out, s);
                }
                Files.move(tmp, tilesFile, StandardCopyOption.REPLACE_EXISTING);
                rewrite = false;
                toWrite.clear();
            } else if (!toWrite.isEmpty()) {
                rewrite = true; // если запись оборвется, в следующий раз файл пишется заново
                boolean fresh = Files.notExists(tilesFile);
                try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(
                    Files.newOutputStream(tilesFile, StandardOpenOption.CREATE, StandardOpenOption.APPEND)))) {
                    if (fresh) out.writeInt(FORMAT);
                    for (Stored s : toWrite) write(out, s);
                }
                rewrite = false;
                toWrite.clear();
            }
            if (membersChanged) {
                Path tmp = membersFile.resolveSibling(membersFile.getFileName() + ".tmp");
                Files.write(tmp, saved.entrySet().stream().map(e -> e.getKey() + " " + e.getValue().mapId + " " + e.getValue().upTo).toList());
                Files.move(tmp, membersFile, StandardCopyOption.REPLACE_EXISTING);
                membersChanged = false;
            }
        } catch (IOException e) {
            LOG.error("[sts_nation_map] cannot save {}", tilesFile, e);
        }
    }

    private static void write(DataOutputStream out, Stored s) throws IOException {
        out.writeInt(s.tile.data().length);
        out.writeLong(s.seq);
        out.writeLong(s.author.getMostSignificantBits());
        out.writeLong(s.author.getLeastSignificantBits());
        out.writeInt(s.tile.x());
        out.writeInt(s.tile.z());
        out.write(s.tile.data());
    }

    private void load() {
        if (Files.exists(tilesFile)) {
            int records = 0;
            try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(tilesFile)))) {
                if (in.readInt() != FORMAT) throw new IOException("unknown format");
                while (in.available() > 0) {
                    int length = in.readInt();
                    if (length < 0 || length > NationMap.MAX_TILE_BYTES) throw new IOException("bad record");
                    long seq = in.readLong();
                    UUID author = new UUID(in.readLong(), in.readLong());
                    int x = in.readInt(), z = in.readInt();
                    byte[] data = new byte[length];
                    in.readFully(data);
                    put(new Stored(seq, author, new NationMap.Tile(x, z, data)));
                    records++;
                }
            } catch (IOException e) {
                // сервер упал посреди записи: все до оборванной записи цело
                LOG.warn("[sts_nation_map] {} is damaged after {} records, keeping those", tilesFile, records, e);
                try {
                    Files.copy(tilesFile, tilesFile.resolveSibling(tilesFile.getFileName() + ".damaged"), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException copy) {
                    LOG.error("[sts_nation_map] cannot keep a copy of the damaged file", copy);
                }
                rewrite = true;
            }
            if (records > 1000 && records > 2 * byChunk.size()) rewrite = true; // в журнале больше половины старых копий
        }
        if (Files.exists(membersFile)) try {
            for (String line : Files.readAllLines(membersFile)) {
                String[] p = line.split(" ");
                saved.put(UUID.fromString(p[0]), new Progress(UUID.fromString(p[1]), Math.min(Long.parseLong(p[2]), lastSeq)));
            }
        } catch (IOException | RuntimeException e) {
            LOG.warn("[sts_nation_map] cannot read {}, members get the whole map again", membersFile, e);
        }
    }

    private static long key(NationMap.Tile t) { return (long) t.x() << 32 | t.z() & 0xFFFFFFFFL; }

    @Override public String toString() {
        return "tiles=" + byChunk.size() + " bytes=" + byChunk.values().stream().mapToLong(t -> t.tile.data().length).sum()
            + " lastSeq=" + lastSeq + " saved=" + saved.values().stream().map(Progress::upTo).toList() + " shown=" + shown.values();
    }
}
