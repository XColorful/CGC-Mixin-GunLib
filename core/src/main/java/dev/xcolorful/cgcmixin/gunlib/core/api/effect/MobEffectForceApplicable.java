package dev.xcolorful.cgcmixin.gunlib.core.api.effect;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 由 Mixin 在 {@code LivingEntity} 上实现的强制添加效果接口（对应上游 {@code MobEffectForceApplicable}）
 * <p>
 * 与 Forge 1.20.1 的 {@code LivingEntity#forceAddEffect} 不同，此路径不检查 {@code canBeAffected}，
 * 因此可以绕过抗性 / 免疫判定。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"方法名沿用上游 gunsmith$forceAddEffectPrime 语义，前缀改为 cgcm$"})
public interface MobEffectForceApplicable {

    @NeedHumanReview
    @PureAiGenerated
    void cgcm$forceAddEffectPrime(MobEffectInstance effect, @Nullable Entity cause);
}
