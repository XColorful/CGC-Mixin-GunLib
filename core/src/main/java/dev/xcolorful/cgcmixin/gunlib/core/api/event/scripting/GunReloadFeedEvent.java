package dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.CustomEvent;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.event.EventDispatcher;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 装弹动作向弹匣供弹时触发的事件（服务端）
 * <p>
 * 对应上游 {@code GunReloadFeedEvent}。CGC 适配版由 {@code ReloadFeedScriptingMixin}
 * 注入 {@code _DefaultGunAction#_defaultReloadFeed} 入口发布；Pre 可取消以跳过本次供弹。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "willLoadBarrel 在 CGC 中以 !isTactical 近似（上游使用 !hasBulletInBarrel）",
        "INVENTORY 背包直读供弹与上游一致不发布事件"
})
public class GunReloadFeedEvent extends CustomEvent {

    private final LivingEntity entity;
    private final GunInfo gunInfo;
    private final boolean willLoadBarrel;

    protected GunReloadFeedEvent(LivingEntity entity, GunInfo gunInfo, boolean willLoadBarrel) {
        this.entity = entity;
        this.gunInfo = gunInfo;
        this.willLoadBarrel = willLoadBarrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity getEntity() {
        return this.entity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public GunInfo getGunInfo() {
        return this.gunInfo;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean willLoadBarrel() {
        return this.willLoadBarrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public CustomEventType getEventType() {
        return CustomEventType.CUSTOM_EVENT;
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

    private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
            CustomGun.getEventPoster().getEventDispatcher(GunReloadFeedEvent.class);

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
        return _EVENT_DISPATCHER;
    }

    /**
     * 供弹前事件，可取消
     */
    @NeedHumanReview
    @PureAiGenerated
    public static class Pre extends GunReloadFeedEvent {
        public Pre(LivingEntity entity, GunInfo gunInfo, boolean willLoadBarrel) {
            super(entity, gunInfo, willLoadBarrel);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean isCancelable() {
            return true;
        }

        private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
                CustomGun.getEventPoster().getEventDispatcher(GunReloadFeedEvent.Pre.class);

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
            return _EVENT_DISPATCHER;
        }
    }

    /**
     * 供弹后事件，不可取消
     */
    @NeedHumanReview
    @PureAiGenerated
    public static class Post extends GunReloadFeedEvent {
        public Post(LivingEntity entity, GunInfo gunInfo, boolean willLoadBarrel) {
            super(entity, gunInfo, willLoadBarrel);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean isCancelable() {
            return false;
        }

        private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
                CustomGun.getEventPoster().getEventDispatcher(GunReloadFeedEvent.Post.class);

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
            return _EVENT_DISPATCHER;
        }
    }
}
