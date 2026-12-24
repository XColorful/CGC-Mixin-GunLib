package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.behavior.SpecialHurtable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * F31 {@code enable_special_hurt}：提供 LivingEntity 层的特殊受伤标记与 {@code hurt} /
 * {@code actuallyHurt} / {@code setHealth} 的重定向点。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinLivingEntity 特殊伤害部分；hurt 中两次 actuallyHurt 调用分别使用 ordinal 0/1 重定向，actuallyHurt 中 setHealth 使用单次重定向",
        "仅在 SpecialHurtable 处于特殊受伤流程时改走包装函数；否则保持原方法调用"
})
@Mixin(LivingEntity.class)
public abstract class LivingEntitySpecialHurtMixin implements SpecialHurtable {

    @Shadow
    public abstract boolean hurt(DamageSource source, float amount);

    @Shadow
    protected abstract void actuallyHurt(DamageSource source, float amount);

    @Shadow
    public abstract void setHealth(float health);

    @Unique
    private boolean cgcm$isDoingSpecialHurtProcedure;

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "hurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
                    ordinal = 0
            )
    )
    private void cgcm$useSpecialActuallyHurtFirst(LivingEntity entity, DamageSource source, float amount) {
        cgcm$redirectActuallyHurt(entity, source, amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "hurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
                    ordinal = 1
            )
    )
    private void cgcm$useSpecialActuallyHurtSecond(LivingEntity entity, DamageSource source, float amount) {
        cgcm$redirectActuallyHurt(entity, source, amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    private void cgcm$redirectActuallyHurt(LivingEntity entity, DamageSource source, float amount) {
        if (this.cgcm$isDoingSpecialHurtProcedure) {
            ((SpecialHurtable) entity).getSpecialHurtFunction2().invoke(source, amount);
        } else {
            this.actuallyHurt(source, amount);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "actuallyHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"
            )
    )
    private void cgcm$useSpecialSetHealth(LivingEntity entity, float value) {
        if (this.cgcm$isDoingSpecialHurtProcedure) {
            ((SpecialHurtable) entity).getSpecialSetHealthFunction().accept(value);
        } else {
            entity.setHealth(value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean cgcm$usingSpecialHurt() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public SpecialHurtable.HurtFunction1 getSpecialHurtFunction1() {
        return this::hurt;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public SpecialHurtable.HurtFunction2 getSpecialHurtFunction2() {
        return this::actuallyHurt;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public SpecialHurtable.FloatConsumer getSpecialSetHealthFunction() {
        return this::setHealth;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$beginSpecialHurt() {
        this.cgcm$isDoingSpecialHurtProcedure = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$endSpecialHurt() {
        this.cgcm$isDoingSpecialHurtProcedure = false;
    }
}
