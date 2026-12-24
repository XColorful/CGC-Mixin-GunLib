package dev.xcolorful.cgcmixin.gunlib.core.feature.potion;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.PotionEffectHolder;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.PotionEffectData;
import dev.xcolorful.cgcmixin.gunlib.core.entity.AreaEffectCloud3D;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityFinishEvent;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * F06 药水效果应用与爆炸药水云生成
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "命中后在 ProjectileHitEntityFinishEvent 对目标生物按概率 / 等级施加子弹上缓存的药水效果",
        "爆炸药水云由 TempExplodePotionCloudMixin 在 _TempExplode#explode 成功返回后调用 onExplosion 生成 AreaEffectCloud3D",
        "生成时任一效果检定成功才加入世界（无成功效果时不生成无效果药水云，与上游 5.3.0+ 一致）"
})
public final class PotionEffectSystem implements ICustomEventHandler {

    private static final PotionEffectSystem INSTANCE = new PotionEffectSystem();

    private PotionEffectSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ProjectileHitEntityFinishEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":potion_effect";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ProjectileHitEntityFinishEvent finishEvent) {
            onHitEntity(finishEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onHitEntity(ProjectileHitEntityFinishEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        Entity victimEntity = event.context.getVictimEntity();
        if (!(victimEntity instanceof LivingEntity victim)) {
            return;
        }
        @Nullable Entity gunProjectile = event.getGunProjectile();
        if (!(gunProjectile instanceof PotionEffectHolder holder)) {
            return;
        }
        List<PotionEffectData> effects = holder.cgcm$getPotionEffects();
        if (effects.isEmpty()) {
            return;
        }
        for (PotionEffectData effectData : effects) {
            effectData.applyTo(victim, gunProjectile);
        }
    }

    /**
     * 由 {@code _TempExplode#explode} 成功爆炸后调用
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onExplosion(Vec3 hitPos, @Nullable IGunProjectile iGunProjectile, Entity gunProjectile) {
        if (iGunProjectile == null || !(gunProjectile instanceof PotionEffectHolder holder)) {
            return;
        }
        int duration = holder.cgcm$getPotionCloudDuration();
        if (duration <= 0) {
            return;
        }
        List<PotionEffectData> effects = holder.cgcm$getPotionEffects();
        if (effects.isEmpty()) {
            return;
        }
        Level level = gunProjectile.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        @Nullable _ExplosionData explosionData = iGunProjectile.getExplosionData(gunProjectile);
        if (explosionData == null || !explosionData.getEnableExplode()) {
            return;
        }
        float radius = Math.max(explosionData.getExplodeScale(), 0.0F);
        float minSizeRate = Math.max(0.0F, holder.cgcm$getPotionCloudMinSizeRate());

        AreaEffectCloud3D cloud = AreaEffectCloud3D.createAtCenter(
                level, hitPos.x(), hitPos.y(), hitPos.z(), radius);
        cloud.setDuration(duration);
        cloud.setWaitTime(0);
        cloud.setRadiusPerTick(-radius * (1.0F - minSizeRate) / duration);

        boolean appliedAny = false;
        for (PotionEffectData effectData : effects) {
            appliedAny |= effectData.applyTo(cloud);
        }
        if (appliedAny) {
            level.addFreshEntity(cloud);
        }
    }
}
