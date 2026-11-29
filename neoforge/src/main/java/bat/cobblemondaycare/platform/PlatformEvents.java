package bat.cobblemondaycare.platform;

import com.mojang.brigadier.CommandDispatcher;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class PlatformEvents {
    private PlatformEvents() {}
    public static void commands(Consumer<CommandDispatcher<CommandSourceStack>> callback) {
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> callback.accept(event.getDispatcher()));
    }
    public static void serverTick(Consumer<MinecraftServer> callback) {
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> callback.accept(event.getServer()));
    }
    public static void worldTick(Consumer<ServerLevel> callback) {
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> {
            if (event.getLevel() instanceof ServerLevel level) callback.accept(level);
        });
    }
    @FunctionalInterface public interface BlockUse {
        InteractionResult interact(Player player, Level level, InteractionHand hand, BlockHitResult hit);
    }
    public static void useBlock(BlockUse callback) {
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            var result = callback.interact(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
            if (result != InteractionResult.PASS) {
                event.setCancellationResult(result);
                event.setCanceled(true);
            }
        });
    }
    public static void playerJoin(Consumer<ServerPlayer> callback) {
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) callback.accept(player);
        });
    }
    public static void playerLeave(Consumer<ServerPlayer> callback) {
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) callback.accept(player);
        });
    }
    @FunctionalInterface public interface BeforeBreak {
        boolean accept(Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity);
    }
    @FunctionalInterface public interface BreakResult {
        void accept(Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity);
    }
    private static BeforeBreak before;
    private static BreakResult canceled;
    private static BreakResult after;
    public static void beforeBreak(BeforeBreak callback) { before = callback; }
    public static void canceledBreak(BreakResult callback) { canceled = callback; }
    public static void afterBreak(BreakResult callback) { after = callback; }
    public static boolean tryBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity) {
        return before == null || before.accept(level, player, pos, state, entity);
    }
    public static void finishBreak(boolean success, Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity) {
        var callback = success ? after : canceled;
        if (callback != null) callback.accept(level, player, pos, state, entity);
    }
    public static CreativeModeTab.Builder creativeTab() { return CreativeModeTab.builder(); }
}
