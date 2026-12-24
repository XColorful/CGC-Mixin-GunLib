package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlBulletData;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlProjectileState;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.FireControlBehavior;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.FireControlTargetSync;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.HomingProjectileBehavior;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/**
 * 在 CGC {@link GunProjectile} 上缓存 F12 火控 / 制导状态，并在 tick 前后驱动目标同步与逐 tick 转向
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "tick HEAD：客户端消费 S2C 锁定目标待处理缓存，服务端执行高速弹持续修正（对应上游 beforeTrace）",
        "tick TAIL：未移除时执行低速制导弹转向（对应上游 tickHoming）",
        "NBT 键使用 cgcmgunlib_fire_control_* 前缀，不修改 CGC 原有 extraDataTag / extraStateTag；GunProjectile 实体类型 noSave，NBT 仅作兜底"
})
@Mixin(GunProjectile.class)
public abstract class GunProjectileFireControlMixin implements FireControlProjectileState {

    @Unique
    private static final String CGCM_ACTIVE = "cgcmgunlib_fire_control_active";
    @Unique
    private static final String CGCM_HOMING = "cgcmgunlib_fire_control_homing";
    @Unique
    private static final String CGCM_TORQUE = "cgcmgunlib_fire_control_torque";
    @Unique
    private static final String CGCM_TORQUE_LERP_RATE = "cgcmgunlib_fire_control_torque_lerp_rate";
    @Unique
    private static final String CGCM_TARGET_UUID = "cgcmgunlib_fire_control_target_uuid";
    @Unique
    private static final String CGCM_RELATIVE_X = "cgcmgunlib_fire_control_relative_x";
    @Unique
    private static final String CGCM_RELATIVE_Y = "cgcmgunlib_fire_control_relative_y";
    @Unique
    private static final String CGCM_RELATIVE_Z = "cgcmgunlib_fire_control_relative_z";

    @Unique
    private final FireControlBulletData cgcm$fireControlData = new FireControlBulletData();

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tick", at = @At("HEAD"))
    private void cgcm$beforeFireControlTick(CallbackInfo ci) {
        GunProjectile self = (GunProjectile) (Object) this;
        if (self.level().isClientSide) {
            FireControlTargetSync.PendingTarget pending = FireControlTargetSync.consumePending(self.getId());
            if (pending != null) {
                this.cgcm$fireControlData.fireControlActive = true;
                this.cgcm$fireControlData.homing = true;
                this.cgcm$fireControlData.torque = pending.torque();
                this.cgcm$fireControlData.torqueLerpRate = pending.torqueLerpRate();
                this.cgcm$fireControlData.targetEntityId = pending.targetId();
            }
        }
        FireControlBehavior.beforeTick(self);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tick", at = @At("TAIL"))
    private void cgcm$afterFireControlTick(CallbackInfo ci) {
        GunProjectile self = (GunProjectile) (Object) this;
        if (!self.isRemoved()) {
            HomingProjectileBehavior.onBulletTick(self);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void cgcm$saveFireControlData(CompoundTag tag, CallbackInfo ci) {
        FireControlBulletData data = this.cgcm$fireControlData;
        tag.putBoolean(CGCM_ACTIVE, data.fireControlActive);
        tag.putBoolean(CGCM_HOMING, data.homing);
        tag.putDouble(CGCM_TORQUE, data.torque);
        tag.putDouble(CGCM_TORQUE_LERP_RATE, data.torqueLerpRate);
        if (data.targetUuid != null) {
            tag.putUUID(CGCM_TARGET_UUID, data.targetUuid);
        }
        if (data.relativePos != null) {
            tag.putDouble(CGCM_RELATIVE_X, data.relativePos.x);
            tag.putDouble(CGCM_RELATIVE_Y, data.relativePos.y);
            tag.putDouble(CGCM_RELATIVE_Z, data.relativePos.z);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void cgcm$loadFireControlData(CompoundTag tag, CallbackInfo ci) {
        FireControlBulletData data = this.cgcm$fireControlData;
        data.fireControlActive = tag.getBoolean(CGCM_ACTIVE);
        data.homing = tag.getBoolean(CGCM_HOMING);
        data.torque = tag.getDouble(CGCM_TORQUE);
        data.torqueLerpRate = tag.getDouble(CGCM_TORQUE_LERP_RATE);
        if (tag.hasUUID(CGCM_TARGET_UUID)) {
            try {
                UUID uuid = tag.getUUID(CGCM_TARGET_UUID);
                data.targetUuid = uuid;
            } catch (IllegalArgumentException ignored) {
                data.targetUuid = null;
            }
        }
        if (tag.contains(CGCM_RELATIVE_X) && tag.contains(CGCM_RELATIVE_Y) && tag.contains(CGCM_RELATIVE_Z)) {
            data.relativePos = new Vec3(tag.getDouble(CGCM_RELATIVE_X), tag.getDouble(CGCM_RELATIVE_Y),
                    tag.getDouble(CGCM_RELATIVE_Z));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public FireControlBulletData cgcm$getFireControlData() {
        return this.cgcm$fireControlData;
    }
}
