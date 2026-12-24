package dev.xcolorful.cgcmixin.gunlib.core.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.ExplosiveBulletData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunExplosiveData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.SafetyDistanceFlag;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.OptionalDouble;
import java.util.function.Predicate;

/**
 * F13 爆炸弹药运行时：发射时缓存空爆 / 近炸 / 安全距离参数，物理 tick 前执行空爆与近炸检测
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 AirburstSystem / ProximityFuseSystem 的子弹运行时部分",
        "空爆与近炸均通过 _TempExplode.explode 触发，因此自然复用 F05 伤害源、F06 药水云、F19 震屏与 F13 破片",
        "近炸改为每个位移切片用一次宽 AABB 取候选后比较包围盒与切片中心距离（上游为圆环射线检测），切片上限 512"
})
public final class ExplosiveProjectileSystem {

    private static final int MAX_PROXIMITY_SLICES = 512;
    private static final double MAX_PROXIMITY_SLICE_STEP = 0.25D;
    private static final double MIN_PROXIMITY_SLICE_STEP = 0.05D;

    private static final TargetingConditions PROXIMITY_TARGETING = TargetingConditions.forCombat();

    private static final String NBT_AIRBURST_ACTIVE = "cgcmgunlib_explosive_airburst_active";
    private static final String NBT_AIRBURST_REMAINING = "cgcmgunlib_explosive_airburst_remaining";
    private static final String NBT_PROXIMITY_DISTANCE = "cgcmgunlib_explosive_proximity_distance";
    private static final String NBT_PROXIMITY_SAFETY = "cgcmgunlib_explosive_proximity_safety";
    private static final String NBT_SAFETY_DISTANCE = "cgcmgunlib_explosive_safety_distance";
    private static final String NBT_SAFETY_PREVENTS_EXPLOSION = "cgcmgunlib_explosive_safety_prevents_explosion";
    private static final String NBT_MOVED_DISTANCE = "cgcmgunlib_explosive_moved_distance";
    private static final String NBT_LAST_TRACE_X = "cgcmgunlib_explosive_last_trace_x";
    private static final String NBT_LAST_TRACE_Y = "cgcmgunlib_explosive_last_trace_y";
    private static final String NBT_LAST_TRACE_Z = "cgcmgunlib_explosive_last_trace_z";

    private ExplosiveProjectileSystem() {
    }

    /**
     * 在 GunProjectile 构造完成时调用（仅服务端），按枪械数据与射手主手物品确定空爆 / 近炸 / 安全距离参数
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void init(GunProjectile projectile, @Nullable LivingEntity shooter,
                            ResourceLocation gunLocation, ExplosiveBulletData state) {
        if (projectile.level().isClientSide || gunLocation == null) {
            return;
        }
        GunIndexInstance gunIndex = ResourceApi.getGunIndexInstance(gunLocation);
        if (gunIndex == null) {
            return;
        }
        GunExplosiveData data = GunsmithLibExtensions.getGunExplosive(gunIndex.getGunData());
        if (data == null) {
            return;
        }
        state.gunExplosive = data;
        state.lastTracePos = projectile.position();
        state.movedDistance = 0.0D;

        double safety = GunExplosiveProperties.resolve(projectile, shooter,
                GunExplosiveProperties.SAFETY_DISTANCE, data.getSafetyDistance());
        state.safetyDistance = Math.max(0.0D, safety);
        state.safetyPreventsExplosion = data.hasSafetyDistanceFlag(SafetyDistanceFlag.PREVENTS_EXPLOSION);

        if (!_TempExplode.isExplode(projectile, projectile)) {
            return;
        }
        ItemStack gunStack = findMatchingGunStack(shooter, gunLocation);
        OptionalDouble selected = AirburstSystem.getSelectedDistance(data, gunStack);
        if (selected.isPresent() && selected.getAsDouble() > 0.0D) {
            double distance = GunExplosiveProperties.resolve(projectile, shooter,
                    GunExplosiveProperties.PROGRAMMED_AIRBURST_DISTANCE, selected.getAsDouble());
            double distribution = data.getAirburstDistancesDistribution();
            if (distribution > 0.0D) {
                double gaussian = (shooter != null ? shooter.getRandom() : projectile.level().getRandom()).nextGaussian();
                double factor = Mth.lerp(Math.atan(gaussian) / Math.PI + 0.5D, 1.0D - distribution, 1.0D + distribution);
                distance *= factor;
            }
            if (distance > 0.0D) {
                state.airburstActive = true;
                state.airburstRemaining = distance;
            }
        }
        double proximity = GunExplosiveProperties.resolve(projectile, shooter,
                GunExplosiveProperties.PROXIMITY_FUSE_DISTANCE, data.getProximityFuseDistance());
        if (proximity > 0.0D) {
            state.proximityFuseDistance = proximity;
            state.proximityAffectedBySafety = data.hasSafetyDistanceFlag(SafetyDistanceFlag.PREVENTS_PROXIMITY_FUSE);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ItemStack findMatchingGunStack(@Nullable LivingEntity shooter, ResourceLocation gunLocation) {
        if (shooter == null) {
            return null;
        }
        for (ItemStack stack : shooter.getHandSlots()) {
            if (stack.isEmpty()) {
                continue;
            }
            var info = dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith.getGunInfo(stack).orElse(null);
            if (info != null && info.gunId().equals(gunLocation)) {
                return stack;
            }
        }
        return null;
    }

    /**
     * 在每 tick 物理检测与移动前调用（ProjectilePhysicsManager#physicTick HEAD）。
     *
     * @return true 表示本 tick 已触发爆炸并应跳过物理 tick（避免重复爆炸 / 重复命中）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean tickPrePhysics(IGunProjectile iGunProjectile, Entity gunProjectile, ExplosiveBulletData state) {
        if (gunProjectile.level().isClientSide || state.gunExplosive == null) {
            return false;
        }
        if (gunProjectile.isRemoved()) {
            return false;
        }
        Vec3 start = gunProjectile.position();
        Vec3 end = start.add(gunProjectile.getDeltaMovement());
        updateMovedDistance(state, start);

        if (state.airburstActive && tryAirburst(iGunProjectile, gunProjectile, state, start, end)) {
            return true;
        }
        return state.proximityFuseDistance > 0.0D
                && tryProximityFuse(iGunProjectile, gunProjectile, state, start, end);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void updateMovedDistance(ExplosiveBulletData state, Vec3 currentPos) {
        if (state.lastTracePos != null) {
            state.movedDistance += state.lastTracePos.distanceTo(currentPos);
        }
        state.lastTracePos = currentPos;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean tryAirburst(IGunProjectile iGunProjectile, Entity gunProjectile,
                                       ExplosiveBulletData state, Vec3 start, Vec3 end) {
        double deltaLength = start.distanceTo(end);
        if (deltaLength <= 1.0E-9D) {
            return false;
        }
        double remaining = state.airburstRemaining - deltaLength;
        if (remaining > 0.0D) {
            state.airburstRemaining = remaining;
            return false;
        }
        state.airburstRemaining = 0.0D;
        double factor = Mth.clamp(1.0D + remaining / deltaLength, 0.0D, 1.0D);
        Vec3 explodePos = start.lerp(end, factor);
        // 安全距离阻止爆炸时保留 active 与 remaining=0，待子弹飞出安全距离后在后续 tick 触发
        if (SafetyDistanceSystem.isExplosionBlockedBySafety(state, gunProjectile, explodePos)) {
            return false;
        }
        state.airburstActive = false;
        return _TempExplode.explode(explodePos, iGunProjectile, gunProjectile);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean tryProximityFuse(IGunProjectile iGunProjectile, Entity gunProjectile,
                                            ExplosiveBulletData state, Vec3 start, Vec3 end) {
        if (!(gunProjectile.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        double deltaLength = start.distanceTo(end);
        if (deltaLength <= 1.0E-9D) {
            return false;
        }
        Vec3 delta = end.subtract(start);
        Vec3 front = delta.scale(1.0D / deltaLength);
        double scanRange = state.proximityFuseDistance;

        Entity owner = gunProjectile instanceof Projectile projectile ? projectile.getOwner() : null;
        Predicate<Entity> entityTest = candidate -> testProximityTarget(candidate, owner);
        AABB sweepBox = new AABB(start, end).inflate(scanRange + Math.max(gunProjectile.getBbWidth(), gunProjectile.getBbHeight()) * 0.5D + 0.25D);
        List<LivingEntity> candidates = serverLevel.getEntitiesOfClass(LivingEntity.class, sweepBox, entityTest);
        if (candidates.isEmpty()) {
            return false;
        }

        double sliceStep = Math.min(MAX_PROXIMITY_SLICE_STEP, Math.max(scanRange / 2.0D, MIN_PROXIMITY_SLICE_STEP));
        int slices = Math.max(1, (int) Math.ceil(deltaLength / sliceStep));
        slices = Math.min(slices, MAX_PROXIMITY_SLICES);
        double safetyBudget = state.proximityAffectedBySafety
                ? state.safetyDistance - state.movedDistance : Double.NEGATIVE_INFINITY;

        for (int i = 0; i < slices; i++) {
            double t = (i + 1.0D) / slices;
            double distanceAlong = t * deltaLength;
            if (safetyBudget > 0.0D && distanceAlong < safetyBudget) {
                continue;
            }
            Vec3 sliceCenter = start.lerp(end, t);
            if (!serverLevel.isPositionEntityTicking(BlockPos.containing(sliceCenter))) {
                break;
            }
            if (!serverLevel.isPositionEntityTicking(BlockPos.containing(sliceCenter.add(front.scale(scanRange + 4.0D))))) {
                // 与上游一致：前端探测块未加载时停止本 tick 近炸检测，避免在未加载区块触发实体加载
                break;
            }
            for (LivingEntity candidate : candidates) {
                if (!candidate.isAlive()) {
                    continue;
                }
                if (candidate.getBoundingBox().distanceToSqr(sliceCenter) > scanRange * scanRange) {
                    continue;
                }
                if (SafetyDistanceSystem.isExplosionBlockedBySafety(state, gunProjectile, sliceCenter)) {
                    continue;
                }
                return _TempExplode.explode(sliceCenter, iGunProjectile, gunProjectile);
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean testProximityTarget(Entity candidate, @Nullable Entity owner) {
        if (!(candidate instanceof LivingEntity victim)) {
            return false;
        }
        if (candidate == owner || (owner != null && (candidate == owner.getVehicle()
                || candidate.isPassengerOfSameVehicle(owner)))) {
            return false;
        }
        if (!victim.isAlive() || !victim.isPickable() || victim.isSpectator()) {
            return false;
        }
        if (owner instanceof LivingEntity gunner) {
            return gunner.canAttack(victim, PROXIMITY_TARGETING);
        }
        return victim instanceof Enemy;
    }

    /**
     * 将运行时状态写入独立 NBT 键（不修改 CGC extraDataTag / extraStateTag）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void saveNbt(CompoundTag tag, ExplosiveBulletData state) {
        if (state.gunExplosive == null) {
            return;
        }
        tag.putBoolean(NBT_AIRBURST_ACTIVE, state.airburstActive);
        tag.putDouble(NBT_AIRBURST_REMAINING, state.airburstRemaining);
        tag.putDouble(NBT_PROXIMITY_DISTANCE, state.proximityFuseDistance);
        tag.putBoolean(NBT_PROXIMITY_SAFETY, state.proximityAffectedBySafety);
        tag.putDouble(NBT_SAFETY_DISTANCE, state.safetyDistance);
        tag.putBoolean(NBT_SAFETY_PREVENTS_EXPLOSION, state.safetyPreventsExplosion);
        tag.putDouble(NBT_MOVED_DISTANCE, state.movedDistance);
        if (state.lastTracePos != null) {
            tag.putDouble(NBT_LAST_TRACE_X, state.lastTracePos.x);
            tag.putDouble(NBT_LAST_TRACE_Y, state.lastTracePos.y);
            tag.putDouble(NBT_LAST_TRACE_Z, state.lastTracePos.z);
        }
    }

    /**
     * 从 NBT 恢复运行时状态；GunProjectile#readAdditionalSaveData 末尾调用
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void loadNbt(GunProjectile projectile, CompoundTag tag, ExplosiveBulletData state) {
        if (!tag.contains(NBT_SAFETY_DISTANCE)) {
            return;
        }
        ResourceLocation gunLocation = projectile.getGunLocation(projectile);
        GunIndexInstance gunIndex = ResourceApi.getGunIndexInstance(gunLocation);
        GunExplosiveData data = gunIndex != null ? GunsmithLibExtensions.getGunExplosive(gunIndex.getGunData()) : null;
        if (data == null) {
            return;
        }
        state.gunExplosive = data;
        state.airburstActive = tag.getBoolean(NBT_AIRBURST_ACTIVE);
        state.airburstRemaining = tag.getDouble(NBT_AIRBURST_REMAINING);
        state.proximityFuseDistance = tag.getDouble(NBT_PROXIMITY_DISTANCE);
        state.proximityAffectedBySafety = tag.getBoolean(NBT_PROXIMITY_SAFETY);
        state.safetyDistance = tag.getDouble(NBT_SAFETY_DISTANCE);
        state.safetyPreventsExplosion = tag.getBoolean(NBT_SAFETY_PREVENTS_EXPLOSION);
        state.movedDistance = tag.getDouble(NBT_MOVED_DISTANCE);
        if (tag.contains(NBT_LAST_TRACE_X)) {
            state.lastTracePos = new Vec3(tag.getDouble(NBT_LAST_TRACE_X),
                    tag.getDouble(NBT_LAST_TRACE_Y), tag.getDouble(NBT_LAST_TRACE_Z));
        } else {
            state.lastTracePos = projectile.position();
        }
    }
}
