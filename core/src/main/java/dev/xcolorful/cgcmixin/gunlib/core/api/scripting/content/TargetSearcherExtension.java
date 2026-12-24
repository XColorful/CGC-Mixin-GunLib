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

        EntityStates target();

        Entity target_entity();

        Vector3d pos();

        Vector3d relative_pos();
    }

    Result search();

    Result search(double range, double angularRadius);
}
