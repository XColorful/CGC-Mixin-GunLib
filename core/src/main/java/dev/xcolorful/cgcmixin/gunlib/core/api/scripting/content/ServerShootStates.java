package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 服务端专用射手状态（对应上游 {@code ServerShootStates}）
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface ServerShootStates extends ShooterStates {

    @NeedHumanReview
    @PureAiGenerated
    boolean shoot_needs_ammo();

    @NeedHumanReview
    @PureAiGenerated
    boolean shoot_consumes_ammo();
}
