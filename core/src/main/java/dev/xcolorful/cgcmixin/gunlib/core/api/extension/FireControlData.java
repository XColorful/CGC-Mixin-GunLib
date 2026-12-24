package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * {@code gunsmithlib_extension.fire_control} 数据
 * <p>
 * 对应上游 GunsmithLib {@code FireControlData}：锁定角范围、锁定距离覆盖、制导扭矩与强扭矩比例。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "range_override 留空或小于 0 时使用武器有效射程",
        "torque 为空表示高速动能弹发射时直接指向目标；不为空表示低速制导弹每 tick 按最大转向角追踪",
        "torque_lerp_rate 按目标方向与当前运动方向的角度差提供额外扭矩"
})
public final class FireControlData {

    private final double angularRange;
    private final double rangeOverride;
    private final @Nullable Double torque;
    private final double torqueLerpRate;

    private FireControlData(double angularRange, double rangeOverride,
                            @Nullable Double torque, double torqueLerpRate) {
        this.angularRange = angularRange;
        this.rangeOverride = rangeOverride;
        this.torque = torque;
        this.torqueLerpRate = torqueLerpRate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable FireControlData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.fire_control must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        double angularRange = ExtensionJson.getDouble(object, "angular_range", 0.0D);
        double rangeOverride = ExtensionJson.getDouble(object, "range_override", -1.0D);
        Double torque = ExtensionJson.hasValue(object, "torque")
                ? ExtensionJson.getDouble(object, "torque", 0.0D)
                : null;
        double torqueLerpRate = ExtensionJson.getDouble(object, "torque_lerp_rate", 0.0D);
        return new FireControlData(angularRange, rangeOverride, torque, torqueLerpRate);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<FireControlData> fromGun(GunInfo gun) {
        return Optional.ofNullable(GunsmithLibExtensions.getFireControl(gun.index().getGunData()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<FireControlData> fromGun(ItemStack stack) {
        return Gunsmith.getGunInfo(stack).flatMap(FireControlData::fromGun);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<FireControlData> fromGunData(@Nullable GunData gunData) {
        return Optional.ofNullable(gunData == null ? null : GunsmithLibExtensions.getFireControl(gunData));
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getAngularRange() {
        return this.angularRange;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getRangeOverride() {
        return this.rangeOverride;
    }

    @NeedHumanReview
    @PureAiGenerated
    public OptionalDouble getTorque() {
        return this.torque == null ? OptionalDouble.empty() : OptionalDouble.of(this.torque);
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getTorqueLerpRate() {
        return this.torqueLerpRate;
    }
}
