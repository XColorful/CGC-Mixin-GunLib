package dev.xcolorful.cgcmixin.gunlib.core.feature.energy;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.GunEnergyStorage;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.EnergyWeaponV2Data;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * F10 新版电池的 NBT 存储实现（{@code gunsmithlib:energy_v2_stored}，long）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 EnergyWeaponV2System.CapProvider 的 long 存储部分",
        "充放电上限每次读取 EnergyWeaponV2Data（含动态属性回调）；shooter 传 null 与上游能力路径一致",
        "未做运行时验证：能力挂接、动态属性回调与长整型能量读写待游戏内测试"
})
public final class EnergyWeaponV2Storage implements GunEnergyStorage {

    private final ItemStack stack;
    private final EnergyWeaponV2Data config;

    public EnergyWeaponV2Storage(ItemStack stack, EnergyWeaponV2Data config) {
        this.stack = stack;
        this.config = config;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long getEnergyStoredL() {
        CompoundTag tag = this.stack.getTag();
        return tag != null ? Math.max(0L, tag.getLong(EnergyWeaponV2Data.NBT_ENERGY_V2_STORED)) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void setEnergyStoredL(long value) {
        this.stack.getOrCreateTag().putLong(EnergyWeaponV2Data.NBT_ENERGY_V2_STORED, Math.max(0L, value));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long getMaxEnergyStoredL() {
        return safeCapacity();
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getMaxReceive() {
        return Math.max(0L, this.config.getMaxInputSpeed(this.stack, null));
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getMaxExtract() {
        return Math.max(0L, this.config.getMaxOutputSpeed(this.stack, null));
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean canReceive() {
        return this.getMaxReceive() > 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean canExtract() {
        return this.getMaxExtract() > 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long extractEnergyL(long maxExtract, boolean simulate) {
        return extractEnergyL(maxExtract, simulate, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long receiveEnergyL(long maxReceive, boolean simulate) {
        return receiveEnergyL(maxReceive, simulate, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long privilegedExtractEnergyL(long maxExtract, boolean simulate) {
        return extractEnergyL(maxExtract, simulate, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long privilegedReceiveEnergyL(long maxReceive, boolean simulate) {
        return receiveEnergyL(maxReceive, simulate, true);
    }

    private long extractEnergyL(long wantedAmount, boolean simulate, boolean privileged) {
        if (wantedAmount <= 0L) {
            return 0L;
        }
        long maxExtract = privileged ? Long.MAX_VALUE : this.getMaxExtract();
        if (maxExtract <= 0L) {
            return 0L;
        }
        long energy = this.getEnergyStoredL();
        long extracted = Math.min(energy, Math.min(maxExtract, wantedAmount));
        if (extracted <= 0L) {
            return 0L;
        }
        if (!simulate) {
            this.setEnergyStoredL(energy - extracted);
        }
        return extracted;
    }

    private long receiveEnergyL(long givenAmount, boolean simulate, boolean privileged) {
        if (givenAmount <= 0L) {
            return 0L;
        }
        long maxReceive = privileged ? Long.MAX_VALUE : this.getMaxReceive();
        if (maxReceive <= 0L) {
            return 0L;
        }
        long capacity = this.safeCapacity();
        long energy = this.getEnergyStoredL();
        if (energy >= capacity) {
            return 0L;
        }
        long space = capacity - energy;
        long received = Math.min(space, Math.min(maxReceive, givenAmount));
        if (received <= 0L) {
            return 0L;
        }
        if (!simulate) {
            this.setEnergyStoredL(energy + received);
        }
        return received;
    }

    private long safeCapacity() {
        return Math.max(0L, this.config.getCapacity(this.stack, null));
    }
}
