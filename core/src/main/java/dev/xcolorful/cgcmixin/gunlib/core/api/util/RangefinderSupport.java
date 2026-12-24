package dev.xcolorful.cgcmixin.gunlib.core.api.util;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.entity.RangefinderMarker;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IBulletSpeedModifier;
import dev.xcolorful.customgun.core.config.SyncConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * F14 测距公共工具：临时射线检测实体缓存与预估射程计算
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 RangefinderSupport；上游监听 Forge LevelEvent.Unload 清理缓存，core 无平台事件，改用 WeakHashMap + WeakReference 自动回收",
        "预估射程公式与 F23 ClientPlaceholders 原实现保持一致：子弹速度（含配件修改与同步倍率）× 子弹生命周期"
})
public final class RangefinderSupport {

    private static final Map<Level, WeakReference<Projectile>> CLIENT_TEST_MARKERS = new WeakHashMap<>();
    private static final Map<Level, WeakReference<Projectile>> SERVER_TEST_MARKERS = new WeakHashMap<>();

    private RangefinderSupport() {
    }

    /**
     * 获取（或创建）用于实体射线检测的临时 {@link RangefinderMarker}；该实体不加入世界。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Projectile getMarkerForEntityClipping(Entity shooter) {
        Level level = shooter.level();
        Map<Level, WeakReference<Projectile>> table = level.isClientSide ? CLIENT_TEST_MARKERS : SERVER_TEST_MARKERS;
        Projectile marker;
        synchronized (table) {
            WeakReference<Projectile> existingRef = table.get(level);
            Projectile existing = existingRef != null ? existingRef.get() : null;
            if (existing == null || !existing.isAlive()) {
                existing = new RangefinderMarker(level);
                table.put(level, new WeakReference<>(existing));
            }
            marker = existing;
        }
        marker.setOwner(shooter);
        marker.setPos(shooter.getEyePosition());
        return marker;
    }

    /**
     * 清空指定 Level 的临时标记缓存（可选调用，正常依赖弱引用回收）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void clearMarkerCache(Level level) {
        Map<Level, WeakReference<Projectile>> table = level.isClientSide ? CLIENT_TEST_MARKERS : SERVER_TEST_MARKERS;
        synchronized (table) {
            table.remove(level);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getEstimatedMaxRange(@Nullable Entity shooter, ItemStack gunStack) {
        if (!(shooter instanceof LivingEntity living)) {
            return 0.0D;
        }
        GunInfo gun = Gunsmith.getGunInfo(gunStack).orElse(null);
        return gun != null ? getEstimatedMaxRange(living, gun) : 0.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getEstimatedMaxRange(LivingEntity shooter, GunInfo gun) {
        ShooterGunModifierCache cache = ILivingShooterGetter.cgc$fromLivingEntity(shooter).cgc$getGunModifierCache();
        Float modifiedSpeed = cache != null
                ? IBulletSpeedModifier.getValue(cache, AttachmentModifierType.BULLET_SPEED)
                : null;
        float speed = modifiedSpeed != null
                ? modifiedSpeed
                : gun.index().getGunData().getBulletData().getBulletSpeed();
        double speedWithMultiplier = speed * SyncConfig.getProjectileSpeedMultiplier();
        return speedWithMultiplier * gun.index().getGunData().getBulletData().getLifetimeSeconds();
    }

    /**
     * 按最大射程与实际射线命中计算测距结果长度（对应上游 AbstractCommonScriptingExtension 的预估射程实现）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static double getEstimatedRange(@Nullable Entity shooter, ItemStack gunStack, int pierce) {
        if (!(shooter instanceof LivingEntity living)) {
            return 0.0D;
        }
        GunInfo gun = Gunsmith.getGunInfo(gunStack).orElse(null);
        if (gun == null) {
            return 0.0D;
        }
        double maxRange = getEstimatedMaxRange(living, gun);
        return Rangefinder.clip(shooter, shooter.getEyePosition(), shooter.getLookAngle(), pierce, maxRange).getLength();
    }
}
