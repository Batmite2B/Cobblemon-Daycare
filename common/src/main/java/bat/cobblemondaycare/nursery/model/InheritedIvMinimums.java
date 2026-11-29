package bat.cobblemondaycare.nursery.model;

import net.minecraft.nbt.CompoundTag;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Breeding floors belong to the individual Pokémon, independently of its actual IVs. */
public final class InheritedIvMinimums {
    public static final List<String> STATS = List.of(
            "hp", "attack", "defence", "special_attack", "special_defence", "speed");
    static final String EGG_KEY = "iv_minimums";
    private static final String POKEMON_KEY = "cobblemondaycare:inherited_iv_minimums";
    private static final String COBBLEMON_PERSISTENT_DATA = "PersistentData";

    private InheritedIvMinimums() {}

    static Map<String, Integer> normalized(Map<String, Integer> values) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String stat : STATS) {
            int value = Math.clamp(values.getOrDefault(stat, 0), 0, 31);
            if (value > 0) result.put(stat, value);
        }
        return Map.copyOf(result);
    }

    static CompoundTag save(Map<String, Integer> values) {
        var tag = new CompoundTag();
        values.forEach(tag::putInt);
        return tag;
    }

    static Map<String, Integer> load(CompoundTag tag) {
        Map<String, Integer> values = new LinkedHashMap<>();
        for (String stat : STATS) {
            int value = Math.clamp(tag.getInt(stat), 0, 31);
            if (value > 0) values.put(stat, value);
        }
        return Map.copyOf(values);
    }

    public static Map<String, Integer> fromPokemonNbt(CompoundTag pokemonData) {
        return fromPersistentData(pokemonData.getCompound(COBBLEMON_PERSISTENT_DATA));
    }

    public static Map<String, Integer> fromPersistentData(CompoundTag persistentData) {
        return load(persistentData.getCompound(POKEMON_KEY));
    }

    public static void writeToPersistentData(CompoundTag persistentData, Map<String, Integer> values) {
        if (!values.isEmpty()) persistentData.put(POKEMON_KEY, save(values));
    }
}
