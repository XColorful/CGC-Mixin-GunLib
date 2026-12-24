package dev.xcolorful.cgcmixin.gunlib.core.feature.energy;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.EnergyWeaponV2Data;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F10 新版能量武器运行时入口
 * <p>
 * 仅负责电池数据的查询与能量存储创建；能量的具体消耗 / 产出由脚本系统（F25）通过
 * {@link dev.xcolorful.cgcmixin.gunlib.core.api.energy.GunEnergyStorage} 控制。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "存在 battery_v2 时旧版 battery 行为（EnergyWeaponSystem）自动停用",
        "不接入 CGC 开火 / 热量流程扣能量，避免与脚本和旧版电池重复扣费"
})
public final class EnergyWeaponV2System {

    private EnergyWeaponV2System() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnergyWeapon(ItemStack stack) {
        return dataOf(stack) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnergyWeapon(@Nullable GunInfo gun) {
        return gun != null && dataOf(gun) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponV2Data dataOf(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return Gunsmith.getGunInfo(stack).map(EnergyWeaponV2System::dataOf).orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponV2Data dataOf(@Nullable GunInfo gun) {
        if (gun == null) {
            return null;
        }
        return GunsmithLibExtensions.getBatteryV2(gun.index().getGunData());
    }

    /**
     * 为带 {@code battery_v2} 配置的枪械创建 NBT 能量存储；无配置时返回 {@code null}
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponV2Storage createStorage(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        EnergyWeaponV2Data data = EnergyWeaponV2Data.of(stack).orElse(null);
        return data != null ? new EnergyWeaponV2Storage(stack, data) : null;
    }
}
