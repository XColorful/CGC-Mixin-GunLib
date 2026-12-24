package dev.xcolorful.cgcmixin.gunlib.core.feature.energy;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McLogicalSide;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IServerPlayerTickEvent;
import dev.xcolorful.customgun.core.api.event.gun.GunFireEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

/**
 * 上游已弃用的充能触发兼容（对应 GunsmithLib {@code ChargeableTriggerSystem}）
 * <p>
 * 上游自 6.2.0 起说明该系统已不生效，推荐改用枪械自带蓄力系统；本实现仅保留旧枪包可能依赖的
 * NBT 充能状态（{@code gunsmithlib:charging} / {@code gunsmithlib:charge_begin_time}）、
 * 开火结束充能与玩家 tick 清理，不触发 {@code gunsmithlib_begin_charging} 脚本（脚本系统 F24/F25 未实现）。
 */
@Deprecated
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 ChargeableTriggerSystem 的 NBT 状态与清理逻辑",
        "脚本回调 gunsmithlib_begin_charging 依赖 F24/F25，本实现不调用脚本"
})
public final class ChargeableTriggerSystem {

    /**
     * @since 6.0.0
     */
    public static final String DEPRECATION_MESSAGE =
            "Trying to get GunsmithLib's charge system, which is deprecated and not functional. " +
                    "Please migrate to TaCZ 1.1.8's charge system.";

    public static final String PDK_CHARGING = "gunsmithlib:charging";
    public static final String PDK_CHARGE_BEGIN_TIME = "gunsmithlib:charge_begin_time";

    private static final Handler HANDLER = new Handler();
    private static final TickHandler TICK_HANDLER = new TickHandler();

    private ChargeableTriggerSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(HANDLER, GunFireEvent.class);
        register.register(TICK_HANDLER, EventType.SERVER_PLAYER_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void beginCharging(Player user, GunInfo gun) {
        if (user == null || gun == null || user.level().isClientSide) {
            return;
        }
        setChargeBeginTime(gun.gunItem(), user.level().getGameTime());
        CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] chargeable trigger began time={} gun={}",
                user.level().getGameTime(), gun.gunLocation());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isCharging(ItemStack gun) {
        return gun.hasTag() && Objects.requireNonNull(gun.getTag()).getBoolean(PDK_CHARGING);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInChargingSequence(ItemStack gun) {
        return gun.hasTag() && Objects.requireNonNull(gun.getTag()).contains(PDK_CHARGE_BEGIN_TIME);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long getChargeBeginTime(ItemStack gun) {
        return (gun.hasTag() && isInChargingSequence(gun))
                ? Objects.requireNonNull(gun.getTag()).getLong(PDK_CHARGE_BEGIN_TIME)
                : 0L;
    }

    /**
     * 单位为刻
     */
    @NeedHumanReview
    @PureAiGenerated
    public static long getChargeTime(ItemStack gun, long now) {
        return isInChargingSequence(gun) ? Math.max(0L, now - getChargeBeginTime(gun)) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setChargeBeginTime(ItemStack gun, long value) {
        CompoundTag tag = gun.getOrCreateTag();
        tag.putBoolean(PDK_CHARGING, true);
        tag.putLong(PDK_CHARGE_BEGIN_TIME, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setChargeFinished(ItemStack gun) {
        if (gun.hasTag()) {
            Objects.requireNonNull(gun.getTag()).remove(PDK_CHARGING);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeChargeBeginTimeIfNeeded(ItemStack gun) {
        if (gun.hasTag() && !isCharging(gun)) {
            Objects.requireNonNull(gun.getTag()).remove(PDK_CHARGE_BEGIN_TIME);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Handler implements ICustomEventHandler {

        private Handler() {
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public String getEventHandlerName() {
            return CgcmGunLib.MOD_ID + ":chargeable_trigger";
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void handleEvent(CustomEventType eventType, ICustomEvent event) {
            if (event instanceof GunFireEvent fireEvent) {
                if (fireEvent.getLogicalSide() != McLogicalSide.CLIENT) {
                    setChargeFinished(fireEvent.getGunItem());
                }
            } else {
                onReceiveWrongEvent(eventType);
            }
        }

    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class TickHandler implements IEventHandler {

        private TickHandler() {
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public String getEventHandlerName() {
            return CgcmGunLib.MOD_ID + ":chargeable_trigger_tick";
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void handleEvent(EventType eventType, IEvent event) {
            if (eventType == EventType.SERVER_PLAYER_TICK_EVENT && event instanceof IServerPlayerTickEvent tickEvent) {
                removeChargeBeginTimeIfNeeded(tickEvent.getPlayer().getMainHandItem());
            } else {
                onReceiveWrongEvent(eventType);
            }
        }
    }
}
