package dev.xcolorful.cgcmixin.gunlib.core.feature.attribute;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.attribute.GunAttributes;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.MagazineCategory;
import dev.xcolorful.customgun.core.api.item.gun.GunDataAccessor;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.AttachmentData;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * 枪械属性求值工具：把枪械面板基础值与实体 / 物品上的属性修饰器合并
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "以指定 base 代替 AttributeInstance 基础值求值，避免临时改写可同步属性的 base 引发额外同步",
        "弹匣容量沿用 GunsmithLib 语义：只在物品属性上生效，背包直读供弹时忽略"
})
public final class GunAttributeMath {

    private GunAttributeMath() {
    }

    /**
     * 使用指定基础值与实体属性修饰器（装备、药水效果等）计算属性值
     */
    @NeedHumanReview
    @PureAiGenerated
    public static double evaluateWithBase(LivingEntity entity, Attribute attribute, double base) {
        @Nullable AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) {
            return attribute.sanitizeValue(base);
        }
        return evaluate(attribute, base, instance.getModifiers());
    }

    /**
     * 使用指定基础值与物品自身的属性修饰器（枪械 + 配件合并后的 MainHand 修饰器）计算属性值
     */
    @NeedHumanReview
    @PureAiGenerated
    public static double evaluateItemAttribute(ItemStack item, Attribute attribute, double base) {
        Collection<AttributeModifier> modifiers = item.getAttributeModifiers(EquipmentSlot.MAINHAND).get(attribute);
        return evaluate(attribute, base, modifiers);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double evaluate(Attribute attribute, double base, Collection<AttributeModifier> modifiers) {
        double addition = base;
        double multiplyBase = 0.0D;
        double multiplyTotal = 1.0D;
        for (AttributeModifier modifier : modifiers) {
            switch (modifier.getOperation()) {
                case ADDITION -> addition += modifier.getAmount();
                case MULTIPLY_BASE -> multiplyBase += modifier.getAmount();
                case MULTIPLY_TOTAL -> multiplyTotal *= 1.0D + modifier.getAmount();
            }
        }
        double value = addition + addition * multiplyBase;
        value *= multiplyTotal;
        return attribute.sanitizeValue(value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getReloadSpeedMultiplier(LivingEntity shooter) {
        return evaluateWithBase(shooter, GunAttributes.RELOAD_SPEED.get(), 1.0D);
    }

    /**
     * {@code GunDataAccessor#getMagAmmoLimit} 的属性版本：先取 CGC 原版弹匣容量，再应用 {@code gunsmithlib:ammo_capacity}
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int computeMagAmmoLimit(IGun gun, ItemStack gunItem) {
        int base = computeBaseMagAmmoLimit(gun, gunItem);
        if (gunItem.getItem() instanceof GunDataAccessor accessor && accessor.useInventoryAmmo(gunItem)) {
            return base;
        }
        double evaluated = evaluateItemAttribute(gunItem, GunAttributes.AMMO_CAPACITY.get(), base);
        long rounded = Math.round(evaluated);
        if (rounded <= 0L) {
            return 0;
        }
        return (int) Math.min(rounded, Integer.MAX_VALUE);
    }

    /**
     * 与 CGC 7.3.0 之前 {@code GunDataAccessor#getMagAmmoLimit} 相同的原版容量计算（保持版本耦合点集中）
     */
    @NeedHumanReview
    @PureAiGenerated(comments = {"复制自 CGC core GunDataAccessor#getMagAmmoLimit，CGC 调整弹匣容量来源时需同步"})
    private static int computeBaseMagAmmoLimit(IGun gun, ItemStack gunItem) {
        var gunLocation = gun.getGunLocation(gunItem);
        @Nullable GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(gunLocation);
        if (gunIndexInstance == null) {
            return 0;
        }
        GunData gunData = gunIndexInstance.getGunData();
        MagazineCategory magazineCategory = MagazineCategory.NONE;
        var attachmentLocation = gun.getAttachmentLocation(gunItem, AttachmentCategory.MAGAZINE);
        @Nullable AttachmentIndexInstance attachmentIndexInstance = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
        if (attachmentIndexInstance != null) {
            AttachmentData attachmentData = attachmentIndexInstance.getAttachmentData();
            magazineCategory = attachmentData.getMagazineCategory();
        }
        if (magazineCategory == null || magazineCategory == MagazineCategory.NONE) {
            return gunData.getDefaultMagSize();
        }
        int[] extendedMagAmmoSize = gunData.getExtendedMagAmmoSize();
        int index = magazineCategory.getIndex() - 1;
        if (index < 0 || index >= extendedMagAmmoSize.length) {
            return 0;
        }
        return extendedMagAmmoSize[index];
    }
}
