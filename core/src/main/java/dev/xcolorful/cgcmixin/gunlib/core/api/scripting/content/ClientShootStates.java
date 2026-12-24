package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 客户端专用射手状态（对应上游 {@code ClientShootStates}）
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface ClientShootStates extends ShooterStates {

    String SCOPE_TYPE_IRON_ZOOM = "IRON_ZOOM";
    String SCOPE_TYPE_SIGHT = "SIGHT";
    String SCOPE_TYPE_SCOPE = "SCOPE";

    @NeedHumanReview
    @PureAiGenerated
    String get_scope_type();
}
