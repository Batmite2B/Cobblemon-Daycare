package bat.cobblemondaycare.client;

import bat.cobblemondaycare.network.OpenDaycareScreenS2CPayload;
import bat.cobblemondaycare.network.PlatformNetwork;
import bat.cobblemondaycare.network.TerminalDisplayS2CPayload;
import bat.cobblemondaycare.network.TerminalEggExportS2CPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class PlatformClientNetwork {
    private PlatformClientNetwork() {}
    public static void register() {
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> NurseryClientNetworking.reset());
        PlatformNetwork.receiveClient(TerminalDisplayS2CPayload.TYPE, NurseryClientNetworking::handle);
        PlatformNetwork.receiveClient(TerminalEggExportS2CPayload.TYPE, NurseryClientNetworking::handle);
        PlatformNetwork.receiveClient(OpenDaycareScreenS2CPayload.TYPE, NurseryClientNetworking::handle);
    }
    public static boolean canSend(CustomPacketPayload.Type<?> type) {
        var listener = Minecraft.getInstance().getConnection();
        return listener != null && NetworkRegistry.hasChannel(listener, type.id());
    }
    public static void send(CustomPacketPayload payload) {
        if (canSend(payload.type())) PacketDistributor.sendToServer(payload);
    }
}
