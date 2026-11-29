package bat.cobblemondaycare.platform;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class PlatformEvents {
    private PlatformEvents() {}
    public static void commands(Consumer<com.mojang.brigadier.CommandDispatcher<CommandSourceStack>> callback) {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> callback.accept(dispatcher));
    }
    public static void serverTick(Consumer<MinecraftServer> callback) { ServerTickEvents.END_SERVER_TICK.register(callback::accept); }
    public static void worldTick(Consumer<ServerLevel> callback) { ServerTickEvents.END_WORLD_TICK.register(callback::accept); }
    public static void useBlock(UseBlockCallback callback) { UseBlockCallback.EVENT.register(callback); }
    public static void playerJoin(Consumer<ServerPlayer> callback) {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> callback.accept(handler.player));
    }
    public static void playerLeave(Consumer<ServerPlayer> callback) {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> callback.accept(handler.player));
    }
    public static void beforeBreak(PlayerBlockBreakEvents.Before callback) { PlayerBlockBreakEvents.BEFORE.register(callback); }
    public static void canceledBreak(PlayerBlockBreakEvents.Canceled callback) { PlayerBlockBreakEvents.CANCELED.register(callback); }
    public static void afterBreak(PlayerBlockBreakEvents.After callback) { PlayerBlockBreakEvents.AFTER.register(callback); }
    public static net.minecraft.world.item.CreativeModeTab.Builder creativeTab() { return FabricItemGroup.builder(); }
}
