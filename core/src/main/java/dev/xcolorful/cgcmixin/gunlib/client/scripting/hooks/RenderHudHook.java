package dev.xcolorful.cgcmixin.gunlib.client.scripting.hooks;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.api.scripting.content.GuiGraphicsAPI;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.AnimScriptReady;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.content.GuiGraphicsAPIImpl;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

import java.util.Optional;

/**
 * 在 HUD 层和手部渲染之前两个时机调用动画状态机脚本的绘制钩子
 * <ul>
 * <li>{@code gunsmithlib_render_hud(context, gui)}：在原版 HUD 渲染完成后调用，
 *     {@code gui} 为 {@link GuiGraphicsAPI}，与 HUD 一起渲染（手部之后）。</li>
 * <li>{@code gunsmithlib_render_hud_before_hand(context, gui)}：在世界渲染结束、手部渲染之前绘制，
 *     {@code gui} 为封装当前临时 GUI {@link GuiGraphics} 的 {@link GuiGraphicsAPI}。
 *     绘制期间会关闭深度测试；绘制结束后恢复深度测试并还原 GUI 投影 / 模型视图矩阵。</li>
 * </ul>
 * 两个钩子都只在主手持有带脚本的枪械时触发。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLib RenderHudHook；CGC 用自定义 RENDER_GUI_EVENT / RENDER_LEVEL_STAGE_EVENT 替代 Forge 事件订阅",
        "gunsmithlib_render_hud 挂在 RenderGuiEvent.Post 等价的 CGC RENDER_GUI_EVENT 上",
        "gunsmithlib_render_hud_before_hand 挂在 CGC RENDER_LEVEL_STAGE_EVENT 的 AFTER_LEVEL 阶段，对应世界渲染结束、手部渲染前",
        "before_hand 临时切换到与 HUD 一致的正交投影并关闭深度测试，结束后恢复原投影 / VertexSorting / 模型视图栈与深度测试；未做运行时验证"
})
public final class RenderHudHook {

    /**
     * 常规 HUD 钩子的名字。
     */
    public static final String HOOK_NAME = "gunsmithlib_render_hud";

    /**
     * 手部渲染之前的 HUD 钩子的名字。
     */
    public static final String BEFORE_HAND_HOOK_NAME = "gunsmithlib_render_hud_before_hand";

    /**
     * 原版 GUI 正交投影的远平面，与 ForgeHooksClient.getGuiFarPlane() 默认值一致。
     */
    private static final float GUI_FAR_PLANE = 21000.0F;
    private static final String MARKER_NAME = "GunsmithLib Client Gun Scripting";

    private RenderHudHook() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void withHudMode(Runnable code) {
        Minecraft minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        var savedProjection = RenderSystem.getProjectionMatrix();
        var savedSorting = RenderSystem.getVertexSorting();
        var guiProjection = new Matrix4f().setOrtho(
                0.0F,
                (float) ((double) window.getWidth() / window.getGuiScale()),
                (float) ((double) window.getHeight() / window.getGuiScale()),
                0.0F, 1000.0F, GUI_FAR_PLANE);
        var modelViewStack = RenderSystem.getModelViewStack();

        RenderSystem.setProjectionMatrix(guiProjection, VertexSorting.ORTHOGRAPHIC_Z);
        modelViewStack.pushPose();
        modelViewStack.setIdentity();
        modelViewStack.translate(0.0D, 0.0D, 1000.0F - GUI_FAR_PLANE);
        RenderSystem.applyModelViewMatrix();
        try {
            var bufferSource = minecraft.renderBuffers().bufferSource();
            RenderSystem.disableDepthTest();
            code.run();
            bufferSource.endBatch();
        } finally {
            RenderSystem.enableDepthTest();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            modelViewStack.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(savedProjection, savedSorting);
        }
    }

    /**
     * 在 HUD 渲染完成后调用脚本，此时手部已经画完，HUD 会盖在手部之上。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onRenderHud(IRenderGuiEvent event) {
        var asr = findMainHandScript().orElse(null);
        if (asr == null) {
            return;
        }
        invokeHook(asr, HOOK_NAME, new GuiGraphicsAPIImpl(event.getGuiGraphics()));
    }

    /**
     * 在世界渲染结束、手部渲染之前调用脚本，此时手部还没画，因此手部会盖在 HUD 之上。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onBeforeRenderingHand(IRenderLevelStageEvent event) {
        if (event == null || event.getStage() != RenderLevelStage.AFTER_LEVEL) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui) {
            return;
        }
        var asr = findMainHandScript().orElse(null);
        if (asr == null) {
            return;
        }
        renderBeforeHand(minecraft, asr);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderBeforeHand(Minecraft minecraft, AnimScriptReady asr) {
        var bufferSource = minecraft.renderBuffers().bufferSource();
        var graphics = new GuiGraphicsAPIImpl(new GuiGraphics(minecraft, bufferSource));
        withHudMode(() -> invokeHook(asr, BEFORE_HAND_HOOK_NAME, graphics));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Optional<AnimScriptReady> findMainHandScript() {
        var stack = Optional.ofNullable(Minecraft.getInstance().player)
                .map(LivingEntity::getMainHandItem)
                .orElse(null);
        if (stack == null || stack.isEmpty()) {
            return Optional.empty();
        }
        return AnimScriptReady.of(stack);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void invokeHook(AnimScriptReady asr, String hookName, GuiGraphicsAPI gui) {
        try {
            asr.runWithContext(() -> {
                LuaFunction func = checkFunction(asr.script().get(hookName));
                if (func != null) {
                    func.call(
                            CoerceJavaToLua.coerce(asr.context()),
                            CoerceJavaToLua.coerce(gui));
                }
            });
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("[{}] Failed to invoke script hook {}", MARKER_NAME, hookName, exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LuaFunction checkFunction(LuaValue luaValue) {
        if (luaValue == null || luaValue.isnil()) {
            return null;
        }
        if (luaValue.isfunction()) {
            return (LuaFunction) luaValue;
        }
        throw new LuaError("bad argument: function or nil expected, got " + luaValue.typename());
    }
}
