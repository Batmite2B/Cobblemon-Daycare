package bat.cobblemondaycare.nursery.model;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TerminalSlotIdentityTest {
    private final UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();

    @Test void swapsOnlyTheTwoPokemonShown() {
        for (boolean towardYard : new boolean[]{true, false}) {
            var move = new NurseryTransfer(towardYard, 1, 5, true, a, b, -1);
            assertTrue(move.matches(a, b));
            assertFalse(move.matches(a, c));
            assertFalse(move.matches(a, (UUID)null));
            assertFalse(move.matches(c, b));
        }
    }

    @Test void reordersOccupiedAndVacantSlotsWithoutTouchingAYard() {
        var swap = NurseryTransfer.reorder(1, 0, 5, a, b);
        assertTrue(swap.reordersParty());
        assertTrue(swap.matches(a,b));
        assertFalse(swap.matches(a,null));
        assertTrue(NurseryTransfer.reorder(1,0,5,a,null).matches(a,null));
        assertFalse(NurseryTransfer.reorder(1,5,5,a,b).hasValidIndices());
        assertFalse(NurseryTransfer.reorder(1,6,5,a,b).hasValidIndices());
        assertFalse(NurseryTransfer.reorder(1,0,5,a,a).matches(a,a));
    }
}
