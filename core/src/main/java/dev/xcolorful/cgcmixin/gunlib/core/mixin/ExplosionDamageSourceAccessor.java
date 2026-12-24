package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 允许替换 {@link Explosion} 的 {@code damageSource}
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 1.20.1 的 _TempExplode$ProjectileExplosion 未暴露 DamageSource 构造参数，通过可变字段访问器替换"})
@Mixin(Explosion.class)
public interface ExplosionDamageSourceAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("damageSource")
    DamageSource cgcm$getDamageSource();

    @NeedHumanReview
    @PureAiGenerated
    @Mutable
    @Accessor("damageSource")
    void cgcm$setDamageSource(DamageSource source);
}
