package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 旧版 TaCZ Fire Control Extension 数据（GunData 顶层 {@code tacz_fire_control_extension:fire_control_system}）
 * <p>
 * 对应上游 GunsmithLib {@code OldFireControlData}；仅在新版 {@code gunsmithlib_extension.fire_control} 缺失时回退使用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"兼容旧数据格式：只读取 aim_cone_angle，未知字段忽略；缺失时按 0 处理"})
public record OldFireControlData(float aimConeAngle) {

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable OldFireControlData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("tacz_fire_control_extension:fire_control_system must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        float aimConeAngle = 0.0F;
        JsonElement angleElement = object.get("aim_cone_angle");
        if (angleElement != null && !angleElement.isJsonNull()) {
            if (!angleElement.isJsonPrimitive() || !angleElement.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("tacz_fire_control_extension:fire_control_system.aim_cone_angle must be a number");
            }
            aimConeAngle = angleElement.getAsFloat();
        }
        return new OldFireControlData(aimConeAngle);
    }
}
