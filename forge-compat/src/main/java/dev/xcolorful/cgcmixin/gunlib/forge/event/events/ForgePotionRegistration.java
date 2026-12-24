package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.potion.PotionEffectSystem;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F06 药水效果与 3D 药水云的平台接线：注册实体类型、CGC 事件处理器与客户端渲染器
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 事件处理器延迟到 FMLCommonSetupEvent 注册，确保 CGC 构造阶段已完成",
        "1.20.1 原版 AREA_EFFECT_CLOUD 使用 NoopRenderer（无独立 AreaEffectCloudRenderer），本实体复用 NoopRenderer 并由 AreaEffectCloud3D#tick 生成粒子",
        "客户端渲染器通过内部类延迟加载，避免专用服务端加载客户端类"
})
public final class ForgePotionRegistration {

    private ForgePotionRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        ModEntities.registerAll(modEventBus);
        modEventBus.addListener(ForgePotionRegistration::onCommonSetup);
        modEventBus.addListener(ForgePotionRegistration::onClientSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(PotionEffectSystem::register);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(_ClientSetup::init);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class _ClientSetup {

        private _ClientSetup() {
        }

        @NeedHumanReview
        @PureAiGenerated
        private static void init() {
            EntityRenderers.register(ModEntities.AREA_EFFECT_CLOUD_3D.get(), NoopRenderer::new);
        }
    }
}
