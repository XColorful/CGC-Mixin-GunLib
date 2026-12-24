package dev.xcolorful.cgcmixin.gunlib.client.feature.papi;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.util.RayTraceUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * 客户端瞄准射线检测：复用 CGC {@link RayTraceUtils.EntityTrace} 进行方块与实体检测
 */
@NeedHumanReview
@PureAiGenerated(comments = {"方块使用原版 ClipContext(COLLIDER, NONE)，实体使用 CGC RayTraceUtils.EntityTrace"})
public final class TargetRaycast {

    private static final Predicate<Entity> ENTITY_FILTER = entity ->
            entity != null
                    && entity.isAlive()
                    && entity.isPickable()
                    && !entity.isSpectator();

    private TargetRaycast() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record Result(HitResult hit, double length) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Result clip(Entity shooter, Vec3 start, Vec3 direction, double range) {
        Vec3 end = start.add(direction.scale(range));
        ClipContext clipContext = new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter);
        BlockHitResult blockHit = shooter.level().clip(clipContext);
        double blockDistanceSqr = blockHit.getType() == HitResult.Type.MISS
                ? Double.MAX_VALUE
                : blockHit.getLocation().distanceToSqr(start);
        double entitySearchEnd = blockHit.getType() == HitResult.Type.MISS
                ? range
                : Math.sqrt(blockDistanceSqr) + 0.125D;
        Vec3 entityEnd = start.add(direction.scale(entitySearchEnd));
        List<EntityHitResult> entityHits = RayTraceUtils.EntityTrace.rayTraceEntities(
                shooter,
                null,
                start,
                entityEnd,
                1.0D,
                entity -> entity != shooter && entity != shooter.getVehicle() && ENTITY_FILTER.test(entity),
                (entity, hitPos) -> new EntityHitResult(entity, hitPos));
        entityHits.sort(Comparator.comparingDouble(hit -> hit.getLocation().distanceToSqr(start)));
        if (!entityHits.isEmpty()) {
            EntityHitResult nearest = entityHits.get(0);
            double distanceSqr = nearest.getLocation().distanceToSqr(start);
            if (distanceSqr <= blockDistanceSqr + 0.125D) {
                return new Result(nearest, Math.sqrt(distanceSqr));
            }
        }
        if (blockHit.getType() != HitResult.Type.MISS) {
            return new Result(blockHit, Math.sqrt(blockDistanceSqr));
        }
        BlockHitResult miss = BlockHitResult.miss(end,
                Direction.getNearest(direction.x, direction.y, direction.z),
                BlockPos.containing(end));
        return new Result(miss, range);
    }
}
