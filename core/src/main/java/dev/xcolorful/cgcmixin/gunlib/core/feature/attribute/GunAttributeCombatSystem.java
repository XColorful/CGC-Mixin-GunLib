package dev.xcolorful.cgcmixin.gunlib.core.feature.attribute;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.attribute.GunAttributes;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterGunModifierCacheEvent;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.*;
import dev.xcolorful.customgun.core.resource.data.data.gun._RecoilData;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet.damage._DistanceDamageData;
import dev.xcolorful.customgun.core.resource.data.data.gun.recoil._RecoilEntryData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 通过 CGC {@code ShooterGunModifierCacheEvent} 将 {@code gunsmithlib:*} 属性接入实际战斗数值
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在 CGC 计算完枪械 + 配件修饰缓存后，以缓存值为基础应用实体属性修饰器（含枪械 / 配件扩展与药水效果如 crossfire）",
        "伤害按 CGC 距离伤害表逐段应用；先过 attack_damage（use_attack_damage 配置），再过 bullet_damage",
        "近战伤害路径不经过缓存，因此不受射击伤害 / 爆头 / 穿甲 / 子弹速度属性影响（与上游一致）"
})
public final class GunAttributeCombatSystem implements ICustomEventHandler {

    private static final GunAttributeCombatSystem INSTANCE = new GunAttributeCombatSystem();

    private GunAttributeCombatSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ShooterGunModifierCacheEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":gun_attribute_combat";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ShooterGunModifierCacheEvent cacheEvent) {
            apply(cacheEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void apply(ShooterGunModifierCacheEvent event) {
        @Nullable LivingEntity shooter = event.getLivingShooter();
        if (shooter == null) {
            return;
        }
        ShooterGunModifierCache cache = event.getCache();
        applyDamage(cache, shooter);
        applyHeadshotMultiplier(cache, shooter);
        applyArmorPiercing(cache, shooter);
        applyBulletSpeed(cache, shooter);
        applyRpm(cache, shooter);
        applyRecoil(cache, shooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applyDamage(ShooterGunModifierCache cache, LivingEntity shooter) {
        @Nullable List<_DistanceDamageData> base =
                IDamageCalculationModifier.getValue(cache, AttachmentModifierType.DAMAGE_CALCULATION);
        if (base == null || base.isEmpty()) {
            return;
        }
        boolean useAttackDamage = GunLibConfig.isUseAttackDamageEnabled();
        boolean changed = false;
        List<_DistanceDamageData> adjusted = new ArrayList<>(base.size());
        for (_DistanceDamageData entry : base) {
            double damage = entry.getDamage();
            if (useAttackDamage) {
                damage = GunAttributeMath.evaluateWithBase(shooter, Attributes.ATTACK_DAMAGE, damage);
            }
            damage = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.BULLET_DAMAGE.get(), damage);
            _DistanceDamageData copy = entry.copy();
            copy.setDamage((float) damage);
            adjusted.add(copy);
            if (damage != entry.getDamage()) {
                changed = true;
            }
        }
        if (changed) {
            IDamageCalculationModifier.setValue(cache, AttachmentModifierType.DAMAGE_CALCULATION, adjusted);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applyHeadshotMultiplier(ShooterGunModifierCache cache, LivingEntity shooter) {
        @Nullable Float base = IHeadshotMultiplierModifier.getValue(cache, AttachmentModifierType.HEADSHOT_MULTIPLIER);
        if (base == null) {
            return;
        }
        double evaluated = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.HEADSHOT_MULTIPLIER.get(), base);
        float result = (float) evaluated;
        if (result != base) {
            IHeadshotMultiplierModifier.setValue(cache, AttachmentModifierType.HEADSHOT_MULTIPLIER, result);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applyArmorPiercing(ShooterGunModifierCache cache, LivingEntity shooter) {
        @Nullable Float base = IArmorIgnoreModifier.getValue(cache, AttachmentModifierType.ARMOR_IGNORE_PERCENT);
        if (base == null) {
            return;
        }
        double evaluated = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.ARMOR_PIERCING_RATIO.get(), base);
        float result = (float) evaluated;
        if (result != base) {
            IArmorIgnoreModifier.setValue(cache, AttachmentModifierType.ARMOR_IGNORE_PERCENT, result);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applyBulletSpeed(ShooterGunModifierCache cache, LivingEntity shooter) {
        @Nullable Float base = IBulletSpeedModifier.getValue(cache, AttachmentModifierType.BULLET_SPEED);
        if (base == null) {
            return;
        }
        // CGC 缓存值单位为米/秒（_DefaultGunFire 中 /20 转米/刻）；gunsmithlib:bullet_speed 语义为米/刻
        double evaluated = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.BULLET_SPEED.get(), base / 20.0D);
        float result = (float) (evaluated * 20.0D);
        if (Math.abs(result - base) > 1e-5F) {
            IBulletSpeedModifier.setValue(cache, AttachmentModifierType.BULLET_SPEED, result);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applyRpm(ShooterGunModifierCache cache, LivingEntity shooter) {
        @Nullable Integer base = IRpmModifier.getValue(cache, AttachmentModifierType.RPM);
        if (base == null) {
            return;
        }
        double evaluated = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.RPM.get(), base);
        int result = (int) Math.round(evaluated);
        if (result != base) {
            IRpmModifier.setValue(cache, AttachmentModifierType.RPM, result);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applyRecoil(ShooterGunModifierCache cache, LivingEntity shooter) {
        @Nullable _RecoilData base = IRecoilDataModifier.getValue(cache, AttachmentModifierType.RECOIL_DATA);
        if (base == null) {
            return;
        }
        double horizontal = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.HORZ_RECOIL.get(), 1.0D);
        double vertical = GunAttributeMath.evaluateWithBase(shooter, GunAttributes.VERT_RECOIL.get(), 1.0D);
        if (horizontal == 1.0D && vertical == 1.0D) {
            return;
        }
        _RecoilData result = base.copy();
        result.setPitchRecoils(scaleRecoilEntries(base.getPitchRecoils(), vertical));
        result.setYawRecoils(scaleRecoilEntries(base.getYawRecoils(), horizontal));
        IRecoilDataModifier.setValue(cache, AttachmentModifierType.RECOIL_DATA, result);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<_RecoilEntryData> scaleRecoilEntries(List<_RecoilEntryData> entries, double scale) {
        List<_RecoilEntryData> result = new ArrayList<>(entries.size());
        for (_RecoilEntryData entry : entries) {
            _RecoilEntryData copy = entry.copy();
            float[] range = entry.getRange();
            if (range != null) {
                copy.setRange(new float[]{(float) (range[0] * scale), (float) (range[1] * scale)});
            }
            result.add(copy);
        }
        return result;
    }
}
