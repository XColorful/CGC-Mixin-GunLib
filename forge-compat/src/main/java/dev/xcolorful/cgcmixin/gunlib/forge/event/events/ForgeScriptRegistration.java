package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptAsyncScheduler;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptEventBridge;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptGunModifierHook;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptPropertyModification;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ammo.AmmoScripting;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F24 脚本系统的平台接线：注册服务端事件桥与异步任务调度器
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与其它 CGC 事件处理器一致在 FMLCommonSetupEvent 中 enqueueWork 注册",
        "客户端异步调度器由 GunLibClientFeatures 注册"
})
public final class ForgeScriptRegistration {

    private ForgeScriptRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeScriptRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ScriptEventBridge.register();
            ScriptAsyncScheduler.registerServer();
            ScriptPropertyModification.register();
            AmmoScripting.register();
            ScriptGunModifierHook.register();
        });
    }
}
