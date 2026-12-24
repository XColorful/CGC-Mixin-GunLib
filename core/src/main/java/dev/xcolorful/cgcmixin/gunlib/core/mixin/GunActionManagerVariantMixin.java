package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.AmmoVariantSystem;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.gun.action.GunActionManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F08 开火模式变体：CGC 成功切换开火模式后，按新的开火模式刷新当前变体对应的枪械 ID
 * <p>
 * 对应上游 {@code MixinLivingEntityFireSelect#postFireSelect}；仅在服务端、且原切换未被取消时执行
 * （F13 空爆挡位选择会在事件中被取消，因此不会误触发）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在 GunActionManager#switchFireMode 返回 true 后调用 AmmoVariantSystem.onFireModeSelect",
        "未做运行时验证：客户端同步开火模式与变体切换消息的先后顺序待游戏内测试"
})
@Mixin(value = GunActionManager.class, remap = false)
public abstract class GunActionManagerVariantMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "switchFireMode", at = @At("RETURN"), remap = false)
    private void cgcm$refreshVariantAfterFireModeSwitch(
            ShooterProperty shooterProperty,
            IGun iGun,
            ItemStack gunItem,
            ILivingShooter iLivingShooter,
            LivingEntity livingShooter,
            CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || livingShooter == null || livingShooter.level().isClientSide()) {
            return;
        }
        AmmoVariantSystem.onFireModeSelect(gunItem, iGun, livingShooter);
    }
}
