package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.attribute.GunAttributes;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeCombatSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeModifierAggregator;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeTooltip;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F02 枪械属性的平台接线：注册属性、挂接到生物实体、接入物品属性事件与配件 Tooltip
 */
@NeedHumanReview(todo = "全部改成装饰器注册，不要在forge侧模组主类里逐个注册；已经有CommonSetup#onCommonSetup的就不要在forge侧反复重新注册")
@PureAiGenerated(comments = {
        "属性经 CGC IRegistrar.registerAll 挂接 mod event bus；EntityAttributeModificationEvent 把所有实体属性挂到全部生物类型",
        "ItemAttributeModifierEvent 将枪械与配件的属性修饰器合并写入 MainHand；ItemTooltipEvent 追加配件属性说明",
        "CGC 事件处理器在 FMLCommonSetupEvent 中注册，确保 CGC 构造阶段已完成"
})
public final class ForgeAttributeRegistration {

    private ForgeAttributeRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        GunAttributes.registerAll(modEventBus);
        modEventBus.addListener(ForgeAttributeRegistration::onEntityAttributeModification);
        modEventBus.addListener(ForgeAttributeRegistration::onCommonSetup);
        MinecraftForge.EVENT_BUS.register(new ForgeAttributeEvents());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            for (IRegistryObject<Attribute> attribute : GunAttributes.ENTITY_ATTRIBUTES) {
                event.add(type, attribute.get());
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(GunAttributeCombatSystem::register);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class ForgeAttributeEvents {

        @NeedHumanReview
        @PureAiGenerated
        @SubscribeEvent
        public void onItemAttributeModifier(ItemAttributeModifierEvent event) {
            if (event.getSlotType() != net.minecraft.world.entity.EquipmentSlot.MAINHAND) {
                return;
            }
            for (GunAttributeModifierAggregator.BakedModifier modifier
                    : GunAttributeModifierAggregator.collectForGun(event.getItemStack())) {
                event.addModifier(modifier.attribute(), modifier.modifier());
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        @SubscribeEvent
        public void onItemTooltip(ItemTooltipEvent event) {
            GunAttributeTooltip.appendAttachmentTooltip(event.getItemStack(), event.getToolTip());
        }
    }
}
