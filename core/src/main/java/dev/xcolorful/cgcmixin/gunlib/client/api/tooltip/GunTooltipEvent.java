package dev.xcolorful.cgcmixin.gunlib.client.api.tooltip;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.core.api.event.CustomEvent;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.event.EventDispatcher;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * CGC 枪械 Tooltip 生命周期事件。
 * <p>
 * 事件通过 CGC 自定义事件系统发布；监听时请使用具体子类（如 {@link Initialize}、{@link ComputeWidth}）
 * 注册，因为 CGC 事件分发器按事件的精确类查找处理器。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：替代上游 Forge EventBus 的 GunTooltipEvent，使用 CGC CustomEvent 体系",
        "按事件精确类分发：监听须注册到具体子类"
})
public abstract class GunTooltipEvent extends CustomEvent {

    private final GunTooltipContext context;

    protected GunTooltipEvent(GunTooltipContext context) {
        this.context = context;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ClientGunTooltip getTooltipComponent() {
        return this.context.instance();
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<GunInfo> getGunInfo() {
        return this.context.getGunInfo();
    }

    @NeedHumanReview
    @PureAiGenerated
    protected GunTooltipContext getContext() {
        return this.context;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isCancelable() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @Nullable CommandSourceStack createCommandSourceStack(@Nullable CommandSource source) {
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getTextName() {
        return this.getClass().getSimpleName();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Component getDisplayName() {
        return Component.literal(this.getTextName());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    @SuppressWarnings("unchecked")
    public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
        Class<? extends ICustomEvent> eventClass = (Class<? extends ICustomEvent>) (Class<?>) this.getClass();
        return CustomGun.getEventPoster().getEventDispatcher(eventClass);
    }

    /**
     * Tooltip 实例创建完成（Context 已构建完成视图）后触发
     */
    @NeedHumanReview
    @PureAiGenerated
    public static class Initialize extends GunTooltipEvent {

        public Initialize(GunTooltipContext context) {
            super(context);
        }
    }

    /**
     * 计算 Tooltip 尺寸阶段事件的公共基类
     */
    @NeedHumanReview
    @PureAiGenerated
    public abstract static class ComputeSize extends GunTooltipEvent {

        protected ComputeSize(GunTooltipContext context) {
            super(context);
        }
    }

    /**
     * 计算 Tooltip 宽度时触发，可泵高或覆盖宽度
     */
    @NeedHumanReview
    @PureAiGenerated
    public static class ComputeWidth extends ComputeSize {

        private final int originalWidth;
        private int width;

        public ComputeWidth(GunTooltipContext context, int width) {
            super(context);
            this.width = width;
            this.originalWidth = width;
        }

        @NeedHumanReview
        @PureAiGenerated
        public int getOriginalWidth() {
            return this.originalWidth;
        }

        @NeedHumanReview
        @PureAiGenerated
        public int getWidth() {
            return this.width;
        }

        @NeedHumanReview
        @PureAiGenerated
        public void pumpWidth(int width) {
            this.width = Math.max(width, this.width);
        }

        @NeedHumanReview
        @PureAiGenerated
        public void setWidth(int width) {
            this.width = width;
        }
    }

    /**
     * 计算 Tooltip 高度时触发，可泵高或覆盖高度
     */
    @NeedHumanReview
    @PureAiGenerated
    public static class ComputeHeight extends ComputeSize {

        private final int originalHeight;
        private int height;

        public ComputeHeight(GunTooltipContext context, int height) {
            super(context);
            this.height = height;
            this.originalHeight = height;
        }

        @NeedHumanReview
        @PureAiGenerated
        public int getOriginalHeight() {
            return this.originalHeight;
        }

        @NeedHumanReview
        @PureAiGenerated
        public int getHeight() {
            return this.height;
        }

        @NeedHumanReview
        @PureAiGenerated
        public void pumpHeight(int height) {
            this.height += height;
        }

        @NeedHumanReview
        @PureAiGenerated
        public void setHeight(int height) {
            this.height = height;
        }
    }
}
