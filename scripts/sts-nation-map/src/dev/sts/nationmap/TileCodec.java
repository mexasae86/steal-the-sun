package dev.sts.nationmap;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import xaero.map.region.MapBlock;
import xaero.map.region.MapTile;
import xaero.map.region.Overlay;

/**
 * One 16x16 map tile as bytes: what Xaero stores per pixel, without the slopes, which depend on the neighbours.
 * Blocks and biomes go by name, because their numbers change when mods are added or removed and the server keeps tiles for months.
 */
final class TileCodec {
    private static final int MAX_RAW = 65536;
    private static final byte FORMAT = 1;
    private static final Map<BlockState, String> NAMES = new HashMap<>();
    private static final Map<String, BlockState> STATES = new HashMap<>();

    static byte[] write(MapTile tile) {
        List<String> names = new ArrayList<>();
        FriendlyByteBuf b = new FriendlyByteBuf(Unpooled.buffer(2048));
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) b.writeVarInt(index(names, name(tile.getBlock(x, z).getState())));
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            ResourceKey<Biome> key = tile.getBlock(x, z).getBiome();
            b.writeVarInt(index(names, key == null ? "" : key.location().toString()));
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
                b.writeVarInt(index(names, name(o.getState()))).writeByte(light(o.getParametres() >> 4) << 4 | o.getOpacity());
            }
        }
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        FriendlyByteBuf all = new FriendlyByteBuf(Unpooled.buffer(4096));
        all.writeByte(FORMAT);
        all.writeCollection(names, FriendlyByteBuf::writeUtf);
        all.writeBytes(b);
        deflater.setInput(all.array(), 0, all.writerIndex());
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
        if (b.readByte() != FORMAT) throw new DataFormatException("unknown tile format");
        List<String> names = b.readList(FriendlyByteBuf::readUtf);
        BlockState[] states = new BlockState[256];
        List<ResourceKey<Biome>> keys = new ArrayList<>(256);
        int[] heights = new int[256], tops = new int[256];
        byte[] lights = new byte[256];
        for (int i = 0; i < 256; i++) states[i] = state(names.get(b.readVarInt()));
        for (int i = 0; i < 256; i++) keys.add(biome(names.get(b.readVarInt()), biomes));
        for (int i = 0; i < 256; i++) heights[i] = b.readShort();
        for (int i = 0; i < 256; i++) tops[i] = heights[i] + b.readUnsignedByte();
        for (int i = 0; i < 256; i++) lights[i] = b.readByte();
        MapBlock[][] blocks = new MapBlock[16][16];
        for (int i = 0; i < 256; i++) {
            MapBlock block = new MapBlock();
            block.prepareForWriting(heights[i]);
            int n = b.readByte();
            for (int k = 0; k < n; k++) {
                BlockState state = state(names.get(b.readVarInt()));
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

    private static int index(List<String> names, String name) {
        int i = names.indexOf(name);
        if (i >= 0) return i;
        names.add(name);
        return names.size() - 1;
    }

    private static String name(BlockState state) {
        // UnknownBlockState карты (блок удаленного мода) не в реестре
        return NAMES.computeIfAbsent(state, s -> Block.BLOCK_STATE_REGISTRY.getId(s) < 0 ? "minecraft:air" : BlockStateParser.serialize(s));
    }

    private static BlockState state(String name) {
        return STATES.computeIfAbsent(name, n -> {
            try {
                return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), n, false).blockState();
            } catch (CommandSyntaxException e) {
                return Blocks.AIR.defaultBlockState(); // такого блока в паке больше нет
            }
        });
    }

    private static ResourceKey<Biome> biome(String name, Registry<Biome> biomes) {
        ResourceKey<Biome> key = name.isEmpty() ? null : ResourceKey.create(Registries.BIOME, ResourceLocation.parse(name));
        return key != null && biomes.containsKey(key) ? key : null;
    }

    private static int light(int bits) { return bits & 15; }
    private static boolean glowing(BlockState state) { return state.getLightEmission() >= 0.5; } // как MapWriter.isGlowing
}
