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

    public static IModConfigSpec<Boolean> USE_ATTACK_DAMAGE;

    private GunLibConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.addComment("If true, gun damage will be affected by `minecraft:generic.attack_damage` attribute, then use the result as base value for `gunsmithlib:bullet_damage` attribute");
        USE_ATTACK_DAMAGE = builder.addConfig("use_attack_damage", DEFAULT_USE_ATTACK_DAMAGE);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUseAttackDamageEnabled() {
        return USE_ATTACK_DAMAGE == null || USE_ATTACK_DAMAGE.get();
    }
}
