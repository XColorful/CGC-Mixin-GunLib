package dev.xcolorful.cgcmixin.gunlib.client.internal;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;


/**
 * 客户端动画脚本状态：当前帧 FOV、变体切换前的枪械信息与主手持枪变化跟踪
 * <p>
 * 对应上游 GunsmithLib {@code GunsmithLibClient.capturedFov} / {@code prevGunLocation} 等字段。
 * 上游变体系统（F08）尚未实现时，本类在客户端 tick 中跟踪同一物品栈的枪械 ID 变化作为兜底；
 * 同时提供显式 setter，供未来的变体切换流程在触发 {@code gunsmithlib:variant_switched} 前写入。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游由 F08 AmmoVariantSystem 在触发切换动画前写入 previous_* 并在触发后清空",
        "在 F08 接入前，onClientTick 仅在主手同一 ItemStack 的枪械 ID 改变时自动记录 previous_*，其余情况保持不可用默认值",
        "未做运行时验证：主手切换与脚本读取时机待游戏内测试"
})
public final class ClientGunScriptingState {

    private static volatile double capturedFov = 70.0;

    private static @Nullable String previousGunLocation = null;
    private static int previousAmmoAmount = -1;
    private static boolean previousHasBulletInBarrel = false;

    private static @Nullable ItemStack lastObservedStack = null;
    private static @Nullable ResourceLocation lastObservedGunLocation = null;
    private static int lastObservedAmmoAmount = -1;
    private static boolean lastObservedHasBulletInBarrel = false;

    private ClientGunScriptingState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getCapturedFov() {
        return capturedFov;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setCapturedFov(double fov) {
        if (Double.isFinite(fov) && fov > 0) {
            capturedFov = fov;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getPreviousGunLocation() {
        return previousGunLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getPreviousAmmoAmount() {
        return previousAmmoAmount;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean previousHasAmmoInBarrel() {
        return previousHasBulletInBarrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPreviousGunLocation(@Nullable ResourceLocation gunLocation) {
        previousGunLocation = gunLocation == null ? null : gunLocation.toString();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPreviousAmmoInfo(int ammoAmount, boolean hasBulletInBarrel) {
        previousAmmoAmount = ammoAmount;
        previousHasBulletInBarrel = hasBulletInBarrel;
    }

    /**
     * 客户端 tick 驱动：主手物品栈不变而枪械 ID 变化时记录切换前状态。
     * 主手离开枪械或切换物品栈时清除 lastObserved，避免把普通切枪误判为变体切换。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            resetObserved();
            return;
        }
        ItemStack stack = player.getMainHandItem();
        GunInfo gun = stack.isEmpty() ? null : Gunsmith.getGunInfo(stack).orElse(null);
        if (gun == null) {
            resetObserved();
            return;
        }
        var gunLocation = gun.gunLocation();
        int ammoAmount = gun.iGun().getMagAmmoCount(stack);
        boolean hasBarrelAmmo = gun.iGun().hasBarrelAmmo(stack);

        if (lastObservedStack == stack
                && lastObservedGunLocation != null
                && !lastObservedGunLocation.equals(gunLocation)) {
            previousGunLocation = lastObservedGunLocation.toString();
            previousAmmoAmount = lastObservedAmmoAmount;
            previousHasBulletInBarrel = lastObservedHasBulletInBarrel;
        } else if (lastObservedStack != stack) {
            previousGunLocation = null;
            previousAmmoAmount = -1;
            previousHasBulletInBarrel = false;
        }

        lastObservedStack = stack;
        lastObservedGunLocation = gunLocation;
        lastObservedAmmoAmount = ammoAmount;
        lastObservedHasBulletInBarrel = hasBarrelAmmo;
    }

    /**
     * F08 变体切换流程结束时调用：清空 previous_* 并重置主手跟踪基线，
     * 避免下一 tick 的兜底检测把刚完成的切换再次记录为 gun id 变化
     */
    @NeedHumanReview
    @PureAiGenerated(comments = {"供 F08 AmmoVariantSystem 客户端切换流程调用；原先仅由客户端 tick 兜底跟踪"})
    public static void onVariantSwitchFinished() {
        resetObserved();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void resetObserved() {
        lastObservedStack = null;
        lastObservedGunLocation = null;
        lastObservedAmmoAmount = -1;
        lastObservedHasBulletInBarrel = false;
        previousGunLocation = null;
        previousAmmoAmount = -1;
        previousHasBulletInBarrel = false;
    }
}
