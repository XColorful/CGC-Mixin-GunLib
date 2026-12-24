package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageCancelReload;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageRefreshGunCache;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageVariantAmmoCount;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageVariantSwitched;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.IPojoItem;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import dev.xcolorful.customgun.core.api.item.pojo.IPojoItemGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static dev.xcolorful.cgcmixin.gunlib.core.feature.variant.ChangeGunIdOption.INTERRUPTS_RELOADING;
import static dev.xcolorful.cgcmixin.gunlib.core.feature.variant.ChangeGunIdOption.PRESERVE_DISPLAY_LOCATION;
import static dev.xcolorful.cgcmixin.gunlib.core.feature.variant.ChangeGunIdOption.UNLOAD_BULLETS;

/**
 * F08 武器变体运行时：部位 / 弹种 / 开火模式变体切换、弹药状态保存与网络同步
 * <p>
 * 对应上游 {@code AmmoVariantSystem}；CGC 适配版用 {@link Gunsmith} / {@link IGun} 的
 * {@code GunDataAccessor}、{@code IGunAmmoDataAccess}、{@code IGunStateAccess} 读写枪械状态，
 * 不直接操作 CGC 内部 NBT 结构。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "NBT 键：gunsmithlib:selected_part（当前部位名）、gunsmithlib:ammo_variant_storage（各部位状态）",
        "枪械 ID 使用 IGunDataAccess#setGunLocation / getGunLocation 写入与查询，不绕过 CGC 物品数据访问接口",
        "未做运行时验证：切换期间的换弹打断、物品栏同步、客户端动画触发与物品同步时序待游戏内测试"
})
public final class AmmoVariantSystem {

    public static final String PDK_SELECTED_PART = "gunsmithlib:selected_part";
    public static final int MAX_DISPLAYED_AMMO_SCANNED = 19999;

    private static final String MSG_EMPTY_PART = "gunsmithlib.message.variant.empty_part";
    private static final String MSG_EMPTY_VARIANT = "gunsmithlib.message.variant.empty_variant";

    private AmmoVariantSystem() {
    }

    // --------部位查询与保存--------

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunAmmoVariantSet.Part> getCurrentPart(ItemStack gun) {
        CompoundTag tag = gun.getTag();
        if (tag != null && tag.contains(PDK_SELECTED_PART)) {
            String name = tag.getString(PDK_SELECTED_PART);
            return GunAmmoVariantSet.of(gun).map(set -> set.partByName().get(name));
        }
        GunInfo gunInfo = Gunsmith.getGunInfo(gun).orElse(null);
        if (gunInfo == null) {
            return Optional.empty();
        }
        ResourceLocation gunId = gunInfo.gunId();
        return GunAmmoVariantSet.of(gun)
                .stream()
                .map(GunAmmoVariantSet::parts)
                .flatMap(List::stream)
                .filter(part -> part.variants().stream()
                        .map(GunAmmoVariantSet.Variant::getGunIds)
                        .flatMap(java.util.Collection::stream)
                        .anyMatch(gunId::equals))
                .findFirst()
                .or(() -> getDefaultPart(gunInfo));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunAmmoVariantSet.Part> getDefaultPart(GunInfo gun) {
        return GunAmmoVariantSet.of(gun)
                .filter(set -> !set.parts().isEmpty())
                .map(set -> set.parts().get(0));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setCurrentPart(ItemStack gun, GunAmmoVariantSet.Part part) {
        gun.getOrCreateTag().putString(PDK_SELECTED_PART, part.name());
    }

    // --------切换部位--------

    @NeedHumanReview
    @PureAiGenerated
    public static void handleSwitchNextPart(ServerPlayer player) {
        Gunsmith.getGunInfo(player.getMainHandItem())
                .ifPresent(gun -> switchToNextPart(gun, player));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void switchToNextPart(GunInfo gunBefore, @Nullable LivingEntity user) {
        Objects.requireNonNull(gunBefore);
        ItemStack gunStack = gunBefore.gunStack();
        int prevAmmo = gunBefore.gunItem().getMagAmmoCount(gunStack);
        boolean prevBarrel = gunBefore.gunItem().hasBarrelAmmo(gunStack);

        if (user != null && user.level().isClientSide()) {
            return;
        }

        GunAmmoVariantSet variantSet = GunAmmoVariantSet.of(gunBefore).orElse(null);
        if (variantSet == null) {
            return;
        }
        GunAmmoVariantSet.Part currentPart = getCurrentPart(gunStack).orElse(null);
        if (currentPart == null) {
            return;
        }
        GunAmmoVariantSet.Part nextPart = nextPart(variantSet, currentPart);
        if (nextPart == null || nextPart.variants().isEmpty()) {
            if (user != null) {
                user.sendSystemMessage(Component.translatable(MSG_EMPTY_PART, nextPart != null ? nextPart.name() : ""));
            }
            return;
        }

        AmmoVariantStorage updatedStorage = storeAndUpdateAmmoVariantData(gunBefore, currentPart);
        AmmoVariantStorage.OfSinglePart nextPartData = updatedStorage.byPartStorage().get(nextPart.name());
        FireModeType fireMode = nextPartData != null && nextPartData.fireMode() != FireModeType.DEFAULT
                ? nextPartData.fireMode()
                : getDefaultFireMode(nextPart);
        int nextVariantIndex = nextPartData == null
                ? 0
                : Math.floorMod(nextPartData.selectedVariant(), nextPart.variants().size());
        GunAmmoVariantSet.Variant nextVariant = nextPart.variants().get(nextVariantIndex);
        ResourceLocation nextGunId = nextVariant.getGunIdOrFallback(fireMode).orElse(null);
        if (nextGunId == null) {
            if (user != null) {
                user.sendSystemMessage(Component.translatable(MSG_EMPTY_PART, nextPart.name()));
            }
            return;
        }

        if (setGunId(gunBefore, nextGunId, user, INTERRUPTS_RELOADING)) {
            Gunsmith.getGunInfo(gunStack).ifPresent(gunAfter -> restoreGunStateFromStorage(gunAfter, nextPartData));
            setCurrentPart(gunStack, nextPart);
            if (user instanceof ServerPlayer serverPlayer) {
                SendUtils.sendMessageToPlayer(serverPlayer, new S2CMessageVariantSwitched(
                        false, false, nextGunId, gunBefore.gunId(), prevAmmo, prevBarrel));
                serverPlayer.inventoryMenu.broadcastChanges();
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable GunAmmoVariantSet.Part nextPart(GunAmmoVariantSet set,
                                                             GunAmmoVariantSet.Part current) {
        List<GunAmmoVariantSet.Part> parts = set.parts();
        if (parts.isEmpty()) {
            return null;
        }
        int currentIndex = set.getPartIndex(current);
        return parts.get(Math.floorMod(currentIndex + 1, parts.size()));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static FireModeType getDefaultFireMode(GunAmmoVariantSet.Part part) {
        List<GunAmmoVariantSet.Variant> variants = part.variants();
        if (variants.isEmpty()) {
            return FireModeType.DEFAULT;
        }
        ResourceLocation firstGunId = variants.get(0).getGunIds().stream().findFirst().orElse(null);
        if (firstGunId == null) {
            return FireModeType.DEFAULT;
        }
        GunIndexInstance index = ResourceApi.getGunIndexInstance(firstGunId);
        if (index == null) {
            return FireModeType.DEFAULT;
        }
        return index.getGunData().getFireModeTypes().stream().findFirst().orElse(FireModeType.DEFAULT);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static AmmoVariantStorage storeAndUpdateAmmoVariantData(GunInfo gun,
                                                                      GunAmmoVariantSet.Part currentPart) {
        int currentVariantIndex = Math.max(0,
                currentPart.gunIdToIndex().getOrDefault(gun.gunId(), 0));
        int storedAmmo = gun.getTotalAmmo();
        AmmoVariantStorage.OfSinglePart currentPartData =
                new AmmoVariantStorage.OfSinglePart(currentVariantIndex, storedAmmo, gun.getFireMode());
        AmmoVariantStorage oldStorage = AmmoVariantStorage.of(gun.gunStack());
        Map<String, AmmoVariantStorage.OfSinglePart> updated = new LinkedHashMap<>(oldStorage.byPartStorage());
        updated.put(currentPart.name(), currentPartData);
        AmmoVariantStorage newStorage = new AmmoVariantStorage(Collections.unmodifiableMap(updated));
        AmmoVariantStorage.set(gun.gunStack(), newStorage);
        return newStorage;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void restoreGunStateFromStorage(GunInfo gun,
                                                   @Nullable AmmoVariantStorage.OfSinglePart partData) {
        gun.setTotalAmmo(partData == null ? 0 : partData.storedAmmo());
    }

    // --------切换弹种 / 模式变体--------

    @NeedHumanReview
    @PureAiGenerated
    public static List<ResourceLocation> getAvailableVariants(ItemStack gunStack) {
        GunInfo gun = Gunsmith.getGunInfo(gunStack).orElse(null);
        if (gun == null) {
            return Collections.emptyList();
        }
        GunAmmoVariantSet.Part part = getCurrentPart(gunStack).orElse(null);
        if (part == null) {
            return Collections.emptyList();
        }
        FireModeType currentFireMode = gun.getFireMode();
        List<ResourceLocation> result = new ArrayList<>(part.variants().size());
        for (GunAmmoVariantSet.Variant variant : part.variants()) {
            result.add(variant.getGunIdOrFallback(currentFireMode).orElse(ResourceTag.NULL_LOCATION));
        }
        return Collections.unmodifiableList(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handleSelectVariant(ServerPlayer player, int index) {
        Gunsmith.getGunInfo(player.getMainHandItem())
                .ifPresent(gun -> switchToVariant(gun, index, player));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void switchToVariant(GunInfo gunBefore, int index, @Nullable LivingEntity user) {
        Objects.requireNonNull(gunBefore);
        ItemStack gunStack = gunBefore.gunStack();
        int prevAmmo = gunBefore.gunItem().getMagAmmoCount(gunStack);
        boolean prevBarrel = gunBefore.gunItem().hasBarrelAmmo(gunStack);

        if (user != null && user.level().isClientSide()) {
            return;
        }

        GunAmmoVariantSet.Part part = getCurrentPart(gunStack).orElse(null);
        if (part == null || part.variants().isEmpty()) {
            return;
        }
        GunAmmoVariantSet.Variant newVariant =
                part.variants().get(Math.floorMod(index, part.variants().size()));
        ResourceLocation newGunId = newVariant.getGunIdOrFallback(gunBefore.getFireMode()).orElse(null);
        if (newGunId == null) {
            if (user != null) {
                user.sendSystemMessage(Component.translatable(MSG_EMPTY_VARIANT, index));
            }
            return;
        }

        ResourceLocation ammoBefore = gunBefore.index().getGunData().getAmmoLocation();
        GunIndexInstance newIndex = ResourceApi.getGunIndexInstance(newGunId);
        ResourceLocation ammoAfter = newIndex != null ? newIndex.getGunData().getAmmoLocation() : null;
        boolean isSameAmmo = Objects.equals(ammoBefore, ammoAfter);
        ChangeGunIdOption[] options = isSameAmmo
                ? new ChangeGunIdOption[0]
                : new ChangeGunIdOption[]{INTERRUPTS_RELOADING, UNLOAD_BULLETS};

        if (setGunId(gunBefore, newGunId, user, options)) {
            if (user instanceof ServerPlayer serverPlayer) {
                SendUtils.sendMessageToPlayer(serverPlayer, new S2CMessageVariantSwitched(
                        true, !isSameAmmo, newGunId, gunBefore.gunId(), prevAmmo, prevBarrel));
                serverPlayer.inventoryMenu.broadcastChanges();
            }
        }
    }

    // --------开火模式变体替换--------

    @NeedHumanReview
    @PureAiGenerated
    public static void onFireModeSelect(ItemStack gunStack, IGun gunInterface, @Nullable LivingEntity user) {
        if (user != null && user.level().isClientSide()) {
            return;
        }
        GunInfo gun = Gunsmith.getGunInfo(gunStack).orElse(null);
        if (gun == null) {
            return;
        }
        GunAmmoVariantSet.Part curPart = getCurrentPart(gunStack).orElse(null);
        if (curPart == null) {
            return;
        }
        if (curPart.getVariantFromGunId(gun.gunId()) instanceof GunAmmoVariantSet.FireModeInvariantVariant) {
            return;
        }
        refreshVariant(gun, user);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void refreshVariant(GunInfo gunBefore, @Nullable LivingEntity user) {
        GunAmmoVariantSet.Part curPart = getCurrentPart(gunBefore.gunStack()).orElse(null);
        if (curPart == null || curPart.variants().isEmpty()) {
            return;
        }
        int nextIndex = Math.floorMod(
                curPart.gunIdToIndex().getOrDefault(gunBefore.gunId(), 0),
                curPart.variants().size());
        switchToVariant(gunBefore, nextIndex, user);
    }

    // --------修改枪械 ID--------

    @NeedHumanReview
    @PureAiGenerated
    public static boolean setGunId(GunInfo gunBefore, ResourceLocation gunIdAfter,
                                   @Nullable LivingEntity user, ChangeGunIdOption... options) {
        Objects.requireNonNull(gunBefore);
        Objects.requireNonNull(gunIdAfter);
        if (user != null && user.level().isClientSide()) {
            return false;
        }
        if (Objects.equals(gunBefore.gunId(), gunIdAfter)) {
            return false;
        }

        ItemStack stack = gunBefore.gunStack();
        ResourceLocation previousDisplayLocation = gunBefore.gunItem().getGunDisplayLocation(stack);

        if (options != null) {
            for (ChangeGunIdOption option : options) {
                if (option == INTERRUPTS_RELOADING && user != null) {
                    interruptReload(user);
                }
                if (option == UNLOAD_BULLETS && user instanceof Player player) {
                    dropAllAmmoIncludingBarrel(gunBefore, player);
                }
            }
        }

        gunBefore.gunItem().setGunLocation(stack, gunIdAfter);
        GunInfo gunAfter = Gunsmith.getGunInfo(stack).orElse(null);
        if (gunAfter == null) {
            gunBefore.gunItem().setGunLocation(stack, gunBefore.gunId());
            return false;
        }

        if (options != null) {
            for (ChangeGunIdOption option : options) {
                if (option == PRESERVE_DISPLAY_LOCATION) {
                    gunBefore.gunItem().setGunDisplayLocation(stack, previousDisplayLocation);
                }
            }
        }

        if (user != null) {
            ShooterGunModifierManager.postChangeEvent(user, stack);
            SendUtils.sendMessageToNearbyPlayersAndSelf(user,
                    new S2CMessageRefreshGunCache(user.getId(), gunIdAfter));
            if (user instanceof ServerPlayer serverPlayer) {
                serverPlayer.inventoryMenu.broadcastChanges();
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void interruptReload(LivingEntity user) {
        ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(user);
        shooter.cgc$cancelReload();
        // CGC 默认 interruptReload 为空实现，这里直接重置换弹计时以避免新枪 ID 被旧换弹流程续上
        ShooterProperty shooterProperty = shooter.cgc$getShooterProperty();
        shooterProperty.reloadTimestamp = -1L;
        shooterProperty.reloadStateType = ReloadState.StateType.NOT_RELOADING;
        if (user instanceof ServerPlayer serverPlayer) {
            SendUtils.sendMessageToPlayer(serverPlayer, new S2CMessageCancelReload());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void dropAllAmmoIncludingBarrel(GunInfo gunBefore, Player player) {
        ItemStack stack = gunBefore.gunStack();
        if (gunBefore.gunItem().hasBarrelAmmo(stack)) {
            gunBefore.gunItem().setBarrelAmmoCount(stack, 0);
            gunBefore.gunItem().setMagAmmoCount(stack,
                    gunBefore.gunItem().getMagAmmoCount(stack) + 1);
        }
        gunBefore.gunItem().unloadAmmo(player, stack);
        gunBefore.setTotalAmmo(0);
    }

    // --------客户端轮盘辅助：背包弹药查询--------

    @NeedHumanReview
    @PureAiGenerated
    public static void handleAmmoQuery(ServerPlayer player, ResourceLocation gunId, int slot) {
        if (gunId == null || slot < 0) {
            return;
        }
        GunInfo gun = Gunsmith.getGunInfo(Gunsmith.createGunItemFromId(gunId)).orElse(null);
        if (gun == null) {
            return;
        }
        int count = scanBackpackAmmo(player, gun);
        SendUtils.sendMessageToPlayer(player, new S2CMessageVariantAmmoCount(slot, count));
    }

    /**
     * 扫描玩家当前背包可用的匹配弹药数；无限供弹或达到显示上限时返回 {@link Integer#MAX_VALUE}
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int scanBackpackAmmo(Player player, GunInfo gun) {
        ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        if (shooter.cgc$hasInfiniteAmmoFeed()) {
            return Integer.MAX_VALUE;
        }
        if (gun.gunItem().useDummyAmmo(gun.gunStack())) {
            int dummyCount = gun.gunItem().getDummyAmmoCount(gun.gunStack());
            return dummyCount >= MAX_DISPLAYED_AMMO_SCANNED ? Integer.MAX_VALUE : dummyCount;
        }
        int count = gun.gunItem().getInventoryAmmoCount(player, gun.gunStack());
        return count >= MAX_DISPLAYED_AMMO_SCANNED ? Integer.MAX_VALUE : count;
    }

    // --------渲染连续性判定--------

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasVariantConnection(ItemStack a, ItemStack b) {
        GunInfo gunA = Gunsmith.getGunInfo(a).orElse(null);
        GunInfo gunB = Gunsmith.getGunInfo(b).orElse(null);
        if (gunA == null || gunB == null) {
            return false;
        }
        GunAmmoVariantSet setA = GunAmmoVariantSet.of(gunA).orElse(null);
        GunAmmoVariantSet setB = GunAmmoVariantSet.of(gunB).orElse(null);
        return setA != null && setA == setB;
    }

    /**
     * 复刻 CGC {@code IAnimationItem#switchItemNeedReset} 的默认实现；
     * 用于 {@code GunItemMixin} 在变体同集合时跳过重置、其余情况保持原逻辑
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean defaultSwitchItemNeedReset(ItemStack oldItem, ItemStack newItem) {
        if (oldItem.isEmpty() || newItem.isEmpty()) {
            return oldItem.isEmpty() != newItem.isEmpty();
        }
        IPojoItem pojoItem1 = IPojoItemGetter.fromItemStack(oldItem);
        IPojoItem pojoItem2 = IPojoItemGetter.fromItemStack(newItem);
        if (pojoItem1 != null && pojoItem2 != null) {
            return !pojoItem1.getPojoLocation(oldItem).equals(pojoItem2.getPojoLocation(newItem))
                    || !pojoItem1.getPojoDisplayLocation(oldItem).equals(pojoItem2.getPojoDisplayLocation(newItem));
        }
        return !ItemStack.matches(oldItem, newItem);
    }
}
