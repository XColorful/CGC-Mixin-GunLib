package dev.xcolorful.cgcmixin.gunlib.core.feature.ricochet;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.projectile.RicochetEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.RicochetData;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 方块命中时的跳弹反射计算与处理
 */
@NeedHumanReview
@PureAiGenerated
public final class RicochetSystem {

    public static final double SPEED_CUTOUT_LINE = 0.1D;
    private static final Map<Entity, Integer> RICOCHET_COUNT = new WeakHashMap<>();

    private RicochetSystem() {
    }

    /**
     * @return 是否已处理为跳弹；true 时调用方应跳过默认方块命中流程
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean tryRicochet(IProjectileProcessRuntime.TickContext tickContext,
                                      IGunProjectile iGunProjectile, Entity gunProjectile) {
        if (gunProjectile.level().isClientSide()) {
            return false;
        }
        RicochetData data = GunsmithLibExtensions.getRicochet(iGunProjectile, gunProjectile);
        if (data == null) {
            return false;
        }
        BlockHitResult hit = tickContext.blockHitResult;
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            return false;
        }
        Vec3 oldVelocity = gunProjectile.getDeltaMovement();
        if (oldVelocity.lengthSqr() <= 1.0E-8D) {
            return false;
        }
        Vec3 normal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
        double dot = normal.dot(oldVelocity.normalize().scale(-1.0D));
        if (data.getMinAngleOfIncidence() > 0.0D && dot > Math.cos(data.getMinAngleOfIncidence())) {
            return false;
        }
        int count = RICOCHET_COUNT.getOrDefault(gunProjectile, 0);
        if (count >= data.getMaxRicochetTimes()) {
            return false;
        }

        float materialBounciness = BuiltinMaterialBounciness.getMaterialBounciness(gunProjectile.level(), hit);
        RicochetEvent event = new RicochetEvent(iGunProjectile, gunProjectile, hit, normal, materialBounciness);
        if (CustomGun.getEventPoster().postCustomEvent(event)) {
            return false;
        }

        count++;
        RICOCHET_COUNT.put(gunProjectile, count);

        double gravityScale = count == 1 ? data.getGravityScale() : 1.0D;
        Vec3 reflected = oldVelocity.subtract(normal.scale(2.0D * oldVelocity.dot(normal)));
        double sin = Math.sqrt(Math.max(0.0D, 1.0D - dot * dot));
        double bulletBounciness = data.getMinBounciness() + sin * (data.getMaxBounciness() - data.getMinBounciness());
        double bounciness = event.getMaterialBouncinessOfHitTarget() * bulletBounciness;
        Vec3 velocityAfterReflect = reflected.scale(bounciness);
        if (velocityAfterReflect.lengthSqr() <= SPEED_CUTOUT_LINE * SPEED_CUTOUT_LINE) {
            velocityAfterReflect = Vec3.ZERO;
            gravityScale = 0.0D;
        }

        Vec3 reflectPos = hit.getLocation().add(normal.scale(gunProjectile.getBoundingBox().getSize() / 2.0D));
        gunProjectile.setPos(reflectPos);
        gunProjectile.setDeltaMovement(velocityAfterReflect);
        if (velocityAfterReflect.lengthSqr() > 1.0E-8D) {
            gunProjectile.lookAt(EntityAnchorArgument.Anchor.FEET, reflectPos.add(velocityAfterReflect));
        }

        float gravity = iGunProjectile.getGravity(gunProjectile);
        if (gravityScale != 1.0D) {
            gravity *= (float) gravityScale;
            iGunProjectile.setGravity(gunProjectile, gravity);
        }
        if (gunProjectile instanceof GunProjectile projectile) {
            RicochetSyncKey.sync(projectile, reflectPos, velocityAfterReflect, gravity);
        }
        return true;
    }
}
