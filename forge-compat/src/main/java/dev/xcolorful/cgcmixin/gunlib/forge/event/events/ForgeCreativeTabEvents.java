package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * F28 内容注册的平台接线：向原版建筑方块创造标签页追加模组方块
 */
@NeedHumanReview
@PureAiGenerated(comments = {"监听原版建筑方块创造标签页并追加 GUN_STEEL_BLOCK / GIGA_AMMO_BLOCK"})
@Mod.EventBusSubscriber(modid = CgcmGunLib.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeCreativeTabEvents {

    @SubscribeEvent
    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (CreativeModeTabs.BUILDING_BLOCKS.equals(event.getTabKey())) {
            event.accept(ModItems.GUN_STEEL_BLOCK);
            event.accept(ModItems.GIGA_AMMO_BLOCK);
        }
    }
}
