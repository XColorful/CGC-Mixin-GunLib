package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * {@code gunsmithlib_extension.ricochet} 数据
 */
@NeedHumanReview
@PureAiGenerated
public final class RicochetData {

    public static final float DEFAULT_MATERIAL_BOUNCINESS = 0.5F;

    private final double minAngleOfIncidenceDegrees;
    private final int maxRicochetTimes;
    private final double gravityScale;
    private final double minBounciness;
    private final double maxBounciness;

    private RicochetData(double minAngleOfIncidenceDegrees,
                         int maxRicochetTimes,
                         double gravityScale,
                         double minBounciness,
                         double maxBounciness) {
        this.minAngleOfIncidenceDegrees = minAngleOfIncidenceDegrees;
        this.maxRicochetTimes = maxRicochetTimes;
        this.gravityScale = gravityScale;
        this.minBounciness = minBounciness;
        this.maxBounciness = maxBounciness;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable RicochetData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.ricochet must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        double minAngleOfIncidence = ExtensionJson.getDouble(object, "min_angle_of_incidence", 0.0D);
        int maxRicochetTimes = ExtensionJson.getInt(object, "max_ricochet_times", 1);
        double gravityScale = ExtensionJson.getDouble(object, "gravity_scale", 1.0D);
        double minBounciness = ExtensionJson.getDouble(object, "min_bounciness", 0.25D);
        double maxBounciness = ExtensionJson.getDouble(object, "max_bounciness", 1.0D);
        return new RicochetData(minAngleOfIncidence, maxRicochetTimes, gravityScale, minBounciness, maxBounciness);
    }

    /**
     * @return 最小入射角，单位为弧度
     */
    @NeedHumanReview
    @PureAiGenerated
    public double getMinAngleOfIncidence() {
        return Math.toRadians(this.minAngleOfIncidenceDegrees);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getMaxRicochetTimes() {
        return this.maxRicochetTimes;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getGravityScale() {
        return this.gravityScale;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getMinBounciness() {
        return this.minBounciness;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getMaxBounciness() {
        return this.maxBounciness;
    }
}
