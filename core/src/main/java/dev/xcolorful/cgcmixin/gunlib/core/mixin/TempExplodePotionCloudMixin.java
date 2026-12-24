package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.potion.PotionEffectSystem;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 在 CGC 枪械爆炸成功后生成配置的药水云
 */
@NeedHumanReview
@PureAiGenerated(comments = {"注入 _TempExplode#explode 返回处；仅在服务端真正爆炸成功（返回 true）时由 PotionEffectSystem 生成"})
@Mixin(value = _TempExplode.class, remap = false)
public abstract class TempExplodePotionCloudMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "explode", at = @At("RETURN"))
    private static void cgcm$spawnPotionCloud(Vec3 hitPos, IGunProjectile iGunProjectile, Entity gunProjectile,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) {
            return;
        }
        PotionEffectSystem.onExplosion(hitPos, iGunProjectile, gunProjectile);
    }
}
