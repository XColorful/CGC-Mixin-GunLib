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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 子弹实体创建事件（服务端）
 * <p>
 * 对应上游 {@code BulletCreateEvent}；CGC 适配版在枪射物加入世界时由
 * {@code ScriptEventBridge} 发布。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 事件系统替代上游 Forge EventBus；子弹与枪械信息从 CGC IGunProjectile 解析"})
public final class BulletCreateEvent extends CustomEvent {

    private final Projectile bullet;
    private final LivingEntity shooter;
    private final GunInfo gun;

    public BulletCreateEvent(@NotNull Projectile bullet, @NotNull LivingEntity shooter, @NotNull GunInfo gun) {
        this.bullet = bullet;
        this.shooter = shooter;
        this.gun = gun;
    }

    @Override
    public boolean isCancelable() {
        return false;
    }

    public @NotNull Projectile getBullet() {
        return this.bullet;
    }

    public @NotNull LivingEntity getShooter() {
        return this.shooter;
    }

    public @NotNull GunInfo getGunInfo() {
        return this.gun;
    }

    public @NotNull ItemStack getGun() {
        return this.gun.gunItem();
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
        return "BulletCreateEvent";
    }

    @Override
    public Component getDisplayName() {
        return Component.literal(this.getTextName());
    }

    private static final EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> _EVENT_DISPATCHER =
            CustomGun.getEventPoster().getEventDispatcher(BulletCreateEvent.class);

    @Override
    public @NotNull EventDispatcher<ICustomEventHandler, ICustomEvent, CustomEventType> getEventDispatcher() {
        return _EVENT_DISPATCHER;
    }
}
