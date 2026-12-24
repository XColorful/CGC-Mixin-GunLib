package dev.xcolorful.cgcmixin.gunlib.core.config;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

/**
 * GunLib 通用配置（沿用 CGC 配置构建器）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"COMMON 配置，位于 config/cgcmgunlib-common.toml；在模组构造阶段由 ForgeConfigRegistration 注册"})
public final class GunLibConfig {

    public static final boolean DEFAULT_USE_ATTACK_DAMAGE = true;
    public static final double DEFAULT_CROSSFIRE_BUFF_POWER = 0.3D;
    public static final boolean DEFAULT_REMOVE_EXPLOSION_IFRAME = true;
    public static final boolean DEFAULT_ALT_AP_FORMULA = true;
    public static final boolean DEFAULT_ENABLE_SPECIAL_HURT = true;
    public static final boolean DEFAULT_ENABLE_REMOVE_INTERCEPTION = true;
    public static final boolean DEFAULT_INTERACT_KEY_INFERENCING = true;
    public static final boolean DEFAULT_IMPROVE_TRACER_ROTATION_STABILITY = true;

    public static IModConfigSpec<Boolean> USE_ATTACK_DAMAGE;
    public static IModConfigSpec<Double> CROSSFIRE_BUFF_POWER;
    public static IModConfigSpec<Boolean> REMOVE_EXPLOSION_IFRAME;
    public static IModConfigSpec<Boolean> ALT_AP_FORMULA;
    public static IModConfigSpec<Boolean> ENABLE_SPECIAL_HURT;
    public static IModConfigSpec<Boolean> ENABLE_REMOVE_INTERCEPTION;
    public static IModConfigSpec<Boolean> INTERACT_KEY_INFERENCING;
    public static IModConfigSpec<Boolean> IMPROVE_TRACER_ROTATION_STABILITY;

    private GunLibConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.addComment("If true, gun damage will be affected by `minecraft:generic.attack_damage` attribute, then use the result as base value for `gunsmithlib:bullet_damage` attribute");
        USE_ATTACK_DAMAGE = builder.addConfig("use_attack_damage", DEFAULT_USE_ATTACK_DAMAGE);
        builder.addComment("Amount of damage scale boost per level of Crossfire buff gives");
        CROSSFIRE_BUFF_POWER = builder.addConfig("crossfire_buff_power",
                DEFAULT_CROSSFIRE_BUFF_POWER, Double.MIN_NORMAL, Double.MAX_VALUE);
        builder.addComment("""
                If true, projectile explosion will bypass targets' i-frame.
                Added in GunsmithLib version 6.4.0""");
        REMOVE_EXPLOSION_IFRAME = builder.addConfig("remove_explosion_iframe", DEFAULT_REMOVE_EXPLOSION_IFRAME);

        builder.addComment("""
                If true, guns' armor piercing mechanic will have only one hit with target armor reduced, instead of dealing two hits.
                This can fix the bug that Apotheosis's magic armor can reduce armor-piercing damage,
                and make Cataclysm's dynamic damage reduction work properly for guns.

                Added in version 4.4.2""");
        ALT_AP_FORMULA = builder.addConfig("alt_ap_formula", DEFAULT_ALT_AP_FORMULA);

        builder.addComment("Enable calling hurt function with invokespecial on entities with a specific tag");
        ENABLE_SPECIAL_HURT = builder.addConfig("enable_special_hurt", DEFAULT_ENABLE_SPECIAL_HURT);

        builder.addComment("If true, intercept suspicious attempts to remove bullet entities.");
        ENABLE_REMOVE_INTERCEPTION = builder.addConfig("enable_remove_interception", DEFAULT_ENABLE_REMOVE_INTERCEPTION);

        builder.addComment("""
                Auto inference whether a block or entity is interactable by its method overriding status.
                This is one of the core technologies in my mod TacInteractKey (https://www.curseforge.com/minecraft/mc-mods/tac-interact-key),
                which is missing in the interact key functionality of TaCZ itself.

                Added in version 4.4.3""");
        INTERACT_KEY_INFERENCING = builder.addConfig("interact_key_inferencing", DEFAULT_INTERACT_KEY_INFERENCING);

        builder.addComment("""
                Disable server side position correction for bullets.
                This fixes tracer effect being randomly rotated after initial tick.
                If unsure, keep this true.

                Added in version 5.9.3""");
        IMPROVE_TRACER_ROTATION_STABILITY = builder.addConfig("improve_tracer_rotation_stability",
                DEFAULT_IMPROVE_TRACER_ROTATION_STABILITY);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUseAttackDamageEnabled() {
        return USE_ATTACK_DAMAGE == null || USE_ATTACK_DAMAGE.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getCrossfireBuffPower() {
        return CROSSFIRE_BUFF_POWER == null ? DEFAULT_CROSSFIRE_BUFF_POWER : CROSSFIRE_BUFF_POWER.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRemoveExplosionIframeEnabled() {
        return REMOVE_EXPLOSION_IFRAME == null ? DEFAULT_REMOVE_EXPLOSION_IFRAME : REMOVE_EXPLOSION_IFRAME.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isAltApFormulaEnabled() {
        return ALT_AP_FORMULA == null ? DEFAULT_ALT_AP_FORMULA : ALT_AP_FORMULA.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isSpecialHurtEnabled() {
        return ENABLE_SPECIAL_HURT == null ? DEFAULT_ENABLE_SPECIAL_HURT : ENABLE_SPECIAL_HURT.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRemoveInterceptionEnabled() {
        return ENABLE_REMOVE_INTERCEPTION == null
                ? DEFAULT_ENABLE_REMOVE_INTERCEPTION
                : ENABLE_REMOVE_INTERCEPTION.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInteractKeyInferencingEnabled() {
        return INTERACT_KEY_INFERENCING == null
                ? DEFAULT_INTERACT_KEY_INFERENCING
                : INTERACT_KEY_INFERENCING.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isImproveTracerRotationStabilityEnabled() {
        return IMPROVE_TRACER_ROTATION_STABILITY == null
                ? DEFAULT_IMPROVE_TRACER_ROTATION_STABILITY
                : IMPROVE_TRACER_ROTATION_STABILITY.get();
    }
}
