package dev.xcolorful.cgcmixin.gunlib.client.feature.tooltip;

import dev.xcolorful.cgcmixin.gunlib.client.api.tooltip.GunTooltipContext;
import dev.xcolorful.cgcmixin.gunlib.client.api.tooltip.GunTooltipEvent;
import dev.xcolorful.cgcmixin.gunlib.client.api.tooltip.RenderGunTooltipTextEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.item.gun.GunTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.client.gui.tooltip.gun.GunTooltipPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import org.apache.commons.lang3.mutable.MutableInt;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * 将 CGC 枪械 Tooltip 的构造、测量与渲染节点转发为 GunLib 事件
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "事件按具体事件类通过 CGC CustomEvent 发布",
        "阶段事件映射到 CGC GunTooltipMask 顺序，取消事件跳过对应部件文本与图片"
})
public final class TooltipEventHooks {

    private static final Map<GunTooltipPart, GunTooltipMask> PART_TO_MASK = new HashMap<>();

    static {
        for (GunTooltipMask mask : GunTooltipMask.values()) {
            PART_TO_MASK.put(mask.getTooltipPart(), mask);
        }
    }

    private TooltipEventHooks() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record StageResult(int extraHeight, boolean canceled) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunTooltipMask maskOf(GunTooltipPart part) {
        return PART_TO_MASK.get(part);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunTooltipContext createContext(ClientGunTooltip tooltip, ClientGunTooltip.Context context) {
        return new GunTooltipContext(tooltip,
                Gunsmith.getGunInfo(context.gunTooltip.gunItem()).orElse(null));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void fireInitialize(ClientGunTooltip tooltip, ClientGunTooltip.Context context) {
        CustomGun.getEventPoster().postCustomEvent(
                new GunTooltipEvent.Initialize(createContext(tooltip, context)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int fireComputeWidth(ClientGunTooltip tooltip, ClientGunTooltip.Context context, int originalWidth) {
        GunTooltipEvent.ComputeWidth event = new GunTooltipEvent.ComputeWidth(createContext(tooltip, context), originalWidth);
        CustomGun.getEventPoster().postCustomEvent(event);
        return event.getWidth();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int fireComputeHeight(ClientGunTooltip tooltip, ClientGunTooltip.Context context, int originalHeight) {
        GunTooltipEvent.ComputeHeight event = new GunTooltipEvent.ComputeHeight(createContext(tooltip, context), originalHeight);
        CustomGun.getEventPoster().postCustomEvent(event);
        return event.getHeight();
    }

    /**
     * 在指定 CGC Tooltip 部件渲染前触发对应阶段事件，并绘制事件追加的额外文本
     *
     * @return 额外渲染高度与是否取消该部件渲染
     */
    @NeedHumanReview
    @PureAiGenerated
    public static StageResult fireTextStage(GunTooltipMask mask,
                                            ClientGunTooltip tooltip,
                                            ClientGunTooltip.Context context,
                                            int x, int y) {
        if (mask == null) {
            return new StageResult(0, false);
        }
        Font font = context.textFont != null ? context.textFont : Minecraft.getInstance().font;
        Matrix4f matrix = context.textMatrix4f != null ? context.textMatrix4f : new Matrix4f();
        MultiBufferSource.BufferSource buffer = context.textBufferSource != null
                ? context.textBufferSource
                : Minecraft.getInstance().renderBuffers().bufferSource();
        RenderGunTooltipTextEvent.RenderContext renderContext =
                new RenderGunTooltipTextEvent.RenderContext(font, x, new MutableInt(y), matrix, buffer);
        RenderGunTooltipTextEvent event = createStageEvent(mask, createContext(tooltip, context), renderContext);
        CustomGun.getEventPoster().postCustomEvent(event);
        if (event.isCanceled()) {
            return new StageResult(0, true);
        }
        event.doRender();
        return new StageResult(event.getHeight(), false);
    }

    /**
     * 所有可见部件渲染完成后触发 AfterPackInfo
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void fireAfterPackInfo(ClientGunTooltip tooltip, ClientGunTooltip.Context context, int x, int y) {
        Font font = context.textFont != null ? context.textFont : Minecraft.getInstance().font;
        Matrix4f matrix = context.textMatrix4f != null ? context.textMatrix4f : new Matrix4f();
        MultiBufferSource.BufferSource buffer = context.textBufferSource != null
                ? context.textBufferSource
                : Minecraft.getInstance().renderBuffers().bufferSource();
        RenderGunTooltipTextEvent.RenderContext renderContext =
                new RenderGunTooltipTextEvent.RenderContext(font, x, new MutableInt(y), matrix, buffer);
        RenderGunTooltipTextEvent event = new RenderGunTooltipTextEvent.AfterPackInfo(
                createContext(tooltip, context), renderContext);
        CustomGun.getEventPoster().postCustomEvent(event);
        if (!event.isCanceled()) {
            event.doRender();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static RenderGunTooltipTextEvent createStageEvent(GunTooltipMask mask,
                                                              GunTooltipContext context,
                                                              RenderGunTooltipTextEvent.RenderContext renderContext) {
        return switch (mask) {
            case DESCRIPTION -> new RenderGunTooltipTextEvent.BeforeDescription(context, renderContext);
            case STATE_INFO -> new RenderGunTooltipTextEvent.AfterDescription(context, renderContext);
            case BASE_INFO -> new RenderGunTooltipTextEvent.AfterAmmoInfo(context, renderContext);
            case ENCHANTMENT_INFO -> new RenderGunTooltipTextEvent.AfterBaseInfo(context, renderContext);
            case GUIDE_TIP -> new RenderGunTooltipTextEvent.AfterExtraDamageInfo(context, renderContext);
            case DETAIL_INFO -> new RenderGunTooltipTextEvent.AfterUpgradeTip(context, renderContext);
        };
    }
}
