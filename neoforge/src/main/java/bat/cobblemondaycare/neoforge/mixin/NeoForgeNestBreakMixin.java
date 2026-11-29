package bat.cobblemondaycare.neoforge.mixin;

import bat.cobblemondaycare.nest.IncubationNestBlock;
import bat.cobblemondaycare.platform.PlatformEvents;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(ServerPlayerGameMode.class)
public abstract class NeoForgeNestBreakMixin {
    @Shadow protected ServerLevel level;
    @Shadow @Final protected ServerPlayer player;

    @WrapMethod(method = "destroyBlock")
    private boolean cobblemondaycare$protectNest(BlockPos pos, Operation<Boolean> original) {
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof IncubationNestBlock)) return original.call(pos);
        var entity = level.getBlockEntity(pos);
        if (!PlatformEvents.tryBreak(level, player, pos, state, entity)) return false;
        boolean success = false;
        try {
            success = original.call(pos) && !level.getBlockState(pos).is(state.getBlock());
            return success;
        } finally {
            PlatformEvents.finishBreak(success, level, player, pos, state, entity);
        }
    }
}
