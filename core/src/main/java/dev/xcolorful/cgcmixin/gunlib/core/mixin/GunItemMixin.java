package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeMath;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.item.gun.GunItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 将 {@code gunsmithlib:ammo_capacity} 物品属性接入 {@code GunItem#getMagAmmoLimit}
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "Mixin 0.8 不支持在接口默认方法上注入，因此在 GunItem 上覆写 GunDataAccessor#getMagAmmoLimit",
        "基础容量与原版 GunDataAccessor#getMagAmmoLimit 保持一致，见 GunAttributeMath#computeBaseMagAmmoLimit"
})
@Mixin(value = GunItem.class, remap = false)
public abstract class GunItemMixin {

    @NeedHumanReview
    @PureAiGenerated
    public int getMagAmmoLimit(ItemStack gunItem) {
        return GunAttributeMath.computeMagAmmoLimit((IGun) (Object) this, gunItem);
    }
}
