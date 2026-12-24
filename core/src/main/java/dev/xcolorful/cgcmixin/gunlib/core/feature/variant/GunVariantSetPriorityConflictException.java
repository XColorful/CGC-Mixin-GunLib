package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 武器变体集合 / 部位优先级冲突（F08）
 *
 * @see GunVariantSorting
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public class GunVariantSetPriorityConflictException extends RuntimeException {

    public GunVariantSetPriorityConflictException() {
        super();
    }

    public GunVariantSetPriorityConflictException(String message) {
        super(message);
    }

    public GunVariantSetPriorityConflictException(String message, Throwable cause) {
        super(message, cause);
    }

    public GunVariantSetPriorityConflictException(Throwable cause) {
        super(cause);
    }

    public GunVariantSetPriorityConflictException(String message, Throwable cause,
                                                  boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
