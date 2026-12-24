package dev.xcolorful.cgcmixin.gunlib.core.api.attribute;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * 始终按百分比显示的属性标记（沿用 GunsmithLib 7.3.0 的类型语义）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"上游仅作为百分比语义标记类，行为与原版 RangedAttribute 相同"})
public class PercentBasedAttribute extends RangedAttribute {

    public PercentBasedAttribute(String descriptionId, double defaultValue, double min, double max) {
        super(descriptionId, defaultValue, min, max);
    }
}
