package bat.cobblemondaycare.nest;

import bat.cobblemondaycare.config.ServerNurserySettings;
import bat.cobblemondaycare.nest.NestRoomCache;
import bat.cobblemondaycare.nest.NestWarmth;
import bat.cobblemondaycare.nest.NestWarmthRules;
import bat.cobblemondaycare.nest.ShelterGeometry;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;

final class NestStatusText {
    private static final String PREFIX = "gui.cobblemondaycare.nest.";

    private NestStatusText() {
    }

    static Component format(long l, long l2, int n, ServerLevel serverLevel, BlockPos blockPos) {
        int n2 = NestWarmthRules.bonus(n);
        long l3 = Math.max(0L, l - l2);
        long l4 = Math.ceilDiv(Math.ceilDiv(l3 * 100L, 100 + n2), 1000L);
        String string = String.format(Locale.ROOT, "%d:%02d", l4 / 60L, l4 % 60L);
        MutableComponent mutableComponent = Component.empty();
        ServerNurserySettings.Bonuses bonuses = ServerNurserySettings.current().bonuses();
        mutableComponent.append(NestStatusText.shelter(n, bonuses.shelterPercent(), serverLevel, blockPos));
        NestStatusText.add(mutableComponent, "boost_light", bonuses.lightPercent(), (n & 2) != 0);
        NestStatusText.add(mutableComponent, "boost_caregiver", bonuses.caregiverPercent(), (n & 4) != 0);
        if (n2 == 0) {
            return Component.translatable((String)"gui.cobblemondaycare.nest.remaining_normal", (Object[])new Object[]{string, mutableComponent});
        }
        return Component.translatable((String)"gui.cobblemondaycare.nest.remaining_details", (Object[])new Object[]{string, n2, mutableComponent});
    }

    private static Component shelter(int n, int n2, ServerLevel serverLevel, BlockPos blockPos) {
        if (n2 == 0) {
            return Component.translatable((String)"gui.cobblemondaycare.nest.boost_room_disabled");
        }
        if ((n & 1) != 0) {
            return Component.translatable((String)"gui.cobblemondaycare.nest.boost_room", (Object[])new Object[]{n2});
        }
        if (NestRoomCache.enclosed(serverLevel, blockPos)) {
            return Component.translatable((String)"gui.cobblemondaycare.nest.boost_room_pending");
        }
        ShelterGeometry.Assessment assessment = NestWarmth.shelterHint(serverLevel, blockPos);
        return switch (assessment.problem()) {
            default -> throw new MatchException(null, null);
            case ROOF -> Component.translatable((String)"gui.cobblemondaycare.nest.boost_room_roof");
            case SIDES -> Component.translatable((String)"gui.cobblemondaycare.nest.boost_room_sides", (Object[])new Object[]{assessment.protectedSides()});
            case UNVERIFIED -> Component.translatable((String)"gui.cobblemondaycare.nest.boost_room_unverified");
            case NONE -> Component.translatable((String)"gui.cobblemondaycare.nest.boost_room_pending");
        };
    }

    private static void add(MutableComponent mutableComponent, String string, int n, boolean bl) {
        if (!mutableComponent.getSiblings().isEmpty()) {
            mutableComponent.append((Component)Component.literal((String)" / "));
        }
        mutableComponent.append((Component)(bl ? Component.translatable((String)(PREFIX + string), (Object[])new Object[]{n}) : Component.translatable((String)(PREFIX + string + "_missing"))));
    }
}

