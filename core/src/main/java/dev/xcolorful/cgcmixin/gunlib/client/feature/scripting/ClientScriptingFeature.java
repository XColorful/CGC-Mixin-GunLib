package dev.xcolorful.cgcmixin.gunlib.client.feature.scripting;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.internal.ClientGunScriptingState;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.WorldToScreenProjection;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.hooks.RenderHudHook;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;

/**
 * F27 客户端脚本运行时入口：驱动上一把枪状态跟踪、世界坐标投影缓存与 HUD 绘制钩子
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CLIENT_TICK_EVENT 更新 ClientGunScriptingState 的 prev_* 兜底记录",
        "RENDER_GUI_EVENT 在 HUD 之后调用 gunsmithlib_render_hud",
        "RENDER_LEVEL_STAGE_EVENT 的 AFTER_ENTITIES 捕获世界视图投影矩阵，AFTER_LEVEL 调用 gunsmithlib_render_hud_before_hand",
        "未做运行时验证：各事件触发时机与渲染状态恢复待游戏内测试"
})
public final class ClientScriptingFeature implements IEventHandler {

    private static final ClientScriptingFeature INSTANCE = new ClientScriptingFeature();
    private static boolean registered;

    private ClientScriptingFeature() {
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
        register.register(INSTANCE, EventType.RENDER_GUI_EVENT);
        register.register(INSTANCE, EventType.RENDER_LEVEL_STAGE_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":client_scripting";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.CLIENT_TICK_EVENT) {
            ClientGunScriptingState.onClientTick();
        } else if (eventType == EventType.RENDER_GUI_EVENT && event instanceof IRenderGuiEvent renderGuiEvent) {
            RenderHudHook.onRenderHud(renderGuiEvent);
        } else if (eventType == EventType.RENDER_LEVEL_STAGE_EVENT && event instanceof IRenderLevelStageEvent stageEvent) {
            WorldToScreenProjection.capture(stageEvent);
            RenderHudHook.onBeforeRenderingHand(stageEvent);
        }
    }
}
