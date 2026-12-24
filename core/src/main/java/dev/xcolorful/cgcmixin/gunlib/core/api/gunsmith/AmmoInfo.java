package dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.resource.instance.data.AmmoIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * 弹药物品查询结果
 *
 * @see Gunsmith#getAmmoInfo(ItemStack)
 */
@NeedHumanReview
@PureAiGenerated
public record AmmoInfo(
        ItemStack ammoItem,
        IAmmo iAmmo,
        ResourceLocation ammoLocation,
        AmmoIndexInstance index
) {

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<AmmoInfo> of(ItemStack ammo) {
        return Gunsmith.getAmmoInfo(ammo);
    }
}
