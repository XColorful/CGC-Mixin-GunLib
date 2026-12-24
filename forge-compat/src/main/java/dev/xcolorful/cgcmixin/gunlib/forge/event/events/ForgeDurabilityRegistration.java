package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.durability.DurabilitySystem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F04 耐久度系统的平台接线：延迟到 FMLCommonSetupEvent 注册 CGC 射击 / 开火事件处理器
 */
@NeedHumanReview
@PureAiGenerated(comments = {"与 F02/F05/F06 一致在 FMLCommonSetupEvent 中 enqueueWork 注册，确保 CGC 已完成构造"})
public final class ForgeDurabilityRegistration {

    private ForgeDurabilityRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeDurabilityRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(DurabilitySystem::register);
    }
}
