package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 原版物品冷却扩展（对应上游 {@code VanillaCooldownExtension}）
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface VanillaCooldownExtension {

    @NeedHumanReview
    @PureAiGenerated
    float get_cooldown_seconds();

    @NeedHumanReview
    @PureAiGenerated
    float get_cooldown_percent();
}
