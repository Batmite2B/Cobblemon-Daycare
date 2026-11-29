package bat.cobblemondaycare.registry;

import bat.cobblemondaycare.CobblemonDaycare;
import bat.cobblemondaycare.block.NurseryBlock;
import bat.cobblemondaycare.block.NurseryTerminalBlock;
import bat.cobblemondaycare.terminal.NurseryTerminalBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import bat.cobblemondaycare.item.NurseryEggItem;
import bat.cobblemondaycare.item.NurseryNurseItem;
import bat.cobblemondaycare.nursery.model.GeneratedEggData;
import bat.cobblemondaycare.entity.NurseryNurseEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Map;

public final class NurseryRegistry {
    public static EntityType<NurseryNurseEntity> NURSERY_NURSE_ENTITY;
    public static Block NURSERY_BLOCK;
    public static Block NURSERY_TERMINAL;
    public static BlockEntityType<NurseryTerminalBlockEntity> NURSERY_TERMINAL_ENTITY;
    public static Block INCUBATION_NEST;
    public static BlockEntityType<bat.cobblemondaycare.nest.IncubationNestBlockEntity> INCUBATION_NEST_ENTITY;
    public static Item INCUBATION_NEST_ITEM;
    public static Item NURSERY_TERMINAL_ITEM;
    public static Item NURSERY_NURSE_ITEM;
    public static Item NURSERY_EGG_ITEM;
    public static CreativeModeTab ITEM_GROUP;

    private NurseryRegistry() {}

    public static void registerEntityType(java.util.function.BiConsumer<ResourceLocation, EntityType<?>> register) {
        NURSERY_NURSE_ENTITY = EntityType.Builder
        .of(NurseryNurseEntity::new, MobCategory.MISC)
        .sized(0.6F, 1.95F)
        .eyeHeight(1.62F)
        .build("cobblemondaycare:nursery_nurse");
        register.accept(id("nursery_nurse"), NURSERY_NURSE_ENTITY);
    }

    public static void registerBlock(java.util.function.BiConsumer<ResourceLocation, Block> register) {
        NURSERY_BLOCK = new NurseryBlock(
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
            .noOcclusion()
    );
        register.accept(id("nursery"), NURSERY_BLOCK);
        NURSERY_TERMINAL = new NurseryTerminalBlock(
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 6.0F)
            .sound(SoundType.METAL).noOcclusion()
    );
        register.accept(id("nursery_terminal"), NURSERY_TERMINAL);
        INCUBATION_NEST = new bat.cobblemondaycare.nest.IncubationNestBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(.6F)
                    .sound(SoundType.GRASS).noOcclusion().dynamicShape()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));
        register.accept(id("incubation_nest"), INCUBATION_NEST);
    }

    public static void registerItem(java.util.function.BiConsumer<ResourceLocation, Item> register) {
        NURSERY_NURSE_ITEM = new NurseryNurseItem(
        new Item.Properties()
    );
        register.accept(id("nursery"), NURSERY_NURSE_ITEM);
        NURSERY_TERMINAL_ITEM = new BlockItem(NURSERY_TERMINAL, new Item.Properties());
        register.accept(id("nursery_terminal"), NURSERY_TERMINAL_ITEM);
        INCUBATION_NEST_ITEM = new bat.cobblemondaycare.nest.IncubationNestItem((bat.cobblemondaycare.nest.IncubationNestBlock) INCUBATION_NEST,new Item.Properties());
        register.accept(id("incubation_nest"), INCUBATION_NEST_ITEM);
        NURSERY_EGG_ITEM = new NurseryEggItem(
        new Item.Properties().stacksTo(1)
    );
        register.accept(id("nursery_egg"), NURSERY_EGG_ITEM);
    }

    public static void registerBlockEntityType(java.util.function.BiConsumer<ResourceLocation, BlockEntityType<?>> register) {
        NURSERY_TERMINAL_ENTITY = BlockEntityType.Builder.of(NurseryTerminalBlockEntity::new, NURSERY_TERMINAL).build(null);
        register.accept(id("nursery_terminal"), NURSERY_TERMINAL_ENTITY);
        INCUBATION_NEST_ENTITY = BlockEntityType.Builder.of(bat.cobblemondaycare.nest.IncubationNestBlockEntity::new,INCUBATION_NEST).build(null);
        register.accept(id("incubation_nest"), INCUBATION_NEST_ENTITY);
    }

    public static void registerCreativeModeTab(java.util.function.BiConsumer<ResourceLocation, CreativeModeTab> register) {
        ITEM_GROUP = bat.cobblemondaycare.platform.PlatformEvents.creativeTab()
        .title(Component.translatable("itemGroup.cobblemondaycare"))
        .icon(() -> NURSERY_TERMINAL_ITEM.getDefaultInstance())
        .displayItems((parameters, output) -> {
            output.accept(NURSERY_TERMINAL_ITEM);
            output.accept(INCUBATION_NEST_ITEM);
            output.accept(createNurseryEgg(new GeneratedEggData(
                "cobblemon:eevee",
                "Normal",
                "hardy",
                "adaptability",
                "cobblemon:poke_ball",
                java.util.List.of("wish"),
                Map.of(
                    "hp", 10,
                    "attack", 10,
                    "defence", 10,
                    "special_attack", 10,
                    "special_defence", 10,
                    "speed", 10
                ),
                false
            )));
        })
        .build();
        register.accept(id("main"), ITEM_GROUP);
    }

    public static ItemStack createNurseryEgg(GeneratedEggData eggData) {
        return NurseryEggItem.createStack(NURSERY_EGG_ITEM, eggData);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CobblemonDaycare.MOD_ID, path);
    }
}
