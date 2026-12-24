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
    public static final boolean DEFAULT_IMPROVE_TRACER_START_POSITION_WHEN_AIMING = true;
    public static final AmmoTypeHudMode DEFAULT_HUD_AMMO_TYPE_OPTION = AmmoTypeHudMode.STYLED;
    public static final boolean DEFAULT_OFFICIAL_FIRE_CONTROL_ON_BLOCKS = true;
    public static final int DEFAULT_OFFICIAL_FIRE_CONTROL_ON_BLOCK_CALIBRATION_PASSES = 4;

    public static IModConfigSpec<Boolean> HINT_ARCANA_INSTALLATION;
    public static IModConfigSpec<Double> PAPI_RANGEFINDING_DISTANCE;
    public static IModConfigSpec<Boolean> IMPROVE_TRACER_START_POSITION_WHEN_AIMING;
    public static IModConfigSpec<AmmoTypeHudMode> HUD_AMMO_TYPE_NAME_OPTION;
    public static IModConfigSpec<AmmoTypeHudMode> HUD_AMMO_TYPE_ICON_OPTION;
    public static IModConfigSpec<Boolean> OFFICIAL_FIRE_CONTROL_ON_BLOCKS;
    public static IModConfigSpec<Integer> OFFICIAL_FIRE_CONTROL_ON_BLOCK_CALIBRATION_PASSES;

    private GunLibClientConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.addComment("If true, hint users to install TaCZ Arcana for weapons that use its ammo type system.");
        HINT_ARCANA_INSTALLATION = builder.addConfig("hint_arcana_installation", true);

        builder.addComment("Max rangefinding distance for aiming target related placeholders.");
        PAPI_RANGEFINDING_DISTANCE = builder.addConfig("papi_rangefinding_distance", 128.0D, 0.0D, 1024.0D);

        builder.addComment("""
                If true, when shoot during aiming and has a scope installed,
                make tracer start under the scope, instead of from the center of the scope.

                Added in version 5.9.3""");
        IMPROVE_TRACER_START_POSITION_WHEN_AIMING = builder.addConfig("improve_tracer_start_position_when_aiming",
                DEFAULT_IMPROVE_TRACER_START_POSITION_WHEN_AIMING);

        builder.addComment("""
                How to display the current ammo type's name in the gun HUD.
                - DISABLE: Keep CGC's default gun HUD
                - ENABLE:  Show the ammo type's name with its original color
                - STYLED:  Show the ammo type's name with unified HUD color""");
        HUD_AMMO_TYPE_NAME_OPTION = builder.addConfig("hud_ammo_type_name_option",
                DEFAULT_HUD_AMMO_TYPE_OPTION);

        builder.addComment("""
                How to display the current ammo type's icon in the gun HUD.
                - DISABLE: Don't display
                - ENABLE:  Show the ammo type's slot texture
                - STYLED:  Show the ammo type's slot texture with unified HUD tint""");
        HUD_AMMO_TYPE_ICON_OPTION = builder.addConfig("hud_ammo_type_icon_option",
                DEFAULT_HUD_AMMO_TYPE_OPTION);

        builder.addComment("""
                If true, fire control from TaCZ 7.0.0 will take effect when aiming at blocks.""");
        OFFICIAL_FIRE_CONTROL_ON_BLOCKS = builder.addConfig("official_fire_control_on_blocks",
                DEFAULT_OFFICIAL_FIRE_CONTROL_ON_BLOCKS);

        builder.addComment("""
                Pass count for drop calculation calibration for official_fire_control_on_blocks.
                Slightly affects client performance.""");
        OFFICIAL_FIRE_CONTROL_ON_BLOCK_CALIBRATION_PASSES = builder.addConfig(
                "official_fire_control_on_block_calibration_passes",
                DEFAULT_OFFICIAL_FIRE_CONTROL_ON_BLOCK_CALIBRATION_PASSES, 0, Integer.MAX_VALUE);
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

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isImproveTracerStartPositionWhenAimingEnabled() {
        return IMPROVE_TRACER_START_POSITION_WHEN_AIMING == null
                ? DEFAULT_IMPROVE_TRACER_START_POSITION_WHEN_AIMING
                : IMPROVE_TRACER_START_POSITION_WHEN_AIMING.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AmmoTypeHudMode getHudAmmoTypeNameOption() {
        return HUD_AMMO_TYPE_NAME_OPTION == null
                ? DEFAULT_HUD_AMMO_TYPE_OPTION
                : HUD_AMMO_TYPE_NAME_OPTION.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AmmoTypeHudMode getHudAmmoTypeIconOption() {
        return HUD_AMMO_TYPE_ICON_OPTION == null
                ? DEFAULT_HUD_AMMO_TYPE_OPTION
                : HUD_AMMO_TYPE_ICON_OPTION.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isOfficialFireControlOnBlocksEnabled() {
        return OFFICIAL_FIRE_CONTROL_ON_BLOCKS == null
                ? DEFAULT_OFFICIAL_FIRE_CONTROL_ON_BLOCKS
                : OFFICIAL_FIRE_CONTROL_ON_BLOCKS.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getOfficialFireControlOnBlockCalibrationPasses() {
        return OFFICIAL_FIRE_CONTROL_ON_BLOCK_CALIBRATION_PASSES == null
                ? DEFAULT_OFFICIAL_FIRE_CONTROL_ON_BLOCK_CALIBRATION_PASSES
                : OFFICIAL_FIRE_CONTROL_ON_BLOCK_CALIBRATION_PASSES.get();
    }
}
