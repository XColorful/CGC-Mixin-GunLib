package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.EntityStates;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.TargetSearcherExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.TargetSearcher;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3d;

/**
 * 目标搜索结果包装（对应上游 {@code TargetSearcherExtensionResultImpl}）
 */
@NeedHumanReview
@PureAiGenerated
public record TargetSearcherExtensionResultImpl(
        EntityStates target,
        Entity target_entity,
        Vector3d pos,
        Vector3d relative_pos
) implements TargetSearcherExtension.Result {

    public TargetSearcherExtensionResultImpl(TargetSearcher.SearchResult result) {
        this(EntityStates.of(result.entity()), result.entity(),
                EntityStatesImpl.toJoml(result.pos()),
                EntityStatesImpl.toJoml(result.relativePos()));
    }
}
