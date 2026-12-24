package dev.xcolorful.cgcmixin.gunlib.core.feature.energy;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.common.McLogicalSide;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.EnergyWeaponData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IServerPlayerTickEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterReloadEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterReloadFeedEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterReloadFinishEvent;
import dev.xcolorful.customgun.core.api.item.GunProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.util.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F09 旧版能量武器（{@code battery}）运行时逻辑
 * <p>
 * 能量保存在枪械 NBT {@code gunsmithlib:energy_stored} 与弹匣 / 虚拟备弹弹药数中；
 * 每次射击的能量消耗复用 CGC 弹药消耗，充放电能力由平台层挂接 Forge Energy 能力。
 * 存在 {@code battery_v2} 扩展的枪械不启用旧版行为。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 EnergyWeaponBehavior 的运行时部分；换弹取消与过热解除接入 CGC ShooterReloadEvent / ShooterReloadFeedEvent / ShooterReloadFinishEvent",
        "CGC 以 NBT 是否存在 dummy_ammo 判定 useDummyAmmo，本实现把备弹清零时移除该键，避免影响背包供弹枪械",
        "未做运行时验证：换弹取消、过热锁转移备弹、magicReload 转移与能力充放电均待游戏内测试"
})
public final class EnergyWeaponSystem implements ICustomEventHandler {

    private static final EnergyWeaponSystem INSTANCE = new EnergyWeaponSystem();
    private static final TickHandler TICK_HANDLER = new TickHandler();

