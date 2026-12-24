package dev.xcolorful.cgcmixin.gunlib.client.input;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.AirburstSystem;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.C2SMessageBallisticComputer;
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
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * F14 弹道计算机客户端按键（默认鼠标中键，可在按键设置中修改）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 BallisticComputerKey；使用 CGC IKeyMapping.Creator 与 IInputKeyManager 注册，不直接依赖 Forge 输入事件",
        "仅主手枪械配置了 airburst_rangefinder_max_distance > 0 时发送 C2SMessageBallisticComputer，服务端负责实际测距"
})
public final class BallisticComputerKey implements IInputKeySubManager {

    private static final class Holder {
        private static final BallisticComputerKey INSTANCE = new BallisticComputerKey();
    }

    private final IKeyMapping keyMapping;

    private BallisticComputerKey() {
        this.keyMapping = CustomGunClient.getKeyMappingCreator().create(
                "key.gunsmithlib.ballistic_computer",
                IKeyConflictContext.Type.IN_GAME,
                IKeyModifier.Type.NONE,
                ClientInputUtils.KeyType.mouse(),
                ClientInputUtils.KeyCode._MOUSE_BUTTON_MIDDLE(),
                GunLibInputKeys.CATEGORY);
        CustomGunClient.getInputKeyManager().registerSubManager(this);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BallisticComputerKey get() {
        return Holder.INSTANCE;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getManagerName() {
        return "cgcmgunlib:ballistic_computer";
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
        this.onPress(event.getAction());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void onMouseInput(IInputKeyManager inputKeyManager, IMouseButtonEvent event) {
        this.onPress(event.getAction());
    }

    @NeedHumanReview
    @PureAiGenerated
    private void onPress(int action) {
        if (InputAction.of(action) != InputAction.PRESS) {
            return;
        }
        if (!ClientInputUtils.isGameplayFocused()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return;
        }
        GunInfo gun = Gunsmith.getGunInfo(player.getMainHandItem()).orElse(null);
        if (gun == null || !AirburstSystem.isAirburstRangefinderSupported(gun)) {
            return;
        }
        SendUtils.sendMessageToServer(new C2SMessageBallisticComputer());
    }
}
