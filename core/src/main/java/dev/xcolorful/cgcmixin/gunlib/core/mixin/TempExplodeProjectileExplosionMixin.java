package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.damage.DamageSourceControlSystem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 1.20.1 枪械爆炸创建时替换爆炸伤害源并注入伤害类型标签
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "目标为 _TempExplode 私有嵌套类 ProjectileExplosion；其与上游 TaCZ ProjectileExplosion 对应",
        "构造完成后按 Explosion#getDamageSource 替换 master_type_explosion，并注入 inject_is / inject_is_not 与 BYPASSES_COOLDOWN"
})
@Mixin(targets = "dev.xcolorful.customgun.core.projectile.impact._TempExplode$ProjectileExplosion", remap = false)
public abstract class TempExplodeProjectileExplosionMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "<init>", at = @At("TAIL"))
    private void cgcm$controlExplosionDamageSource(
            Level level, @Nullable Entity owner, Entity exploder, Vec3 hitPos,
            float explosionDamage, float radius, boolean knockback, Explosion.BlockInteraction mode,
            CallbackInfo ci) {
        Explosion self = (Explosion) (Object) this;
        DamageSource original = self.getDamageSource();
        DamageSource replaced = DamageSourceControlSystem.modifyExplosionDamageSource(owner, exploder, original);
        DamageSource finalSource = replaced != null ? replaced : original;
        DamageSourceControlSystem.injectExplosionDamageSource(exploder, finalSource);
        if (finalSource != original) {
            ((ExplosionDamageSourceAccessor) self).cgcm$setDamageSource(finalSource);
        }
    }
}
