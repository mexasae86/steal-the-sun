package dev.sts.nationmap;

import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import xaero.map.region.MapBlock;
import xaero.map.region.MapTile;
import xaero.map.region.Overlay;

/** One 16x16 map tile as bytes: what Xaero stores per pixel, without the slopes, which depend on the neighbours. */
final class TileCodec {
    private static final int MAX_RAW = 65536;

    static byte[] write(MapTile tile, Registry<Biome> biomes) {
        FriendlyByteBuf b = new FriendlyByteBuf(Unpooled.buffer(2048));
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) b.writeVarInt(id(tile.getBlock(x, z).getState()));
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            ResourceKey<Biome> key = tile.getBlock(x, z).getBiome();
            Biome biome = key == null ? null : biomes.get(key);
            b.writeVarInt(biome == null ? 0 : biomes.getId(biome) + 1);
        }
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) b.writeShort(tile.getBlock(x, z).getHeight());
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) b.writeByte(tile.getBlock(x, z).getTopHeight() - tile.getBlock(x, z).getHeight());
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) b.writeByte(light(tile.getBlock(x, z).getParametres() >> 8));
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            MapBlock block = tile.getBlock(x, z);
            int n = block.getNumberOfOverlays();
            b.writeByte(n);
            for (int i = 0; i < n; i++) {
                Overlay o = block.getOverlays().get(i);
                b.writeVarInt(id(o.getState())).writeByte(light(o.getParametres() >> 4) << 4 | o.getOpacity());
            }
        }
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        deflater.setInput(b.array(), 0, b.writerIndex());
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] part = new byte[4096];
        while (!deflater.finished()) out.write(part, 0, deflater.deflate(part));
        deflater.end();
        return out.toByteArray();
    }

    static MapBlock[][] read(byte[] data, Registry<Biome> biomes) throws DataFormatException {
        byte[] raw = new byte[MAX_RAW];
        Inflater inflater = new Inflater();
        inflater.setInput(data);
        int length = inflater.inflate(raw);
        inflater.end();
        FriendlyByteBuf b = new FriendlyByteBuf(Unpooled.wrappedBuffer(raw, 0, length));
        BlockState[] states = new BlockState[256];
        List<ResourceKey<Biome>> keys = new ArrayList<>(256);
        int[] heights = new int[256], tops = new int[256];
        byte[] lights = new byte[256];
        for (int i = 0; i < 256; i++) states[i] = Block.stateById(b.readVarInt());
        for (int i = 0; i < 256; i++) keys.add(biomes.getHolder(b.readVarInt() - 1).map(h -> h.key()).orElse(null));
        for (int i = 0; i < 256; i++) heights[i] = b.readShort();
        for (int i = 0; i < 256; i++) tops[i] = heights[i] + b.readUnsignedByte();
        for (int i = 0; i < 256; i++) lights[i] = b.readByte();
        MapBlock[][] blocks = new MapBlock[16][16];
        for (int i = 0; i < 256; i++) {
            MapBlock block = new MapBlock();
            block.prepareForWriting(heights[i]);
            int n = b.readByte();
            for (int k = 0; k < n; k++) {
                BlockState state = Block.stateById(b.readVarInt());
                int packed = b.readUnsignedByte();
                Overlay o = new Overlay(state, (byte) (packed >> 4), glowing(state));
                o.increaseOpacity(packed & 15);
                block.addOverlay(o);
            }
            block.write(states[i], heights[i], tops[i], keys.get(i), lights[i], glowing(states[i]), false);
            blocks[i >> 4][i & 15] = block;
        }
        return blocks;
    }

    private static int id(BlockState state) { return Math.max(0, Block.BLOCK_STATE_REGISTRY.getId(state)); }
    private static int light(int bits) { return bits & 15; }
    private static boolean glowing(BlockState state) { return state.getLightEmission() >= 0.5; } // как MapWriter.isGlowing
}
