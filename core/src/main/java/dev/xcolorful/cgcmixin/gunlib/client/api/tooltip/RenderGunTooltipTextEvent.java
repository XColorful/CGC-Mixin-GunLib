package dev.xcolorful.cgcmixin.gunlib.client.api.tooltip;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * 枪械 Tooltip 文本阶段事件。
 * <p>
 * 按 CGC {@code GunTooltipMask} 顺序映射阶段：
 * <ul>
 *     <li>{@link BeforeDescription}：DESCRIPTION 前</li>
 *     <li>{@link AfterDescription}：STATE_INFO 前</li>
 *     <li>{@link AfterAmmoInfo}：BASE_INFO 前</li>
 *     <li>{@link AfterBaseInfo}：ENCHANTMENT_INFO 前</li>
 *     <li>{@link AfterExtraDamageInfo}：GUIDE_TIP 前</li>
 *     <li>{@link AfterUpgradeTip}：DETAIL_INFO 前</li>
 *     <li>{@link AfterPackInfo}：全部可见部件之后</li>
 * </ul>
 * 取消某个阶段事件会跳过对应 CGC 部件的文本与图片渲染。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：阶段映射到 CGC GunTooltipMask 部件顺序；支持 enqueue 额外文本渲染器"})
public abstract class RenderGunTooltipTextEvent extends GunTooltipEvent {

    /**
     * CGC Tooltip 文本渲染上下文
     */
    @NeedHumanReview
    @PureAiGenerated
    public record RenderContext(
            Font font,
            int x,
            MutableInt y0,
            Matrix4f matrix,
            MultiBufferSource.BufferSource buffer
    ) {

        public RenderContext(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffer) {
            this(font, x, new MutableInt(y), matrix, buffer);
        }

        @NeedHumanReview
        @PureAiGenerated
        public int y() {
            return this.y0.getValue();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    public interface RenderFunc extends ToIntFunction<RenderContext> {
    }

    private final RenderContext renderContext;
    private List<RenderFunc> renderers;
    private int height;

    public RenderGunTooltipTextEvent(GunTooltipContext context, RenderContext renderContext) {
        super(context);
        this.renderContext = renderContext;
    }

    @NeedHumanReview
    @PureAiGenerated
    public RenderContext getRenderContext() {
        return this.renderContext;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getHeight() {
        return this.height;
    }

    /**
     * 追加固定高度的空白占位，用于在额外渲染器之前留出间距
     */
    @NeedHumanReview
    @PureAiGenerated
    public void pumpHeight(int height) {
        this.enqueue(ctx -> height);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void enqueue(RenderFunc renderer) {
        if (this.renderers == null) {
            this.renderers = new ArrayList<>();
        }
        this.renderers.add(renderer);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isCancelable() {
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @ApiStatus.Internal
    public void doRender() {
        if (this.renderers == null) {
            return;
        }
        for (RenderFunc renderer : this.renderers) {
            int lineHeight = renderer.applyAsInt(this.renderContext);
            this.height += lineHeight;
            this.renderContext.y0().add(lineHeight);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class BeforeDescription extends RenderGunTooltipTextEvent {

        public BeforeDescription(GunTooltipContext context, RenderContext renderContext) {
            super(context, renderContext);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class AfterDescription extends RenderGunTooltipTextEvent {

        public AfterDescription(GunTooltipContext context, RenderContext renderContext) {
            super(context, renderContext);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class AfterAmmoInfo extends RenderGunTooltipTextEvent {

        public AfterAmmoInfo(GunTooltipContext context, RenderContext renderContext) {
            super(context, renderContext);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class AfterBaseInfo extends RenderGunTooltipTextEvent {

        public AfterBaseInfo(GunTooltipContext context, RenderContext renderContext) {
            super(context, renderContext);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class AfterExtraDamageInfo extends RenderGunTooltipTextEvent {

        public AfterExtraDamageInfo(GunTooltipContext context, RenderContext renderContext) {
            super(context, renderContext);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class AfterUpgradeTip extends RenderGunTooltipTextEvent {

        public AfterUpgradeTip(GunTooltipContext context, RenderContext renderContext) {
            super(context, renderContext);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class AfterPackInfo extends RenderGunTooltipTextEvent {

        public AfterPackInfo(GunTooltipContext context, RenderContext renderContext) {
            super(context, renderContext);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean isCancelable() {
            return false;
        }
    }
}