    private EnergyWeaponSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ShooterReloadEvent.class);
        register.register(INSTANCE, ShooterReloadFeedEvent.class);
        register.register(INSTANCE, ShooterReloadFinishEvent.class);
        register.register(TICK_HANDLER, EventType.SERVER_PLAYER_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":energy_weapon";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ShooterReloadFeedEvent feedEvent) {
            onReloadFinished(feedEvent);
        } else if (event instanceof ShooterReloadFinishEvent finishEvent) {
            onReloadFinished(finishEvent);
        } else if (event instanceof ShooterReloadEvent reloadEvent) {
            onReload(reloadEvent);
        } else {
            onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class TickHandler implements IEventHandler {

        private TickHandler() {
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public String getEventHandlerName() {
            return CgcmGunLib.MOD_ID + ":energy_weapon_tick";
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void handleEvent(EventType eventType, IEvent event) {
            if (eventType == EventType.SERVER_PLAYER_TICK_EVENT && event instanceof IServerPlayerTickEvent tickEvent) {
                tickPlayer(tickEvent.getPlayer());
            } else {
                onReceiveWrongEvent(eventType);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnergyWeapon(ItemStack stack) {
        return dataOf(stack) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnergyWeapon(@Nullable GunInfo gun) {
        return gun != null && dataOf(gun) != null;
    }

    /**
     * 读取枪械的旧版电池数据；存在 {@code battery_v2} 时返回 {@code null}
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponData dataOf(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        return gun != null ? dataOf(gun) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable EnergyWeaponData dataOf(@Nullable GunInfo gun) {
        if (gun == null) {
            return null;
        }
        GunsmithLibSharedDataExtension extension = GunsmithLibExtensions.get(gun.index().getGunData());
        if (extension == null || extension.hasBatteryV2()) {
            return null;
        }
        return extension.getBatteryData();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean canEnergyWeaponReload(EnergyWeaponData data, IGun gun, ItemStack stack) {
        return data.needsReloadOnFullHeat() && gun.hasOverheatLock(stack);
    }

    /**
     * {@code needs_reload_on_full_heat} 枪械过热锁定期间是否阻止 CGC 自动降温解锁（由 DefaultGunStateMixin 调用）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldHoldOverheatLock(ItemStack stack, @Nullable IGun gun) {
        if (gun == null) {
            return false;
        }
        EnergyWeaponData data = dataOf(stack);
        return data != null && data.needsReloadOnFullHeat() && gun.hasOverheatLock(stack);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onReload(ShooterReloadEvent event) {
        if (!isServer(event.getLogicalSide())) {
            return;
        }
        ItemStack stack = event.getGunItem();
        EnergyWeaponData data = dataOf(stack);
        if (data == null) {
            return;
        }
        IGun gun = event.getIGun();
        if (gun == null) {
            gun = dev.xcolorful.customgun.core.api.item.gun.IGunGetter.fromItemStack(stack);
        }
        if (gun == null) {
            return;
        }
        ILivingShooter iShooter = event.getILivingShooter();
        if (iShooter != null && iShooter.cgc$hasInfiniteAmmoFeed()) {
            return;
        }
        if (!canEnergyWeaponReload(data, gun, stack)) {
            event.setCanceled(true);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onReloadFinished(ShooterReloadEvent event) {
        if (!isServer(event.getLogicalSide())) {
            return;
        }
        ItemStack stack = event.getGunItem();
        EnergyWeaponData data = dataOf(stack);
        if (data == null) {
            return;
        }
        IGun gun = event.getIGun();
        if (gun == null) {
            gun = dev.xcolorful.customgun.core.api.item.gun.IGunGetter.fromItemStack(stack);
        }
        if (gun == null) {
            return;
        }
        if (data.needsReloadOnFullHeat()) {
            gun.setOverheatLock(stack, false);
            gun.setHeatCount(stack, 0.0F);
        }
        ILivingShooter iShooter = event.getILivingShooter();
        if (iShooter != null && iShooter.cgc$hasInfiniteAmmoFeed()) {
            setDummyAmmo(gun, stack, 0);
        }
        if (event.getLivingShooter() instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void tickPlayer(Player player) {
        if (player == null || player.level().isClientSide) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        EnergyWeaponData data = dataOf(stack);
        if (data == null) {
            return;
        }
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        if (gun == null) {
            return;
        }
        IGun iGun = gun.gunItem();
        boolean needsReload = canEnergyWeaponReload(data, iGun, stack);
        if (needsReload) {
            // 需要换散热器时，将弹匣转移至备弹
            int ammo = gun.getTotalAmmo();
            if (ammo > 0) {
                iGun.setMagAmmoCount(stack, 0);
                iGun.setBarrelAmmoCount(stack, 0);
                setDummyAmmo(iGun, stack, gun.getDummyAmmoAmount() + ammo);
                syncInventory(player);
            }
            return;
        }
        int total = gun.getTotalAmmo();
        int max = gun.getTotalMagazineSize();
        if (total > max) {
            // 防止配件改变弹容量后弹药溢出
            setDummyAmmo(iGun, stack, 0);
            gun.setTotalAmmo(max);
            syncInventory(player);
            return;
        }
        int dummy = gun.getDummyAmmoAmount();
        if (dummy <= 0) {
            removeDummyKeyIfEmpty(stack);
            return;
        }
        // 能开火时，将备弹转移至弹匣
        if (total != max) {
            int moved = Gunsmith.magicReload(player, stack, Math.min(dummy, max - total));
            if (moved > 0) {
                removeDummyKeyIfEmpty(stack);
                syncInventory(player);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void setDummyAmmo(IGun gun, ItemStack stack, int amount) {
        if (amount <= 0) {
            NBTUtils.removeKey(stack, GunProperty.DUMMY_AMMO.getTagName());
            return;
        }
        gun.setDummyAmmoCount(stack, amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void removeDummyKeyIfEmpty(ItemStack stack) {
        if (stack.hasTag() && stack.getTag().contains(GunProperty.DUMMY_AMMO.getTagName())
                && stack.getTag().getInt(GunProperty.DUMMY_AMMO.getTagName()) <= 0) {
            NBTUtils.removeKey(stack, GunProperty.DUMMY_AMMO.getTagName());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void syncInventory(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isServer(@Nullable McLogicalSide side) {
        return side == null || side.isServer();
    }

    // --------Forge Energy 能力使用的数据换算 --------

    @NeedHumanReview
    @PureAiGenerated
    public static int getEnergyStored(ItemStack stack) {
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        EnergyWeaponData data = dataOf(gun);
        if (gun == null || data == null) {
            return 0;
        }
        long frontend = (long) data.getEnergyPerShot() * gun.getTotalAmmo();
        long backend = (long) data.getEnergyPerShot() * gun.getDummyAmmoAmount();
        int remainder = 0;
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            remainder = Math.max(0, tag.getInt(EnergyWeaponData.NBT_ENERGY_STORED));
        }
        long total = frontend + backend + remainder;
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, total));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getMaxEnergyStored(ItemStack stack) {
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        EnergyWeaponData data = dataOf(gun);
        if (gun == null || data == null) {
            return 0;
        }
        long total = (long) data.getEnergyPerShot() * gun.getTotalMagazineSize();
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, total));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int receiveEnergy(ItemStack stack, int maxReceive, boolean simulate) {
        if (maxReceive <= 0) {
            return 0;
        }
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        EnergyWeaponData data = dataOf(gun);
        if (gun == null || data == null) {
            return 0;
        }
        int chargePower = data.getChargePower();
        if (chargePower <= 0) {
            return 0;
        }
        int stored = getEnergyStored(stack);
        int maxStored = getMaxEnergyStored(stack);
        long received = Math.min((long) maxStored - stored, Math.min(chargePower, maxReceive));
        if (received <= 0) {
            return 0;
        }
        if (!simulate) {
            setEnergyStored(gun, data, (int) Math.min(Integer.MAX_VALUE, stored + received));
        }
        return (int) Math.min(Integer.MAX_VALUE, received);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setEnergyStored(GunInfo gun, EnergyWeaponData data, int value) {
        ItemStack stack = gun.gunStack();
        int clamped = Math.max(0, value);
        int perShot = data.getEnergyPerShot();
        long totalAmmoLong = clamped / perShot;
        int totalAmmo = (int) Math.min(Integer.MAX_VALUE, totalAmmoLong);
        int remainder = (int) (clamped - (long) totalAmmo * perShot);

        boolean needsReload = canEnergyWeaponReload(data, gun.gunItem(), stack);
        if (needsReload || totalAmmo == 0) {
            gun.gunItem().setMagAmmoCount(stack, 0);
            gun.gunItem().setBarrelAmmoCount(stack, 0);
            setDummyAmmo(gun.gunItem(), stack, totalAmmo);
        } else {
            BoltType boltType = gun.index().getGunData().getBoltType();
            boolean hasBarrel = boltType != null && boltType.useBarrelAmmo();
            if (hasBarrel) {
                gun.gunItem().setBarrelAmmoCount(stack, 1);
            }
            int totalExcludeBarrel = Math.max(0, totalAmmo - (hasBarrel ? 1 : 0));
            int magSize = gun.gunItem().getMagAmmoLimit(stack);
            int magAmmo = Math.min(totalExcludeBarrel, magSize);
            int batteryAmmo = Math.max(totalExcludeBarrel - magAmmo, 0);
            gun.gunItem().setMagAmmoCount(stack, magAmmo);
            setDummyAmmo(gun.gunItem(), stack, batteryAmmo);
        }
        stack.getOrCreateTag().putInt(EnergyWeaponData.NBT_ENERGY_STORED, remainder);
    }
}
