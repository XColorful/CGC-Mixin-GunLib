package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.TargetSearcherCache;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F12 火控与制导的平台接线：服务端 tick 清理目标搜索缓存
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与其它 CGC 事件处理器一致在 FMLCommonSetupEvent 中 enqueueWork 注册",
        "客户端缓存清理与线程判定由 ForgeClientFeatureRegistration -> GunLibClientFeatures -> FireControlVisuals 注册"
})
public final class ForgeFireControlRegistration {

    private ForgeFireControlRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeFireControlRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(TargetSearcherCache::registerServer);
    }
}
