package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * 破片分布方式，对应上游 {@code gunsmithlib_extension.gun_explosive.fragments.distribution}
 */
@NeedHumanReview
@PureAiGenerated
public enum FragDistribution {
    RANDOM("random"),
    UNIFORM("uniform");

    private final String jsonName;

    FragDistribution(String jsonName) {
        this.jsonName = jsonName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getJsonName() {
        return this.jsonName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable FragDistribution fromJson(@Nullable String raw, String path) {
        if (raw == null) {
            return RANDOM;
        }
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "random" -> RANDOM;
            case "uniform" -> UNIFORM;
            default -> throw new IllegalArgumentException(path + " must be one of random, uniform, got '" + raw + "'");
        };
    }

    /**
     * 均匀分布模式下的采样网格边长，与上游 {@code FragDistribution.computeUniformModeCount} 一致
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int computeUniformModeCount(int dataCount, boolean isHalfBall) {
        return computeUniformModeCount((double) dataCount, isHalfBall);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int computeUniformModeCount(double dataCount, boolean isHalfBall) {
        return Math.round((float) Math.sqrt(dataCount / (isHalfBall ? 1 : 2)));
    }
}
