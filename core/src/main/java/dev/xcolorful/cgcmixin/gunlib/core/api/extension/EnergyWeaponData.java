package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * {@code gunsmithlib_extension.battery} 旧版能量武器数据（仅枪械 data 支持）
 * <p>
 * 上游自 6.2.0 起标记弃用，但仍保留用于旧枪包兼容；存在 {@code battery_v2} 时该配置不生效。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLib EnergyWeaponData",
        "energy_per_shot 必须 >= 1（缺少时按 0 处理会在能量换算时除零）；charge_power 必须 >= 0"
})
public final class EnergyWeaponData {

    public static final String NBT_ENERGY_STORED = "gunsmithlib:energy_stored";

    private final int energyPerShot;
    private final int chargePower;
    private final boolean needsReloadOnFullHeat;

    private EnergyWeaponData(int energyPerShot, int chargePower, boolean needsReloadOnFullHeat) {
        this.energyPerShot = energyPerShot;
        this.chargePower = chargePower;
        this.needsReloadOnFullHeat = needsReloadOnFullHeat;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.battery must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        int energyPerShot = ExtensionJson.getInt(object, "energy_per_shot", 0);
        if (energyPerShot < 1) {
            throw new IllegalArgumentException(
                    "gunsmithlib_extension.battery.energy_per_shot must be at least 1");
        }
        int chargePower = ExtensionJson.getInt(object, "charge_power", 0);
        if (chargePower < 0) {
            throw new IllegalArgumentException(
                    "gunsmithlib_extension.battery.charge_power must be at least 0");
        }
        boolean needsReload = ExtensionJson.getBoolean(object, "needs_reload_on_full_heat", false);
        return new EnergyWeaponData(energyPerShot, chargePower, needsReload);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getEnergyPerShot() {
        return this.energyPerShot;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getChargePower() {
        return this.chargePower;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean needsReloadOnFullHeat() {
        return this.needsReloadOnFullHeat;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<EnergyWeaponData> fromGun(GunInfo gun) {
        return Optional.ofNullable(GunsmithLibExtensions.getBattery(gun.index().getGunData()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<EnergyWeaponData> fromGun(ItemStack stack) {
        return Gunsmith.getGunInfo(stack).flatMap(EnergyWeaponData::fromGun);
    }
}
