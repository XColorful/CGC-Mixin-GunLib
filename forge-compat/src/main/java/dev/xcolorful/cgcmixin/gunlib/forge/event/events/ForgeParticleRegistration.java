package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.particle.HitParticleSystem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F17 粒子扩展的平台接线：网络消息（无粒子爆炸包）与服务端命中粒子处理器
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与其它 CGC 事件处理器一致在 FMLCommonSetupEvent 中 enqueueWork 注册",
        "客户端开火粒子 / 弹道轨迹处理器由 GunLibClientFeatures 在客户端 setup 注册"
})
public final class ForgeParticleRegistration {

    private ForgeParticleRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeParticleRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ForgeNetworkRegistry.register();
            HitParticleSystem.register();
        });
    }
}
