package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoHitEntityEvent;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 脚本回调执行上下文（ThreadLocal）
 * <p>
 * 在事件桥调用 Lua 回调时记录当前子弹与命中事件，供
 * {@code bullet_entity()} / {@code ammo_hit_entity_event()} 无参访问器读取。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"与 CGC 回调同线程同步执行；回调返回前由桥恢复旧值，避免泄漏"})
public final class ScriptExecutionContext {

    private static final ThreadLocal<Entity> CURRENT_BULLET = new ThreadLocal<>();
    private static final ThreadLocal<AmmoHitEntityEvent> CURRENT_HIT_EVENT = new ThreadLocal<>();

    private ScriptExecutionContext() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity getBullet() {
        return CURRENT_BULLET.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable AmmoHitEntityEvent getHitEvent() {
        return CURRENT_HIT_EVENT.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void set(@Nullable Entity bullet, @Nullable AmmoHitEntityEvent event) {
        if (bullet == null) {
            CURRENT_BULLET.remove();
        } else {
            CURRENT_BULLET.set(bullet);
        }
        if (event == null) {
            CURRENT_HIT_EVENT.remove();
        } else {
            CURRENT_HIT_EVENT.set(event);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity swapBullet(@Nullable Entity bullet) {
        Entity previous = CURRENT_BULLET.get();
        set(bullet, CURRENT_HIT_EVENT.get());
        return previous;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable AmmoHitEntityEvent swapHitEvent(@Nullable AmmoHitEntityEvent event) {
        AmmoHitEntityEvent previous = CURRENT_HIT_EVENT.get();
        set(CURRENT_BULLET.get(), event);
        return previous;
    }
}
