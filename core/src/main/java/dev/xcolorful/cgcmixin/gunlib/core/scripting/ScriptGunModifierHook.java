package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ammo.AmmoScripting;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.attachment.AttachmentScripting;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterGunModifierCacheEvent;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.GunModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IAdsModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IAimInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IArmorIgnoreModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IBulletSpeedModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IEffectiveRangeModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IFireAspectModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IHeadshotMultiplierModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IKnockbackStrengthModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IOtherInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IPierceCountModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IProneInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IRpmModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.ISneakInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IWeightModifier;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F26 弹药 / 配件脚本属性修改接线
 * <p>
 * 1. 监听 {@link ShooterGunModifierCacheEvent}，在 CGC 计算完配件缓存后按「弹药 → 各配件」链式
 * 修改缓存中的标量属性。<br>
 * 2. 提供 {@link #modifyRuntimeValue}，由 {@code GunScriptManager#evalByScript} 混入在枪械逻辑脚本
 * 计算运行时属性后继续链式修改。
 * <p>
 * 属性 id 映射为上游 TaCZ {@code GunProperties} 名称，无法用标量表达的复杂修饰器暂不接入。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "缓存阶段只修改不在 GunScriptManager#evalByScript 中重复计算的属性（ADS/BULLET_SPEED/FIRE_ASPECT/RPM/EFFECTIVE_RANGE/WEIGHT/INACCURACY）",
        "运行时阶段处理 ARMOR_IGNORE_PERCENT/HEADSHOT_MULTIPLIER/PIERCE_COUNT/KNOCKBACK_STRENGTH，避免与缓存阶段重复叠加",
        "DAMAGE_CALCULATION/BULLET_EXPLOSION/RECOIL_DATA/MELEE/MUZZLE/MAGAZINE_CATEGORY 为复杂或非数值修饰器，legacy modify_property 脚本链不接入",
        "ThreadLocal 重入保护防止脚本内再次触发 ShooterGunModifierCacheEvent（如 damage_attachment）递归",
        "未做运行时验证：脚本属性修改时机、缓存刷新链路与数值类型转换待游戏内测试"
})
public final class ScriptGunModifierHook implements ICustomEventHandler {

    private static final ScriptGunModifierHook INSTANCE = new ScriptGunModifierHook();
    private static final ThreadLocal<Boolean> IN_MODIFIER = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static boolean registered;

