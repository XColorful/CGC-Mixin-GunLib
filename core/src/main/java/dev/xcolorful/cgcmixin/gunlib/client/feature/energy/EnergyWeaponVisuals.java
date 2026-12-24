package dev.xcolorful.cgcmixin.gunlib.client.feature.energy;

import dev.xcolorful.cgcmixin.gunlib.client.api.display.GunDisplayExtensionApi;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.GunBattery;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.CurrentAmmoDisplayType;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.EnergyWeaponData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.EnergyWeaponV2Data;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponV2System;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端电池显示数据接口（对应上游 GunsmithLib {@code EnergyWeaponVisuals}）
 * <p>
 * 本分支仅提供 HUD 所需的数值查询接口与字段；电池 HUD 绘制（上游需专用贴图资源）与
 * 过热视听反馈分别由 F20 / F21 接入。不新增任何美术资产。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "不引入上游 battery_hud_back/front 贴图（受 CC-BY-NC-ND-4.0 限制），HUD 以 action bar 百分比文本呈现",
        "F20 起 isEnabledFor 按显示扩展 current_ammo_display_type 判定",
        "未做运行时验证：数据查询逻辑待游戏内 HUD 接入时验证"
})
public final class EnergyWeaponVisuals {

    private EnergyWeaponVisuals() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class HUD {

        private HUD() {
        }

        @NeedHumanReview
        @PureAiGenerated
        public static boolean isEnabled() {
            Minecraft minecraft = Minecraft.getInstance();
            LivingEntity player = minecraft.player;
            return player != null && isEnabledFor(player.getMainHandItem());
        }

        @NeedHumanReview
        @PureAiGenerated
        public static boolean isEnabledFor(ItemStack gun) {
            if (gun == null || gun.isEmpty()) {
                return false;
            }
            CurrentAmmoDisplayType displayType = GunDisplayExtensionApi.getCurrentAmmoDisplayType(gun);
            return switch (displayType) {
                case DEFAULT -> EnergyWeaponSystem.isEnergyWeapon(gun) || EnergyWeaponV2System.isEnergyWeapon(gun);
                case BATTERY -> true;
                case COUNTER -> false;
            };
        }

        /**
         * 电池 HUD 显示百分比（0~100）：能量武器取能量百分比，强制电池模式的普通枪械按弹药占比计算
         */
        @NeedHumanReview
        @PureAiGenerated
        public static int getDisplayBatteryPercent(ItemStack gun) {
            if (gun == null || gun.isEmpty()) {
                return 0;
            }
            if (EnergyWeaponSystem.isEnergyWeapon(gun) || EnergyWeaponV2System.isEnergyWeapon(gun)) {
                return getBatteryPercent(gun);
            }
            GunInfo info = Gunsmith.getGunInfo(gun).orElse(null);
            if (info == null) {
                return 0;
            }
            int max = info.getTotalMagazineSize();
            if (max <= 0) {
                return 0;
            }
            long total = (long) info.getTotalAmmo() + info.getDummyAmmoAmount();
            return (int) Math.max(0L, Math.min(100L, total * 100L / max));
        }

        /**
         * 当前电池百分比（0~100），无电池数据或上限 <= 0 时返回 0
         */
        @NeedHumanReview
        @PureAiGenerated
        public static int getBatteryPercent(ItemStack gun) {
            if (gun == null || gun.isEmpty()) {
                return 0;
            }
            EnergyWeaponData v1 = EnergyWeaponSystem.dataOf(gun);
            if (v1 != null) {
                int max = EnergyWeaponSystem.getMaxEnergyStored(gun);
                if (max <= 0) {
                    return 0;
                }
                long stored = EnergyWeaponSystem.getEnergyStored(gun);
                return (int) Math.max(0L, Math.min(100L, stored * 100L / max));
            }
            var v2 = EnergyWeaponV2Data.of(gun).orElse(null);
            if (v2 != null) {
                long max = v2.getCapacity(gun, null);
                if (max <= 0L) {
                    return 0;
                }
                long stored = GunBattery.getEnergyStored(gun);
                return (int) Math.max(0L, Math.min(100L, stored * 100L / max));
            }
            return 0;
        }

        /**
         * 旧版 battery 的备弹显示换算（能量 / energy_per_shot）；非旧版电池返回 0
         */
        @NeedHumanReview
        @PureAiGenerated
        public static int getBackupAmmoDisplay(ItemStack gun) {
            EnergyWeaponData data = EnergyWeaponSystem.dataOf(gun);
            if (data == null) {
                return 0;
            }
            return EnergyWeaponSystem.getEnergyStored(gun) / data.getEnergyPerShot();
        }

        /**
         * 主手枪械是否处于过热锁（F21 过热反馈字段接口）
         */
        @NeedHumanReview
        @PureAiGenerated
        public static boolean isOverheated(ItemStack gun) {
            if (gun == null || gun.isEmpty()) {
                return false;
            }
            @Nullable IGun iGun = IGunGetter.fromItemStack(gun);
            return iGun != null && iGun.hasOverheatLock(gun);
        }

        @NeedHumanReview
        @PureAiGenerated
        public static long getStoredEnergy(ItemStack gun) {
            EnergyWeaponData v1 = EnergyWeaponSystem.dataOf(gun);
            if (v1 != null) {
                return EnergyWeaponSystem.getEnergyStored(gun);
            }
            return GunBattery.getEnergyStored(gun);
        }

        @NeedHumanReview
        @PureAiGenerated
        public static long getMaxEnergyStored(ItemStack gun) {
            EnergyWeaponData v1 = EnergyWeaponSystem.dataOf(gun);
            if (v1 != null) {
                return EnergyWeaponSystem.getMaxEnergyStored(gun);
            }
            return EnergyWeaponV2Data.of(gun)
                    .map(data -> data.getCapacity(gun, null))
                    .orElse(0L);
        }
    }
}
