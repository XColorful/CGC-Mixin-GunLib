package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.AirburstSelectSystem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F13 爆炸弹药扩展的平台接线：网络消息与服务端挡位切换处理器
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与其它 CGC 事件处理器一致在 FMLCommonSetupEvent 中 enqueueWork 注册",
        "客户端空爆 HUD / 输入处理器由 ForgeClientFeatureRegistration -> GunLibClientFeatures 统一在 FMLClientSetupEvent 注册"
})
public final class ForgeExplosiveRegistration {

    private ForgeExplosiveRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeExplosiveRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ForgeNetworkRegistry.register();
            AirburstSelectSystem.register();
        });
    }
}
