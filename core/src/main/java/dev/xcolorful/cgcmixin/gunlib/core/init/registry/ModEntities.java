package dev.xcolorful.cgcmixin.gunlib.core.init.registry;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.entity.AreaEffectCloud3D;
import dev.xcolorful.cgcmixin.gunlib.core.entity.MagicLaser;
import dev.xcolorful.cgcmixin.gunlib.core.entity.RangefinderMarker;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * 实体注册（沿用 {@code gunsmithlib} 命名空间）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"使用 CGC IRegistrarFactory 注册 EntityType；参数沿用上游 AreaEffectCloud3D 的免疫火焰 / 尺寸 / 追踪配置"})
public final class ModEntities {

    public static final IRegistrar<EntityType<?>> ENTITY_TYPES =
            CustomGun.getRegistrarFactory().createEntityTypes(ModSounds.LEGACY_NAMESPACE);

    public static final IRegistryObject<EntityType<AreaEffectCloud3D>> AREA_EFFECT_CLOUD_3D =
            ENTITY_TYPES.register("area_effect_cloud_3d", () -> EntityType.Builder
                    .<AreaEffectCloud3D>of(AreaEffectCloud3D::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(6.0F, 6.0F)
                    .clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE)
                    .build("area_effect_cloud_3d"));

    public static final IRegistryObject<EntityType<RangefinderMarker>> RANGEFINDER_MARKER =
            ENTITY_TYPES.register("rangefinder_marker", () -> EntityType.Builder
                    .<RangefinderMarker>of(RangefinderMarker::new, MobCategory.MISC)
                    .sized(0.0625F, 0.0625F)
                    .noSummon()
                    .noSave()
                    .fireImmune()
                    .clientTrackingRange(32)
                    .updateInterval(20)
                    .build("rangefinder_marker"));

    public static final IRegistryObject<EntityType<MagicLaser>> MAGIC_LASER =
            ENTITY_TYPES.register("magic_laser", () -> EntityType.Builder
                    .<MagicLaser>of(MagicLaser::new, MobCategory.MISC)
                    .noSummon()
                    .noSave()
                    .clientTrackingRange(0)
                    .updateInterval(20)
                    .build("magic_laser"));

    private ModEntities() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        ENTITY_TYPES.registerAll(registrarHook);
    }
}
