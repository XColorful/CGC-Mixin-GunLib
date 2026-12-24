package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.api.scripting.GunDisplayProperties;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.hooks.ModifyDisplayPropertyHook;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.gui.tooltip.gun.GunStateInfoPart;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 将动画脚本的 {@code gunsmithlib_displayed_ammo_amount} 属性接入 CGC 枪械 Tooltip 弹药量
 * <p>
 * 对应上游 GunsmithLib {@code MixinClientGunTooltip} 的弹药量显示改写。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "分别重定向 GunStateInfoPart.build 中带枪膛与不带枪膛两处弹药量读取",
        "未做运行时验证：Tooltip 缓存刷新与脚本返回类型转换待游戏内测试"
})
@Mixin(value = GunStateInfoPart.class, remap = false)
public abstract class GunTooltipAmmoDisplayMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "build",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;getMagAmmoCountWithBarrel(Lnet/minecraft/world/item/ItemStack;Ldev/xcolorful/customgun/core/api/item/gun/BoltType;)I",
                    remap = false
            ),
            remap = false
    )
    private int cgcm$modifyTooltipAmmoAmountWithBarrel(IGun gun, ItemStack gunItem, BoltType boltType) {
        int original = gun.getMagAmmoCountWithBarrel(gunItem, boltType);
        return ModifyDisplayPropertyHook.modifyProperty(
                gunItem, GunDisplayProperties.AMMO_AMOUNT, Integer.class, original);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "build",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;getMagAmmoCount(Lnet/minecraft/world/item/ItemStack;)I",
                    remap = false
            ),
            remap = false
    )
    private int cgcm$modifyTooltipAmmoAmount(IGun gun, ItemStack gunItem) {
        int original = gun.getMagAmmoCount(gunItem);
        return ModifyDisplayPropertyHook.modifyProperty(
                gunItem, GunDisplayProperties.AMMO_AMOUNT, Integer.class, original);
    }
}
