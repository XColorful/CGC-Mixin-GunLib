package dev.xcolorful.cgcmixin.gunlib.core.api.util;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.RaytraceControlData;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.core.api.resource.data.tag.RaytraceType;
import dev.xcolorful.customgun.core.projectile.physics.ProjectilePhysicsManager;
import dev.xcolorful.customgun.core.util.EntityUtils;
import dev.xcolorful.customgun.core.util.RayTraceUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * F14 测距核心（对应上游 {@code mod.chloeprime.gunsmithlib.api.util.Rangefinder}）。
 * <p>
 * 方块检测复用 CGC {@link RayTraceUtils.BlockTrace#rayTraceBlocksWithFilter}，并按主手枪械的
 * F16 {@code raytrace_control} 扩展与 CGC 全局穿透规则动态生成过滤谓词；实体检测复用
 * {@link RayTraceUtils.EntityTrace#rayTraceEntities}，按穿透数量取最近 {@code pierce + 1} 个实体。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "方块默认过滤复用 ProjectilePhysicsManager.PROJECTILE_TARGET_BLOCK_FILTER，避免写死全局静态过滤",
        "与上游一致：实体命中数量小于 pierce + 1 且方块命中时返回方块结果，否则返回第 pierce + 1 个实体，否则 MISS",
        "限制：测距射线不执行方块的子弹受害方块回调，仅做视觉 / 碰撞射线检测"
})
public final class Rangefinder {

    private Rangefinder() {
    }

    /**
     * 测距结果（与上游 Rangefinder.Result 对应）
     */
    @NeedHumanReview
    @PureAiGenerated
    public interface Result {

        @NeedHumanReview
        @PureAiGenerated
        double getLength();

        @NeedHumanReview
        @PureAiGenerated
        default double getLengthOrDefault(double fallback) {
            return this.getLength();
        }

        @NeedHumanReview
        @PureAiGenerated
        default HitResult asHitResult() {
            return Objects.requireNonNull((HitResult) this);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class BlockResult extends BlockHitResult implements Result {

        private final double length;

        public BlockResult(double length, Vec3 location, Direction direction, BlockPos pos, boolean inside) {
            super(location, direction, pos, inside);
            this.length = length;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public double getLength() {
            return this.length;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class EntityResult extends EntityHitResult implements Result {

        private final double length;

        public EntityResult(double length, Entity entity, Vec3 location) {
            super(entity, location);
            this.length = length;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public double getLength() {
            return this.length;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class MissResult extends HitResult implements Result {

        private final double length;

        public MissResult(double length, Vec3 location) {
            super(location);
            this.length = length;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public Type getType() {
            return Type.MISS;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public double getLength() {
            return this.length;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public double getLengthOrDefault(double fallback) {
            return this.length == 0.0D ? fallback : this.length;
        }
    }

    /**
     * 沿视线做测距，考虑子弹可穿透实体数量 {@code pierce} 与最大距离 {@code maxRange}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Result clip(Entity shooter, Vec3 start, Vec3 direction, int pierce, double maxRange) {
        Level level = shooter.level();
        Vec3 end = start.add(direction.scale(maxRange));
        ClipContext clipContext = new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter);
        BlockHitResult blockHit = traceBlocks(level, clipContext, shooter);
        double blockLengthSqr = blockHit.getLocation().distanceToSqr(start);

        int entityLimit = Math.max(1, pierce + 1);
        Vec3 entityEnd = start.add(direction.scale(Math.sqrt(blockLengthSqr) + 0.125D));
        Projectile marker = RangefinderSupport.getMarkerForEntityClipping(shooter);
        Predicate<Entity> entityFilter = entity ->
                entity != null
                        && entity != shooter
                        && entity != shooter.getVehicle()
                        && !entity.isPassengerOfSameVehicle(shooter)
                        && entity.isAlive()
                        && entity.isPickable()
                        && !entity.isSpectator()
                        && !EntityUtils.is(entity, RaytraceType.ENTITY.getProjectilePassthrough());
        List<EntityHitResult> entityHits = RayTraceUtils.EntityTrace.rayTraceEntities(
                marker,
                shooter,
                start,
                entityEnd,
                1.0D,
                entityFilter,
                (entity, hitPos) -> new EntityHitResult(entity, hitPos));
        entityHits.sort(Comparator.comparingDouble(hit -> hit.getLocation().distanceToSqr(start)));
        if (entityHits.size() > entityLimit) {
            entityHits = new ArrayList<>(entityHits.subList(0, entityLimit));
        }

        if (blockHit.getType() == HitResult.Type.MISS && entityHits.isEmpty()) {
            return new MissResult(maxRange, end);
        }

        EntityHitResult furthestHit = null;
        double furthestLengthSqr = 0.0D;
        for (EntityHitResult hit : entityHits) {
            double lengthSqr = hit.getLocation().distanceToSqr(start);
            if (lengthSqr <= blockLengthSqr + 0.125D && lengthSqr > furthestLengthSqr) {
                furthestLengthSqr = lengthSqr;
                furthestHit = hit;
            }
        }

        if (entityHits.size() < entityLimit && blockHit.getType() != HitResult.Type.MISS) {
            double length = blockHit.getLocation().distanceTo(start);
            return new BlockResult(length, blockHit.getLocation(), blockHit.getDirection(),
                    blockHit.getBlockPos(), blockHit.isInside());
        }
        if (furthestHit != null) {
            double length = furthestHit.getLocation().distanceTo(start);
            return new EntityResult(length, furthestHit.getEntity(), furthestHit.getLocation());
        }
        return new MissResult(0.0D, start);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static BlockHitResult traceBlocks(Level level, ClipContext clipContext, Entity shooter) {
        Predicate<BlockState> fallback = ProjectilePhysicsManager.PROJECTILE_TARGET_BLOCK_FILTER;
        @Nullable RaytraceControlData controlData = getRaytraceControl(shooter);
        Predicate<BlockState> ignorePredicate = state -> {
            if (state == null) {
                return false;
            }
            return controlData != null ? controlData.shouldIgnore(state, fallback) : fallback.test(state);
        };
        return RayTraceUtils.BlockTrace.rayTraceBlocksWithFilter(
                level,
                clipContext.getFrom(),
                clipContext.getTo(),
                (blockState, blockPos) -> clipContext.getBlockShape(blockState, level, blockPos),
                (fluidState, blockPos) -> clipContext.getFluidShape(fluidState, level, blockPos),
                ignorePredicate);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable RaytraceControlData getRaytraceControl(Entity shooter) {
        if (!(shooter instanceof LivingEntity living)) {
            return null;
        }
        GunInfo gun = Gunsmith.getGunInfo(living.getMainHandItem()).orElse(null);
        return gun != null ? GunsmithLibExtensions.getRaytraceControl(gun.index().getGunData()) : null;
    }
}
