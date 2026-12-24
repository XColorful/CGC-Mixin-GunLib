package dev.xcolorful.cgcmixin.gunlib.forgeclient.init;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.feature.GunLibClientFeatures;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@NeedHumanReview
@PureAiGenerated(comments = {"客户端特性处理器（GunLibClientFeatures）在 FMLClientSetupEvent 中注册；Dist.CLIENT 装饰器避免专用服务端加载客户端类"})
@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = CgcmGunLib.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(GunLibClientFeatures::init);
    }
}
