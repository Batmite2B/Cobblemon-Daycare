package bat.cobblemondaycare.breeding.service;

import bat.cobblemondaycare.config.ServerNurserySettings;
import bat.cobblemondaycare.nursery.model.ParentSnapshot;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MasudaChanceTest {
    private static final UUID A = UUID.fromString("49a7ba62-9113-42e1-9f8a-bc23ce08ddbd");
    private static final UUID B = UUID.fromString("a3d462a5-de48-4cbe-aaf8-9e3e4feecbfc");

    private static ParentSnapshot parent(String type, String ot) {
        CompoundTag data = new CompoundTag();
        data.putString("PokemonOriginalTrainerType", type);
        if (ot != null) data.putString("PokemonOriginalTrainer", ot);
        return new ParentSnapshot(UUID.randomUUID(), "cobblemon:eevee", "Normal", "FEMALE",
            "hardy", "runaway", "poke_ball", true, false, 10, 10, 10, 10, 10, 10,
            List.of("FIELD"), List.of(), data);
    }

    @Test void differentOriginalPlayerTrainersEnableBonusWithoutChangingNormalRoll() {
        var previous = ServerNurserySettings.current();
        ServerNurserySettings.install(ServerNurserySettings.DEFAULT);
        try {
            var a = parent("PLAYER", A.toString());
            var same = parent("PLAYER", A.toString());
            var other = parent("PLAYER", B.toString());
            var npc = parent("NPC", B.toString());
            var none = parent("NONE", null);
            var malformed = parent("PLAYER", "invalid");
            assertEquals(4096, ShinyChanceService.effectiveDenominator(a, same));
            assertEquals(683, ShinyChanceService.effectiveDenominator(a, other));
            assertEquals(683, ShinyChanceService.effectiveDenominator(other, a));
            assertEquals(4096, ShinyChanceService.effectiveDenominator(a, npc));
            assertEquals(4096, ShinyChanceService.effectiveDenominator(a, none));
            assertEquals(4096, ShinyChanceService.effectiveDenominator(a, malformed));
            var service = new ShinyChanceService();
            assertFalse(service.rollShiny(2239, a, same));
            assertTrue(service.rollShiny(2239, a, other));
            assertFalse(service.rollShiny(2239, a, npc));
        } finally {
            ServerNurserySettings.install(previous);
        }
    }
}
