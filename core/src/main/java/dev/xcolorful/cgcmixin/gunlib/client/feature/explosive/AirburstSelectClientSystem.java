package dev.xcolorful.cgcmixin.gunlib.client.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.AirburstSystem;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.explosive.C2SMessageSelectAirburst;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterSwitchFireModeEvent;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * F13 客户端空爆挡位切换：潜行 + 切换开火模式键时取消原开火模式切换并循环空爆挡位
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 AirburstSelectInput#onFireSelectInput",
        "客户端先本地写 NBT 并发音效，再发送 C2SMessageSelectAirburst 由服务端确认写入并同步物品栏"
})
public final class AirburstSelectClientSystem implements ICustomEventHandler {

    private static final AirburstSelectClientSystem INSTANCE = new AirburstSelectClientSystem();
    private static boolean registered;

    private AirburstSelectClientSystem() {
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
        return CgcmGunLib.MOD_ID + ":airburst_select_client";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ShooterSwitchFireModeEvent switchEvent && switchEvent.getLogicalSide().isClient()) {
            onClientSwitchFireMode(switchEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onClientSwitchFireMode(ShooterSwitchFireModeEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return;
        }
        ItemStack gunItem = event.getGunItem();
        GunInfo gun = Gunsmith.getGunInfo(gunItem).orElse(null);
        if (gun == null) {
            return;
        }
        int count = AirburstSystem.getAirburstDistanceCount(gun);
        if (count < 2 || !player.isShiftKeyDown()) {
            return;
        }
        event.setCanceled(true);
        int next = (AirburstSystem.getSelectedDistanceIndex(gunItem) + 1) % count;
        AirburstSystem.setSelectedDistanceIndex(gunItem, next);
        if (AirburstSystem.isAirburstRangefinderSupported(gun)) {
            ExplosiveSoundClient.playComputerButtonSound();
        } else {
            ExplosiveSoundClient.playFireSelectSound(gunItem);
        }
        SendUtils.sendMessageToServer(new C2SMessageSelectAirburst(next));
    }
}
