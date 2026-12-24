package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.init.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * F12 制导弹丸防漂移：把 CGC 枪射物 {@code ModEntities.GUN_PROJECTILE} 的网络更新间隔从 4 tick 缩短到 2 tick
 * <p>
 * 对应上游 GunsmithLib {@code MixinBullet} 中对 {@code EntityType.Builder.updateInterval} 的调整。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 在 ModEntities.lambda$static$0 中调用 updateInterval(4)；重定向为 min(原值, 2)",
        "对全部 GunProjectile 生效而非仅制导弹，与上游一致（上游同样直接调整子弹 EntityType 的全局 updateInterval）",
        "未做运行时验证：ModEntities 类初始化是否早于 Mixin 应用、lambda 方法名是否被重映射待实测；若注入失败需改为 <clinit> 或其它钩子"
})
@Mixin(value = ModEntities.class, remap = false)
public abstract class ModEntitiesUpdateIntervalMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "lambda$static$0",
            at = @At(
                    value = "INVOKE",
                    remap = true,
                    target = "Lnet/minecraft/world/entity/EntityType$Builder;updateInterval(I)Lnet/minecraft/world/entity/EntityType$Builder;"
            )
    )
    private static EntityType.Builder<?> cgcm$shortenGunProjectileUpdateInterval(EntityType.Builder<?> builder,
                                                                                 int originalInterval) {
        return builder.updateInterval(Math.min(originalInterval, 2));
    }
}
