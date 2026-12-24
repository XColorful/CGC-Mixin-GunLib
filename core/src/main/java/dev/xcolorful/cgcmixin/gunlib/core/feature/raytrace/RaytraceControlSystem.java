package dev.xcolorful.cgcmixin.gunlib.core.feature.raytrace;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.RaytraceControlData;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/**
 * 将枪械 / 弹药级 {@code raytrace_control} 与 CGC 全局穿透过滤合并
 */
@NeedHumanReview
@PureAiGenerated
public final class RaytraceControlSystem {

    private RaytraceControlSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Predicate<BlockState> makePredicate(IGunProjectile projectile, Entity gunProjectile,
                                                      Predicate<BlockState> fallback) {
        RaytraceControlData data = GunsmithLibExtensions.getRaytraceControl(projectile, gunProjectile);
        if (data == null) {
            return fallback;
        }
        return state -> data.shouldIgnore(state, fallback);
    }
}
