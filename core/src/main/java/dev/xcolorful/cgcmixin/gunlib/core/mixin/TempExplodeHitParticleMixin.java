package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.particle.HitParticleSystem;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F17 在枪射物自爆 / 空爆 / 引信爆炸成功后生成爆炸命中粒子 / AAA 替换粒子
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "直接命中时粒子已由 ProjectileHitBlockEvent / ProjectileHitEntityEvent 生成，HitParticleSystem 以 handled 标记跳过重复生成",
        "爆炸被安全距离阻止（返回 false）时清除标记，不影响同一弹丸之后的爆炸"
})
@Mixin(value = _TempExplode.class, remap = false)
public abstract class TempExplodeHitParticleMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "explode", at = @At("RETURN"))
    private static void cgcm$spawnExplosionHitParticles(Vec3 hitPos, IGunProjectile iGunProjectile, Entity gunProjectile,
                                                        CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) {
            HitParticleSystem.clearHitHandled(gunProjectile);
            return;
        }
        HitParticleSystem.onExplosion(hitPos, iGunProjectile, gunProjectile);
    }
}
