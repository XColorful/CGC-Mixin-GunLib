package dev.xcolorful.cgcmixin.gunlib.core.feature.rangefinder;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.SafetyDistanceFlag;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.Rangefinder;
import dev.xcolorful.cgcmixin.gunlib.core.entity.RangefinderMarker;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.AirburstSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.GunExplosiveProperties;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.SafetyDistanceSystem;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.rangefinder.S2CMessageBallisticComputerFeedback;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * F14 弹道计算机服务端逻辑：测距并将结果写入枪械自定义空爆距离
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 AirburstSystem#onBallisticComputerPressed 与 rangefinderFeedback",
        "瞄准状态读取 CGC 服务端 ShooterProperty#isAiming；成功 / 清除成功后发送 S2C 反馈音效并同步物品栏 NBT",
        "测距成功后额外在命中点生成 RangefinderMarker 同步实体供客户端渲染准星（上游无此世界标记）"
})
public final class BallisticComputerSystem {

    private BallisticComputerSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPressed(ServerPlayer user) {
        if (user == null || user.level().isClientSide || !user.isAlive()) {
            return;
        }
        GunInfo gun = Gunsmith.getGunInfo(user.getMainHandItem()).orElse(null);
        if (gun == null) {
            return;
        }
        Double maxDistance = AirburstSystem.getAirburstRangefinderMaxDistance(gun);
        if (maxDistance == null) {
            return;
        }
        if (maxDistance <= 0.0D) {
            return;
        }
        boolean aiming = ILivingShooterGetter.cgc$fromLivingEntity(user).cgc$getShooterProperty().isAiming;
        if (aiming) {
            Rangefinder.Result result = Rangefinder.clip(user, user.getEyePosition(), user.getLookAngle(), 0, maxDistance);
            if (result.asHitResult().getType() != HitResult.Type.MISS) {
                double distance = GunExplosiveProperties.resolve(null, user,
                        GunExplosiveProperties.MEASURED_AIRBURST_DISTANCE, result.getLength());
                double safeCheck = SafetyDistanceSystem.checkSafetyDistance(gun, distance,
                        SafetyDistanceFlag.PREVENTS_AIRBURST_RANGEFINDING, user);
                if (safeCheck <= 0.0D) {
                    AirburstSystem.setAirburstRangefinderStoredDistance(gun.gunItem(), distance);
                    user.inventoryMenu.broadcastChanges();
                    Vec3 hitPos = result.asHitResult().getLocation();
                    spawnMarker(user, hitPos);
                    SendUtils.sendMessageToPlayer(user, new S2CMessageBallisticComputerFeedback());
                    CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] ballistic computer measured distance={} pos=({}, {}, {})",
                            distance, hitPos.x, hitPos.y, hitPos.z);
                } else {
                    user.displayClientMessage(AirburstSystem.msgTooClose(safeCheck), true);
                }
            } else {
                user.displayClientMessage(AirburstSystem.MSG_TOO_FAR, true);
            }
        } else if (AirburstSystem.clearAirburstRangefinderStoredDistance(gun.gunItem())) {
            user.inventoryMenu.broadcastChanges();
            SendUtils.sendMessageToPlayer(user, new S2CMessageBallisticComputerFeedback());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void spawnMarker(ServerPlayer user, Vec3 hitPos) {
        if (!(user.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        RangefinderMarker marker = new RangefinderMarker(serverLevel);
        marker.setPos(hitPos.x, hitPos.y, hitPos.z);
        serverLevel.addFreshEntity(marker);
    }
}
