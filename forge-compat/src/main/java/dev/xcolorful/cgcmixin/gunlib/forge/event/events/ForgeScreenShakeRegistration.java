package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.client.feature.screenshake.ScreenShakeSystemClient;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.screenshake.ScreenShakeSystem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F19 屏幕震动的平台接线：注册网络消息与 CGC 服务端 / 客户端事件处理器
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "仿照 CGC-Mixin-Overrider 在 FMLCommonSetupEvent / FMLClientSetupEvent 中注册，确保所有模组构造阶段（含 CGC）已完成",
        "客户端处理器通过内部类延迟加载，避免专用服务端加载客户端类"
})
public final class ForgeScreenShakeRegistration {

    private ForgeScreenShakeRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeScreenShakeRegistration::onCommonSetup);
        modEventBus.addListener(ForgeScreenShakeRegistration::onClientSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ForgeNetworkRegistry.register();
            ScreenShakeSystem.register();
        });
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
            ScreenShakeSystemClient.register();
        }
    }
}
