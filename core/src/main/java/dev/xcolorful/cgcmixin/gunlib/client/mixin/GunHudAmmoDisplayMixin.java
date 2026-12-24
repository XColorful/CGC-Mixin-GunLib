package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.api.scripting.GunDisplayProperties;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.hooks.ModifyDisplayPropertyHook;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.gui.overlay.gunhud._GunHudBuilder;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 将动画脚本的 {@code gunsmithlib_displayed_ammo_amount} 属性接入 CGC 枪械 HUD action bar 弹药量
 * <p>
 * 对应上游 GunsmithLib {@code MixinGunHudOverlay} 的弹药量显示改写。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "仅重定向 _GunHudBuilder.getMessage 中 getMagAmmoCountWithBarrel 的返回值，不修改枪械实际弹药数据",
        "未做运行时验证：HUD action bar 文本刷新时机与脚本返回类型转换待游戏内测试"
})
@Mixin(value = _GunHudBuilder.class, remap = false)
public abstract class GunHudAmmoDisplayMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "getMessage",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;getMagAmmoCountWithBarrel(Lnet/minecraft/world/item/ItemStack;Ldev/xcolorful/customgun/core/api/item/gun/BoltType;)I",
                    remap = false
            ),
            remap = false
    )
    private static int cgcm$modifyHudAmmoAmount(IGun gun, ItemStack gunItem, BoltType boltType) {
        int original = gun.getMagAmmoCountWithBarrel(gunItem, boltType);
        return ModifyDisplayPropertyHook.modifyProperty(
                gunItem, GunDisplayProperties.AMMO_AMOUNT, Integer.class, original);
    }
}
