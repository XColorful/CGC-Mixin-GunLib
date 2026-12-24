package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeModifierAggregator;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeTooltip;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * F02 枪械属性的 Forge 事件总线接线
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "ItemAttributeModifierEvent 将枪械与配件的属性修饰器合并写入 MainHand；ItemTooltipEvent 追加配件属性说明"
})
@Mod.EventBusSubscriber(modid = CgcmGunLib.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeAttributeEvents {

    @SubscribeEvent
    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        if (event.getSlotType() != EquipmentSlot.MAINHAND) {
            return;
        }
        for (GunAttributeModifierAggregator.BakedModifier modifier
                : GunAttributeModifierAggregator.collectForGun(event.getItemStack())) {
            event.addModifier(modifier.attribute(), modifier.modifier());
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        GunAttributeTooltip.appendAttachmentTooltip(event.getItemStack(), event.getToolTip());
    }
}
