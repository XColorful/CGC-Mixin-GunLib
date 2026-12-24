package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.SafetyDistanceSystem;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F13 安全距离：在爆炸入口阻止仍在安全距离内的枪射物爆炸
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinBullet 安全距离阻止爆炸逻辑",
        "返回 false 后 _TempExplode.preExplode 不会 discard 弹丸，下一 tick 继续飞行直到离开安全距离"
})
@Mixin(value = _TempExplode.class, remap = false)
public abstract class TempExplodeSafetyMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private static void cgcm$blockExplodeInSafeDistance(Vec3 hitPos, IGunProjectile iGunProjectile,
                                                        Entity gunProjectile,
                                                        CallbackInfoReturnable<Boolean> cir) {
        if (SafetyDistanceSystem.isExplosionBlockedBySafety(gunProjectile, hitPos)) {
            cir.setReturnValue(false);
        }
    }
}
