package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.SafetyDistanceSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.screenshake.ScreenShakeSystem;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * CGC 暂无爆炸事件，在 {@code _TempExplode#explode} 入口按已启用爆炸数据触发屏幕震动
 */
@NeedHumanReview
@PureAiGenerated(comments = {"注入 _TempExplode.explode 入口；仅当枪射物带启用的爆炸数据且在服务端时由 ScreenShakeSystem 处理"})
@Mixin(value = _TempExplode.class, remap = false)
public abstract class TempExplodeMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "explode", at = @At("HEAD"))
    private static void cgcm$onExplode(Vec3 hitPos, IGunProjectile iGunProjectile, Entity gunProjectile, CallbackInfo ci) {
        // F13 安全距离阻止爆炸时，不与其它 HEAD 注入争抢顺序，直接跳过屏幕震动
        if (SafetyDistanceSystem.isExplosionBlockedBySafety(gunProjectile, hitPos)) {
            return;
        }
        ScreenShakeSystem.onExplosion(hitPos, iGunProjectile, gunProjectile);
    }
}
