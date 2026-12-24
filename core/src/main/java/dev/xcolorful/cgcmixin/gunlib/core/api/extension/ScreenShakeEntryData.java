package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * {@code gunsmithlib_extension.screen_shake} 的单个触发条目数据
 */
@NeedHumanReview
@PureAiGenerated
public final class ScreenShakeEntryData {

    private final double basePower;
    private final double range;
    private final double yawMagnitude;
    private final double pitchMagnitude;
    private final double rollMagnitude;
    private final double intensity;
    private final double restitution;
    private final double drag;
    private final double translationMagnitudeX;
    private final double translationMagnitudeY;
    private final double translationMagnitudeZ;

    private ScreenShakeEntryData(double basePower,
                                 double range,
                                 double yawMagnitude,
                                 double pitchMagnitude,
                                 double rollMagnitude,
                                 double intensity,
                                 double restitution,
                                 double drag,
                                 double translationMagnitudeX,
                                 double translationMagnitudeY,
                                 double translationMagnitudeZ) {
        this.basePower = basePower;
        this.range = range;
        this.yawMagnitude = yawMagnitude;
        this.pitchMagnitude = pitchMagnitude;
        this.rollMagnitude = rollMagnitude;
        this.intensity = intensity;
        this.restitution = restitution;
        this.drag = drag;
        this.translationMagnitudeX = translationMagnitudeX;
        this.translationMagnitudeY = translationMagnitudeY;
        this.translationMagnitudeZ = translationMagnitudeZ;
    }

    public static @Nullable ScreenShakeEntryData fromJson(@Nullable JsonElement element, String path) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException(path + " must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        try {
            return new ScreenShakeEntryData(
                    ExtensionJson.getDouble(object, "base_power", 20.0D),
                    ExtensionJson.getDouble(object, "range", 32.0D),
                    ExtensionJson.getDouble(object, "magnitude_yaw", 0.5D),
                    ExtensionJson.getDouble(object, "magnitude_pitch", 1.0D),
                    ExtensionJson.getDouble(object, "magnitude_roll", 0.5D),
                    ExtensionJson.getDouble(object, "intensity", 1.3D),
                    ExtensionJson.getDouble(object, "restitution", 0.08D),
                    ExtensionJson.getDouble(object, "drag", 0.3D),
                    ExtensionJson.getDouble(object, "translation_magnitude_x", 0.0D),
                    ExtensionJson.getDouble(object, "translation_magnitude_y", 0.0D),
                    ExtensionJson.getDouble(object, "translation_magnitude_z", 0.0D));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(path + "." + e.getMessage(), e);
        }
    }

    public double getBasePower() {
        return this.basePower;
    }

    public double getRange() {
        return this.range;
    }

    public double getYawMagnitude() {
        return this.yawMagnitude;
    }

    public double getPitchMagnitude() {
        return this.pitchMagnitude;
    }

    public double getRollMagnitude() {
        return this.rollMagnitude;
    }

    public double getIntensity() {
        return this.intensity;
    }

    public double getRestitution() {
        return this.restitution;
    }

    public double getDrag() {
        return this.drag;
    }

    public double getTranslationMagnitudeX() {
        return this.translationMagnitudeX;
    }

    public double getTranslationMagnitudeY() {
        return this.translationMagnitudeY;
    }

    public double getTranslationMagnitudeZ() {
        return this.translationMagnitudeZ;
    }
}
