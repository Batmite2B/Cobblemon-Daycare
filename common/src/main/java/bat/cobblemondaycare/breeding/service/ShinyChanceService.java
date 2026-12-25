package bat.cobblemondaycare.breeding.service;

import bat.cobblemondaycare.config.ServerNurserySettings;
import bat.cobblemondaycare.nursery.model.ParentSnapshot;
import bat.cobblemondaycare.nursery.service.NurseryService;
import net.minecraft.nbt.CompoundTag;
import java.util.Random;
import java.util.UUID;

public final class ShinyChanceService {
    private static final long SALT = 0x5DEECE66DL ^ 0xC0BB1E5L;

    /** Keep original single-roll behavior for other callers. */
    public boolean rollShiny(long seed) {
        return roll(seed, ServerNurserySettings.current().breeding().shinyOddsDenominator(), 1);
    }

    public boolean rollShiny(long seed, ParentSnapshot a, ParentSnapshot b) {
        var settings = ServerNurserySettings.current().breeding();
        return roll(seed, settings.shinyOddsDenominator(), rolls(settings, a, b));
    }

    private static boolean roll(long seed, int denominator, int rolls) {
        Random random = new Random(seed ^ SALT);
        for (int i = 0; i < rolls; i++) {
            if (random.nextInt(denominator) == 0) return true;
        }
        return false;
    }

    private static int rolls(ServerNurserySettings.Breeding settings, ParentSnapshot a, ParentSnapshot b) {
        if (settings.masudaRolls() <= 1) return 1;
        UUID first = playerOriginalTrainer(a);
        UUID second = playerOriginalTrainer(b);
        return first != null && second != null && !first.equals(second) ? settings.masudaRolls() : 1;
    }

    private static UUID playerOriginalTrainer(ParentSnapshot parent) {
        if (parent == null || parent.pokemonData() == null) return null;
        CompoundTag data = parent.pokemonData();
        // These are Cobblemon's native serialized fields, not current owner/name.
        if (!"PLAYER".equals(data.getString("PokemonOriginalTrainerType"))) return null;
        String raw = data.getString("PokemonOriginalTrainer");
        try {
            UUID uuid = UUID.fromString(raw);
            return uuid.toString().equalsIgnoreCase(raw) ? uuid : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /** The screen already displays odds as 1/N; N is rounded for multiple rolls. */
    public static int effectiveDenominator(ParentSnapshot a, ParentSnapshot b) {
        var settings = ServerNurserySettings.current().breeding();
        int n = settings.shinyOddsDenominator();
        int total = rolls(settings, a, b);
        if (total == 1 || n == 1) return n;
        double chance = -Math.expm1(total * Math.log1p(-1.0 / n));
        return (int) Math.max(1L, Math.round(1.0 / chance));
    }

    public static int selectedHabitatDenominator(NurseryService.DaycareStateView state) {
        for (var yard : state.yards()) {
            if (yard.yardIndex() == state.selectedYardIndex() && yard.unlocked() &&
                yard.compatibility().compatible()) {
                return effectiveDenominator(yard.parentA(), yard.parentB());
            }
        }
        return ServerNurserySettings.current().breeding().shinyOddsDenominator();
    }
}
