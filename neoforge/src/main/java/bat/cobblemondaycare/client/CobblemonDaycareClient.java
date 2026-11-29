package bat.cobblemondaycare.client;

import bat.cobblemondaycare.client.render.IncubationNestRenderer;
import bat.cobblemondaycare.client.render.NurseryNurseRenderer;
import bat.cobblemondaycare.client.render.NurseryTerminalRenderer;
import bat.cobblemondaycare.client.screen.EggGroupTab;
import bat.cobblemondaycare.registry.NurseryRegistry;
import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class CobblemonDaycareClient {
    private CobblemonDaycareClient() {}
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(NurseryRegistry.NURSERY_NURSE_ENTITY, NurseryNurseRenderer::new);
            event.registerBlockEntityRenderer(NurseryRegistry.NURSERY_TERMINAL_ENTITY, NurseryTerminalRenderer::new);
            event.registerBlockEntityRenderer(NurseryRegistry.INCUBATION_NEST_ENTITY, IncubationNestRenderer::new);
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Post event) -> {
            if (event.getScreen() instanceof PCGUI pc) {
                var pokemon = pc.getPreviewPokemon$common();
                int left = (pc.width - PCGUI.BASE_WIDTH) / 2;
                int bottom = (pc.height + PCGUI.BASE_HEIGHT) / 2;
                if (bottom - 1 + EggGroupTab.HEIGHT <= pc.height) {
                    EggGroupTab.draw(event.getGuiGraphics(), left + 1, bottom - 1, pokemon == null ? null : pokemon.getSpecies());
                }
            }
        });
        PlatformClientNetwork.register();
    }
}
