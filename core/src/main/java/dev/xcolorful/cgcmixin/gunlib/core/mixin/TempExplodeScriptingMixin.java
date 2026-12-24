package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoHitAnythingEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoSelfExplodeEvent;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.SafetyDistanceSystem;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptEventBridge;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 在 {@code _TempExplode#explode} 发布 {@link AmmoSelfExplodeEvent} / {@link AmmoHitAnythingEvent}
 * <p>
 * 对应上游 {@code MixinBullet} 中的自爆事件发布逻辑。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "HEAD 先发布 AmmoHitAnythingEvent.Pre 与 AmmoSelfExplodeEvent.Pre；任一被取消则取消爆炸并返回 false",
        "安全距离阻止时不发布事件，与 TempExplodeSafetyMixin 的阻止保持一致",
        "CGC 所有爆炸入口共用 _TempExplode#explode，因此直接命中、空爆、近炸与延迟引信都会触发这两个事件；与上游仅延迟自爆触发 AmmoSelfExplodeEvent 存在范围差异",
        "RETURN 仅在原方法返回 true 时发布 Post 事件"
})
@Mixin(value = _TempExplode.class, remap = false)
public abstract class TempExplodeScriptingMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private static void cgcm$postSelfExplodePre(Vec3 hitPos, IGunProjectile iGunProjectile,
                                                Entity gunProjectile, CallbackInfoReturnable<Boolean> cir) {
        if (gunProjectile == null || gunProjectile.level().isClientSide()) {
            return;
        }
        if (SafetyDistanceSystem.isExplosionBlockedBySafety(gunProjectile, hitPos)) {
            return;
        }
        AmmoHitAnythingEvent.Pre anyPre = new AmmoHitAnythingEvent.Pre(
                gunProjectile.level(),
                new net.minecraft.world.phys.EntityHitResult(gunProjectile, gunProjectile.position()),
                gunProjectile);
        boolean canceled = ScriptEventBridge.postSelfExplodePre(anyPre, gunProjectile.level());
        if (canceled) {
            cir.setReturnValue(false);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "explode", at = @At("RETURN"))
    private static void cgcm$postSelfExplodePost(Vec3 hitPos, IGunProjectile iGunProjectile,
                                                 Entity gunProjectile, CallbackInfoReturnable<Boolean> cir) {
        if (gunProjectile == null || gunProjectile.level().isClientSide()) {
            return;
        }
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            ScriptEventBridge.postSelfExplodePost(new AmmoSelfExplodeEvent.Post(gunProjectile.level(), gunProjectile),
                    gunProjectile.level());
        }
    }
}
