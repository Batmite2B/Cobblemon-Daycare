package bat.cobblemondaycare.nest;

public final class NestShinyVisual {
    public static final int MAX_MODEL = 36;
    private static final int AMBIENT_INTERVAL = 160;

    private NestShinyVisual() {
    }

    static int model(int n, boolean bl) {
        if (!bl) {
            return n;
        }
        return switch (n) {
            case 1 -> 23;
            case 2 -> 24;
            case 3 -> 25;
            case 4 -> 21;
            case 5 -> 26;
            case 6 -> 27;
            case 7 -> 19;
            case 8 -> 28;
            case 9 -> 22;
            case 10 -> 29;
            case 11 -> 30;
            case 12 -> 31;
            case 13 -> 32;
            case 14 -> 33;
            case 15 -> 34;
            case 16 -> 35;
            case 17 -> 36;
            case 18 -> 20;
            default -> n;
        };
    }

    static int visibleModel(int n) {
        return n >= 0 && n <= 36 ? n : 0;
    }

    static boolean ambientTick(long l, long l2, int n) {
        return Math.floorMod(l + (long)Long.hashCode(l2 * -7046029254386353131L) + (long)n * 37L, 160) == 0;
    }
}

