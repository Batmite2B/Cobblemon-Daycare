package bat.cobblemondaycare.network;

import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class PlatformNetwork {
    private PlatformNetwork() {}
    public static <T extends CustomPacketPayload> void s2c(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.playS2C().register(type, codec);
    }
    public static <T extends CustomPacketPayload> void c2s(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.playC2S().register(type, codec);
    }
    public static <T extends CustomPacketPayload> void receiveServer(CustomPacketPayload.Type<T> type, BiConsumer<T,ServerPlayer> callback) {
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> callback.accept(payload, context.player()));
    }
    public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return ServerPlayNetworking.canSend(player, type);
    }
    public static void send(ServerPlayer player, CustomPacketPayload payload) { ServerPlayNetworking.send(player, payload); }
}
