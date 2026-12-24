package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问 1.20.1 {@code ItemCooldowns$CooldownInstance} 的起止时间
 */
@NeedHumanReview
@PureAiGenerated(comments = {"目标为包私有内部类，通过 targets 指定"})
@Mixin(targets = "net.minecraft.world.item.ItemCooldowns$CooldownInstance")
public interface CooldownInstanceAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("startTime")
    int cgcm$getStartTime();

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("endTime")
    int cgcm$getEndTime();
}
