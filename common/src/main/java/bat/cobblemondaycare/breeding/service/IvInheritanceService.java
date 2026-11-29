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
        var minimums = new LinkedHashMap<>(minimumsForParent(InheritedIvMinimums.fromPokemonNbt(a.pokemonData()),
                itemA, stat -> getIv(a, stat)));
        minimumsForParent(InheritedIvMinimums.fromPokemonNbt(b.pokemonData()), itemB, stat -> getIv(b, stat))
                .forEach((stat, floor) -> minimums.merge(stat, floor, Math::max));
        return Map.copyOf(minimums);
    }

    static Map<String, Integer> minimumsForParent(Map<String, Integer> saved, BreedingItemSnapshot item,
                                                   java.util.function.ToIntFunction<String> actualIv) {
        String forced = powerItemStat(item);
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String stat : STAT_ORDER) {
            int floor = saved.getOrDefault(stat, 0);
            if (stat.equals(forced)) floor = Math.max(floor, actualIv.applyAsInt(stat));
            if (floor > 0) result.put(stat, Math.min(floor, 31));
        }
        return Map.copyOf(result);
    }

    public static List<Integer> minimumsForPokemon(com.cobblemon.mod.common.pokemon.Pokemon pokemon) {
        var stats = List.of(com.cobblemon.mod.common.api.pokemon.stats.Stats.HP,
                com.cobblemon.mod.common.api.pokemon.stats.Stats.ATTACK,
                com.cobblemon.mod.common.api.pokemon.stats.Stats.DEFENCE,
                com.cobblemon.mod.common.api.pokemon.stats.Stats.SPECIAL_ATTACK,
                com.cobblemon.mod.common.api.pokemon.stats.Stats.SPECIAL_DEFENCE,
                com.cobblemon.mod.common.api.pokemon.stats.Stats.SPEED);
        var floors = minimumsForParent(InheritedIvMinimums.fromPersistentData(pokemon.getPersistentData()),
                BreedingItemSnapshot.fromStack(pokemon.heldItem()),
                stat -> pokemon.getIvs().getOrDefault(stats.get(STAT_ORDER.indexOf(stat))));
        return STAT_ORDER.stream().map(stat -> floors.getOrDefault(stat, 0)).toList();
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
