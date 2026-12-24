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

    public LivingEntity getEntity() {
        return this.entity;
    }

    public GunInfo getGunInfo() {
        return this.gunInfo;
    }

    public boolean willLoadBarrel() {
        return this.willLoadBarrel;
    }

    @Override
    public CustomEventType getEventType() {
        return CustomEventType.CUSTOM_EVENT;
    }

    @Override
    public @Nullable CommandSourceStack createCommandSourceStack(@Nullable CommandSource source) {
        return null;
    }

    @Override
    public String getTextName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public Component getDisplayName() {
        return Component.literal(this.getTextName());
    }

    private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
            CustomGun.getEventPoster().getEventDispatcher(GunReloadFeedEvent.class);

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

        @Override
        public boolean isCancelable() {
            return true;
        }

        private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
                CustomGun.getEventPoster().getEventDispatcher(GunReloadFeedEvent.Pre.class);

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

        @Override
        public boolean isCancelable() {
            return false;
        }

        private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
                CustomGun.getEventPoster().getEventDispatcher(GunReloadFeedEvent.Post.class);

        @Override
        public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
            return _EVENT_DISPATCHER;
        }
    }
}
