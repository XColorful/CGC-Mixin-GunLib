package dev.xcolorful.cgcmixin.gunlib.client.feature.behavior;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.api.event.IClientPlayerTickEvent;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterSwitchAimEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * F31 {@code CantAimWhenGunItemIsInCooldown}（客户端常开）：
 * 玩家瞄准且主手物品处于原版物品冷却时取消瞄准。
 * <p>
 * 对应上游 GunsmithLib {@code CantAimWhenGunItemIsInCooldown}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "客户端 tick 监听 CLIENT_PLAYER_TICK_EVENT 检查并调用 ILocalShooter#cgc$aim(false)，由 CGC 自身发送 C2S 瞄准状态包，不直接改服务端状态",
        "瞄准按键按下时由 ShooterSwitchAimEvent（客户端侧）取消开启瞄准的事件，避免主手冷却期间进入瞄准状态",
        "上游配置为常开、无独立配置项，本实现保持一致"
})
public final class CantAimWhenGunItemIsInCooldownClient implements ICustomEventHandler {

    private static final CantAimWhenGunItemIsInCooldownClient INSTANCE = new CantAimWhenGunItemIsInCooldownClient();
    private static final TickHandler TICK_HANDLER = new TickHandler();
    private static boolean registered;

    private CantAimWhenGunItemIsInCooldownClient() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ShooterSwitchAimEvent.class);
        register.register(TICK_HANDLER, EventType.CLIENT_PLAYER_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":cant_aim_when_gun_item_is_in_cooldown";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ShooterSwitchAimEvent aimEvent && aimEvent.getLogicalSide().isClient()) {
            onAimSwitch(aimEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void cancelAimingIfCoolingDown() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return;
        }
        if (!ILocalShooterGetter.fromLocalPlayer(player).cgc$isAim()) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            ILocalShooterGetter.fromLocalPlayer(player).cgc$aim(false);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onAimSwitch(ShooterSwitchAimEvent event) {
        if (!event.getIsAiming()) {
            return;
        }
        LivingEntity livingShooter = event.getLivingShooter();
        if (!(livingShooter instanceof LocalPlayer player)) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(event.getGunItem().getItem())) {
            event.setCanceled(true);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class TickHandler implements IEventHandler {

        private TickHandler() {
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public String getEventHandlerName() {
            return CgcmGunLib.MOD_ID + ":cant_aim_when_gun_item_is_in_cooldown_tick";
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void handleEvent(EventType eventType, IEvent event) {
            if (eventType == EventType.CLIENT_PLAYER_TICK_EVENT && event instanceof IClientPlayerTickEvent) {
                cancelAimingIfCoolingDown();
            }
        }
    }
}
