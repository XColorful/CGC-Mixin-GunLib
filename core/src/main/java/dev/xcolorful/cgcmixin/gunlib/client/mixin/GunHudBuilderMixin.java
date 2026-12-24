package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.feature.display.EnergyWeaponHudClient;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.gui.overlay.gunhud._GunHudBuilder;
import dev.xcolorful.customgun.core.api.item.IGun;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F20：在 CGC 枪械 HUD 消息构建返回后按 {@code current_ammo_display_type} 改写弹药显示
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 1.20.1 枪械 HUD 为 action bar 文本，替代上游 MixinGunHudOverlay 的绘制重定向",
        "未做运行时验证：HUD 刷新时机与文本样式待游戏内测试"
})
@Mixin(value = _GunHudBuilder.class, remap = false)
public abstract class GunHudBuilderMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getMessage", at = @At("RETURN"), cancellable = true, remap = false)
    private static void cgcm$modifyGunHudMessage(LocalPlayer localPlayer, IGun iGun, ItemStack gunItem,
                                                 CallbackInfoReturnable<Component> cir) {
        Component original = cir.getReturnValue();
        if (original != null) {
            cir.setReturnValue(EnergyWeaponHudClient.modifyMessage(localPlayer, iGun, gunItem, original));
        }
    }
}
