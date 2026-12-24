package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.projectile.physics.IProjectilePhysicsRuntime;
import dev.xcolorful.customgun.core.projectile.impact._ProjectileHit;
import dev.xcolorful.customgun.core.util.EntityUtils;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.UUID;

/**
 * F31 {@code alt_ap_formula}：用一次带临时护甲削减的伤害替代 CGC 的两段穿甲结算。
 * <p>
 * 对应上游 GunsmithLib {@code AlternativeArmorPierceFormulaMixin}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "Redirect _ProjectileHit#_executeProjectileHitEntity 的两次 EntityUtils.hurt：第一次对 LivingEntity 添加 ARMOR / ARMOR_TOUGHNESS 的 MULTIPLY_TOTAL = -armorIgnorePercent 瞬态修饰器并造成全额伤害，第二次直接返回 false",
        "CGC 在 armorIgnorePercent == 1 时跳过第一段伤害，此时由第二段 redirect 补上替代公式的唯一一次全额伤害（仍使用 bulletDamage 伤害源）",
        "伤害源沿用 F05 已替换的 bulletDamage（master_type）；开启后穿甲段不再执行，master_type_ap 与仅作用于穿甲段的配置不生效，与上游一致",
        "未做运行时验证：Redirect 追加方法参数的捕获与属性修饰器移除时机待游戏内测试"
})
@Mixin(value = _ProjectileHit.class, remap = false)
public abstract class ProjectileHitAltArmorPierceMixin {

    @Unique
    private static final UUID CGCM_AP_MODIFIER_ID = UUID.fromString("9a5f8d71-ac5c-4ad5-87c9-44c134bd7ceb");

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "_executeProjectileHitEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/util/EntityUtils;hurt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
                    ordinal = 0
            )
    )
    private static boolean cgcm$altArmorPierce(Entity target, DamageSource source, float originalAmount,
                                               IProjectilePhysicsRuntime.EntityHitResult entityHitResult,
                                               IGunProjectile iGunProjectile, Entity gunProjectile,
                                               ProjectileHitEntityEvent hitEvent) {
        if (!GunLibConfig.isAltApFormulaEnabled()) {
            return EntityUtils.hurt(target, source, originalAmount);
        }
        float fullDamage = cgcm$computeFullDamage(hitEvent);
        float armorIgnorePercent = Mth.clamp(iGunProjectile.getArmorIgnorePercent(gunProjectile), 0.0F, 1.0F);
        return cgcm$applyAltArmorPierce(target, source, fullDamage, armorIgnorePercent);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "_executeProjectileHitEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/util/EntityUtils;hurt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
                    ordinal = 1
            )
    )
    private static boolean cgcm$cancelApPartDamage(Entity target, DamageSource source, float originalAmount,
                                                   IProjectilePhysicsRuntime.EntityHitResult entityHitResult,
                                                   IGunProjectile iGunProjectile, Entity gunProjectile,
                                                   ProjectileHitEntityEvent hitEvent) {
        if (!GunLibConfig.isAltApFormulaEnabled()) {
            return EntityUtils.hurt(target, source, originalAmount);
        }
        float armorIgnorePercent = Mth.clamp(iGunProjectile.getArmorIgnorePercent(gunProjectile), 0.0F, 1.0F);
        if (armorIgnorePercent < 1.0F) {
            return false;
        }
        // CGC 在 armorIgnorePercent == 1 时跳过第一段伤害，这里补上替代公式的唯一一次全额伤害
        DamageSource bulletSource = hitEvent.context.getBulletDamage();
        DamageSource alternateSource = bulletSource != null ? bulletSource : source;
        return cgcm$applyAltArmorPierce(target, alternateSource,
                cgcm$computeFullDamage(hitEvent), armorIgnorePercent);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float cgcm$computeFullDamage(ProjectileHitEntityEvent hitEvent) {
        float baseDamage = hitEvent.context.getBaseDamage();
        return hitEvent.context.isHeadshot()
                ? baseDamage * hitEvent.context.getHeadshotMultiplier()
                : baseDamage;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean cgcm$applyAltArmorPierce(Entity target, DamageSource source,
                                                    float fullDamage, float armorIgnorePercent) {
        if (!(target instanceof LivingEntity victim)) {
            return EntityUtils.hurt(target, source, fullDamage);
        }
        if (armorIgnorePercent <= 0.0F) {
            return EntityUtils.hurt(target, source, fullDamage);
        }
        AttributeInstance armor = victim.getAttribute(Attributes.ARMOR);
        AttributeInstance toughness = victim.getAttribute(Attributes.ARMOR_TOUGHNESS);
        AttributeModifier modifier = new AttributeModifier(CGCM_AP_MODIFIER_ID, "Bullet's Armor Piercing",
                -armorIgnorePercent, AttributeModifier.Operation.MULTIPLY_TOTAL);
        try {
            if (armor != null) {
                armor.addTransientModifier(modifier);
            }
            if (toughness != null) {
                toughness.addTransientModifier(modifier);
            }
            return EntityUtils.hurt(target, source, fullDamage);
        } finally {
            if (armor != null) {
                armor.removeModifier(modifier);
            }
            if (toughness != null) {
                toughness.removeModifier(modifier);
            }
        }
    }
}
