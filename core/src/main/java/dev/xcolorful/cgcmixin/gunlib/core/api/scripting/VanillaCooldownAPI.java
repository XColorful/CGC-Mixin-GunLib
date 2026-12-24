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

    float gunsmith_getCooldownSeconds();

    float gunsmith_getCooldownPercent();
}
