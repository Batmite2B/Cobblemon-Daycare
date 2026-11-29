package bat.cobblemondaycare.platform;

import bat.cobblemondaycare.nest.IncubationNestBlockEntity;
import bat.cobblemondaycare.registry.NurseryRegistry;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public final class PlatformInventory {
    private PlatformInventory() {}
    public static void registerIntake() {} // NeoForge registers after the block entity types are available.
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NurseryRegistry.INCUBATION_NEST_ENTITY,
            (nest, side) -> new Intake(nest));
    }
    public static boolean export(HopperBlockEntity hopper, ItemStack egg) {
        var level = hopper.getLevel();
        if (level == null) return false;
        var inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, hopper.getBlockPos(), Direction.UP);
        return inventory != null && ItemHandlerHelper.insertItem(inventory, egg.copyWithCount(1), false).isEmpty();
    }
    private record Intake(IncubationNestBlockEntity nest) implements IItemHandler {
        @Override public int getSlots() { return 1; }
        @Override public ItemStack getStackInSlot(int slot) { return ItemStack.EMPTY; }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0 || stack.isEmpty() || !nest.acceptAutomatedEgg(stack, simulate)) return stack;
            if (!simulate) nest.commitIntake();
            return stack.getCount() == 1 ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - 1);
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && stack.is(NurseryRegistry.NURSERY_EGG_ITEM);
        }
    }
}
