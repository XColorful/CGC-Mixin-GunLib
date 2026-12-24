package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.internal.ClientGunScriptingState;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 捕获关卡渲染使用的世界 FOV（{@code useFovSetting == true} 的调用），供动画脚本 FOV 查询读取
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与 CGC 自身 GameRendererMixin 的 HEAD 注入不冲突；仅记录 useFovSetting=true 的世界 FOV，避免手部渲染 useFovSetting=false 覆盖",
        "未做运行时验证：FOV 数值与实际开镜/疾跑 FOV 同步待游戏内测试"
})
@Mixin(GameRenderer.class)
public abstract class GameRendererFovClientMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getFov", at = @At("RETURN"))
    private void cgcm$captureWorldFov(Camera camera, float partialTicks, boolean useFovSetting,
                                      CallbackInfoReturnable<Double> cir) {
        if (useFovSetting) {
            ClientGunScriptingState.setCapturedFov(cir.getReturnValueD());
        }
    }
}
