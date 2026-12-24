package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.GunEnergyProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

/**
 * {@code gunsmithlib_extension.battery_v2} 新版能量武器数据（仅枪械 data 支持）
 * <p>
 * 上游自 6.2.0 引入；电池以 64 位整数存储 FE，具体能量用途由脚本控制。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLib EnergyWeaponV2Data",
        "dynamic_* 为 true 时通过 GunEnergyProperties 回调读取修改值；F25 脚本系统未实现前默认恒等"
})
public final class EnergyWeaponV2Data {

    public static final String NBT_ENERGY_V2_STORED = "gunsmithlib:energy_v2_stored";

    public static final String PROP_NAME_MAX_CAPACITY = GunEnergyProperties.ENERGY_CAPACITY;
    public static final String PROP_NAME_MAX_INPUT_SPEED = GunEnergyProperties.MAX_ENERGY_INPUT_SPEED;
    public static final String PROP_NAME_MAX_OUTPUT_SPEED = GunEnergyProperties.MAX_ENERGY_OUTPUT_SPEED;

    private final long capacity;
    private final long maxInputSpeed;
    private final long maxOutputSpeed;
    private final boolean dynamicCapacity;
    private final boolean dynamicMaxInputSpeed;
    private final boolean dynamicMaxOutputSpeed;

    private EnergyWeaponV2Data(long capacity,
                               long maxInputSpeed,
                               long maxOutputSpeed,
                               boolean dynamicCapacity,
                               boolean dynamicMaxInputSpeed,
                               boolean dynamicMaxOutputSpeed) {
        this.capacity = capacity;
        this.maxInputSpeed = maxInputSpeed;
        this.maxOutputSpeed = maxOutputSpeed;
        this.dynamicCapacity = dynamicCapacity;
        this.dynamicMaxInputSpeed = dynamicMaxInputSpeed;
        this.dynamicMaxOutputSpeed = dynamicMaxOutputSpeed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponV2Data fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.battery_v2 must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        long capacity = ExtensionJson.getLong(object, "capacity", 0L);
        if (capacity < 0L) {
            throw new IllegalArgumentException(
                    "gunsmithlib_extension.battery_v2.capacity must be at least 0");
        }
        long maxInputSpeed = ExtensionJson.getLong(object, "max_input_speed", 0L);
        if (maxInputSpeed < 0L) {
            throw new IllegalArgumentException(
                    "gunsmithlib_extension.battery_v2.max_input_speed must be at least 0");
        }
        long maxOutputSpeed = ExtensionJson.getLong(object, "max_output_speed", 0L);
        if (maxOutputSpeed < 0L) {
            throw new IllegalArgumentException(
                    "gunsmithlib_extension.battery_v2.max_output_speed must be at least 0");
        }
        boolean dynamicCapacity = ExtensionJson.getBoolean(object, "dynamic_capacity", false);
        boolean dynamicMaxInputSpeed = ExtensionJson.getBoolean(object, "dynamic_max_input_speed", false);
        boolean dynamicMaxOutputSpeed = ExtensionJson.getBoolean(object, "dynamic_max_output_speed", false);
        return new EnergyWeaponV2Data(capacity, maxInputSpeed, maxOutputSpeed,
                dynamicCapacity, dynamicMaxInputSpeed, dynamicMaxOutputSpeed);
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getStaticCapacity() {
        return this.capacity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getStaticMaxInputSpeed() {
        return this.maxInputSpeed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getStaticMaxOutputSpeed() {
        return this.maxOutputSpeed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isCapacityDynamic() {
        return this.dynamicCapacity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isInputSpeedDynamic() {
        return this.dynamicMaxInputSpeed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isOutputSpeedDynamic() {
        return this.dynamicMaxOutputSpeed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getCapacity(ItemStack gunStack, @Nullable LivingEntity shooter) {
        Objects.requireNonNull(gunStack);
        if (!this.isCapacityDynamic()) {
            return this.getStaticCapacity();
        }
        return GunEnergyProperties.resolve(gunStack, shooter, PROP_NAME_MAX_CAPACITY, this.getStaticCapacity());
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getMaxInputSpeed(ItemStack gunStack, @Nullable LivingEntity shooter) {
        Objects.requireNonNull(gunStack);
        if (!this.isInputSpeedDynamic()) {
            return this.getStaticMaxInputSpeed();
        }
        return GunEnergyProperties.resolve(gunStack, shooter, PROP_NAME_MAX_INPUT_SPEED, this.getStaticMaxInputSpeed());
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getMaxOutputSpeed(ItemStack gunStack, @Nullable LivingEntity shooter) {
        Objects.requireNonNull(gunStack);
        if (!this.isOutputSpeedDynamic()) {
            return this.getStaticMaxOutputSpeed();
        }
        return GunEnergyProperties.resolve(gunStack, shooter, PROP_NAME_MAX_OUTPUT_SPEED, this.getStaticMaxOutputSpeed());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<EnergyWeaponV2Data> of(GunInfo gun) {
        return Optional.ofNullable(GunsmithLibExtensions.getBatteryV2(gun.index().getGunData()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<EnergyWeaponV2Data> of(ItemStack gun) {
        return Gunsmith.getGunInfo(gun).flatMap(EnergyWeaponV2Data::of);
    }
}
