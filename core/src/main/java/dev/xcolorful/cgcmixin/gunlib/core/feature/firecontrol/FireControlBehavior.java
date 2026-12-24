package dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlBulletData;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlProjectileState;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.FireControlData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.TargetSearcher;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * F12 火控行为（服务端主逻辑）
 * <p>
 * 对应上游 GunsmithLib {@code FireControlBehavior}：
 * 子弹创建时搜索锁定目标；无 {@code torque} 的高速动能弹在发射时直接把速度矢量指向目标，
 * 并在飞行中持续按目标实时命中点修正；有 {@code torque} 的低速弹交给 {@link HomingProjectileBehavior}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "发射时机对应上游 InternalBulletCreateEvent：本实现挂在 _DefaultGunFire#doGunFire 的 level.addFreshEntity（doBulletSpread 之后、加入世界之前）",
        "高速弹持续修正对应上游 BulletReadyToTraceEvent（HIGH 优先级）；本实现挂在 GunProjectile#tick HEAD（processTick 之前）",
        "无 torque 的客户端路径不修改初速度，依赖服务端 setShouldReceiveVelocityUpdates / 位置同步（F31 过滤已因 ChunkMap trackDeltas 修正而绕开）",
        "未做运行时验证：锁定目标选择、弹道修正与客户端表现待游戏内确认"
})
public final class FireControlBehavior {

    private FireControlBehavior() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onBulletCreate(@Nullable LivingEntity shooter, @Nullable GunData gunData, Projectile bullet) {
        if (shooter == null || gunData == null) {
            return;
        }
        double bulletSpeed = bullet.getDeltaMovement().length();
        if (bulletSpeed <= 1.0E-3D) {
            return;
        }
        TargetSearcher.SearchResult aimResult = TargetSearcher.search(shooter, gunData, 1.0F).orElse(null);
        if (aimResult == null) {
            return;
        }
        Vec3 bulletPos = bullet.position();
        if (aimResult.pos().distanceToSqr(bulletPos) < 1.0E-6D) {
            return;
        }
        FireControlData fireControlData = GunsmithLibExtensions.getFireControl(gunData);
        OptionalDouble torque = fireControlData != null ? fireControlData.getTorque() : OptionalDouble.empty();
        if (torque.isEmpty()) {
            if (!(bullet instanceof FireControlProjectileState holder)) {
                return;
            }
            FireControlBulletData state = holder.cgcm$getFireControlData();
            state.fireControlActive = true;
            state.homing = false;
            state.targetUuid = aimResult.entity().getUUID();
            state.relativePos = aimResult.relativePos();
            if (bullet.level().isClientSide) {
                return;
            }
            Vec3 fixedTargetPos = aimResult.realtimeHitPosition(bullet.getOwner());
            Vec3 direction = fixedTargetPos.subtract(bulletPos);
            if (direction.lengthSqr() <= 1.0E-8D) {
                return;
            }
            updateBulletMotion(bullet, direction.normalize().scale(bulletSpeed));
            CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] fire control high-speed lock bulletId={} targetId={} target={} angularRange={} rangeOverride={}",
                    bullet.getId(), aimResult.entity().getId(), aimResult.entity().getUUID(),
                    fireControlData != null ? fireControlData.getAngularRange() : -1.0D,
                    fireControlData != null ? fireControlData.getRangeOverride() : -1.0D);
        } else {
            HomingProjectileBehavior.onBulletCreate(shooter, bullet, torque.getAsDouble(),
                    fireControlData.getTorqueLerpRate(), aimResult.entity());
        }
    }

    /**
     * 高速弹每 tick 在物理移动前朝目标实时命中点修正速度矢量（仅服务端执行）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void beforeTick(Projectile bullet) {
        if (!(bullet instanceof FireControlProjectileState holder)) {
            return;
        }
        FireControlBulletData state = holder.cgcm$getFireControlData();
        if (!state.fireControlActive || state.homing || bullet.level().isClientSide || state.relativePos == null) {
            return;
        }
        Entity target = HomingProjectileBehavior.findTarget(bullet, state);
        if (target == null || !target.isAlive()) {
            return;
        }
        Vec3 oldMotion = bullet.getDeltaMovement();
        double speed = oldMotion.length();
        if (speed <= 1.0E-4D) {
            return;
        }
        Vec3 newTarget = TargetSearcher.realtimeHitPosition(target, state.relativePos, bullet.getOwner());
        Vec3 direction = newTarget.subtract(bullet.position());
        if (direction.lengthSqr() <= 1.0E-8D) {
            return;
        }
        updateBulletMotion(bullet, direction.normalize().scale(speed));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void updateBulletMotion(Entity bullet, Vec3 motion) {
        bullet.setDeltaMovement(motion);
        double xz = motion.with(Direction.Axis.Y, 0.0D).length();
        bullet.setYRot((float) Math.toDegrees(Mth.atan2(motion.x(), motion.z())));
        bullet.setXRot((float) Math.toDegrees(Mth.atan2(motion.y(), xz)));
    }
}
