package bat.cobblemondaycare.network;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class PlatformNetwork {
    private static final List<Consumer<PayloadRegistrar>> REGISTRATIONS = new ArrayList<>();
    private static final Map<CustomPacketPayload.Type<?>, Consumer<CustomPacketPayload>> CLIENT = new HashMap<>();
    private static final Map<CustomPacketPayload.Type<?>, BiConsumer<CustomPacketPayload,ServerPlayer>> SERVER = new HashMap<>();
    private PlatformNetwork() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("3").optional();
        REGISTRATIONS.forEach(entry -> entry.accept(registrar));
    }
    public static <T extends CustomPacketPayload> void s2c(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        REGISTRATIONS.add(registrar -> registrar.playToClient(type, codec, (payload, ctx) -> {
            var handler = CLIENT.get(type);
            if (handler != null) handler.accept(payload);
        }));
    }
    public static <T extends CustomPacketPayload> void c2s(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        REGISTRATIONS.add(registrar -> registrar.playToServer(type, codec, (payload, ctx) -> {
            var handler = SERVER.get(type);
            if (handler != null && ctx.player() instanceof ServerPlayer serverPlayer) handler.accept(payload, serverPlayer);
        }));
    }
    @SuppressWarnings("unchecked")
    public static <T extends CustomPacketPayload> void receiveServer(CustomPacketPayload.Type<T> type, BiConsumer<T,ServerPlayer> callback) {
        SERVER.put(type, (payload, player) -> callback.accept((T) payload, player));
    }
    @SuppressWarnings("unchecked")
    public static <T extends CustomPacketPayload> void receiveClient(CustomPacketPayload.Type<T> type, Consumer<T> callback) {
        CLIENT.put(type, payload -> callback.accept((T) payload));
    }
    public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return NetworkRegistry.hasChannel(player.connection, type.id());
    }
    public static void send(ServerPlayer player, CustomPacketPayload payload) { PacketDistributor.sendToPlayer(player, payload); }
}
