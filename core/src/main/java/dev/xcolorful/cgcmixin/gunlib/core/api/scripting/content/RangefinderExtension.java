package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 测距扩展（对应上游 {@code RangefinderExtension}）
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface RangefinderExtension {

    @NeedHumanReview
    @PureAiGenerated
    double get_estimated_range();

    @NeedHumanReview
    @PureAiGenerated
    double get_estimated_range(int pierce);
}
