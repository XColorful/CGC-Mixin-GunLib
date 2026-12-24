package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.gui.GunVariantSelectWheelScreen;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.animation.statemachine.AnimStateContext;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F08：打开变体轮盘时隐藏准心
 * <p>
 * 对应上游 {@code MixinAnimationStateContext#hideCrosshairWhenSwitchingVariant}
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC AnimStateContext#shouldHideCrossHair 为普通方法，直接 RETURN 注入修改返回值",
        "未做运行时验证：轮盘界面打开时准心显隐与脚本状态机准心逻辑叠加待游戏内测试"
})
@Mixin(value = AnimStateContext.class, remap = false)
public abstract class AnimStateContextVariantMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "shouldHideCrossHair", at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcm$hideCrosshairOnVariantWheel(CallbackInfoReturnable<Boolean> cir) {
        if (Minecraft.getInstance().screen instanceof GunVariantSelectWheelScreen) {
            cir.setReturnValue(true);
        }
    }
}
