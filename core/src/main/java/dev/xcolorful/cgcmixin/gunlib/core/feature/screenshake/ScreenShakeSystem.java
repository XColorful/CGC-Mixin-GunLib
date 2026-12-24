package dev.xcolorful.cgcmixin.gunlib.core.feature.screenshake;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.ScreenShakeData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.ScreenShakeEntryData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.ScreenShakeType;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.screenshake.S2CMessageScreenShake;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.gun.GunFireEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitBlockEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityFinishEvent;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 屏幕震动服务端触发与参数下发
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：监听 GunFireEvent / ProjectileHitBlockEvent / ProjectileHitEntityFinishEvent，爆炸由 TempExplodeMixin 触发",
        "复用 CGC IMessage 与 SendUtils 向范围内玩家逐个下发按距离平方衰减后的参数"
})
public final class ScreenShakeSystem implements ICustomEventHandler {

    public static final double MAX_POWER = 45.0D;

    private static final ScreenShakeSystem INSTANCE = new ScreenShakeSystem();

    private ScreenShakeSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, GunFireEvent.class);
        register.register(INSTANCE, ProjectileHitBlockEvent.class);
        register.register(INSTANCE, ProjectileHitEntityFinishEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":screen_shake";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof GunFireEvent fireEvent) {
            onGunFire(fireEvent);
        } else if (event instanceof ProjectileHitBlockEvent hitBlockEvent) {
            onProjectileHitBlock(hitBlockEvent);
        } else if (event instanceof ProjectileHitEntityFinishEvent hitEntityEvent) {
            onProjectileHitEntity(hitEntityEvent);
        }
    }

    /**
     * 按目标到震源的距离平方衰减，受 {@code range} 截断并限制最大 45
     */
    @NeedHumanReview
    @PureAiGenerated
    public static double computePower(ScreenShakeEntryData data, double distanceSqr) {
        double range = data.getRange();
        if (range <= 0.0D) {
            return 0.0D;
        }
        double falloff = Math.max(1.0D - distanceSqr / (range * range), 0.0D);
        return Math.min(MAX_POWER, falloff * data.getBasePower());
    }

    /**
     * 由 {@code _TempExplode#explode} Mixin 在服务端爆炸发生时调用
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onExplosion(Vec3 hitPos, @Nullable IGunProjectile iGunProjectile, Entity gunProjectile) {
        if (iGunProjectile == null || !isExplosive(iGunProjectile, gunProjectile)) {
            return;
        }
        if (!(gunProjectile.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ScreenShakeData data = GunsmithLibExtensions.getScreenShake(iGunProjectile, gunProjectile);
        if (data == null) {
            return;
        }
        ScreenShakeEntryData entry = data.getOnExplosion().orElse(null);
        if (entry == null) {
            return;
        }
        sendNearby(serverLevel, hitPos, entry, ScreenShakeType.EXPLOSION);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onGunFire(GunFireEvent event) {
        if (!event.getLogicalSide().isServer()) {
            return;
        }
        LivingEntity shooter = event.getLivingShooter();
        if (shooter == null || !(shooter.level() instanceof ServerLevel)) {
            return;
        }
        ItemStack gunItem = event.getGunItem();
        GunInfo gunInfo = Gunsmith.getGunInfo(gunItem).orElse(null);
        if (gunInfo == null) {
            return;
        }
        ScreenShakeData data = GunsmithLibExtensions.getScreenShake(gunInfo.index().getGunData());
        if (data == null) {
            return;
        }
        ScreenShakeEntryData entry = data.getOnShoot().orElse(null);
        if (entry == null) {
            return;
        }
        sendNearby((ServerLevel) shooter.level(), shooter.getEyePosition(), entry, ScreenShakeType.SHOOT);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onProjectileHitBlock(ProjectileHitBlockEvent event) {
        Entity gunProjectile = event.getGunProjectile();
        IGunProjectile iGunProjectile = event.getIGunProjectile();
        if (gunProjectile == null || iGunProjectile == null
                || !(gunProjectile.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (isExplosive(iGunProjectile, gunProjectile)) {
            return;
        }
        ScreenShakeData data = GunsmithLibExtensions.getScreenShake(iGunProjectile, gunProjectile);
        if (data == null) {
            return;
        }
        ScreenShakeEntryData entry = data.getOnImpact().orElse(null);
        if (entry == null) {
            return;
        }
        sendNearby(serverLevel, event.getBlockHitResult().getLocation(), entry, ScreenShakeType.IMPACT);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onProjectileHitEntity(ProjectileHitEntityFinishEvent event) {
        if (!event.getLogicalSide().isServer()) {
            return;
        }
        Entity gunProjectile = event.getGunProjectile();
        IGunProjectile iGunProjectile = event.getIGunProjectile();
        if (gunProjectile == null || iGunProjectile == null
                || !(gunProjectile.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ScreenShakeData data = GunsmithLibExtensions.getScreenShake(iGunProjectile, gunProjectile);
        if (data == null) {
            return;
        }
        Entity victim = event.context.getVictimEntity();
        if (victim == null) {
            victim = event.getHitResult_VictimEntity();
        }
        if (victim instanceof ServerPlayer victimPlayer) {
            ScreenShakeEntryData hitEntry = data.getOnHit().orElse(null);
            if (hitEntry != null) {
                sendToHitTarget(victimPlayer, gunProjectile, hitEntry);
            }
        }
        if (!isExplosive(iGunProjectile, gunProjectile)) {
            ScreenShakeEntryData impactEntry = data.getOnImpact().orElse(null);
            if (impactEntry != null) {
                Vec3 hitPos = event.getEntityHitResult().hitPos();
                sendNearby(serverLevel, hitPos != null ? hitPos : gunProjectile.position(),
                        impactEntry, ScreenShakeType.IMPACT);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void sendToHitTarget(ServerPlayer victim, @Nullable Entity gunProjectile,
                                        ScreenShakeEntryData entry) {
        Vec3 eyePos = victim.getEyePosition();
        Vec3 sourcePos;
        if (gunProjectile != null) {
            Vec3 bulletPos = gunProjectile.position();
            if (!bulletPos.equals(eyePos)) {
                Vec3 delta = bulletPos.subtract(eyePos);
                sourcePos = delta.lengthSqr() > 1.0E-8D
                        ? eyePos.add(delta.normalize().scale(entry.getRange() / 100.0D))
                        : eyePos;
            } else {
                sourcePos = bulletPos;
            }
        } else {
            sourcePos = eyePos.add(victim.getLookAngle().scale(entry.getRange() / 100.0D));
        }
        double power = computePower(entry, eyePos.distanceToSqr(sourcePos));
        if (power <= 0.0D) {
            return;
        }
        SendUtils.sendMessageToPlayer(victim, createMessage(sourcePos, power, entry, ScreenShakeType.HIT));
        CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] screen shake trigger={} pos=({}, {}, {}) targets=1",
                ScreenShakeType.HIT.name(), sourcePos.x, sourcePos.y, sourcePos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void sendNearby(ServerLevel level, Vec3 pos, ScreenShakeEntryData entry, ScreenShakeType type) {
        double range = entry.getRange();
        if (range <= 0.0D) {
            return;
        }
        double rangeSqr = range * range;
        int sent = 0;
        for (ServerPlayer player : level.players()) {
            double distanceSqr = player.getEyePosition().distanceToSqr(pos);
            if (distanceSqr > rangeSqr) {
                continue;
            }
            double power = computePower(entry, distanceSqr);
            if (power <= 0.0D) {
                continue;
            }
            SendUtils.sendMessageToPlayer(player, createMessage(pos, power, entry, type));
            sent++;
        }
        CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] screen shake trigger={} pos=({}, {}, {}) targets={}",
                type.name(), pos.x, pos.y, pos.z, sent);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static S2CMessageScreenShake createMessage(Vec3 pos, double power, ScreenShakeEntryData entry,
                                                       ScreenShakeType type) {
        return new S2CMessageScreenShake(
                pos.x, pos.y, pos.z,
                (float) power,
                (float) entry.getYawMagnitude(),
                (float) entry.getPitchMagnitude(),
                (float) entry.getRollMagnitude(),
                (float) entry.getIntensity(),
                (float) entry.getRestitution(),
                (float) entry.getDrag(),
                (float) entry.getTranslationMagnitudeX(),
                (float) entry.getTranslationMagnitudeY(),
                (float) entry.getTranslationMagnitudeZ(),
                type);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isExplosive(IGunProjectile iGunProjectile, Entity gunProjectile) {
        _ExplosionData explosionData = iGunProjectile.getExplosionData(gunProjectile);
        return explosionData != null && explosionData.getEnableExplode();
    }
}
