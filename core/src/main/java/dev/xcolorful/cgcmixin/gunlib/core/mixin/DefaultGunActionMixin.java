package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeMath;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.gun.action._DefaultGunAction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 将 {@code gunsmithlib:reload_speed} 接入 CGC 换弹进度计算
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "重定向 _DefaultGunAction#tickReload 的 System.currentTimeMillis()，按属性倍率缩放已流逝时间（与上游 getReloadTime * attribute 等效）",
        "只缩放进度计算的时钟，不影响换弹开始时间戳本身；倍率为 0 时换弹停留在起始阶段"
})
@Mixin(value = _DefaultGunAction.class, remap = false)
public abstract class DefaultGunActionMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "tickReload", at = @At(value = "INVOKE", target = "Ljava/lang/System;currentTimeMillis()J"))
    private static long cgcmgunlib$scaledCurrentTimeMillis(ShooterProperty shooterProperty,
                                                           IGun iGun, ItemStack gunItem,
                                                           ILivingShooter iLivingShooter,
                                                           LivingEntity livingShooter) {
        long now = System.currentTimeMillis();
        if (shooterProperty.reloadTimestamp <= 0L || livingShooter == null) {
            return now;
        }
        double speed = GunAttributeMath.getReloadSpeedMultiplier(livingShooter);
        if (speed == 1.0D) {
            return now;
        }
        long elapsed = now - shooterProperty.reloadTimestamp;
        return shooterProperty.reloadTimestamp + (long) (elapsed * speed);
    }
}
