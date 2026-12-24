package dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.event.EventDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;

/**
 * 子弹自爆（定时引信 / 空爆 / 近炸 / 直接命中爆炸）事件
 * <p>
 * 对应上游 {@code AmmoSelfExplodeEvent}；同时作为 {@link AmmoHitAnythingEvent} 的子类被监听。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：发布点位于 _TempExplode#explode（所有爆炸入口共用），因此包含直接命中、空爆、近炸与延迟引信爆炸",
        "取消 Pre 会阻止本次爆炸并让 _TempExplode.explode 返回 false"
})
public final class AmmoSelfExplodeEvent {

    private AmmoSelfExplodeEvent() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Pre extends AmmoHitAnythingEvent.Pre {
        public Pre(Level level, Entity ammo) {
            super(level, hitSelf(ammo), ammo);
        }

        private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
                CustomGun.getEventPoster().getEventDispatcher(AmmoSelfExplodeEvent.Pre.class);

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
            return _EVENT_DISPATCHER;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Post extends AmmoHitAnythingEvent.Post {
        public Post(Level level, Entity ammo) {
            super(level, hitSelf(ammo), ammo);
        }

        private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
                CustomGun.getEventPoster().getEventDispatcher(AmmoSelfExplodeEvent.Post.class);

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
            return _EVENT_DISPATCHER;
        }
    }

    private static EntityHitResult hitSelf(Entity entity) {
        return new EntityHitResult(entity, entity.position());
    }
}
