package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.attribute.GunAttributes;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * F02 枪械属性的平台接线：注册属性并挂接到全部生物实体
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "属性经 CGC IRegistrar.registerAll 挂接 mod event bus；EntityAttributeModificationEvent 把所有实体属性挂到全部生物类型",
        "ItemAttributeModifierEvent 与 ItemTooltipEvent 由 ForgeAttributeEvents 通过装饰器监听",
        "CGC 事件处理器 GunAttributeCombatSystem 由 core CommonSetup#onCommonSetup 统一注册"
})
@Mod.EventBusSubscriber(modid = CgcmGunLib.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeAttributeRegistration {

    @SubscribeEvent
    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            for (IRegistryObject<Attribute> attribute : GunAttributes.ENTITY_ATTRIBUTES) {
                event.add(type, attribute.get());
            }
        }
    }
}
