package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.damage.DamageSourceControlSystem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F05 伤害来源控制的平台接线：在 FMLCommonSetupEvent 中注册 CGC 事件处理器
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 事件处理器延迟到 FMLCommonSetupEvent 注册，确保 CGC 构造阶段已完成"})
public final class ForgeDamageSourceRegistration {

    private ForgeDamageSourceRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeDamageSourceRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(DamageSourceControlSystem::register);
    }
}
