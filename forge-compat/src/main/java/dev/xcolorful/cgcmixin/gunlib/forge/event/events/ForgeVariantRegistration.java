package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.GunVariantSyncSystem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F08 变体系统的平台接线：在 FMLCommonSetupEvent 中注册服务端数据包重载与同步处理器
 */
@NeedHumanReview
@PureAiGenerated(comments = {"与其它 CGC 事件处理器一致，在 FMLCommonSetupEvent 中 enqueueWork 注册"})
public final class ForgeVariantRegistration {

    private ForgeVariantRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ForgeVariantRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(GunVariantSyncSystem::register);
    }
}
