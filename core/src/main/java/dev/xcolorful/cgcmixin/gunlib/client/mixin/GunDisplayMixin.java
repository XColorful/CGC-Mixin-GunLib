package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.api.display.EnhancedGunDisplay;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunDisplayExtensionData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.customgun.client.resource.assets.display.GunDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F20 客户端枪械显示扩展：
 * <ul>
 *     <li>通过 {@link EnhancedGunDisplay} 暴露 {@code gunsmithlib_extension} 显示字段</li>
 *     <li>把 {@code unlock_transparency} 映射到 CGC 现有 {@code enable_transparency}（第一人称半透明渲染）</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC GunDisplay.enable_transparency 已等价覆盖上游 unlock_transparency 的第一人称 entityTranslucent 行为（见 GunItemRenderer#renderFirstPerson），因此直接映射",
        "hide_heat_bar_overlay 仅解析保存：CGC 1.20.1 无热量条 overlay（GunHeatOverlay 为空占位）",
        "未做运行时验证：半透明渲染映射与显示扩展读取待游戏内测试"
})
@Mixin(value = GunDisplay.class, remap = false)
public abstract class GunDisplayMixin implements EnhancedGunDisplay {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public GunDisplayExtensionData getGunsmithLibDisplayExtension() {
        return GunsmithLibExtensions.getGunDisplayExtensionData((GunDisplay) (Object) this);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getEnableTransparency", at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcm$unlockTransparency(CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }
        GunDisplayExtensionData extension = this.getGunsmithLibDisplayExtension();
        if (extension != null && extension.unlocksTransparency()) {
            cir.setReturnValue(true);
        }
    }
}
