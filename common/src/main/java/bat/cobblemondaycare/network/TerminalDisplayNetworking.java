package bat.cobblemondaycare.network;

import bat.cobblemondaycare.nursery.service.NurseryService;
import bat.cobblemondaycare.terminal.TerminalDisplayState;
import net.minecraft.server.level.ServerPlayer;

import bat.cobblemondaycare.platform.PlatformEvents;
import java.util.Map;
import java.util.WeakHashMap;

public final class TerminalDisplayNetworking {
    private static final Map<ServerPlayer, TerminalDisplayState> LAST_SENT = new WeakHashMap<>();
    private TerminalDisplayNetworking() {}

    public static void register() {
        PlatformNetwork.s2c(TerminalDisplayS2CPayload.TYPE, TerminalDisplayS2CPayload.STREAM_CODEC);
        PlatformEvents.playerJoin(TerminalDisplayNetworking::sync);
        PlatformEvents.playerLeave(LAST_SENT::remove);
        PlatformEvents.serverTick(server -> {
            if (server.getTickCount() % 20 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    sync(player);
                }
            }
        });
    }

    private static void sync(ServerPlayer player) {
        if (!PlatformNetwork.canSend(player, TerminalDisplayS2CPayload.TYPE)) {
            return;
        }
        TerminalDisplayState current = NurseryService.getInstance().getTerminalDisplayState(player);
        if (!current.equals(LAST_SENT.get(player))) {
            PlatformNetwork.send(player, new TerminalDisplayS2CPayload(current));
            LAST_SENT.put(player, current);
        }
    }
}
