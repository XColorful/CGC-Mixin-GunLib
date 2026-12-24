package dev.xcolorful.cgcmixin.gunlib.core.api.event.projectile;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.projectile.GunProjectileEvent;
import dev.xcolorful.customgun.core.event.EventDispatcher;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 枪射物命中方块后、执行跳弹前触发的事件
 * <p>
 * 取消事件会阻止本次跳弹，子弹将进入 CGC 默认方块命中流程。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：使用 CGC 自定义事件系统替代上游 Forge EventBus；材质弹性由外部处理器按需覆盖"})
public final class RicochetEvent extends GunProjectileEvent {

    private final @NotNull BlockHitResult blockHitResult;
    private final @NotNull Vec3 normal;
    private float materialBouncinessOfHitTarget;

    public RicochetEvent(@NotNull IGunProjectile iGunProjectile,
                         @NotNull Entity gunProjectile,
                         @NotNull BlockHitResult blockHitResult,
                         @NotNull Vec3 normal,
                         float initialMaterialBounciness) {
        super(iGunProjectile, gunProjectile);
        this.blockHitResult = blockHitResult;
        this.normal = normal;
        this.materialBouncinessOfHitTarget = initialMaterialBounciness;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @NotNull BlockHitResult getHitResult() {
        return this.blockHitResult;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @NotNull Vec3 getNormal() {
        return this.normal;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getMaterialBouncinessOfHitTarget() {
        return this.materialBouncinessOfHitTarget;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setMaterialBouncinessOfHitTarget(float materialBouncinessOfHitTarget) {
        this.materialBouncinessOfHitTarget = materialBouncinessOfHitTarget;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity getBulletEntity() {
        return this.getGunProjectile();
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
        return "RicochetEvent";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Component getDisplayName() {
        return Component.literal(this.getTextName());
    }

    private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
            CustomGun.getEventPoster().getEventDispatcher(RicochetEvent.class);

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
        return _EVENT_DISPATCHER;
    }
}
