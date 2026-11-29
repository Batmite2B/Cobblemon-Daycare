package bat.cobblemondaycare.network;

import bat.cobblemondaycare.nursery.model.GeneratedEggData;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DaycareGeneticPreviewTest {
    @Test
    void persistedEggProjectsItsFloorAndNeverItsRoll() {
        var egg = new GeneratedEggData("cobblemon:litten", "Normal", "hardy", "blaze",
                "cobblemon:poke_ball", List.of(), Map.of("hp", 29, "attack", 30), false,
                Map.of("hp", 24, "attack", 26));
        var saved = egg.save();
        var read = GeneratedEggData.load(saved);
        assertEquals(Map.of("hp", 24, "attack", 26), read.ivMinimums());
        assertEquals(29, read.ivs().get("hp"));
        var preview = NurseryNetworking.toEggPreview(read, null, null);
        assertEquals(24, preview.hpRollMin());
        assertEquals(26, preview.attackRollMin());
        assertEquals(0, preview.hpIv());
        assertEquals(0, preview.attackIv());

        saved.remove("iv_minimums");
        assertEquals(Map.of(), GeneratedEggData.load(saved).ivMinimums());
        assertEquals(29, GeneratedEggData.load(saved).ivs().get("hp"));
    }
}
