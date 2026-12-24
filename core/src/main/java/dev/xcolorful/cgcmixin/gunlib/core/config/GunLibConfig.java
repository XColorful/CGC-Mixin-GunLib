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

    public static IModConfigSpec<Boolean> USE_ATTACK_DAMAGE;
    public static IModConfigSpec<Double> CROSSFIRE_BUFF_POWER;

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
}
