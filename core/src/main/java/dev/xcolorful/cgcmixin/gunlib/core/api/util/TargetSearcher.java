package dev.xcolorful.cgcmixin.gunlib.core.api.util;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.attribute.GunAttributes;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.FireControlData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.OldFireControlData;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeMath;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.TargetSearcherCache;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IEffectiveRangeModifier;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.util.EntityUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * F12 火控目标搜索公共 API
 * <p>
 * 对应上游 GunsmithLib {@code mod.chloeprime.gunsmithlib.api.util.TargetSearcher}：
 * 使用射手视角锥形范围搜索满足 {@code shooter.canAttack} 的存活实体，结合 F02 属性
 * {@code gunsmithlib:aim_lock_range} / {@code gunsmithlib:aim_lock_angle} 与枪械有效射程计算锁定目标。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 Basis.fromEntityBody：用实体 body yaw 旋转相对位置，LivingEntity 取 yBodyRot，其余实体取 getYRot",
        "相对位置与固定碰撞箱保持与上游 Hunt/SearchResult 一致，realtimeHitPosition 使用 CGC EntityUtils.Hitbox.getTracedHitbox 延迟补偿",
        "LOS 沿用上游原版 clip(COLLIDER, NONE, null)，不走 raytrace_control",
        "search(LivingEntity, GunData, float) 为 CGC 内部入口；公共搜索保留 GunInfo 重载与 range/maxAngle 重载供 F25 脚本后续接入"
})
public final class TargetSearcher {

    public static final double MAX_DISTANCE = 64 * 16;

    private TargetSearcher() {
    }

    /**
     * 目标搜索结果：命中点与相对目标身体基的局部偏移
     */
    @NeedHumanReview
    @PureAiGenerated
    public record SearchResult(Entity entity, Vec3 pos, Vec3 relativePos) {

        public SearchResult(Entity entity, Vec3 pos) {
            this(entity, pos, toLocal(entity, pos.subtract(entity.position())));
        }

