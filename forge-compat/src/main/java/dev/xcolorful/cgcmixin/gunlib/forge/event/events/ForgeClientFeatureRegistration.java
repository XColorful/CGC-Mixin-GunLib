package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.client.feature.GunLibClientFeatures;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 客户端特性平台接线：在 FMLClientSetupEvent 中注册 Tooltip 与占位符处理器
 */
@NeedHumanReview
@PureAiGenerated(comments = {"客户端入口通过内部类延迟加载，避免专用服务端加载客户端类"})
public final class ForgeClientFeatureRegistration {

    private ForgeClientFeatureRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeClientFeatureRegistration::onClientSetup);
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
            GunLibClientFeatures.init();
        }
    }
}
