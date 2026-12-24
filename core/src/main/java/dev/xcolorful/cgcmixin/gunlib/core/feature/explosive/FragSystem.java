package dev.xcolorful.cgcmixin.gunlib.core.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.ExplosiveBulletData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.FragDistribution;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunExplosiveData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunExplosiveFragData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.init.registry.ModEntities;
import dev.xcolorful.customgun.core.resource.data.index.GunIndex;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/**
 * F13 破片系统：CGC 爆炸成功后以 {@code fragments.config_id} 对应枪械生成破片子弹
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 FragSystem：上游使用假玩家 + 枪械物品发射并维护曳光弹起点椅子实体，CGC 改为直接构造 GunProjectile",
        "限制：破片 GunProjectile 以 shooter 为 owner、livingShooter 传 null，因此不携带射手枪械修饰缓存，也不触发 CGC 开火事件 / Lua 脚本",
        "限制：CGC _TempExplode 不提供 HitResult 与方块面法线，破片总按完整球形分布生成（未复刻命中方块时数量减半并镜像入射面的优化）"
})
public final class FragSystem {

    private FragSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onExplosion(Vec3 hitPos, IGunProjectile iGunProjectile, Entity gunProjectile) {
        if (!(gunProjectile.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity shooter = gunProjectile instanceof Projectile projectile
                && projectile.getOwner() instanceof LivingEntity le ? le : null;
        if (shooter == null) {
            return;
        }
        GunExplosiveData data = GunsmithLibExtensions.getGunExplosive(iGunProjectile, gunProjectile);
        GunExplosiveFragData fragData = data != null ? data.getFragData() : null;
        if (fragData == null || fragData.getConfigId() == null) {
            return;
        }
        ResourceLocation launcherId = fragData.getConfigId();
        GunIndex launcherIndexPojo = ResourceApi.getGunIndex(launcherId);
        GunIndexInstance launcherIndex = ResourceApi.getGunIndexInstance(launcherId);
        if (launcherIndexPojo == null || launcherIndex == null) {
            return;
        }
        ResourceLocation displayLocation = launcherIndexPojo.getDisplayIndexLocation();
        if (displayLocation == null) {
            displayLocation = launcherId;
        }
        ResourceLocation ammoLocation = launcherIndex.getGunData().getAmmoLocation();
        if (ammoLocation == null) {
            ammoLocation = ResourceTag.NULL_LOCATION;
        }
        double modifiedCount = GunExplosiveProperties.resolve(gunProjectile, shooter,
                GunExplosiveProperties.FRAG_COUNT, fragData.getCount());
        int count = (int) Math.max(0.0D, Math.round(modifiedCount));
        if (count <= 0) {
            return;
        }
        RandomSource rng = shooter.getRandom();
        ResourceLocation finalAmmoLocation = ammoLocation;
        switch (fragData.getDistribution()) {
            case RANDOM -> {
                for (int i = 0; i < count; i++) {
                    Vec3 direction = randomDirection(rng);
                    float velocity = (float) fragData.sampleFragVelocity(rng);
                    spawnFragment(serverLevel, shooter, hitPos, launcherId, displayLocation,
                            finalAmmoLocation, direction, velocity);
                }
            }
            case UNIFORM -> {
                int countPitch = FragDistribution.computeUniformModeCount(count, false);
                if (countPitch <= 0) {
                    return;
                }
                int countYaw = countPitch * 2;
                double stepPitch = Math.PI / countPitch;
                double stepYaw = 2.0D * Math.PI / countYaw;
                double saltPitch = rng.nextDouble() - 0.5D;
                double saltYaw = rng.nextDouble() - 0.5D;
                double basePitch = -Math.PI / 2.0D;
                double baseYaw = -Math.PI;
                for (int pi = 0; pi < countPitch; pi++) {
                    double pitch = basePitch + (pi + saltPitch) * stepPitch;
                    for (int yi = 0; yi < countYaw; yi++) {
                        double yaw = baseYaw + (yi + saltYaw) * stepYaw;
                        Vec3 direction = rot2fwd(pitch, yaw);
                        float velocity = (float) fragData.sampleFragVelocity(rng);
                        spawnFragment(serverLevel, shooter, hitPos, launcherId, displayLocation,
                                finalAmmoLocation, direction, velocity);
                    }
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void spawnFragment(ServerLevel level, LivingEntity shooter, Vec3 spawnPos,
                                      ResourceLocation launcherId, ResourceLocation displayLocation,
                                      ResourceLocation ammoLocation, Vec3 direction, float velocity) {
        GunProjectile frag = GunProjectile.create(ModEntities.GUN_PROJECTILE.get(), level, spawnPos,
                null, launcherId, displayLocation, ammoLocation);
        frag.setOwner(shooter);
        frag.shoot(direction.x, direction.y, direction.z, velocity, 0.0F);
        level.addFreshEntity(frag);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 randomDirection(RandomSource rng) {
        double x = rng.nextGaussian();
        double y = rng.nextGaussian();
        double z = rng.nextGaussian();
        double length = Math.sqrt(x * x + y * y + z * z);
        if (length <= 1.0E-6D) {
            return new Vec3(0.0D, 1.0D, 0.0D);
        }
        return new Vec3(x / length, y / length, z / length);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 rot2fwd(double pitch, double yaw) {
        double cosPitch = Math.cos(pitch);
        return new Vec3(Math.sin(yaw) * cosPitch, Math.sin(pitch), Math.cos(yaw) * cosPitch);
    }
}
