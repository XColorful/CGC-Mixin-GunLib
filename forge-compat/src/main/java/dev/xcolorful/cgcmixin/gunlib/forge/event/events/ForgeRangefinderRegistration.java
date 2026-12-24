package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * F14 测距标记实体的平台接线：在客户端注册实体渲染器
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "实体类型已在 ForgePotionRegistration 中通过 ModEntities.registerAll 注册，这里只补充客户端渲染器",
        "客户端渲染器通过内部类延迟加载，避免专用服务端加载客户端类"
})
public final class ForgeRangefinderRegistration {

    private ForgeRangefinderRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeRangefinderRegistration::onClientSetup);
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
            EntityRenderers.register(ModEntities.RANGEFINDER_MARKER.get(),
                    dev.xcolorful.cgcmixin.gunlib.client.renderer.entity.RangefinderMarkerRenderer::new);
        }
    }
}
