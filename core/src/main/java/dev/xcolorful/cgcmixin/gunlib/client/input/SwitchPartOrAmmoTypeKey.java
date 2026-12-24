package dev.xcolorful.cgcmixin.gunlib.client.input;

import dev.xcolorful.cgcmixin.gunlib.client.feature.variant.GunVariantClientSystem;
import dev.xcolorful.cgcmixin.gunlib.client.gui.GunVariantSelectWheelScreen;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.AmmoVariantSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.GunAmmoVariantSet;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.C2SMessageSwitchNextPart;
import dev.xcolorful.customgun.client.CustomGunClient;
import dev.xcolorful.customgun.client.api.event.IInputKeyEvent;
import dev.xcolorful.customgun.client.api.event.IMouseButtonEvent;
import dev.xcolorful.customgun.client.api.input.IInputKeyManager;
import dev.xcolorful.customgun.client.api.input.IInputKeySubManager;
import dev.xcolorful.customgun.client.api.input.IKeyConflictContext;
import dev.xcolorful.customgun.client.api.input.IKeyMapping;
import dev.xcolorful.customgun.client.api.input.IKeyModifier;
import dev.xcolorful.customgun.client.api.input.InputAction;
import dev.xcolorful.customgun.client.util.ClientInputUtils;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * F08 切换部位 / 弹种按键（默认 X）：短按切换下一个部位，长按打开变体轮盘
 * <p>
 * 对应上游 {@code SwitchPartOrAmmoTypeKey}；通过 CGC {@link IInputKeySubManager} 注册按键，
 * 长按判定由客户端 tick 事件驱动（见 {@link GunVariantClientSystem}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "使用 ClientInputUtils.KeyType.keyboard() + _KEY_X()，通过 CGC KeyMappingCreator 注册，默认不冲突 IN_GAME",
        "长按阈值 500ms；换弹中忽略短按与长按；长按仅在主手存在变体集合且当前部位变体数 > 1 时打开轮盘",
        "未做运行时验证：按键焦点、长按打开界面与松开选择变体的时序待游戏内测试"
})
public final class SwitchPartOrAmmoTypeKey implements IInputKeySubManager {

    public static final long SHORT_CLICK_THRESHOLD_MS = 500L;

    private static final class Holder {
        private static final SwitchPartOrAmmoTypeKey INSTANCE = new SwitchPartOrAmmoTypeKey();
    }

    private final IKeyMapping keyMapping;
    private int pressingCount;
    private long lastPressTime;

    private SwitchPartOrAmmoTypeKey() {
        this.keyMapping = CustomGunClient.getKeyMappingCreator().create(
                "key.gunsmithlib.switch_part_or_ammo_type",
                IKeyConflictContext.Type.IN_GAME,
                IKeyModifier.Type.NONE,
                ClientInputUtils.KeyType.keyboard(),
                ClientInputUtils.KeyCode._KEY_X(),
                GunLibInputKeys.CATEGORY);
        CustomGunClient.getInputKeyManager().registerSubManager(this);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SwitchPartOrAmmoTypeKey get() {
        return Holder.INSTANCE;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean matchesKey(int keyCode, int scanCode) {
        return get().keyMapping.get().matches(keyCode, scanCode);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean matchesMouse(int button) {
        return get().keyMapping.get().matchesMouse(button);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getManagerName() {
        return "cgcmgunlib:switch_part_or_ammo_type";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean registerEventHandler() {
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean unregisterEventHandler() {
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public IKeyMapping getKeyMapping() {
        return this.keyMapping;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void onKeyInput(IInputKeyManager inputKeyManager, IInputKeyEvent event) {
        this.onSignal(event.getAction());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void onMouseInput(IInputKeyManager inputKeyManager, IMouseButtonEvent event) {
        this.onSignal(event.getAction());
    }

    @NeedHumanReview
    @PureAiGenerated
    private void onSignal(int actionCode) {
        if (this.pressingCount == 0 && !ClientInputUtils.isGameplayFocused()) {
            return;
        }
        InputAction action = InputAction.of(actionCode);
        long now = System.currentTimeMillis();
        if (action == InputAction.PRESS) {
            if (!ClientInputUtils.isGameplayFocused()) {
                return;
            }
            this.pressingCount++;
            this.lastPressTime = now;
            return;
        }
        if (action == InputAction.REPEAT) {
            return;
        }
        this.pressingCount = Math.max(0, this.pressingCount - 1);
        if (now - this.lastPressTime < SHORT_CLICK_THRESHOLD_MS) {
            onShortPress();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onShortPress() {
        if (isReloading()) {
            return;
        }
        boolean connected = Optional.ofNullable(Minecraft.getInstance().getConnection())
                .map(ClientPacketListener::getConnection)
                .filter(Connection::isConnected)
                .isPresent();
        if (connected) {
            SendUtils.sendMessageToServer(new C2SMessageSwitchNextPart());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        SwitchPartOrAmmoTypeKey key = get();
        if (key.pressingCount == 0) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - key.lastPressTime >= SHORT_CLICK_THRESHOLD_MS) {
            onLongPress();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onLongPress() {
        SwitchPartOrAmmoTypeKey key = get();
        if (isReloading()) {
            return;
        }
        key.pressingCount = 0;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen instanceof GunVariantSelectWheelScreen) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (GunAmmoVariantSet.of(stack).isEmpty()) {
            return;
        }
        List<net.minecraft.resources.ResourceLocation> ids = AmmoVariantSystem.getAvailableVariants(stack);
        if (ids.size() <= 1) {
            return;
        }
        minecraft.setScreen(new GunVariantSelectWheelScreen(ids));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isReloading() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        return shooter.cgc$getSynReloadState().getStateType().isReloading();
    }
}
