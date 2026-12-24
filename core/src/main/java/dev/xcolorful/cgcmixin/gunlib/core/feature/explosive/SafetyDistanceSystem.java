package dev.xcolorful.cgcmixin.gunlib.core.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.ExplosiveBulletData;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.ExplosiveProjectileState;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunExplosiveData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.SafetyDistanceFlag;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F13 安全距离判定：阻止安全距离内的空爆装表、近炸引信、爆炸与破片
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 SafetyDistanceSystem",
        "已飞行距离由 ExplosiveProjectileSystem 在每 tick 物理前累加（上一个 tick 起点到当前 tick 起点）"
})
public final class SafetyDistanceSystem {

    private SafetyDistanceSystem() {
    }

    /**
     * @return 给定的测距结果是否处于安全距离外（未被安全距离阻止）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isOutSafeDistance(GunInfo gun, double distance, SafetyDistanceFlag flag,
                                            @Nullable LivingEntity shooter) {
        return !isInSafeDistance(gun, distance, flag, shooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInSafeDistance(GunInfo gun, double distance, SafetyDistanceFlag flag,
                                           @Nullable LivingEntity shooter) {
        return checkSafetyDistance(gun, distance, flag, shooter) > 0.0D;
    }

    /**
     * 检查给定距离是否被安全距离阻止。
     *
     * @return 被阻止时返回安全距离（> 0），否则返回 0
     */
    @NeedHumanReview
    @PureAiGenerated
    public static double checkSafetyDistance(GunInfo gun, double distance, SafetyDistanceFlag flag,
                                             @Nullable LivingEntity shooter) {
        GunExplosiveData data = GunExplosiveData.fromGun(gun).orElse(null);
        if (data == null || !data.hasSafetyDistanceFlag(flag)) {
            return 0.0D;
        }
        double safetyDistance = GunExplosiveProperties.resolve(null, shooter,
                GunExplosiveProperties.SAFETY_DISTANCE, data.getSafetyDistance());
        return distance < safetyDistance ? safetyDistance : 0.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getSafetyDistance(GunInfo gun, @Nullable LivingEntity shooter) {
        GunExplosiveData data = GunExplosiveData.fromGun(gun).orElse(null);
        if (data == null) {
            return 0.0D;
        }
        return GunExplosiveProperties.resolve(null, shooter,
                GunExplosiveProperties.SAFETY_DISTANCE, data.getSafetyDistance());
    }

    /**
     * 依据枪射物状态判断在 {@code hitPos} 爆炸是否仍在安全距离内
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isExplosionBlockedBySafety(ExplosiveBulletData state, Entity bullet, Vec3 hitPos) {
        if (!state.safetyPreventsExplosion) {
            return false;
        }
        double safetyBudget = state.safetyDistance - state.movedDistance;
        double safetyBudgetSqr = Math.copySign(safetyBudget * safetyBudget, safetyBudget);
        return bullet.position().distanceToSqr(hitPos) < safetyBudgetSqr;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isExplosionBlockedBySafety(Entity bullet, Vec3 hitPos) {
        if (!(bullet instanceof ExplosiveProjectileState holder)) {
            return false;
        }
        ExplosiveBulletData state = holder.cgcm$getExplosiveBulletData();
        if (state.gunExplosive == null) {
            return false;
        }
        return isExplosionBlockedBySafety(state, bullet, hitPos);
    }
}
