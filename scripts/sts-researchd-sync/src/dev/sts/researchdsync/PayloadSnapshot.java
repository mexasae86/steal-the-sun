package dev.sts.researchdsync;

import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Researchd puts its live team data into packets, and Netty encodes them on another thread. If a second player joins
 * at that moment, the data changes during encoding and the first player is kicked with a ConcurrentModificationException.
 * The payload mixins replace the data with a copy, made on the server thread through the packet's own codec.
 */
public final class PayloadSnapshot {
    private PayloadSnapshot() {}

    public static <T> T copy(StreamCodec<? super RegistryFriendlyByteBuf, T> codec, T live) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread()) return live; // decoding on a client
        RegistryFriendlyByteBuf buf =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess(), ConnectionType.NEOFORGE);
        try {
            codec.encode(buf, live);
            return codec.decode(buf);
        } finally {
            buf.release();
        }
    }
}
