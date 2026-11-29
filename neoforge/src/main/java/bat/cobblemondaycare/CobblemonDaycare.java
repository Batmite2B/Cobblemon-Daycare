package bat.cobblemondaycare;

import bat.cobblemondaycare.client.CobblemonDaycareClient;
import bat.cobblemondaycare.command.NurseryCommands;
import bat.cobblemondaycare.config.HabitatUnlockCosts;
import bat.cobblemondaycare.config.ServerNurserySettings;
import bat.cobblemondaycare.entity.HealingMachineNurseManager;
import bat.cobblemondaycare.entity.NurseryNurseEntity;
import bat.cobblemondaycare.nest.IncubationNestBlock;
import bat.cobblemondaycare.nest.NestHatchSounds;
import bat.cobblemondaycare.network.NurseryNetworking;
import bat.cobblemondaycare.network.PlatformNetwork;
import bat.cobblemondaycare.network.TerminalDisplayNetworking;
import bat.cobblemondaycare.platform.PlatformInventory;
import bat.cobblemondaycare.registry.NurseryRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CobblemonDaycare.MOD_ID)
public final class CobblemonDaycare {
    public static final String MOD_ID = "cobblemondaycare";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public CobblemonDaycare(IEventBus modBus) {
        modBus.addListener(CobblemonDaycare::register);
        modBus.addListener(CobblemonDaycare::attributes);
        modBus.addListener(PlatformInventory::registerCapabilities);
        modBus.addListener(PlatformNetwork::registerPayloads);
        NeoForge.EVENT_BUS.addListener(CobblemonDaycare::serverStarting);
        NurseryNetworking.register();
        TerminalDisplayNetworking.register();
        NurseryCommands.register();
        HealingMachineNurseManager.register();
        IncubationNestBlock.protectOccupiedBreaks();
        if (FMLEnvironment.dist == Dist.CLIENT) CobblemonDaycareClient.register(modBus);
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.ENTITY_TYPE, registry -> NurseryRegistry.registerEntityType(registry::register));
        event.register(Registries.BLOCK, registry -> NurseryRegistry.registerBlock(registry::register));
        event.register(Registries.ITEM, registry -> NurseryRegistry.registerItem(registry::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, registry -> NurseryRegistry.registerBlockEntityType(registry::register));
        event.register(Registries.CREATIVE_MODE_TAB, registry -> NurseryRegistry.registerCreativeModeTab(registry::register));
        event.register(Registries.SOUND_EVENT, registry -> NestHatchSounds.register(registry::register));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(NurseryRegistry.NURSERY_NURSE_ENTITY, NurseryNurseEntity.createAttributes().build());
    }

    private static void serverStarting(ServerStartingEvent event) {
        var file = FMLPaths.CONFIGDIR.get().resolve(HabitatUnlockCosts.FILE_NAME);
        ServerNurserySettings.install(ServerNurserySettings.load(file,
                id -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).isPresent(),
                warning -> LOGGER.warn("{}: {}", file, warning)));
    }
}
