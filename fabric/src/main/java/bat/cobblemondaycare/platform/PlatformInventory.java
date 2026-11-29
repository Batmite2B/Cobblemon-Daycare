package bat.cobblemondaycare.platform;

import bat.cobblemondaycare.nest.IncubationNestBlockEntity;
import bat.cobblemondaycare.registry.NurseryRegistry;
import java.util.Collections;
import java.util.Iterator;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import net.fabricmc.fabric.api.transfer.v1.item.*;
import net.fabricmc.fabric.api.transfer.v1.storage.*;
import net.fabricmc.fabric.api.transfer.v1.transaction.*;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

public final class PlatformInventory {
    private static final WeakHashMap<IncubationNestBlockEntity, WeakReference<Intake>> INTAKES = new WeakHashMap<>();
    private PlatformInventory() {}
    private static synchronized Intake intake(IncubationNestBlockEntity nest) {
        var reference = INTAKES.get(nest);
        var storage = reference == null ? null : reference.get();
        if (storage == null) {
            storage = new Intake(nest);
            INTAKES.put(nest, new WeakReference<>(storage));
        }
        return storage;
    }
    public static void registerIntake() {
        ItemStorage.SIDED.registerForBlockEntity((nest, side) -> intake(nest), NurseryRegistry.INCUBATION_NEST_ENTITY);
    }
    public static boolean export(HopperBlockEntity hopper, ItemStack egg) {
        try (var transaction = Transaction.openOuter()) {
            if (InventoryStorage.of(hopper, Direction.UP).insert(ItemVariant.of(egg), 1, transaction) != 1) return false;
            transaction.commit();
            return true;
        }
    }
    private static final class Intake extends SnapshotParticipant<IncubationNestBlockEntity.IntakeSnapshot> implements Storage<ItemVariant> {
        private final IncubationNestBlockEntity nest;
        Intake(IncubationNestBlockEntity nest) { this.nest = nest; }
        @Override public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount <= 0 || !nest.acceptAutomatedEgg(resource.toStack(), true)) return 0;
            updateSnapshots(transaction);
            if (!nest.acceptAutomatedEgg(resource.toStack(), false)) return 0;
            return 1;
        }
        @Override protected IncubationNestBlockEntity.IntakeSnapshot createSnapshot() { return nest.snapshotIntake(); }
        @Override protected void readSnapshot(IncubationNestBlockEntity.IntakeSnapshot snapshot) { nest.restoreIntake(snapshot); }
        @Override protected void onFinalCommit() { nest.commitIntake(); }
        @Override public boolean supportsExtraction() { return false; }
        @Override public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) { return 0; }
        @Override public Iterator<StorageView<ItemVariant>> iterator() { return Collections.emptyIterator(); }
    }
}
