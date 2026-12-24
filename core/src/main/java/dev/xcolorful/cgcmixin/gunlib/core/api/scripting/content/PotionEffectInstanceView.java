package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 药水效果实例只读视图（对应上游 {@code PotionEffectInstanceView}）
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface PotionEffectInstanceView {

    @NeedHumanReview
    @PureAiGenerated
    int duration_ticks();

    @NeedHumanReview
    @PureAiGenerated
    default float duration_seconds() {
        return this.duration_ticks() / 20.0F;
    }

    @NeedHumanReview
    @PureAiGenerated
    int amplifier();

    @NeedHumanReview
    @PureAiGenerated
    default int level() {
        return this.amplifier() + 1;
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean is_ambient();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_visible();

    @NeedHumanReview
    @PureAiGenerated
    boolean shows_icon();
}
