package dev.xcolorful.cgcmixin.gunlib.core.api.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 双端共享脚本扩展 API（v1）
 * <p>
 * 对应上游 {@code CommonScriptingExtension}。逻辑脚本宿主为 CGC {@code GunScriptApi}，
 * 客户端动画脚本宿主为 CGC {@code GunAnimStateContext}，两者都实现了本接口。
 */
@NeedHumanReview
@PureAiGenerated
public interface CommonScriptingExtension extends VanillaCooldownAPI, RangefinderAPI, BetterAsyncAPI {

    @NeedHumanReview
    @PureAiGenerated
    dev.xcolorful.cgcmixin.gunlib.core.scripting.GunsmithLibCommonScriptExtension gunsmithlib_extension();

    @NeedHumanReview
    @PureAiGenerated
    String gunsmith_getGunId();
}
