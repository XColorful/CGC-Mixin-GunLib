package dev.xcolorful.cgcmixin.gunlib.client.feature.variant;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.feature.display.GunDisplayRedirection;
import dev.xcolorful.cgcmixin.gunlib.client.gui.GunVariantSelectWheelScreen;
import dev.xcolorful.cgcmixin.gunlib.client.input.SwitchPartOrAmmoTypeKey;
import dev.xcolorful.cgcmixin.gunlib.client.internal.ClientGunScriptingState;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.GunsmithLibScriptingConstants;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.GunAmmoVariantSet;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.GunAmmoVariantSetLoader;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.GunVariantRegistry;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageVariantSwitched;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import dev.xcolorful.customgun.client.api.entity.ILocalShooter;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterReload;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * F08 客户端运行时：注册表同步应用、切换后的客户端枪械 ID / 状态机上下文更新、换弹打断与待执行重载
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLibClient 的 setClientGunIdAndUpdateAnimationStateMachineContext / triggerAnimation / cancelReload / clearAndReloadWeapon",
        "CGC 没有 TaCZ 的同步背包弹药属性，换弹由 CGC LocalShooterReload#reload 基于本地背包直接判定，无需额外同步计数",
        "LocalShooterReload 通过反射读取 CGC LocalPlayerMixin 注入的 cgc$localReload 字段；升级 CGC 后需核对字段名",
        "未做运行时验证：切换动画触发、换弹打断与不同弹药类型切换后的自动重载时序待游戏内测试"
})
public final class GunVariantClientSystem implements IEventHandler {

    private static final GunVariantClientSystem INSTANCE = new GunVariantClientSystem();
    private static final int PENDING_RELOAD_TIMEOUT_TICKS = 40;
    private static final @Nullable Field LOCAL_RELOAD_FIELD = findLocalReloadField();
    private static boolean registered;

    private static @Nullable ResourceLocation pendingReloadGunLocation;
    private static int pendingReloadTicks;

    private GunVariantClientSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.CLIENT_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":gun_variant_client";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case CLIENT_TICK_EVENT -> {
                SwitchPartOrAmmoTypeKey.onClientTick();
                tryPendingClientReload();
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onVariantSetsSync(Map<ResourceLocation, String> rawSets,
                                         Map<ResourceLocation, List<ResourceLocation>> redirections) {
        Map<ResourceLocation, GunAmmoVariantSet> parsed = GunAmmoVariantSetLoader.parseRawMap(rawSets);
        try {
            GunVariantRegistry.mergeByGunLocation(parsed.values());
        } catch (Exception e) {
            CgcmGunLib.LOGGER.error("GunVariantClientSystem: failed to merge variant sets", e);
        }
        GunDisplayRedirection.setRedirectionData(redirections);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onVariantSwitched(S2CMessageVariantSwitched message) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
        if (iGun == null) {
            return;
        }
        iGun.setGunLocation(stack, message.newGunLocation());
        updateStateMachineContext(stack);

        if (message.reloadInstead()) {
            Gunsmith.getGunInfo(stack).ifPresent(gun -> gun.setTotalAmmo(0));
            ShooterGunModifierManager.postChangeEvent(player, stack);
            ClientGunScriptingState.onVariantSwitchFinished();
            queueClientReload(message.newGunLocation());
            tryPendingClientReload();
            return;
        }

        String animationKey = message.isVariant()
                ? GunsmithLibScriptingConstants.GUNSMITHLIB_INPUT_VARIANT_SWITCHED
                : GunsmithLibScriptingConstants.GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED;
        ClientGunScriptingState.setPreviousGunLocation(message.prevGunLocation());
        ClientGunScriptingState.setPreviousAmmoInfo(message.prevAmmo(), message.prevBarrel());
        try {
            triggerStateMachineInput(stack, animationKey);
        } finally {
            ClientGunScriptingState.setPreviousGunLocation(null);
            ClientGunScriptingState.setPreviousAmmoInfo(-1, false);
            ClientGunScriptingState.onVariantSwitchFinished();
        }
        ShooterGunModifierManager.postChangeEvent(player, stack);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void updateStateMachineContext(ItemStack stack) {
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(stack);
        if (display == null) {
            return;
        }
        LuaAnimStateMachine<GunAnimStateContext> stateMachine = display.getAnimStateMachine();
        if (stateMachine != null) {
            stateMachine.processContextIfExist(context -> context.setCurrentGunItem(stack));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void triggerStateMachineInput(ItemStack stack, String animationKey) {
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(stack);
        if (display == null) {
            return;
        }
        LuaAnimStateMachine<GunAnimStateContext> stateMachine = display.getAnimStateMachine();
        if (stateMachine == null) {
            return;
        }
        stateMachine.processContextIfExist(context -> context.setCurrentGunItem(stack));
        stateMachine.trigger(animationKey);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void cancelLocalReload(LocalPlayer player) {
        if (LOCAL_RELOAD_FIELD == null) {
            return;
        }
        try {
            Object value = LOCAL_RELOAD_FIELD.get(player);
            if (value instanceof LocalShooterReload reload) {
                reload.cancelReload();
            }
        } catch (Exception e) {
            CgcmGunLib.LOGGER.error("GunVariantClientSystem: failed to cancel local reload", e);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Field findLocalReloadField() {
        try {
            Field field = LocalPlayer.class.getDeclaredField("cgc$localReload");
            field.setAccessible(true);
            return field;
        } catch (Exception e) {
            CgcmGunLib.LOGGER.error("GunVariantClientSystem: failed to locate LocalPlayer cgc$localReload field", e);
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void receiveBackpackAmmoCount(int slot, int count) {
        if (Minecraft.getInstance().screen instanceof GunVariantSelectWheelScreen screen) {
            screen.receiveBackpackAmmoCount(slot, count);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void queueClientReload(ResourceLocation newGunLocation) {
        pendingReloadGunLocation = newGunLocation;
        pendingReloadTicks = PENDING_RELOAD_TIMEOUT_TICKS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void clearPendingReload() {
        pendingReloadGunLocation = null;
        pendingReloadTicks = 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void tryPendingClientReload() {
        if (pendingReloadGunLocation == null || pendingReloadTicks <= 0) {
            clearPendingReload();
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            clearPendingReload();
            return;
        }
        ItemStack stack = player.getMainHandItem();
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        if (gun == null || !gun.gunLocation().equals(pendingReloadGunLocation)) {
            clearPendingReload();
            return;
        }
        ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        ILocalShooter localShooter = ILocalShooterGetter.fromLocalPlayer(player);
        boolean reloading = shooter.cgc$getSynReloadState().getStateType().isReloading();
        boolean stateLocked = localShooter.cgc$getLocalShooterProperty().clientStateLock();
        if (reloading || stateLocked) {
            pendingReloadTicks--;
            if (pendingReloadTicks <= 0) {
                CgcmGunLib.LOGGER.warn("GunVariantClientSystem: timed out waiting to reload {}",
                        pendingReloadGunLocation);
                clearPendingReload();
            }
            return;
        }
        clearPendingReload();
        localShooter.cgc$reload();
    }
}
