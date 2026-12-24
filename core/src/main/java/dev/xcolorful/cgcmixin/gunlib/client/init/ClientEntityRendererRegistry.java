package dev.xcolorful.cgcmixin.gunlib.client.init;

import dev.xcolorful.cgcmixin.gunlib.client.feature.energy.laser.MagicLaserRenderer;
import dev.xcolorful.cgcmixin.gunlib.client.renderer.entity.RangefinderMarkerRenderer;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

@NeedHumanReview
@PureAiGenerated(comments = {
        "1.20.1 原版 AREA_EFFECT_CLOUD 使用 NoopRenderer（无独立 AreaEffectCloudRenderer），本实体复用 NoopRenderer 并由 AreaEffectCloud3D#tick 生成粒子",
        "激光与测距标记沿用无贴图线段渲染器，不引入原美术资源"
})
public class ClientEntityRendererRegistry {

    private static final ClientEntityRendererRegistry INSTANCE = new ClientEntityRendererRegistry();

    public static ClientEntityRendererRegistry get() {
        return INSTANCE;
    }

    private ClientEntityRendererRegistry() {
    }

    @FunctionalInterface
    public interface EntityRendererRegistrar {
        <T extends Entity> void register(
                EntityType<? extends T> entityType,
                EntityRendererProvider<T> entityRendererProvider
        );
    }

    public void registerEntityRenderers(EntityRendererRegistrar registrar) {
        registrar.register(ModEntities.MAGIC_LASER.get(), MagicLaserRenderer::new);
        registrar.register(ModEntities.AREA_EFFECT_CLOUD_3D.get(), NoopRenderer::new);
        registrar.register(ModEntities.RANGEFINDER_MARKER.get(), RangefinderMarkerRenderer::new);
    }
}
