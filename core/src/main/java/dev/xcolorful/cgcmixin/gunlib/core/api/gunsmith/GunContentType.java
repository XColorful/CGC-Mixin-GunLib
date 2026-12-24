package dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * CGC 枪械内容类型（枪械 / 弹药 / 配件）内容 ID 读写与按 ID 构造物品
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应 GunsmithLib TaCZContentType；内容 ID 读写复用 CGC IGun / IAmmo / IAttachment 数据接口，空 ID 判定使用 CGC ResourceTag.NULL_LOCATION"})
public enum GunContentType {
    GUN,
    AMMO,
    ATTACHMENT;

    @NeedHumanReview
    @PureAiGenerated
    public Optional<ResourceLocation> getId(ItemStack stack) {
        ResourceLocation id = switch (this) {
            case GUN -> {
                IGun gun = IGunGetter.fromItemStack(stack);
                yield gun != null ? gun.getGunLocation(stack) : null;
            }
            case AMMO -> {
                IAmmo ammo = IAmmoGetter.fromItemStack(stack);
                yield ammo != null ? ammo.getAmmoLocation(stack) : null;
            }
            case ATTACHMENT -> {
                IAttachment attachment = IAttachmentGetter.fromItemStack(stack);
                yield attachment != null ? attachment.getAttachmentLocation(stack) : null;
            }
        };
        return id == null || ResourceTag.NULL_LOCATION.equals(id) ? Optional.empty() : Optional.of(id);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setId(ItemStack stack, ResourceLocation value) {
        switch (this) {
            case GUN -> {
                IGun gun = IGunGetter.fromItemStack(stack);
                if (gun != null) {
                    gun.setGunLocation(stack, value);
                }
            }
            case AMMO -> {
                IAmmo ammo = IAmmoGetter.fromItemStack(stack);
                if (ammo != null) {
                    ammo.setAmmoLocation(stack, value);
                }
            }
            case ATTACHMENT -> {
                IAttachment attachment = IAttachmentGetter.fromItemStack(stack);
                if (attachment != null) {
                    attachment.setAttachmentLocation(stack, value);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public ItemStack createWithId(ResourceLocation id) {
        return switch (this) {
            case GUN -> createGunItem(id);
            case AMMO -> Gunsmith.createAmmoItemFromId(id);
            case ATTACHMENT -> Gunsmith.createAttachmentItemFromId(id);
        };
    }

    /**
     * 枪械设置内容 ID 后按目标枪械数据初始化默认开火模式；非枪械类型无操作
     */
    @NeedHumanReview
    @PureAiGenerated
    public void initDefaultFireMode(ItemStack stack, ResourceLocation contentId) {
        if (this != GUN) {
            return;
        }
        GunIndexInstance index = ResourceApi.getGunIndexInstance(contentId);
        IGun gun = IGunGetter.fromItemStack(stack);
        if (index == null || gun == null) {
            return;
        }
        List<FireModeType> fireModes = index.getGunData().getFireModeTypes();
        if (!fireModes.isEmpty()) {
            gun.setFireModeType(stack, fireModes.get(0));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunContentType> of(ItemStack stack) {
        for (GunContentType type : values()) {
            if (type.getId(stack).isPresent()) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ItemStack createGunItem(ResourceLocation id) {
        ItemStack stack = Gunsmith.createGunItemFromId(id);
        GUN.initDefaultFireMode(stack, id);
        return stack;
    }
}
