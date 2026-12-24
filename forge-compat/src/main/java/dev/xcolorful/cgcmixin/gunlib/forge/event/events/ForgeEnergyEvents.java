package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.GunEnergyStorage;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponV2Storage;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponV2System;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * 为带旧版 {@code battery} 配置的枪械物品挂接 Forge Energy {@link IEnergyStorage} 能力
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "仅对 EnergyWeaponSystem#isEnergyWeapon 的枪械挂接（存在 battery_v2 时不挂接旧版能力）",
        "能力键沿用上游 gunsmithlib:energy_weapon_cap；能量值存于枪械 NBT gunsmithlib:energy_stored 与弹药数换算",
        "平台 API 新增：AttachCapabilitiesEvent<ItemStack>、ForgeCapabilities.ENERGY、IEnergyStorage、LazyOptional、ICapabilityProvider"
})
public final class ForgeEnergyEvents {

    public static final ResourceLocation ENERGY_WEAPON_CAP_LOCATION = Objects.requireNonNull(
            CustomGun.getMcRegistry().createResourceLocation("gunsmithlib:energy_weapon_cap"),
            "Invalid capability id");
    public static final ResourceLocation ENERGY_WEAPON_V2_CAP_LOCATION = Objects.requireNonNull(
            CustomGun.getMcRegistry().createResourceLocation("gunsmithlib:energy_weapon_v2_cap"),
            "Invalid capability id");

    public ForgeEnergyEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        EnergyWeaponV2Storage v2Storage = EnergyWeaponV2System.createStorage(stack);
        if (v2Storage != null) {
            EnergyWeaponV2CapabilityProvider provider = new EnergyWeaponV2CapabilityProvider(v2Storage);
            event.addCapability(ENERGY_WEAPON_V2_CAP_LOCATION, provider);
            event.addListener(provider::invalidate);
            return;
        }
        if (!EnergyWeaponSystem.isEnergyWeapon(stack)) {
            return;
        }
        EnergyWeaponCapabilityProvider provider = new EnergyWeaponCapabilityProvider(stack);
        event.addCapability(ENERGY_WEAPON_CAP_LOCATION, provider);
        event.addListener(provider::invalidate);
    }

    /**
     * 新版 battery_v2 的 Forge Energy 能力包装：实现 {@link GunEnergyStorage} 与 Forge {@link IEnergyStorage}
     * <p>
     * Forge 的 int 接口在超出 {@link Integer#MAX_VALUE} 时饱和截断；long 精度请通过 {@link GunEnergyStorage}
     * 的 {@code *L} 方法读取。{@code receiveEnergy}/{@code extractEnergy} 的 int 入参本身不会超过 int 上限。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static final class EnergyWeaponV2CapabilityProvider implements ICapabilityProvider, GunEnergyStorage, IEnergyStorage {

        private final EnergyWeaponV2Storage storage;
        private final LazyOptional<IEnergyStorage> lazyStorage = LazyOptional.of(() -> this);

        public EnergyWeaponV2CapabilityProvider(EnergyWeaponV2Storage storage) {
            this.storage = storage;
        }

        @NeedHumanReview
        @PureAiGenerated
        public void invalidate() {
            this.lazyStorage.invalidate();
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            if (cap != ForgeCapabilities.ENERGY) {
                return LazyOptional.empty();
            }
            return this.lazyStorage.cast();
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public long receiveEnergyL(long maxReceive, boolean simulate) {
            return this.storage.receiveEnergyL(maxReceive, simulate);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public long extractEnergyL(long maxExtract, boolean simulate) {
            return this.storage.extractEnergyL(maxExtract, simulate);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public long getEnergyStoredL() {
            return this.storage.getEnergyStoredL();
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public long getMaxEnergyStoredL() {
            return this.storage.getMaxEnergyStoredL();
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void setEnergyStoredL(long value) {
            this.storage.setEnergyStoredL(value);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public long privilegedReceiveEnergyL(long maxReceive, boolean simulate) {
            return this.storage.privilegedReceiveEnergyL(maxReceive, simulate);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public long privilegedExtractEnergyL(long maxExtract, boolean simulate) {
            return this.storage.privilegedExtractEnergyL(maxExtract, simulate);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return saturate(this.storage.receiveEnergyL(Math.max(0, maxReceive), simulate));
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return saturate(this.storage.extractEnergyL(Math.max(0, maxExtract), simulate));
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int getEnergyStored() {
            return saturate(this.storage.getEnergyStoredL());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int getMaxEnergyStored() {
            return saturate(this.storage.getMaxEnergyStoredL());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean canExtract() {
            return this.storage.canExtract();
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean canReceive() {
            return this.storage.canReceive();
        }

        private static int saturate(long value) {
            return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, value));
        }
    }

    /**
     * 旧版 battery 的 Forge Energy 能力包装：充放电语义委托给 core 的 EnergyWeaponSystem
     */
    @NeedHumanReview
    @PureAiGenerated
    public static final class EnergyWeaponCapabilityProvider implements ICapabilityProvider, IEnergyStorage {

        private final ItemStack stack;
        private final LazyOptional<IEnergyStorage> lazyStorage = LazyOptional.of(() -> this);

        public EnergyWeaponCapabilityProvider(ItemStack stack) {
            this.stack = stack;
        }

        @NeedHumanReview
        @PureAiGenerated
        public void invalidate() {
            this.lazyStorage.invalidate();
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            if (cap != ForgeCapabilities.ENERGY) {
                return LazyOptional.empty();
            }
            return this.lazyStorage.cast();
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return EnergyWeaponSystem.receiveEnergy(this.stack, maxReceive, simulate);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int getEnergyStored() {
            return EnergyWeaponSystem.getEnergyStored(this.stack);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int getMaxEnergyStored() {
            return EnergyWeaponSystem.getMaxEnergyStored(this.stack);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean canExtract() {
            return false;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public boolean canReceive() {
            return true;
        }
    }
}
