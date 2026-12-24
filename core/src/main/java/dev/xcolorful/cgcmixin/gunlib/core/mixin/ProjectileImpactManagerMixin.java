package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.cgcmixin.gunlib.core.feature.ricochet.RicochetSystem;
import dev.xcolorful.customgun.core.projectile.impact.ProjectileImpactManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 {@code ProjectileHitBlockEvent} 未被取消后、默认方块命中处理前尝试跳弹
 */
@NeedHumanReview
@PureAiGenerated(comments = {"注入 onBulletVictimHit / onNonBulletVictimHit 两个分支调用点，确保 ProjectileHitBlockEvent 仍先触发"})
@Mixin(value = ProjectileImpactManager.class, remap = false)
public abstract class ProjectileImpactManagerMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = "impactTick",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/projectile/impact/ProjectileImpactManager;onBulletVictimHit(Lnet/minecraft/world/phys/BlockHitResult;Ldev/xcolorful/customgun/core/api/block/IBulletVictimBlock;Lnet/minecraft/world/level/block/Block;Ldev/xcolorful/customgun/core/api/entity/IGunProjectile;Lnet/minecraft/world/entity/Entity;)Z",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void cgcm$tryRicochetVictim(IProjectileProcessRuntime.TickContext tickContext,
                                        IGunProjectile iGunProjectile, Entity gunProjectile, CallbackInfo ci) {
        cgcm$tryRicochet(tickContext, iGunProjectile, gunProjectile, ci);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = "impactTick",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/projectile/impact/ProjectileImpactManager;onNonBulletVictimHit(Lnet/minecraft/world/phys/BlockHitResult;Lnet/minecraft/world/level/block/Block;Ldev/xcolorful/customgun/core/api/entity/IGunProjectile;Lnet/minecraft/world/entity/Entity;)Z",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void cgcm$tryRicochetNonVictim(IProjectileProcessRuntime.TickContext tickContext,
                                           IGunProjectile iGunProjectile, Entity gunProjectile, CallbackInfo ci) {
        cgcm$tryRicochet(tickContext, iGunProjectile, gunProjectile, ci);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void cgcm$tryRicochet(IProjectileProcessRuntime.TickContext tickContext,
                                         IGunProjectile iGunProjectile, Entity gunProjectile, CallbackInfo ci) {
        if (RicochetSystem.tryRicochet(tickContext, iGunProjectile, gunProjectile)) {
            tickContext.deltaMovement = gunProjectile.getDeltaMovement();
            ci.cancel();
        }
    }
}
