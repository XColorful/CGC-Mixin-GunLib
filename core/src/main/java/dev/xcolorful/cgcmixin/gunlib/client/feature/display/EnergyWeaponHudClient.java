package dev.xcolorful.cgcmixin.gunlib.client.feature.display;

import dev.xcolorful.cgcmixin.gunlib.client.feature.energy.EnergyWeaponVisuals;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponSystem;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/**
 * F20 枪械 HUD 显示扩展：按 {@code current_ammo_display_type} 将 CGC 弹药计数替换为电池显示
 * <p>
 * CGC 1.20.1 枪械 HUD 为原版 action bar 文本（{@code _GunHudBuilder#getMessage}）；
 * 本实现不引入上游电池 HUD 贴图，改用百分比文本 + 备弹换算，保持原开火模式括号样式。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 无 TaCZ GunHudOverlay / 贴图电池条：降级为 action bar 百分比文本，不新增美术资产",
        "对应上游 EnergyWeaponVisuals.HUD.modifyCurrentAmmoDisplay / modifyBackupAmmoDisplay",
        "未做运行时验证：电池模式切换与 HUD 文本显示待游戏内测试"
})
public final class EnergyWeaponHudClient {

    private EnergyWeaponHudClient() {
    }

    /**
     * 修改 CGC 生成的枪械 HUD 消息；非电池显示模式仍交给 F21 弹药类型 HUD 装饰后返回
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Component modifyMessage(LocalPlayer player, IGun iGun, ItemStack gunItem, Component original) {
        if (gunItem == null || gunItem.isEmpty() || iGun == null) {
            return original;
        }
        if (!EnergyWeaponVisuals.HUD.isEnabledFor(gunItem)) {
            return AmmoTypeHudClient.decorateMessage(gunItem, original);
        }
        return AmmoTypeHudClient.decorateMessage(gunItem, buildBatteryMessage(player, iGun, gunItem));
    }

    private static Component buildBatteryMessage(LocalPlayer player, IGun iGun, ItemStack gunItem) {
        int percent = EnergyWeaponVisuals.HUD.getDisplayBatteryPercent(gunItem);
        ChatFormatting percentColor = percent <= 0
                ? ChatFormatting.RED
                : (percent >= 100 ? ChatFormatting.AQUA : ChatFormatting.WHITE);
        MutableComponent message = Component.literal(percent + "%").withStyle(percentColor);

        int reserve;
        ChatFormatting reserveColor;
        boolean forceShowReserve;
        if (iGun.useDummyAmmo(gunItem)) {
            reserve = iGun.getDummyAmmoCount(gunItem);
            reserveColor = ChatFormatting.DARK_AQUA;
            forceShowReserve = true;
        } else {
            reserve = player != null ? iGun.getInventoryAmmoCount(player, gunItem) : 0;
            reserveColor = ChatFormatting.GRAY;
            forceShowReserve = iGun.useInventoryAmmo(gunItem);
        }
        if (EnergyWeaponSystem.isEnergyWeapon(gunItem)) {
            reserve = EnergyWeaponVisuals.HUD.getBackupAmmoDisplay(gunItem);
            reserveColor = ChatFormatting.DARK_AQUA;
            forceShowReserve = reserve > 0;
        }
        if (reserve > 0 || forceShowReserve) {
            message.append(Component.literal(" "))
                    .append(Component.literal(String.valueOf(reserve)).withStyle(reserveColor));
        }
        return wrapFireMode(message, iGun.getFireModeType(gunItem));
    }

    private static Component wrapFireMode(Component message, FireModeType fireModeType) {
        return switch (fireModeType) {
            case AUTO -> message;
            case BURST -> Component.literal("<<< ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(message)
                    .append(Component.literal(" >>>").withStyle(ChatFormatting.DARK_GRAY));
            case SEMI -> Component.literal("| ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(message)
                    .append(Component.literal(" |").withStyle(ChatFormatting.DARK_GRAY));
            case DEFAULT -> Component.literal("x ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(message)
                    .append(Component.literal(" x").withStyle(ChatFormatting.DARK_GRAY));
        };
    }
}
