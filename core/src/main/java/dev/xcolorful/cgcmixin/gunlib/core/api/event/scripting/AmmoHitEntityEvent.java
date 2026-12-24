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
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 子弹命中实体事件（服务端）
 * <p>
 * 对应上游 {@code AmmoHitEntityEvent}；在 {@code AmmoHitAnythingEvent.Pre} 之后、伤害结算前发布。
 * 取消仅阻止伤害，不阻止子弹消失 / 穿透。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：命中结果来自 CGC ProjectileHitEntityEvent 的 Context 与 EntityHitResult",
        "上游 EntityKineticBullet 类型替换为 CGC Entity（即 GunProjectile）"
})
public final class AmmoHitEntityEvent extends CustomEvent {

    private final Level level;
    private final EntityHitResult hitResult;
    private final Entity hitTarget;
    private final Entity ammo;
    private boolean isHeadshot;
    private float baseDamage;
    private float headshotMultiplier = 1.0F;

    public AmmoHitEntityEvent(Level level, EntityHitResult hitResult, Entity hitTarget, Entity ammo, boolean isHeadshot) {
        this.level = level;
        this.hitResult = hitResult;
        this.hitTarget = hitTarget;
        this.ammo = ammo;
        this.isHeadshot = isHeadshot;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isCancelable() {
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Level getLevel() {
        return this.level;
    }

    @NeedHumanReview
    @PureAiGenerated
    public EntityHitResult getHitResult() {
        return this.hitResult;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Entity getHitTarget() {
        return this.hitTarget;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Entity getAmmo() {
        return this.ammo;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isHeadshot() {
        return this.isHeadshot;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getBaseDamage() {
        return this.baseDamage;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getHeadshotMultiplier() {
        return this.headshotMultiplier;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setBaseDamage(float baseDamage) {
        this.baseDamage = baseDamage;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setHeadshotMultiplier(float headshotMultiplier) {
        this.headshotMultiplier = headshotMultiplier;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setHeadshot(boolean headshot) {
        this.isHeadshot = headshot;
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
        return "AmmoHitEntityEvent";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Component getDisplayName() {
        return Component.literal(this.getTextName());
    }

    private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
            CustomGun.getEventPoster().getEventDispatcher(AmmoHitEntityEvent.class);

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
        return _EVENT_DISPATCHER;
    }
}
