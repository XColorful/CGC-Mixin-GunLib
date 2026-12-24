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

    int duration_ticks();

    default float duration_seconds() {
        return this.duration_ticks() / 20.0F;
    }

    int amplifier();

    default int level() {
        return this.amplifier() + 1;
    }

    boolean is_ambient();

    boolean is_visible();

    boolean shows_icon();
}
