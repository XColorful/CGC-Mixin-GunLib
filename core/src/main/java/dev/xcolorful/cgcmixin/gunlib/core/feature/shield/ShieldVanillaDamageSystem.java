package dev.xcolorful.cgcmixin.gunlib.core.feature.shield;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.ShieldData;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.ILivingAttackEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F11 枪盾原版伤害格挡：在 CGC {@code ILivingAttackEvent} 取消被枪盾格挡的攻击
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在 LivingAttackEvent 阶段取消伤害，避免进入原版 hurt 结算；同时复刻原版举盾对近战攻击者的击退与斧头破盾（undisableable_by_axes 时跳过 disableShield）",
        "因在事件阶段直接取消，原版 ShieldBlockEvent 不会触发（与其他模组 ShieldBlockEvent 监听器的交互见分支记录限制）"
})
public final class ShieldVanillaDamageSystem implements IEventHandler {

    private static final ShieldVanillaDamageSystem INSTANCE = new ShieldVanillaDamageSystem();

    private ShieldVanillaDamageSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.LIVING_ATTACK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":shield_vanilla_damage";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.LIVING_ATTACK_EVENT && event instanceof ILivingAttackEvent attackEvent) {
            onLivingAttack(attackEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onLivingAttack(ILivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }
        DamageSource source = event.getSource();
        ItemStack weapon = victim.getMainHandItem();
        @Nullable Vec3 sourcePos = ShieldBehavior.getBetterSourcePosition(source);
        if (sourcePos == null) {
            return;
        }
        if (!ShieldBehavior.canBlockVanillaDamage(victim, sourcePos, weapon)) {
            return;
        }
        @Nullable ShieldData used = ShieldBehavior.getUsedShieldForBlockingVanillaDamage(victim, weapon);
        event.setCanceled(true);
        ShieldBehavior.playBlockSound(victim);
        ShieldBehavior.sendBlockAnimation(victim, ShieldBehavior.ANIMATION_SHIELD_BLOCKS_DAMAGE);
        ShieldBehavior.debugLog("VANILLA", victim);

        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            return;
        }
        Entity direct = source.getDirectEntity();
        if (!(direct instanceof LivingEntity attacker)) {
            return;
        }
        // 复刻 LivingEntity#blockedByShield 对近战攻击者的击退
        attacker.knockback(0.5D, attacker.getX() - victim.getX(), attacker.getZ() - victim.getZ());
        // 复刻 Player#blockUsingShield 的斧头破盾；undisableable_by_axes 时禁止破盾
        if (victim instanceof Player player && attacker.canDisableShield()
                && used != null && used.canBeDisabledByAxes()) {
            player.disableShield(true);
        }
    }
}
