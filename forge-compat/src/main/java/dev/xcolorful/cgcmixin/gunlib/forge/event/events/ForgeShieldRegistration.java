package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.shield.ShieldBulletSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.shield.ShieldVanillaDamageSystem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F11 枪盾的平台接线：延迟到 FMLCommonSetupEvent 注册子弹与受击事件处理器
 */
@NeedHumanReview
@PureAiGenerated(comments = {"与其它 CGC 事件处理器一致在 FMLCommonSetupEvent 中 enqueueWork 注册；音效复用 ForgeContentRegistration 的 ModSounds 注册链"})
public final class ForgeShieldRegistration {

    private ForgeShieldRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeShieldRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ShieldBulletSystem.register();
            ShieldVanillaDamageSystem.register();
        });
    }
}
