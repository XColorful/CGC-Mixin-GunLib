package dev.xcolorful.cgcmixin.gunlib.forgeclient.init;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.init.ClientEntityRendererRegistry;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview
@PureAiGenerated(comments = {"激光、3D 药水云与测距标记的客户端实体渲染器通过 EntityRenderersEvent.RegisterRenderers 注册"})
@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = CgcmGunLib.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeClientEntityRendererRegistry {

    private static final ClientEntityRendererRegistry CLIENT_ENTITY_RENDERER_REGISTRY =
            ClientEntityRendererRegistry.get();

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        CLIENT_ENTITY_RENDERER_REGISTRY.registerEntityRenderers(event::registerEntityRenderer);
    }
}
