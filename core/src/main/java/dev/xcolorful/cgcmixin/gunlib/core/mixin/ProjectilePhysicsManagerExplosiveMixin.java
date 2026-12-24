package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.ExplosiveProjectileState;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.ExplosiveProjectileSystem;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.projectile.physics.ProjectilePhysicsManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 弹丸物理检测前执行 F13 空爆 / 近炸检测
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "注入 ProjectilePhysicsManager#physicTick HEAD；触发爆炸后 _TempExplode.explode 已 discard 弹丸，取消物理 tick 防止重复爆炸",
        "后续 ProjectileProcessManager 仍会调用 impactTick（tickContext 命中列表为空，安全）并在 isRemoved 检查处返回，不再移动弹丸"
})
@Mixin(value = ProjectilePhysicsManager.class, remap = false)
public abstract class ProjectilePhysicsManagerExplosiveMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "physicTick", at = @At("HEAD"), cancellable = true)
    private void cgcm$tickExplosiveProjectile(IProjectileProcessRuntime.TickContext tickContext,
                                              IGunProjectile iGunProjectile, Entity gunProjectile,
                                              CallbackInfo ci) {
        if (!(gunProjectile instanceof ExplosiveProjectileState holder)) {
            return;
        }
        if (ExplosiveProjectileSystem.tickPrePhysics(iGunProjectile, gunProjectile,
                holder.cgcm$getExplosiveBulletData())) {
            ci.cancel();
        }
    }
}
