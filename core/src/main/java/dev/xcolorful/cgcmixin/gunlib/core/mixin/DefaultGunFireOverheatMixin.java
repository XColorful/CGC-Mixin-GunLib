package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.overheat.OverheatFeedbackSystem;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.gun.attack.IGunAttackRuntime;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.gun.attack._DefaultGunFire;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Supplier;

/**
 * F21 过热视听反馈：CGC 开火达成满热量并写入过热锁的瞬间，为开启
 * {@code enable_overheat_feedback} 的枪械在服务端播放冷却音效
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinModernKineticGunScriptAPI#sfxFeedback / OverheatFeedback.tryPlayCooldownSound",
        "重定向 _DefaultGunFire#doGunFire 内 IGun#setOverheatLock 调用；只在过热锁由 false 变为 true 时播放",
        "未覆盖脚本侧（F24 未实现）直接调用 setOverheatLock 的路径；未做运行时验证，注入点与触发时序待游戏内确认"
})
@Mixin(value = _DefaultGunFire.class, remap = false)
public abstract class DefaultGunFireOverheatMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "doGunFire",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;setOverheatLock(Lnet/minecraft/world/item/ItemStack;Z)V"
            ),
            remap = false
    )
    private static void cgcmgunlib$playOverheatFeedbackSound(IGun iGun, ItemStack gunItem, boolean locked,
                                                             IGunAttackRuntime.GunFirePropertyCache propertyCache,
                                                             IGun methodGun, ItemStack methodStack,
                                                             ILivingShooter iLivingShooter,
                                                             LivingEntity livingShooter,
                                                             Supplier<Float> supplier1,
                                                             Supplier<Float> supplier2,
                                                             GunData gunData) {
        boolean wasLocked = iGun.hasOverheatLock(gunItem);
        iGun.setOverheatLock(gunItem, locked);
        if (locked && !wasLocked && livingShooter != null) {
            OverheatFeedbackSystem.tryPlayCooldownSound(livingShooter, gunItem);
        }
    }
}
