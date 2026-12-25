package bat.cobblemondaycare.client.screen;

import bat.cobblemondaycare.network.DaycareYardPayload;
import bat.cobblemondaycare.network.OpenDaycareScreenS2CPayload;

/** Presentation helpers for the existing status well; the server owns the odds. */
public final class ShinyOddsStatus {
    private ShinyOddsStatus() {}
    public static boolean visible(DaycareYardPayload yard) {
        return yard != null && yard.unlocked() && yard.compatible() && yard.eggPreview() != null;
    }
    public static int statusHeight(int height, DaycareYardPayload yard) {
        return visible(yard) ? (height == 16 ? 10 : 14) : height;
    }
    public static int subtitleOffset(boolean breeding) {
        return breeding ? 10 : 13;
    }
    public static String label(OpenDaycareScreenS2CPayload payload, String localizedLabel) {
        return localizedLabel + ": 1/" + payload.shinyOddsDenominator();
    }
}
