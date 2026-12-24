package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3d;

/**
 * 目标搜索器扩展（对应上游 {@code TargetSearcherExtension}）
 * <p>
 * 复用 F12 {@code TargetSearcher} 的目标搜索实现。
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface TargetSearcherExtension {

    /**
     * 火控搜索返回结果（对应上游 {@code TargetSearcherExtension.Result}）
     */
    @NeedHumanReview
    @PureAiGenerated
    interface Result {

        @NeedHumanReview
        @PureAiGenerated
        EntityStates target();

        @NeedHumanReview
        @PureAiGenerated
        Entity target_entity();

        @NeedHumanReview
        @PureAiGenerated
        Vector3d pos();

        @NeedHumanReview
        @PureAiGenerated
        Vector3d relative_pos();
    }

    @NeedHumanReview
    @PureAiGenerated
    Result search();

    @NeedHumanReview
    @PureAiGenerated
    Result search(double range, double angularRadius);
}