        @NeedHumanReview
        @PureAiGenerated
        public Vec3 realtimeHitPosition(@Nullable Entity shooter) {
            return TargetSearcher.realtimeHitPosition(this.entity, this.relativePos, shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<SearchResult> search(LivingEntity shooter, GunInfo gun, float partialTicks) {
        return search(shooter, gun.index().getGunData(), partialTicks);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<SearchResult> search(LivingEntity shooter, GunData gunData, float partialTicks) {
        FireControlData data = GunsmithLibExtensions.getFireControl(gunData);
        ShooterGunModifierCache cache = ILivingShooterGetter.cgc$fromLivingEntity(shooter).cgc$getGunModifierCache();
        double baseRange;
        if (data != null && data.getRangeOverride() >= 0.0D) {
            baseRange = data.getRangeOverride();
        } else {
            Float effectiveRange = cache != null
                    ? IEffectiveRangeModifier.getValue(cache, AttachmentModifierType.EFFECTIVE_RANGE)
                    : null;
            baseRange = effectiveRange != null ? effectiveRange.doubleValue() : -1.0D;
        }
        double modifiedRange = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.AIM_LOCK_RANGE.get(), baseRange);
        if (modifiedRange <= 0.0D) {
            return Optional.empty();
        }
        double baseAngularRange = Math.max(0.0D, data != null ? data.getAngularRange() : getOldAimConeSizeOfGun(gunData));
        double angularRange = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.AIM_LOCK_ANGLE.get(), baseAngularRange);
        if (angularRange < 0.5D) {
            return Optional.empty();
        }
        return search(shooter, Math.min(modifiedRange, MAX_DISTANCE), Math.toRadians(angularRange / 2.0D), partialTicks);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double getOldAimConeSizeOfGun(@Nullable GunData gunData) {
        OldFireControlData oldData = GunsmithLibExtensions.getOldFireControl(gunData);
        return oldData != null ? oldData.aimConeAngle() : 0.0D;
    }

    /**
     * @param range    最大锁定距离
     * @param maxAngle 最大锁定夹角（半角，单位弧度）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Optional<SearchResult> search(LivingEntity shooter, double range, double maxAngle, float partialTicks) {
        if (!TargetSearcherCache.isThreadSupported(Thread.currentThread())) {
            return search0(shooter, range, maxAngle, partialTicks);
        }
        TargetSearcherCache.CacheKey cacheKey = new TargetSearcherCache.CacheKey(shooter, range, maxAngle, partialTicks);
        Map<TargetSearcherCache.CacheKey, SearchResult> cacheMap = TargetSearcherCache.CACHE_MAP.get();
        if (cacheMap.containsKey(cacheKey)) {
            return Optional.ofNullable(cacheMap.get(cacheKey));
        }
        SearchResult result = search0(shooter, range, maxAngle, partialTicks).orElse(null);
        cacheMap.put(cacheKey, result);
        return Optional.ofNullable(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Optional<SearchResult> search0(LivingEntity shooter, double range, double maxAngle, float partialTicks) {
        Vec3 lookAngle = shooter.getViewVector(partialTicks);
        Vec3 muzzle = shooter.getEyePosition(partialTicks);
        AABB testArea = shooter.getBoundingBox().inflate(range + 2.0D);
        double cosConeAngle = Math.cos(maxAngle);
        double rangeSqr = range * range;
        List<LivingEntity> candidates = shooter.level().getEntities(
                EntityTypeTest.forClass(LivingEntity.class),
                testArea,
                candidate -> candidate != shooter && shooter.canAttack(candidate));
        SearchResult best = null;
        double bestPriority = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            Vec3 pos = getEstimatedHitPos(shooter, candidate, partialTicks).orElse(null);
            if (pos == null || pos.distanceToSqr(muzzle) > rangeSqr) {
                continue;
            }
            Vec3 offset = pos.subtract(muzzle);
            if (offset.lengthSqr() < 1.0E-6D) {
                continue;
            }
            double cos = offset.dot(lookAngle) / offset.length();
            if (cos < cosConeAngle) {
                continue;
            }
            double priority = getAimPriority(muzzle, pos, lookAngle);
            if (priority < bestPriority) {
                bestPriority = priority;
                best = new SearchResult(candidate, pos);
            }
        }
        return Optional.ofNullable(best);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<Vec3> getEstimatedHitPos(LivingEntity shooter, Entity target, float partialTicks) {
        if (!(target instanceof LivingEntity)) {
            return getEstimatedHitPosForNonHumanoidTarget(shooter, target, partialTicks);
        }
        AABB targetBb = target.getBoundingBox();
        boolean maybeHumanoid = target.getPose() == Pose.STANDING
                && targetBb.getYsize() > Math.max(targetBb.getXsize(), targetBb.getZsize());
        if (!maybeHumanoid) {
            return getEstimatedHitPosForNonHumanoidTarget(shooter, target, partialTicks);
        }
        Vec3 footPos = target.getPosition(partialTicks);
        Vec3 eyePos = target.getEyePosition(partialTicks);
        Vec3[] candidatePositions = {eyePos, eyePos.add(footPos).scale(0.5D), footPos};
        for (Vec3 candidatePos : candidatePositions) {
            if (hasLineOfSight(shooter, candidatePos, partialTicks)) {
                return Optional.of(candidatePos);
            }
        }
        return Optional.empty();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Optional<Vec3> getEstimatedHitPosForNonHumanoidTarget(LivingEntity shooter, Entity target, float partialTicks) {
        Vec3 position = target.getEyePosition(partialTicks);
        return hasLineOfSight(shooter, position, partialTicks) ? Optional.of(position) : Optional.empty();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasLineOfSight(LivingEntity shooter, Vec3 point, float partialTicks) {
        Vec3 start = shooter.getEyePosition(partialTicks);
        return shooter.level().clip(new ClipContext(start, point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null))
                .getType() == HitResult.Type.MISS;
    }

    /**
     * 使用目标点离视线直线的距离作为优先级
     */
    @NeedHumanReview
    @PureAiGenerated
    private static double getAimPriority(Vec3 muzzle, Vec3 targetPos, Vec3 lookDir) {
        double c2 = muzzle.distanceToSqr(targetPos);
        double a = lookDir.dot(targetPos.subtract(muzzle));
        return c2 - a * a;
    }

    /**
     * 按目标固定命中箱与 body 基还原预测命中点
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Vec3 realtimeHitPosition(Entity target, Vec3 relativePos, @Nullable Entity shooter) {
        AABB bb = EntityUtils.Hitbox.getTracedHitbox(target, shooter);
        Vec3 pos = bb.getCenter().with(Direction.Axis.Y, bb.minY);
        return pos.add(toGlobal(target, relativePos));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double getBodyYawRadians(Entity entity) {
        float yaw = entity instanceof LivingEntity living ? living.yBodyRot : entity.getYRot();
        return Math.toRadians(yaw);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 toLocal(Entity entity, Vec3 worldOffset) {
        double yaw = getBodyYawRadians(entity);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        return new Vec3(
                cos * worldOffset.x + sin * worldOffset.z,
                worldOffset.y,
                -sin * worldOffset.x + cos * worldOffset.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 toGlobal(Entity entity, Vec3 localOffset) {
        double yaw = getBodyYawRadians(entity);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        return new Vec3(
                cos * localOffset.x - sin * localOffset.z,
                localOffset.y,
                sin * localOffset.x + cos * localOffset.z);
    }
}
