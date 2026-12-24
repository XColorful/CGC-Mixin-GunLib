package dev.xcolorful.cgcmixin.gunlib.client.feature.firecontrol;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.Rangefinder;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.RangefinderSupport;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.TargetSearcher;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IBulletSpeedModifier;
import dev.xcolorful.customgun.core.config.SyncConfig;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F12 官方火控瞄准方块目标时的落点预测与落点校准
 * <p>
 * 对应上游 GunsmithLib {@code MixinRangefinderManager} 的 {@code official_fire_control_on_blocks} 与
 * {@code official_fire_control_on_block_calibration_passes}：CGC 没有 TaCZ {@code RangefinderManager}，
 * 本类在客户端瞄准方块时按弹道参数模拟下坠，并用若干次射线迭代校准落点，最终把预测命中点交给
 * {@link FireControlVisuals} 绘制为屏幕标记。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 BlockRayTrace + calculateDrop + calibration passes；方块检测复用 F14 Rangefinder.clip（含 F16 raytrace_control 与实体过滤，命中实体时不显示方块预测）",
        "子弹速度公式与 CGC _DefaultGunFire / GunZeroingAddon 一致：附件 IBulletSpeedModifier 或基础速度 × SyncConfig 倍率 / 20",
        "仅在主手枪械存在 fire_control（新版或旧版）且开镜瞄准进度 >= 0.9 时启用；未做运行时验证"
})
public final class FireControlBlockPrediction {

    private static long lastDebugTick = Long.MIN_VALUE;

    private FireControlBlockPrediction() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record Prediction(Vec3 impactPos, double distance, double drop) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Prediction predict(LocalPlayer player, GunInfo gun, float partialTicks) {
        if (!GunLibClientConfig.isOfficialFireControlOnBlocksEnabled()) {
            return null;
        }
        GunData gunData = gun.index().getGunData();
        if (GunsmithLibExtensions.getFireControl(gunData) == null
                && GunsmithLibExtensions.getOldFireControl(gunData) == null) {
            return null;
        }
        float aimingProgress = ILocalShooterGetter.fromLocalPlayer(player).cgc$getRenderAimingProgress(partialTicks);
        if (aimingProgress < 0.9F) {
            return null;
        }
        _BulletData bulletData = gunData.getBulletData();
        if (bulletData == null) {
            return null;
        }
        double maxDistance = Math.min(RangefinderSupport.getEstimatedMaxRange(player, gun), TargetSearcher.MAX_DISTANCE);
        if (!(maxDistance > 0.0D)) {
            return null;
        }
        Vec3 start = player.getEyePosition(partialTicks);
        Vec3 look = player.getViewVector(partialTicks);
        Rangefinder.Result initial = Rangefinder.clip(player, start, look, 0, maxDistance);
        if (!(initial instanceof Rangefinder.BlockResult blockResult)) {
            return null;
        }
        double distance = blockResult.getLength();
        if (!(distance > 0.0D)) {
            return null;
        }
        float speedPerTick = getBulletSpeedPerTick(player, bulletData);
        if (!(speedPerTick > 0.0F)) {
            return null;
        }
        double gravity = bulletData.getGravity();
        double friction = bulletData.getFriction();
        double drop = calculateDrop(distance, look.y, speedPerTick, gravity, friction);
        if (!Double.isFinite(drop)) {
            return null;
        }
        Vec3 predictedHit = blockResult.getLocation();
        int passes = GunLibClientConfig.getOfficialFireControlOnBlockCalibrationPasses();
        for (int i = 0; i < passes; i++) {
            Vec3 direction = look.scale(distance)
                    .with(Direction.Axis.Y, 0.0D)
                    .add(0.0D, drop + look.y * distance, 0.0D)
                    .normalize();
            Rangefinder.Result next = Rangefinder.clip(player, start, direction, 0, maxDistance);
            if (!(next instanceof Rangefinder.BlockResult nextBlock)) {
                break;
            }
            distance = nextBlock.getLength();
            predictedHit = nextBlock.getLocation();
            drop = calculateDrop(distance, look.y, speedPerTick, gravity, friction);
            if (!Double.isFinite(drop)) {
                break;
            }
        }
        logDebug(player, gun, predictedHit, distance, drop);
        return new Prediction(predictedHit, distance, drop);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float getBulletSpeedPerTick(LocalPlayer player, _BulletData bulletData) {
        ShooterGunModifierCache cache = ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getGunModifierCache();
        Float modifiedSpeed = cache != null
                ? IBulletSpeedModifier.getValue(cache, AttachmentModifierType.BULLET_SPEED)
                : null;
        double speed = modifiedSpeed != null ? modifiedSpeed : bulletData.getBulletSpeed();
        speed *= SyncConfig.getProjectileSpeedMultiplier();
        return Mth.clamp((float) (speed / 20.0D), 0.0F, Float.MAX_VALUE);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double calculateDrop(double distance, double lookY, float speedPerTick, double gravity, double friction) {
        double traveled = 0.0D;
        double vertical = 0.0D;
        double speed = speedPerTick;
        double verticalVelocity = lookY * speedPerTick;
        int maxTicks = 20 * 30;
        for (int i = 0; i < maxTicks && traveled < distance && speed > 1.0E-4D; i++) {
            double step = Math.min(speed, distance - traveled);
            double ratio = step / speed;
            vertical += verticalVelocity * ratio;
            traveled += step;
            speed *= 1.0D - friction;
            verticalVelocity = verticalVelocity * (1.0D - friction) - gravity;
        }
        return vertical - lookY * distance;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void logDebug(LocalPlayer player, GunInfo gun, Vec3 pos, double distance, double drop) {
        long gameTime = player.level().getGameTime();
        if (gameTime / 10L == lastDebugTick / 10L) {
            return;
        }
        lastDebugTick = gameTime;
        CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] fire control block prediction gun={} distance={} drop={} pos=({}, {}, {})",
                gun.gunLocation(), distance, drop, pos.x, pos.y, pos.z);
    }
}
