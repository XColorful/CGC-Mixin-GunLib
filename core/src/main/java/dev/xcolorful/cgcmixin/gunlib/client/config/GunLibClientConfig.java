package dev.xcolorful.cgcmixin.gunlib.client.config;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

/**
 * GunLib 客户端配置（沿用 CGC 配置构建器）
 */
@NeedHumanReview
@PureAiGenerated
public final class GunLibClientConfig {

    public static final double DEFAULT_PAPI_RANGEFINDING_DISTANCE = 128.0D;

    public static IModConfigSpec<Boolean> HINT_ARCANA_INSTALLATION;
    public static IModConfigSpec<Double> PAPI_RANGEFINDING_DISTANCE;

    private GunLibClientConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.addComment("If true, hint users to install TaCZ Arcana for weapons that use its ammo type system.");
        HINT_ARCANA_INSTALLATION = builder.addConfig("hint_arcana_installation", true);

        builder.addComment("Max rangefinding distance for aiming target related placeholders.");
        PAPI_RANGEFINDING_DISTANCE = builder.addConfig("papi_rangefinding_distance", 128.0D, 0.0D, 1024.0D);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isHintArcanaInstallationEnabled() {
        return HINT_ARCANA_INSTALLATION == null || HINT_ARCANA_INSTALLATION.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getPapiRangefindingDistance() {
        return PAPI_RANGEFINDING_DISTANCE == null
                ? DEFAULT_PAPI_RANGEFINDING_DISTANCE
                : PAPI_RANGEFINDING_DISTANCE.get();
    }
}
