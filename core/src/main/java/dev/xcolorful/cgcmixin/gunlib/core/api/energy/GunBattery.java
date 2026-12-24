package dev.xcolorful.cgcmixin.gunlib.core.api.energy;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.EnergyWeaponV2Data;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponV2Storage;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponV2System;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 新版电池（{@code battery_v2}）公共操作入口，供 F25 脚本 API 与外部扩展使用。
 * <p>
 * 对应上游 {@code BatteryExtension} / {@code ServerBatteryExtension} 的能力集合。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "F25 脚本系统尚未实现，本类先提供 Java 侧读写 / 充放电 / 特权充放电接口",
        "存储位于枪械 NBT gunsmithlib:energy_v2_stored（64 位长整型）"
})
public final class GunBattery {

    private GunBattery() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunEnergyStorage> getStorage(ItemStack gun) {
        EnergyWeaponV2Storage storage = EnergyWeaponV2System.createStorage(gun);
        return Optional.ofNullable(storage);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long getEnergyStored(ItemStack gun) {
        EnergyWeaponV2Storage storage = EnergyWeaponV2System.createStorage(gun);
        return storage != null ? storage.getEnergyStoredL() : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setEnergyStored(ItemStack gun, long value) {
        EnergyWeaponV2Storage storage = EnergyWeaponV2System.createStorage(gun);
        if (storage != null) {
            storage.setEnergyStoredL(value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long extractEnergy(ItemStack gun, long wantedAmount) {
        return extractEnergy(gun, wantedAmount, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long extractEnergy(ItemStack gun, long wantedAmount, boolean simulate) {
        EnergyWeaponV2Storage storage = EnergyWeaponV2System.createStorage(gun);
        return storage != null ? storage.extractEnergyL(wantedAmount, simulate) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long privilegedExtractEnergy(ItemStack gun, long wantedAmount) {
        return privilegedExtractEnergy(gun, wantedAmount, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long privilegedExtractEnergy(ItemStack gun, long wantedAmount, boolean simulate) {
        EnergyWeaponV2Storage storage = EnergyWeaponV2System.createStorage(gun);
        return storage != null ? storage.privilegedExtractEnergyL(wantedAmount, simulate) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long receiveEnergy(ItemStack gun, long givenAmount) {
        return receiveEnergy(gun, givenAmount, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long receiveEnergy(ItemStack gun, long givenAmount, boolean simulate) {
        EnergyWeaponV2Storage storage = EnergyWeaponV2System.createStorage(gun);
        return storage != null ? storage.receiveEnergyL(givenAmount, simulate) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long privilegedReceiveEnergy(ItemStack gun, long givenAmount) {
        return privilegedReceiveEnergy(gun, givenAmount, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long privilegedReceiveEnergy(ItemStack gun, long givenAmount, boolean simulate) {
        EnergyWeaponV2Storage storage = EnergyWeaponV2System.createStorage(gun);
        return storage != null ? storage.privilegedReceiveEnergyL(givenAmount, simulate) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long getConfiguredCapacity(ItemStack gun) {
        return configured(gun, ConfigField.CAPACITY);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long getConfiguredMaxInputSpeed(ItemStack gun) {
        return configured(gun, ConfigField.INPUT_SPEED);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long getConfiguredMaxOutputSpeed(ItemStack gun) {
        return configured(gun, ConfigField.OUTPUT_SPEED);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponV2Data getData(ItemStack gun) {
        return EnergyWeaponV2Data.of(gun).orElse(null);
    }

    private static long configured(ItemStack gun, ConfigField field) {
        EnergyWeaponV2Data data = EnergyWeaponV2Data.of(gun).orElse(null);
        if (data == null) {
            return 0L;
        }
        return switch (field) {
            case CAPACITY -> data.getStaticCapacity();
            case INPUT_SPEED -> data.getStaticMaxInputSpeed();
            case OUTPUT_SPEED -> data.getStaticMaxOutputSpeed();
        };
    }

    private enum ConfigField {
        CAPACITY,
        INPUT_SPEED,
        OUTPUT_SPEED
    }
}
