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
        ItemStack gunItem,
        IGun iGun,
        ResourceLocation gunLocation,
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
        int mag = this.iGun.getMagAmmoCount(this.gunItem);
        int barrel = this.index.getGunData().getBoltType().useBarrelAmmo()
                && this.iGun.hasBarrelAmmo(this.gunItem) ? 1 : 0;
        return mag + barrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getTotalMagazineSize() {
        int mag = this.iGun.getMagAmmoLimit(this.gunItem);
        int barrel = this.index.getGunData().getBoltType().useBarrelAmmo() ? 1 : 0;
        return mag + barrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setTotalAmmo(int value) {
        if (!this.index.getGunData().getBoltType().useBarrelAmmo()) {
            this.iGun.setMagAmmoCount(this.gunItem, value);
        } else if (value > 0) {
            this.iGun.setBarrelAmmoCount(this.gunItem, 1);
            this.iGun.setMagAmmoCount(this.gunItem, value - 1);
        } else {
            this.iGun.setBarrelAmmoCount(this.gunItem, 0);
            this.iGun.setMagAmmoCount(this.gunItem, 0);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getDummyAmmoAmount() {
        return this.iGun.getDummyAmmoCount(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setDummyAmmoAmount(int amount) {
        this.iGun.setDummyAmmoCount(this.gunItem, amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void addDummyAmmoAmount(int amount) {
        this.iGun.addDummyAmmoCount(this.gunItem, amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    public FireModeType getFireMode() {
        return this.iGun.getFireModeType(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setFireMode(@Nullable FireModeType fireModeType) {
        if (fireModeType != null) {
            this.iGun.setFireModeType(this.gunItem, fireModeType);
        }
    }
}
