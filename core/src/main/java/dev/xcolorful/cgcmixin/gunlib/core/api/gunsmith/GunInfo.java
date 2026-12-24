package dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 枪械物品查询结果
 *
 * @see Gunsmith#getGunInfo(ItemStack)
 */
@NeedHumanReview
@PureAiGenerated
public record GunInfo(
        ItemStack gunStack,
        IGun gunItem,
        ResourceLocation gunId,
        GunIndexInstance index
) {

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunInfo> of(ItemStack gun) {
        return Gunsmith.getGunInfo(gun);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getTotalAmmo() {
        int mag = this.gunItem.getMagAmmoCount(this.gunStack);
        int barrel = this.index.getGunData().getBoltType().useBarrelAmmo()
                && this.gunItem.hasBarrelAmmo(this.gunStack) ? 1 : 0;
        return mag + barrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getTotalMagazineSize() {
        int mag = this.gunItem.getMagAmmoLimit(this.gunStack);
        int barrel = this.index.getGunData().getBoltType().useBarrelAmmo() ? 1 : 0;
        return mag + barrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setTotalAmmo(int value) {
        if (!this.index.getGunData().getBoltType().useBarrelAmmo()) {
            this.gunItem.setMagAmmoCount(this.gunStack, value);
        } else if (value > 0) {
            this.gunItem.setBarrelAmmoCount(this.gunStack, 1);
            this.gunItem.setMagAmmoCount(this.gunStack, value - 1);
        } else {
            this.gunItem.setBarrelAmmoCount(this.gunStack, 0);
            this.gunItem.setMagAmmoCount(this.gunStack, 0);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getDummyAmmoAmount() {
        return this.gunItem.getDummyAmmoCount(this.gunStack);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setDummyAmmoAmount(int amount) {
        this.gunItem.setDummyAmmoCount(this.gunStack, amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void addDummyAmmoAmount(int amount) {
        this.gunItem.addDummyAmmoCount(this.gunStack, amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    public FireModeType getFireMode() {
        return this.gunItem.getFireModeType(this.gunStack);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setFireMode(@Nullable FireModeType fireModeType) {
        if (fireModeType != null) {
            this.gunItem.setFireModeType(this.gunStack, fireModeType);
        }
    }
}
