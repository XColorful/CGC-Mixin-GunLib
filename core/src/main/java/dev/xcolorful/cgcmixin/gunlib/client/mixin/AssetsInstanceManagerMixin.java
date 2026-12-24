package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.feature.display.GunDisplayRedirection;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.resource._AssetsInstanceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F20：CGC 客户端资源重载完成后刷新显示 redirection 覆盖关系
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 1.20.1 的 ClientIndexManager 已废弃，实际索引刷新在 _AssetsInstanceManager#reload 完成",
        "未做运行时验证：资源包重载 / 数据包重载后的 redirection 刷新待游戏内测试"
})
@Mixin(value = _AssetsInstanceManager.class, remap = false)
public abstract class AssetsInstanceManagerMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "reload", at = @At("RETURN"), remap = false)
    private static void cgcm$refreshDisplayRedirections(CallbackInfo ci) {
        GunDisplayRedirection.applyCurrent();
    }
}
