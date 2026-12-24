package dev.xcolorful.cgcmixin.gunlib.core.feature.shield;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F11 枪盾子弹格挡：在 {@code ProjectileHitEntityEvent} 取消格挡的子弹伤害与命中效果
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "使用子弹命中位置与玩家视线夹角按 block_bullet_damage_angle 判定；取消事件会跳过 CGC 命中伤害与命中效果",
        "仅服务端处理；命中失败/角度不足时不干预原命中流程"
})
public final class ShieldBulletSystem implements ICustomEventHandler {

    private static final ShieldBulletSystem INSTANCE = new ShieldBulletSystem();

    private ShieldBulletSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ProjectileHitEntityEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":shield_bullet";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ProjectileHitEntityEvent hitEvent) {
            onProjectileHitEntity(hitEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onProjectileHitEntity(ProjectileHitEntityEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        Entity victim = event.context.getVictimEntity();
        if (victim == null) {
            victim = event.getHitResult_VictimEntity();
        }
        if (!(victim instanceof LivingEntity livingVictim)) {
            return;
        }
        @Nullable Entity projectileEntity = event.getGunProjectile();
        Vec3 bulletPos = event.getEntityHitResult().hitPos();
        if (bulletPos == null) {
            bulletPos = projectileEntity != null ? projectileEntity.position() : livingVictim.position();
        }
        ItemStack weapon = livingVictim.getMainHandItem();
        if (!ShieldBehavior.canBlockBulletDamage(livingVictim, bulletPos, weapon)) {
            return;
        }
        event.setCanceled(true);
        ShieldBehavior.playBlockSound(livingVictim);
        ShieldBehavior.sendBlockAnimation(livingVictim, ShieldBehavior.ANIMATION_SHIELD_BLOCKS_BULLET);
        ShieldBehavior.debugLog("BULLET", livingVictim);
    }
}
