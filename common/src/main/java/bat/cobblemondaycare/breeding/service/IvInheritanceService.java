package bat.cobblemondaycare.breeding.service;

import bat.cobblemondaycare.nursery.model.BreedingItemSnapshot;
import bat.cobblemondaycare.nursery.model.ParentSnapshot;
import bat.cobblemondaycare.nursery.model.InheritedIvMinimums;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class IvInheritanceService {
    private static final List<String> STAT_ORDER = InheritedIvMinimums.STATS;

    public Map<String, Integer> generateInheritedIvs(ParentSnapshot a, ParentSnapshot b,
                                                     BreedingItemSnapshot itemA, BreedingItemSnapshot itemB,
                                                     long seed) {
        return roll(a, b, itemA, itemB, seed).ivs();
    }

    Result roll(ParentSnapshot a, ParentSnapshot b, BreedingItemSnapshot itemA, BreedingItemSnapshot itemB,
                long seed) {
        Map<String, Integer> minimums = guaranteedMinimums(a, b, itemA, itemB);
        Random random = new Random(seed);
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String stat : STAT_ORDER) {
            result.put(stat, random.nextInt(32));
        }

        int inheritedCount = hasDestinyKnot(itemA, itemB) ? 5 : 3;
        List<String> remainingStats = new ArrayList<>(STAT_ORDER);
        String forcedA = powerItemStat(itemA);
        String forcedB = powerItemStat(itemB);
        if (forcedA != null) {
            remainingStats.remove(forcedA);
            inheritedCount--;
        }
        if (forcedB != null) {
            remainingStats.remove(forcedB);
            inheritedCount--;
        }
        for (int i = 0; i < inheritedCount && !remainingStats.isEmpty(); i++) {
            String stat = remainingStats.remove(random.nextInt(remainingStats.size()));
            ParentSnapshot source = random.nextBoolean() ? a : b;
            result.put(stat, getIv(source, stat));
        }
        minimums.forEach((stat, floor) -> result.merge(stat, floor, Math::max));
        return new Result(Map.copyOf(result), minimums);
    }

    record Result(Map<String, Integer> ivs, Map<String, Integer> minimums) {}

    private boolean hasDestinyKnot(BreedingItemSnapshot itemA, BreedingItemSnapshot itemB) {
        return itemA.matchesSuffix("destiny_knot") || itemB.matchesSuffix("destiny_knot");
    }

    public static Map<String, Integer> guaranteedMinimums(ParentSnapshot a, ParentSnapshot b,
                                                           BreedingItemSnapshot itemA, BreedingItemSnapshot itemB) {
        var savedA = InheritedIvMinimums.fromPokemonNbt(a.pokemonData());
        var savedB = InheritedIvMinimums.fromPokemonNbt(b.pokemonData());
        String statA = powerItemStat(itemA);
        String statB = powerItemStat(itemB);
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String stat : STAT_ORDER) {
            int floor = Math.max(savedA.getOrDefault(stat, 0), savedB.getOrDefault(stat, 0));
            if (stat.equals(statA)) floor = Math.max(floor, getIv(a, stat));
            if (stat.equals(statB)) floor = Math.max(floor, getIv(b, stat));
            if (floor > 0) result.put(stat, Math.min(floor, 31));
        }
        return Map.copyOf(result);
    }

    private static String powerItemStat(BreedingItemSnapshot item) {
        if (item == null || item.isEmpty()) {
            return null;
        }
        if (item.matchesSuffix("power_weight")) {
            return "hp";
        }
        if (item.matchesSuffix("power_bracer")) {
            return "attack";
        }
        if (item.matchesSuffix("power_belt")) {
            return "defence";
        }
        if (item.matchesSuffix("power_lens")) {
            return "special_attack";
        }
        if (item.matchesSuffix("power_band")) {
            return "special_defence";
        }
        if (item.matchesSuffix("power_anklet")) {
            return "speed";
        }
        return null;
    }

    private static int getIv(ParentSnapshot snapshot, String stat) {
        return switch (stat) {
            case "hp" -> snapshot.hpIv();
            case "attack" -> snapshot.attackIv();
            case "defence" -> snapshot.defenceIv();
            case "special_attack" -> snapshot.specialAttackIv();
            case "special_defence" -> snapshot.specialDefenceIv();
            case "speed" -> snapshot.speedIv();
            default -> 0;
        };
    }
}
