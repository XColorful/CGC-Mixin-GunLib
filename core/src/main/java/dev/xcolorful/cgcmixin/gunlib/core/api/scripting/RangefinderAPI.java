package dev.xcolorful.cgcmixin.gunlib.core.api.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 测距 API（v1）
 * <p>
 * 对应上游 {@code RangefinderAPI}。
 */
@NeedHumanReview
@PureAiGenerated
public interface RangefinderAPI {

    double gunsmith_getEstimatedRange();

    double gunsmith_getEstimatedRange(int pierce);
}
