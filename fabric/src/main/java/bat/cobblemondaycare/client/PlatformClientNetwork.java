package bat.cobblemondaycare.client;

import bat.cobblemondaycare.network.OpenDaycareScreenS2CPayload;
import bat.cobblemondaycare.network.TerminalDisplayS2CPayload;
import bat.cobblemondaycare.network.TerminalEggExportS2CPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class PlatformClientNetwork {
    private PlatformClientNetwork() {}
    public static void register() {
        ClientPlayConnectionEvents.INIT.register((handler, client) -> NurseryClientNetworking.reset());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> NurseryClientNetworking.reset());
        ClientPlayNetworking.registerGlobalReceiver(TerminalDisplayS2CPayload.TYPE, (payload, ctx) -> NurseryClientNetworking.handle(payload));
        ClientPlayNetworking.registerGlobalReceiver(TerminalEggExportS2CPayload.TYPE, (payload, ctx) -> ctx.client().execute(() -> NurseryClientNetworking.handle(payload)));
        ClientPlayNetworking.registerGlobalReceiver(OpenDaycareScreenS2CPayload.TYPE, (payload, ctx) -> ctx.client().execute(() -> NurseryClientNetworking.handle(payload)));
    }
    public static boolean canSend(CustomPacketPayload.Type<?> type) { return ClientPlayNetworking.canSend(type); }
    public static void send(CustomPacketPayload payload) { ClientPlayNetworking.send(payload); }
}
