package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.PotionEffectInstanceView;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ShooterStates;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * {@link PotionEffectInstanceView} 包装（对应上游 {@code MobEffectInstanceWrapper}）
 */
@NeedHumanReview
@PureAiGenerated
public record MobEffectInstanceWrapper(MobEffectInstance instance) implements PotionEffectInstanceView {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int duration_ticks() {
        return this.instance.getDuration();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int amplifier() {
        return this.instance.getAmplifier();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_ambient() {
        return this.instance.isAmbient();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_visible() {
        return this.instance.isVisible();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean shows_icon() {
        return this.instance.showIcon();
    }

    /**
     * 按供给 CGC 射手同步状态构造通用射手状态（同端通用）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static ShooterStates shooterStates(net.minecraft.world.entity.LivingEntity shooter) {
        return new BaseShooterStatesImpl(shooter);
    }
}