    private ScriptGunModifierHook() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ShooterGunModifierCacheEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":script_gun_modifier_hook";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ShooterGunModifierCacheEvent cacheEvent) {
            applyCacheModifications(cacheEvent);
        } else {
            onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applyCacheModifications(ShooterGunModifierCacheEvent event) {
        if (event.getLogicalSide().isClient() || IN_MODIFIER.get()) {
            return;
        }
        LivingEntity shooter = event.getLivingShooter();
        if (shooter == null || shooter.level().isClientSide) {
            return;
        }
        IGun iGun = event.getIGun();
        ItemStack gunItem = event.getGunItem();
        if (iGun == null || gunItem == null || gunItem.isEmpty()) {
            return;
        }
        GunInfo gun = Gunsmith.getGunInfo(gunItem).orElse(null);
        if (gun == null) {
            return;
        }
        ShooterGunModifierCache cache = event.getCache();
        ILivingShooter iLivingShooter = event.getILivingShooter();
        IN_MODIFIER.set(Boolean.TRUE);
        try {
            apply(cache, AttachmentModifierType.ADS, "ads", Float.class,
                    IAdsModifier::getValue, IAdsModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.BULLET_SPEED, "ammo_speed", Float.class,
                    IBulletSpeedModifier::getValue, IBulletSpeedModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.FIRE_ASPECT, "fire_aspect", Boolean.class,
                    IFireAspectModifier::getValue, IFireAspectModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.RPM, "rpm", Integer.class,
                    IRpmModifier::getValue, IRpmModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.EFFECTIVE_RANGE, "effective_range", Float.class,
                    IEffectiveRangeModifier::getValue, IEffectiveRangeModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.WEIGHT, "weight_modifier", Float.class,
                    IWeightModifier::getValue, IWeightModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.AIM_INACCURACY, "aim_inaccuracy", Float.class,
                    IAimInaccuracyModifier::getValue, IAimInaccuracyModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.SNEAK_INACCURACY, "sneak_inaccuracy", Float.class,
                    ISneakInaccuracyModifier::getValue, ISneakInaccuracyModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.PRONE_INACCURACY, "prone_inaccuracy", Float.class,
                    IProneInaccuracyModifier::getValue, IProneInaccuracyModifier::setValue, gun, iLivingShooter, shooter);
            apply(cache, AttachmentModifierType.OTHER_INACCURACY, "other_inaccuracy", Float.class,
                    IOtherInaccuracyModifier::getValue, IOtherInaccuracyModifier::setValue, gun, iLivingShooter, shooter);
        } finally {
            IN_MODIFIER.set(Boolean.FALSE);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <T> void apply(ShooterGunModifierCache cache,
                                  AttachmentModifierType type,
                                  String scriptId,
                                  Class<T> valueType,
                                  CacheGetter<T> getter,
                                  CacheSetter<T> setter,
                                  GunInfo gun,
                                  @Nullable ILivingShooter iLivingShooter,
                                  LivingEntity shooter) {
        T original = getter.get(cache, type);
        if (original == null) {
            return;
        }
        T value = AmmoScripting.modifyProperty(gun.gunStack(), iLivingShooter, shooter, gun.gunItem(),
                "modify_property", scriptId, valueType, original);
        value = AttachmentScripting.modifyGunProperty(value, gun.gunItem(), iLivingShooter, gun.gunStack(),
                shooter, "modify_property", scriptId, valueType);
        if (value != null && !value.equals(original)) {
            setter.set(cache, type, value);
        }
    }

    /**
     * 运行时属性修改：由 GunScriptManager#evalByScript 的混入在枪械脚本计算后调用
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Object modifyRuntimeValue(ItemStack gunItem, GunScriptApi scriptApi,
                                            GunModifierType modifierType, Object value) {
        if (value == null || gunItem == null || gunItem.isEmpty() || scriptApi == null || IN_MODIFIER.get()) {
            return value;
        }
        LivingEntity shooter = scriptApi.getLivingShooter();
        if (shooter != null && shooter.level().isClientSide) {
            return value;
        }
        GunInfo gun = Gunsmith.getGunInfo(gunItem).orElse(null);
        if (gun == null) {
            return value;
        }
        IN_MODIFIER.set(Boolean.TRUE);
        try {
            return switch (modifierType) {
                case ARMOR_IGNORE_PERCENT -> modifyFloat(gun, scriptApi, shooter,
                        "armor_ignore", value);
                case HEADSHOT_MULTIPLIER -> modifyFloat(gun, scriptApi, shooter,
                        "head_shot", value);
                case PIERCE_COUNT -> modifyInt(gun, scriptApi, shooter,
                        "pierce", value);
                case KNOCKBACK_STRENGTH -> modifyFloat(gun, scriptApi, shooter,
                        "knockback", value);
                default -> value;
            };
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("Failed to apply ammo/attachment runtime modifier {}", modifierType, exception);
            return value;
        } finally {
            IN_MODIFIER.set(Boolean.FALSE);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Object modifyFloat(GunInfo gun, GunScriptApi scriptApi,
                                      @Nullable LivingEntity shooter, String scriptId, Object value) {
        if (!(value instanceof Float original)) {
            return value;
        }
        ILivingShooter iLivingShooter = scriptApi.getILivingShooter();
        Float modified = AmmoScripting.modifyProperty(gun.gunStack(), iLivingShooter, shooter, gun.gunItem(),
                "modify_property", scriptId, Float.class, original);
        modified = AttachmentScripting.modifyGunProperty(modified, gun.gunItem(), iLivingShooter, gun.gunStack(),
                shooter, "modify_property", scriptId, Float.class);
        return modified != null ? modified : original;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Object modifyInt(GunInfo gun, GunScriptApi scriptApi,
                                    @Nullable LivingEntity shooter, String scriptId, Object value) {
        if (!(value instanceof Integer original)) {
            return value;
        }
        ILivingShooter iLivingShooter = scriptApi.getILivingShooter();
        Integer modified = AmmoScripting.modifyProperty(gun.gunStack(), iLivingShooter, shooter, gun.gunItem(),
                "modify_property", scriptId, Integer.class, original);
        modified = AttachmentScripting.modifyGunProperty(modified, gun.gunItem(), iLivingShooter, gun.gunStack(),
                shooter, "modify_property", scriptId, Integer.class);
        return modified != null ? modified : original;
    }

    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    private interface CacheGetter<T> {
        @Nullable T get(ShooterGunModifierCache cache, AttachmentModifierType type);
    }

    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    private interface CacheSetter<T> {
        void set(ShooterGunModifierCache cache, AttachmentModifierType type, T value);
    }
}
