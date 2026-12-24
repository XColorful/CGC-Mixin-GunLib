package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponSystem;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.gun.state._DefaultGunState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F09 {@code needs_reload_on_full_heat} 支持：旧版电池枪械过热锁定期间阻止 CGC 自动降温解锁，
 * 直到换弹完成由 {@code EnergyWeaponSystem} 清除过热锁与热量。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "Mixin 目标为 CGC 内部类 _DefaultGunState（非平台类），与 DefaultGunActionMixin 同属 CGC 内部注入模式",
        "仅对带 battery 且 needs_reload_on_full_heat=true 的枪械生效；过热锁由 ShooterReloadFeedEvent/Finish 清除",
        "未做运行时验证：过热锁保持与换弹解除时序待游戏内测试"
})
@Mixin(value = _DefaultGunState.class, remap = false)
public abstract class DefaultGunStateMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tickHeatCooldown", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmgunlib$holdOverheatLockForLegacyBattery(ShooterProperty shooterProperty,
                                                                   IGun iGun,
                                                                   ItemStack gunItem,
                                                                   ILivingShooter iLivingShooter,
                                                                   LivingEntity livingShooter,
                                                                   long heatTimestamp,
                                                                   CallbackInfo ci) {
        if (EnergyWeaponSystem.shouldHoldOverheatLock(gunItem, iGun)) {
            ci.cancel();
        }
    }
}
