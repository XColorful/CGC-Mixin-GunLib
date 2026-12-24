package dev.xcolorful.cgcmixin.gunlib.core.api.effect;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.DoubleSupplier;

/**
 * 每级按配置倍率提升属性的状态效果（沿用 GunsmithLib {@code AttackDamageMobEffect} 语义）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"属性修饰器值 = multiplier * (amplifier + 1)，配合 MULTIPLY_TOTAL 实现每级 (1 + amplifier * power) 的倍率叠加"})
public class AttackDamageMobEffect extends MobEffect {

    protected final DoubleSupplier multiplier;

    public AttackDamageMobEffect(MobEffectCategory category, int color, DoubleSupplier multiplier) {
        super(category, color);
        this.multiplier = multiplier;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public double getAttributeModifierValue(int amplifier, @NotNull AttributeModifier modifier) {
        return this.multiplier.getAsDouble() * (amplifier + 1);
    }
}
