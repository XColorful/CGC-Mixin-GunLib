package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModBlocks;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModItems;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModSounds;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * F28 内容注册的平台接线
 */
@NeedHumanReview
@PureAiGenerated(comments = {"通过 CGC IRegistrar.registerAll 挂接 Forge mod event bus，并监听原版建筑方块创造标签页"})
public final class ForgeContentRegistration {

    private ForgeContentRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        ModSounds.registerAll(modEventBus);
        ModBlocks.registerAll(modEventBus);
        ModItems.registerAll(modEventBus);
        modEventBus.addListener(ForgeContentRegistration::addCreativeTabItems);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (CreativeModeTabs.BUILDING_BLOCKS.equals(event.getTabKey())) {
            event.accept(ModItems.GUN_STEEL_BLOCK);
            event.accept(ModItems.GIGA_AMMO_BLOCK);
        }
    }
}
