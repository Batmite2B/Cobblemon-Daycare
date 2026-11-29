package bat.cobblemondaycare.client;

import bat.cobblemondaycare.network.OpenDaycareScreenS2CPayload;
import bat.cobblemondaycare.network.TerminalDisplayS2CPayload;
import bat.cobblemondaycare.terminal.TerminalDisplayState;

public final class NurseryClientNetworking {
    private static TerminalDisplayState terminalState;

    public static TerminalDisplayState terminalState() {
        return terminalState;
    }

    private NurseryClientNetworking() {
    }

    public static void reset() { terminalState = null; }

    public static void handle(TerminalDisplayS2CPayload payload) {
        terminalState = payload.state();
    }

    public static void handle(bat.cobblemondaycare.network.TerminalEggExportS2CPayload payload) {
        if (net.minecraft.client.Minecraft.getInstance().screen instanceof bat.cobblemondaycare.client.screen.DaycareScreen screen) {
            screen.applyEggExportState(payload);
        }
    }

    public static void handle(OpenDaycareScreenS2CPayload payload) {
        NurseryClientController.handleOpen(payload);
    }
}
