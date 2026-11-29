package bat.cobblemondaycare.nursery.model;

import java.util.Objects;
import java.util.UUID;

public record NurseryTransfer(boolean toHabitat, int yardIndex, int partySlot, boolean parentB,
                              UUID expectedPokemonId, UUID expectedDestinationId, int partySourceSlot) {
    public NurseryTransfer(boolean toHabitat, int yardIndex, int partySlot, boolean parentB, UUID expectedPokemonId) {
        this(toHabitat, yardIndex, partySlot, parentB, expectedPokemonId, null, -1);
    }

    public static NurseryTransfer reorder(int yardIndex, int source, int target, UUID moving, UUID destination) {
        return new NurseryTransfer(false, yardIndex, target, false, moving, destination, source);
    }

    public boolean reordersParty() { return partySourceSlot != -1; }

    public boolean hasValidIndices() {
        return yardIndex >= 0 && yardIndex < 4 && partySlot >= 0 && partySlot < 6
                && (!reordersParty() || (!toHabitat && !parentB && partySourceSlot >= 0
                    && partySourceSlot < 6 && partySourceSlot != partySlot));
    }

    public boolean matches(UUID actualPokemonId, UUID actualDestinationId) {
        return hasValidIndices() && expectedPokemonId != null && expectedPokemonId.equals(actualPokemonId)
                && !expectedPokemonId.equals(actualDestinationId)
                && Objects.equals(expectedDestinationId, actualDestinationId);
    }

    public boolean matches(UUID actualPokemonId, boolean destinationOccupied) {
        return !destinationOccupied && matches(actualPokemonId, (UUID) null);
    }
}
