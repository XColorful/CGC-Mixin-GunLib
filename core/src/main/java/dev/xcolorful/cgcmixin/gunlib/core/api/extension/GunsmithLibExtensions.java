package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.ResourcePojo;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.index.AmmoIndex;
import dev.xcolorful.customgun.core.resource.instance.data.AmmoIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;

/**
 * {@code gunsmithlib_extension} 查询入口
 */
@NeedHumanReview
@PureAiGenerated
public final class GunsmithLibExtensions {

    public static final String EXTENSION_KEY = "gunsmithlib_extension";

    private GunsmithLibExtensions() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunsmithLibSharedDataExtension get(@Nullable ResourcePojo<?> pojo) {
        if (pojo instanceof GunsmithLibExtensionHolder holder) {
            return holder.getGunsmithLibExtension();
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunsmithLibSharedDataExtension> getOptional(@Nullable ResourcePojo<?> pojo) {
        return Optional.ofNullable(get(pojo));
    }

    /**
     * F20 客户端显示扩展字段（仅客户端枪械显示 JSON 使用）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunDisplayExtensionData getGunDisplayExtensionData(@Nullable ResourcePojo<?> pojo) {
        GunsmithLibSharedDataExtension extension = get(pojo);
        return extension != null ? extension.getGunDisplayExtensionData() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> @Nullable T getGunOrAmmo(GunData gunData, Function<GunsmithLibSharedDataExtension, T> getter) {
        if (gunData == null) {
            return null;
        }
        T onGun = apply(get(gunData), getter);
        if (onGun != null) {
            return onGun;
        }
        AmmoIndex ammoIndex = ResourceApi.getAmmoIndex(gunData.getAmmoLocation());
        return apply(get(ammoIndex), getter);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable RaytraceControlData getRaytraceControl(GunData gunData) {
        return getGunOrAmmo(gunData, GunsmithLibSharedDataExtension::getRaytraceControlData);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable RicochetData getRicochet(GunData gunData) {
        return getGunOrAmmo(gunData, GunsmithLibSharedDataExtension::getRicochetData);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ScreenShakeData getScreenShake(GunData gunData) {
        return apply(get(gunData), GunsmithLibSharedDataExtension::getScreenShakeData);
    }

    /**
     * F12 火控扩展：仅支持枪械 data，不回退弹药扩展
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable FireControlData getFireControl(@Nullable GunData gunData) {
        return apply(get(gunData), GunsmithLibSharedDataExtension::getFireControlData);
    }

    /**
     * F12 旧版 TaCZ Fire Control Extension 顶层数据（由 GunData 混入解析）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable OldFireControlData getOldFireControl(@Nullable GunData gunData) {
        if ((Object) gunData instanceof OldFireControlHolder holder) {
            return holder.cgcm$getOldFireControlData();
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable FireControlData getFireControl(IGunProjectile projectile, Entity gunProjectile) {
        return getForProjectile(projectile, gunProjectile, GunsmithLibSharedDataExtension::getFireControlData);
    }

    /**
     * F13 爆炸弹药扩展仅支持枪械 data，不回退弹药扩展
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunExplosiveData getGunExplosive(GunData gunData) {
        return apply(get(gunData), GunsmithLibSharedDataExtension::getGunExplosiveData);
    }

    /**
     * F09 旧版电池扩展仅支持枪械 data，不回退弹药扩展
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponData getBattery(GunData gunData) {
        return apply(get(gunData), GunsmithLibSharedDataExtension::getBatteryData);
    }

    /**
     * F21 是否开启过热视听反馈：仅支持枪械 data，不回退弹药扩展，默认 false
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean enableOverheatFeedback(GunData gunData) {
        Boolean value = apply(get(gunData), GunsmithLibSharedDataExtension::enableOverheatFeedback);
        return Boolean.TRUE.equals(value);
    }

    /**
     * F10 新版电池扩展仅支持枪械 data，不回退弹药扩展
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponV2Data getBatteryV2(GunData gunData) {
        return apply(get(gunData), GunsmithLibSharedDataExtension::getBatteryV2Data);
    }

    /**
     * 从枪射物缓存的枪械数据读取爆炸弹药扩展，不回退弹药扩展
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunExplosiveData getGunExplosive(IGunProjectile projectile, Entity gunProjectile) {
        GunIndexInstance gunIndex = projectile.getGunIndexInstanceCache();
        if (gunIndex == null) {
            gunIndex = ResourceApi.getGunIndexInstance(projectile.getGunLocation(gunProjectile));
        }
        return gunIndex != null ? getGunExplosive(gunIndex.getGunData()) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ScreenShakeData getScreenShake(IGunProjectile projectile, Entity gunProjectile) {
        GunIndexInstance gunIndex = projectile.getGunIndexInstanceCache();
        if (gunIndex == null) {
            gunIndex = ResourceApi.getGunIndexInstance(projectile.getGunLocation(gunProjectile));
        }
        return gunIndex != null ? getScreenShake(gunIndex.getGunData()) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> @Nullable T getForProjectile(IGunProjectile projectile, Entity gunProjectile,
                                                   Function<GunsmithLibSharedDataExtension, T> getter) {
        GunIndexInstance gunIndex = projectile.getGunIndexInstanceCache();
        if (gunIndex == null) {
            gunIndex = ResourceApi.getGunIndexInstance(projectile.getGunLocation(gunProjectile));
        }
        if (gunIndex != null) {
            T onGun = apply(get(gunIndex.getGunData()), getter);
            if (onGun != null) {
                return onGun;
            }
        }
        AmmoIndexInstance ammoIndex = projectile.getAmmoIndexInstanceCache();
        if (ammoIndex == null) {
            ammoIndex = ResourceApi.getAmmoIndexInstance(projectile.getAmmoLocation(gunProjectile));
        }
        return ammoIndex != null ? apply(get(ammoIndex.getPojo()), getter) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable RaytraceControlData getRaytraceControl(IGunProjectile projectile, Entity gunProjectile) {
        return getForProjectile(projectile, gunProjectile, GunsmithLibSharedDataExtension::getRaytraceControlData);
    }

    /**
     * F17 命中粒子：枪械 data 优先，未配置时回退弹药索引扩展
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable HitParticleData[] getHitParticles(GunData gunData) {
        return getGunOrAmmo(gunData, GunsmithLibSharedDataExtension::getHitParticles);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable HitParticleData[] getHitParticles(IGunProjectile projectile, Entity gunProjectile) {
        return getForProjectile(projectile, gunProjectile, GunsmithLibSharedDataExtension::getHitParticles);
    }

    /**
     * F17 开火粒子：枪械 data 优先，未配置时回退弹药索引扩展
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable HitParticleData[] getShootParticles(GunData gunData) {
        return getGunOrAmmo(gunData, GunsmithLibSharedDataExtension::getShootParticles);
    }

    /**
     * F18 弹道轨迹：枪械 data 优先，未配置时回退弹药索引扩展
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable HitParticleData[] getBulletTrails(IGunProjectile projectile, Entity gunProjectile) {
        return getForProjectile(projectile, gunProjectile, GunsmithLibSharedDataExtension::getBulletTrails);
    }

    /**
     * F18 是否隐藏原版弹道曳光：仅当该枪械 / 弹药扩展配置了 {@code bullet_trails} 时读取对应扩展的
     * {@code hide_vanilla_bullet_trails}（默认 true）；未配置轨迹时返回 false
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean hideVanillaBulletTrails(IGunProjectile projectile, Entity gunProjectile) {
        Boolean value = getForProjectile(projectile, gunProjectile,
                extension -> extension.getBulletTrails() != null ? extension.hideVanillaBulletTrails() : null);
        return Boolean.TRUE.equals(value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable RicochetData getRicochet(IGunProjectile projectile, Entity gunProjectile) {
        return getForProjectile(projectile, gunProjectile, GunsmithLibSharedDataExtension::getRicochetData);
    }

    private static <T> @Nullable T apply(@Nullable GunsmithLibSharedDataExtension extension,
                                         Function<GunsmithLibSharedDataExtension, T> getter) {
        return extension == null ? null : getter.apply(extension);
    }
}
