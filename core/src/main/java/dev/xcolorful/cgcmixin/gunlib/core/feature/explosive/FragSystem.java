package dev.xcolorful.cgcmixin.gunlib.core.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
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
import org.jetbrains.annotations.Nullable;

/**
 * F13 破片系统：CGC 爆炸成功后以 {@code fragments.config_id} 对应枪械生成破片子弹
 * <p>
 * F25 追加 {@link #createFragile(Entity, Vec3, GunExplosiveFragData, boolean)}，供脚本
 * {@code bullet_entity():control_panel():create_fragments(...)} 调用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 FragSystem：上游使用假玩家 + 枪械物品发射并维护曳光弹起点椅子实体，CGC 改为直接构造 GunProjectile",
        "限制：破片 GunProjectile 以 shooter 为 owner、livingShooter 传 null，因此不携带射手枪械修饰缓存，也不触发 CGC 开火事件 / Lua 脚本",
        "限制：CGC _TempExplode 不提供 HitResult 与方块面法线，破片总按完整球形分布生成（未复刻命中方块时数量减半并镜像入射面的优化）",
        "createFragile 显式传入的 GunExplosiveFragData 必须含 config_id；triggersScriptModification=false 时跳过 frag_count 的脚本属性修改"
})
public final class FragSystem {

    private FragSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onExplosion(Vec3 hitPos, IGunProjectile iGunProjectile, Entity gunProjectile) {
        GunExplosiveData data = GunsmithLibExtensions.getGunExplosive(iGunProjectile, gunProjectile);
        GunExplosiveFragData fragData = data != null ? data.getFragData() : null;
        if (fragData == null || fragData.getConfigId() == null) {
            return;
        }
        spawnFromData(gunProjectile, hitPos, fragData, true);
    }

    /**
     * 供脚本控制面板调用：在指定位置生成破片
     *
     * @param explicitData               显式破片配置；为 null 时读取枪械配置的破片数据
     * @param triggersScriptModification 是否允许脚本 modify_property 修改 frag_count
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void createFragile(Entity gunProjectile, Vec3 center,
                                     @Nullable GunExplosiveFragData explicitData,
                                     boolean triggersScriptModification) {
        if (gunProjectile == null || center == null || !(gunProjectile.level() instanceof ServerLevel)) {
            return;
        }
        GunExplosiveFragData fragData = explicitData;
        if (fragData == null && gunProjectile instanceof IGunProjectile projectile) {
            GunExplosiveData data = GunsmithLibExtensions.getGunExplosive(projectile, gunProjectile);
            fragData = data != null ? data.getFragData() : null;
        }
        if (fragData == null || fragData.getConfigId() == null) {
            return;
        }
        spawnFromData(gunProjectile, center, fragData, triggersScriptModification);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void spawnFromData(Entity gunProjectile, Vec3 hitPos,
                                      GunExplosiveFragData fragData,
                                      boolean triggersScriptModification) {
        if (!(gunProjectile.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity shooter = gunProjectile instanceof Projectile projectile
                && projectile.getOwner() instanceof LivingEntity le ? le : null;
        var launcherLocation = fragData.getConfigId();
        if (launcherLocation == null) {
            return;
        }
        GunIndex launcherIndexPojo = ResourceApi.getGunIndex(launcherLocation);
        GunIndexInstance launcherIndex = ResourceApi.getGunIndexInstance(launcherLocation);
        if (launcherIndexPojo == null || launcherIndex == null) {
            return;
        }
        var displayLocation = launcherIndexPojo.getDisplayIndexLocation();
        if (displayLocation == null) {
            displayLocation = launcherLocation;
        }
        var ammoLocation = launcherIndex.getGunData().getAmmoLocation();
        if (ammoLocation == null) {
            ammoLocation = ResourceTag.NULL_LOCATION;
        }
        double baseCount = fragData.getCount();
        double modifiedCount = triggersScriptModification
                ? GunExplosiveProperties.resolve(gunProjectile, shooter, GunExplosiveProperties.FRAG_COUNT, baseCount)
                : baseCount;
        int count = (int) Math.max(0.0D, Math.round(modifiedCount));
        if (count <= 0) {
            return;
        }
        RandomSource rng = shooter != null ? shooter.getRandom() : serverLevel.getRandom();
        var finalAmmoLocation = ammoLocation;
        switch (fragData.getDistribution()) {
            case RANDOM -> {
                for (int i = 0; i < count; i++) {
                    Vec3 direction = randomDirection(rng);
                    float velocity = (float) fragData.sampleFragVelocity(rng);
                    spawnFragment(serverLevel, shooter, hitPos, launcherLocation, displayLocation,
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
                        spawnFragment(serverLevel, shooter, hitPos, launcherLocation, displayLocation,
                                finalAmmoLocation, direction, velocity);
                    }
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void spawnFragment(ServerLevel level, @Nullable LivingEntity shooter, Vec3 spawnPos,
                                      ResourceLocation launcherLocation, ResourceLocation displayLocation,
                                      ResourceLocation ammoLocation, Vec3 direction, float velocity) {
        GunProjectile frag = GunProjectile.create(ModEntities.GUN_PROJECTILE.get(), level, spawnPos,
                null, launcherLocation, displayLocation, ammoLocation);
        if (shooter != null) {
            frag.setOwner(shooter);
        }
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
