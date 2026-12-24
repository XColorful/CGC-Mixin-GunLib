package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.DurabilityData;
import dev.xcolorful.cgcmixin.gunlib.core.feature.durability.DurabilitySystem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让带 {@code durability} 扩展的 CGC 枪械 / 配件进入原版耐久体系：
 * 可损坏、可附魔（经验修补 / 耐久）、支持自定义耐久条颜色与修理材料
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在 Item 上新增 getMaxDamage(ItemStack) / isDamageable(ItemStack) 覆写 Forge IForgeItem 默认实现，避免 core 引入 net.minecraftforge 类型",
        "Item#getMaxDamage() 在 1.20.1 为 final，因此必须走 ItemStack 敏感重载",
        "未做运行时验证：新增方法覆写接口默认方法、物品栏耐久条与附魔 / 铁砧表现待实测"
})
@Mixin(Item.class)
public abstract class ItemDurabilityMixin {

    /**
     * 覆写 Forge {@code IForgeItem#getMaxDamage(ItemStack)} 默认实现
     */
    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("deprecation")
    public int getMaxDamage(ItemStack stack) {
        Item self = (Item) (Object) this;
        if (DurabilitySystem.hasDurabilityCapability(self)) {
            DurabilityData data = DurabilitySystem.of(stack);
            if (data != null) {
                return data.getMaxDurability();
            }
        }
        return self.getMaxDamage();
    }

    /**
     * 覆写 Forge {@code IForgeItem#isDamageable(ItemStack)} 默认实现
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean isDamageable(ItemStack stack) {
        Item self = (Item) (Object) this;
        if (DurabilitySystem.hasDurabilityCapability(self)) {
            return DurabilitySystem.of(stack) != null;
        }
        return self.canBeDepleted();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "canBeDepleted", at = @At("HEAD"), cancellable = true)
    private void cgcm$durabilityCapabilityCanBeDepleted(CallbackInfoReturnable<Boolean> cir) {
        if (DurabilitySystem.hasDurabilityCapability((Item) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getBarColor", at = @At("HEAD"), cancellable = true)
    private void cgcm$durabilityBarColor(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!DurabilitySystem.hasDurabilityCapability((Item) (Object) this)) {
            return;
        }
        DurabilityData data = DurabilitySystem.of(stack);
        if (data == null) {
            return;
        }
        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 0) {
            return;
        }
        float durabilityPercent = 1.0F - stack.getDamageValue() / (float) maxDamage;
        Integer color = data.getBarColor(durabilityPercent);
        if (color != null) {
            cir.setReturnValue(color);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "isValidRepairItem", at = @At("HEAD"), cancellable = true)
    private void cgcm$durabilityRepairMaterial(ItemStack weapon, ItemStack material,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (!DurabilitySystem.hasDurabilityCapability((Item) (Object) this)) {
            return;
        }
        DurabilityData data = DurabilitySystem.of(weapon);
        if (data == null) {
            return;
        }
        DurabilityData.RepairMaterial repairMaterial = data.getRepairMaterial();
        if (repairMaterial != null && repairMaterial.matches(material)) {
            cir.setReturnValue(true);
        }
    }
}
