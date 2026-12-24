package dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.CustomEvent;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.event.EventDispatcher;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 子弹命中任何目标（实体 / 方块 / 自爆）的前后事件
 * <p>
 * 对应上游 {@code AmmoHitAnythingEvent}。{@link Pre} 可取消以阻止 CGC 默认命中处理；
 * {@link Post} 不可取消。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：事件由 ScriptEventBridge / TempExplodeScriptingMixin 在服务端发布"})
public class AmmoHitAnythingEvent extends CustomEvent {

    private final Level level;
    private final HitResult hitResult;
    private final Entity ammo;

    public AmmoHitAnythingEvent(Level level, HitResult hitResult, Entity ammo) {
        this.level = level;
        this.hitResult = hitResult;
        this.ammo = ammo;
    }

    @NeedHumanReview
    @PureAiGenerated
    public final Level getLevel() {
        return this.level;
    }

    @NeedHumanReview
    @PureAiGenerated
    public final HitResult getHitResult() {
        return this.hitResult;
    }

    @NeedHumanReview
    @PureAiGenerated
    public final Entity getAmmo() {
        return this.ammo;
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
            CustomGun.getEventPoster().getEventDispatcher(AmmoHitAnythingEvent.class);

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
        return _EVENT_DISPATCHER;
    }

    /**
     * 命中前事件，可取消
     */
    @NeedHumanReview
    @PureAiGenerated
    public static class Pre extends AmmoHitAnythingEvent {
        public Pre(Level level, HitResult hitResult, Entity ammo) {
            super(level, hitResult, ammo);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean isCancelable() {
            return true;
        }

        private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
                CustomGun.getEventPoster().getEventDispatcher(AmmoHitAnythingEvent.Pre.class);

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
            return _EVENT_DISPATCHER;
        }
    }

    /**
     * 命中后事件，不可取消
     */
    @NeedHumanReview
    @PureAiGenerated
    public static class Post extends AmmoHitAnythingEvent {
        public Post(Level level, HitResult hitResult, Entity ammo) {
            super(level, hitResult, ammo);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean isCancelable() {
            return false;
        }

        private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
                CustomGun.getEventPoster().getEventDispatcher(AmmoHitAnythingEvent.Post.class);

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
            return _EVENT_DISPATCHER;
        }
    }
}
