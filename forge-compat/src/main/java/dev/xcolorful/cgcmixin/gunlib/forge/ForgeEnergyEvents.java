package dev.xcolorful.cgcmixin.gunlib.forge;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponSystem;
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

    public static final ResourceLocation ENERGY_WEAPON_CAP_ID = Objects.requireNonNull(
            CustomGun.getMcRegistry().createResourceLocation("gunsmithlib:energy_weapon_cap"),
            "Invalid capability id");

    public ForgeEnergyEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        if (!EnergyWeaponSystem.isEnergyWeapon(stack)) {
            return;
        }
        EnergyWeaponCapabilityProvider provider = new EnergyWeaponCapabilityProvider(stack);
        event.addCapability(ENERGY_WEAPON_CAP_ID, provider);
        event.addListener(provider::invalidate);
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
