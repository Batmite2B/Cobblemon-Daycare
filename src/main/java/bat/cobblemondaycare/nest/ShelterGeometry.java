package bat.cobblemondaycare.nest;

final class ShelterGeometry {
    static final int OPEN = 0;
    static final int COVER = 1;
    static final int SOLID = 2;
    static final int RACK = 3;
    private static final int ROOF_HEIGHT = 8;
    private static final int SIDE_DISTANCE = 12;
    private static final int MAX_RACK_DROP = 8;
    private static final int[][] SIDES = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final Assessment SHELTERED = new Assessment(Problem.NONE, 3);
    private static final Assessment MISSING_ROOF = new Assessment(Problem.ROOF, 0);
    private static final Assessment UNVERIFIED = new Assessment(Problem.UNVERIFIED, 0);

    static boolean check(int n, int n2, int n3, Blocks blocks) {
        return ShelterGeometry.assess(n, n2, n3, blocks).problem() == Problem.NONE;
    }

    static Assessment diagnose(int n4, int n5, int n6, Blocks blocks) {
        boolean[] blArray = new boolean[]{false};
        Assessment assessment = ShelterGeometry.assess(n4, n5, n6, (n, n2, n3) -> {
            int cell = blocks.at(n, n2, n3);
            if (cell < 0) {
                blArray[0] = true;
            }
            return cell;
        });
        return blArray[0] && assessment.problem() != Problem.NONE ? UNVERIFIED : assessment;
    }

    static Assessment assess(int n, int n2, int n3, Blocks blocks) {
        int n4 = ShelterGeometry.roof(n, n2, n3, blocks);
        if (n4 < 0) {
            return MISSING_ROOF;
        }
        int n5 = 0;
        for (int[] nArray : SIDES) {
            if (ShelterGeometry.roof(n + nArray[0], n2, n3 + nArray[1], blocks) < 0) continue;
            ++n5;
        }
        if (n5 < 2) {
            return MISSING_ROOF;
        }
        int n6 = ShelterGeometry.protectedSides(n, n2, n3, n4, blocks);
        if (n6 == 3) {
            return SHELTERED;
        }
        int n7 = n2;
        while (n2 - n7 < 8 && blocks.at(n, n7 - 2, n3) == 3) {
            --n7;
        }
        if (n7 != n2 && (n2 - n7 < 8 || blocks.at(n, n7 - 2, n3) != 3)) {
            n6 = Math.max(n6, ShelterGeometry.protectedSides(n, n7, n3, n4 + n2 - n7, blocks));
        }
        return n6 == 3 ? SHELTERED : new Assessment(Problem.SIDES, n6);
    }

    private static int protectedSides(int n, int n2, int n3, int n4, Blocks blocks) {
        int[] nArray;
        int n5 = 0;
        int[][] nArray2 = SIDES;
        int n6 = nArray2.length;
        for (int i = 0; !(i >= n6 || ShelterGeometry.protectedSide(n, n2, n3, n4, (nArray = nArray2[i])[0], nArray[1], blocks) && ++n5 == 3); ++i) {
        }
        return n5;
    }

    private static int roof(int n, int n2, int n3, Blocks blocks) {
        for (int i = 1; i <= 8; ++i) {
            int n4 = blocks.at(n, n2 + i, n3);
            if (n4 < 0) {
                return -1;
            }
            if (n4 != 2) continue;
            return i;
        }
        return -1;
    }

    private static boolean protectedSide(int n, int n2, int n3, int n4, int n5, int n6, Blocks blocks) {
        for (int i = 1; i <= 12; ++i) {
            int n7 = 0;
            for (int j = -1; j <= 1; ++j) {
                int n8 = n + i * n5 + j * n6;
                int n9 = n3 + i * n6 + j * n5;
                boolean bl = false;
                for (int k = -1; k < Math.min(n4, 2); ++k) {
                    int n10 = blocks.at(n8, n2 + k, n9);
                    if (n10 != 1 && n10 != 2) continue;
                    bl = true;
                    break;
                }
                if (!bl || ++n7 != 2) continue;
                return true;
            }
        }
        return false;
    }

    private ShelterGeometry() {
    }

    @FunctionalInterface
    static interface Blocks {
        public int at(int var1, int var2, int var3);
    }

    record Assessment(Problem problem, int protectedSides) {
    }

    static enum Problem {
        NONE,
        ROOF,
        SIDES,
        UNVERIFIED;

    }
}

