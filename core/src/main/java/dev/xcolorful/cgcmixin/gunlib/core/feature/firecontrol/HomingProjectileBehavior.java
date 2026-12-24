package dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlBulletData;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlProjectileState;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.firecontrol.S2CMessageSyncLockedTarget;
import dev.xcolorful.customgun.core.util.EntityUtils;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F12 低速制导弹丸转向行为
 * <p>
 * 对应上游 GunsmithLib {@code HomingProjectileBehavior}：每 tick 将速度方向朝目标延迟补偿命中箱中心
 * 沿最短圆弧旋转，最大转角为 {@code torque} 度加上与角度差成正比的 {@code torque_lerp_rate}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游使用子弹 PersistentData 保存状态并依赖 S2C 同步目标 UUID；CGC 侧保存在 FireControlProjectileState 混入状态中，并由 S2CMessageSyncLockedTarget 同时同步目标与扭矩参数",
        "客户端本地 tick 也执行相同转向（与上游 tickHoming 一致），服务端 2 tick 位置 / 速度同步修正漂移",
        "slerp 使用 Vec3 实现 Godot / JOML 等价的 Rodrigues 旋转，不新增依赖",
        "未做运行时验证：客户端预测与服务端修正是否一致待实测"
})
public final class HomingProjectileBehavior {

    private HomingProjectileBehavior() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onBulletCreate(@Nullable LivingEntity shooter, Projectile bullet, double torque,
                                      double torqueLerpRate, @Nullable Entity target) {
        if (target == null || !(bullet instanceof FireControlProjectileState holder)) {
            return;
        }
        FireControlBulletData state = holder.cgcm$getFireControlData();
        state.fireControlActive = true;
        state.homing = true;
        state.torque = torque;
        state.torqueLerpRate = torqueLerpRate;
        state.targetUuid = target.getUUID();
        state.targetEntityId = target.getId();
        if (!bullet.level().isClientSide) {
            if (shooter != null) {
                SendUtils.sendMessageToNearbyPlayers(shooter,
                        new S2CMessageSyncLockedTarget(bullet.getId(), target.getId(), torque, torqueLerpRate));
            }
            CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] fire control homing bullet created bulletId={} targetId={} target={} torque={} torqueLerpRate={}",
                    bullet.getId(), target.getId(), target.getUUID(), torque, torqueLerpRate);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onBulletTick(Projectile bullet) {
        if (!(bullet instanceof FireControlProjectileState holder)) {
            return;
        }
        FireControlBulletData state = holder.cgcm$getFireControlData();
        if (!state.fireControlActive || !state.homing || state.torque <= 1.0E-4D) {
            return;
        }
        Vec3 oldVelocity = bullet.getDeltaMovement();
        double oldSpeed = oldVelocity.length();
        if (oldSpeed <= 1.0E-4D) {
            return;
        }
        Entity target = findTarget(bullet, state);
        if (target == null || !target.isAlive()) {
            return;
        }
        Vec3 oldDirection = oldVelocity.scale(1.0D / oldSpeed);
        AABB targetBox = EntityUtils.Hitbox.getTracedHitbox(target, bullet.getOwner());
        Vec3 targetDirection = targetBox.getCenter().subtract(bullet.position()).normalize();
        if (targetDirection.lengthSqr() <= 1.0E-8D) {
            return;
        }
        double totalAngle = Math.abs(angleTo(oldDirection, targetDirection));
        if (totalAngle <= 1.0E-8D) {
            return;
        }
        double totalTorque = Math.toRadians(state.torque) + totalAngle * state.torqueLerpRate;
        Vec3 newDirection = slerp(oldDirection, targetDirection, Math.min(1.0D, totalTorque / totalAngle));
        if (newDirection.lengthSqr() >= 1.0E-4D) {
            Vec3 newVelocity = newDirection.normalize().scale(oldSpeed);
            bullet.setDeltaMovement(newVelocity);
            double horizontal = newVelocity.horizontalDistance();
            bullet.setYRot((float) Math.toDegrees(Mth.atan2(newVelocity.x, newVelocity.z)));
            bullet.setXRot((float) Math.toDegrees(Mth.atan2(newVelocity.y, horizontal)));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity findTarget(Entity bullet, FireControlBulletData state) {
        Level level = bullet.level();
        if (state.targetUuid != null && level instanceof ServerLevel serverLevel) {
            Entity serverTarget = serverLevel.getEntity(state.targetUuid);
            if (serverTarget != null) {
                return serverTarget;
            }
        }
        if (state.targetEntityId >= 0) {
            return level.getEntity(state.targetEntityId);
        }
        return null;
    }

    /**
     * modified from Godot's Vector3.slerp with Rodrigues rotation
     */
    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 slerp(Vec3 start, Vec3 end, double percent) {
        double startLengthSqr = start.lengthSqr();
        double endLengthSqr = end.lengthSqr();
        if (startLengthSqr == 0.0D || endLengthSqr == 0.0D) {
            return start.lerp(end, percent);
        }
        Vec3 axis = start.cross(end);
        double axisLengthSqr = axis.lengthSqr();
        if (axisLengthSqr == 0.0D) {
            return start.lerp(end, percent);
        }
        axis = axis.scale(1.0D / Math.sqrt(axisLengthSqr));
        double startLength = Math.sqrt(startLengthSqr);
        double resultLength = Mth.lerp(percent, startLength, Math.sqrt(endLengthSqr));
        double rotation = angleTo(start, end) * percent;
        double cos = Math.cos(rotation);
        double sin = Math.sin(rotation);
        double dot = axis.dot(start);
        Vec3 rotated = start.scale(cos)
                .add(axis.cross(start).scale(sin))
                .add(axis.scale(dot * (1.0D - cos)));
        return rotated.scale(resultLength / startLength);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double angleTo(Vec3 start, Vec3 end) {
        return Math.atan2(start.cross(end).length(), start.dot(end));
    }
}
