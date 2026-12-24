package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.cgcmixin.gunlib.core.feature.behavior.SpecialHurtable;
import dev.xcolorful.customgun.core.util.EntityUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F31 {@code enable_special_hurt}：在 CGC 的 {@link EntityUtils#hurt} 入口路由特殊受伤。
 * <p>
 * 覆盖 CGC 子弹命中、近战与爆炸伤害调用点（上游仅包装 TaCZ 子弹命中）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "入口为 CGC EntityUtils.hurt；同时覆盖 _ProjectileHit（子弹）、_DefaultGunAttack（近战）与 _TempExplode（爆炸）",
        "仅服务端、配置开启且目标为 usingSpecialHurt 为真的 SpecialHurtable 时接管，其余保持原逻辑"
})
@Mixin(value = EntityUtils.class, remap = false)
public abstract class EntityUtilsSpecialHurtMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private static void cgcm$useSpecialHurt(Entity entity, DamageSource damageSource, float amount,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (!GunLibConfig.isSpecialHurtEnabled()) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel)) {
            return;
        }
        if (!(entity instanceof SpecialHurtable special) || !special.cgcm$usingSpecialHurt()) {
            return;
        }
        cir.setReturnValue(special.getSpecialHurtFunction1().invoke(damageSource, amount));
    }
}
