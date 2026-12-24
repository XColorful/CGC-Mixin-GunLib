package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.cgcmixin.gunlib.core.feature.behavior.SuspiciousBehaviorFirewall;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F31 {@code enable_remove_interception}：服务端拦截来自可疑行为上下文的 CGC 枪射物销毁请求。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinEntity#setRemoved；目标实体由 TaCZ EnhancedKineticBullet 改为 CGC IGunProjectile",
        "仅拦截 RemovalReason#shouldDestroy()（KILLED / DISCARDED）且 SuspiciousBehaviorFirewall 判定为可疑上下文；dev.xcolorful. 前缀保证 CGC 自身清理路径不被误拦"
})
@Mixin(Entity.class)
public abstract class EntityRemoveInterceptionMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "setRemoved", at = @At("HEAD"), cancellable = true)
    private void cgcm$preventSuspiciousRemove(Entity.RemovalReason reason, CallbackInfo ci) {
        if (!GunLibConfig.isRemoveInterceptionEnabled()) {
            return;
        }
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        if (!(self instanceof IGunProjectile)) {
            return;
        }
        if (reason.shouldDestroy() && SuspiciousBehaviorFirewall.isUnderSuspiciousContext()) {
            ci.cancel();
        }
    }
}
