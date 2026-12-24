package dev.xcolorful.cgcmixin.gunlib.core.api.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 原版物品冷却 API（v1）
 * <p>
 * 对应上游 {@code VanillaCooldownAPI}。
 */
@NeedHumanReview
@PureAiGenerated
public interface VanillaCooldownAPI {

    @NeedHumanReview
    @PureAiGenerated
    float gunsmith_getCooldownSeconds();

    @NeedHumanReview
    @PureAiGenerated
    float gunsmith_getCooldownPercent();
}
