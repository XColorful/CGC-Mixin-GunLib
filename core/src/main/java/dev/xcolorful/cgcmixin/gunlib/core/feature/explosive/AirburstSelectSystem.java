package dev.xcolorful.cgcmixin.gunlib.core.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterSwitchFireModeEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * F13 空爆挡位切换的服务端部分：处理客户端请求，以及服务端射手发起的 Shift + 切换开火模式
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "客户端在 ShooterSwitchFireModeEvent 中取消原开火模式切换并打开本地 NBT，再通过 C2SMessageSelectAirburst 发送目标挡位",
        "服务端同时监听 ShooterSwitchFireModeEvent，兼容服务端逻辑直接切换开火模式的情况（检查潜行）"
})
public final class AirburstSelectSystem implements ICustomEventHandler {

    private static final AirburstSelectSystem INSTANCE = new AirburstSelectSystem();
    private static boolean registered;

    private AirburstSelectSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CustomGun.getEventRegister().register(INSTANCE, ShooterSwitchFireModeEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":airburst_select";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ShooterSwitchFireModeEvent switchEvent && switchEvent.getLogicalSide().isServer()) {
            onServerSwitchFireMode(switchEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onServerSwitchFireMode(ShooterSwitchFireModeEvent event) {
        LivingEntity shooter = event.getLivingShooter();
        if (shooter == null || !shooter.isShiftKeyDown()) {
            return;
        }
        ItemStack gunStack = event.getGunItem();
        GunInfo gun = Gunsmith.getGunInfo(gunStack).orElse(null);
        if (gun == null || AirburstSystem.getAirburstDistanceCount(gun) < 2) {
            return;
        }
        event.setCanceled(true);
        int next = (AirburstSystem.getSelectedDistanceIndex(gunStack) + 1) % AirburstSystem.getAirburstDistanceCount(gun);
        AirburstSystem.setSelectedDistanceIndex(gunStack, next);
        if (shooter instanceof ServerPlayer player) {
            player.inventoryMenu.broadcastChanges();
        }
    }

    /**
     * 处理客户端 {@code C2SMessageSelectAirburst}：校验挡位后写入主手枪械 NBT
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onSelectRequest(ServerPlayer player, int requestedIndex) {
        ItemStack gunStack = player.getMainHandItem();
        GunInfo gun = Gunsmith.getGunInfo(gunStack).orElse(null);
        if (gun == null) {
            return;
        }
        int count = AirburstSystem.getAirburstDistanceCount(gun);
        if (count < 2) {
            return;
        }
        int normalized = Math.floorMod(requestedIndex, count);
        AirburstSystem.setSelectedDistanceIndex(gunStack, normalized);
        player.inventoryMenu.broadcastChanges();
    }
}
