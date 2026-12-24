package dev.xcolorful.cgcmixin.gunlib.core.feature.attribute;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.AttributeModifierData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static net.minecraft.world.item.ItemStack.ATTRIBUTE_MODIFIER_FORMAT;

/**
 * 配件 Tooltip 的属性修饰器文本（“作为配件安装时：”）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "沿用上游 GunsmithLib 文本格式与本地化键，由平台侧 ItemTooltipEvent 调用",
        "枪械 Tooltip 的伤害 / 穿甲 / 爆头数值修正待 CGC 提供基础信息部件实现后再接入"
})
public final class GunAttributeTooltip {

    private GunAttributeTooltip() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void appendAttachmentTooltip(ItemStack stack, List<Component> tooltip) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        @Nullable AttachmentInfo attachment = Gunsmith.getAttachmentInfo(stack).orElse(null);
        if (attachment == null) {
            return;
        }
        @Nullable GunsmithLibSharedDataExtension extension =
                GunsmithLibExtensions.get(attachment.index().getAttachmentData());
        if (extension == null || extension.getAttributeModifiers().isEmpty()) {
            return;
        }
        List<BakedLine> lines = new ArrayList<>();
        for (AttributeModifierData data : extension.getAttributeModifiers()) {
            @Nullable Attribute attribute = data.resolveAttribute();
            if (attribute == null) {
                continue;
            }
            AttributeModifier modifier = data.createModifier();
            double amount = modifier.getAmount();
            if (amount == 0.0D) {
                continue;
            }
            lines.add(new BakedLine(attribute, modifier));
        }
        if (lines.isEmpty()) {
            return;
        }
        tooltip.add(CommonComponents.EMPTY);
        tooltip.add(Component.translatable("gunsmithlib.item.modifiers.attachment").withStyle(ChatFormatting.GRAY));
        for (BakedLine line : lines) {
            Attribute attribute = line.attribute();
            AttributeModifier modifier = line.modifier();
            double amount = modifier.getAmount();
            double amountDisplay;
            if (modifier.getOperation() != AttributeModifier.Operation.MULTIPLY_BASE
                    && modifier.getOperation() != AttributeModifier.Operation.MULTIPLY_TOTAL) {
                amountDisplay = attribute.equals(Attributes.KNOCKBACK_RESISTANCE) ? amount * 10.0D : amount;
            } else {
                amountDisplay = amount * 100.0D;
            }
            if (amount > 0.0D) {
                tooltip.add(Component.translatable("attribute.modifier.plus." + modifier.getOperation().toValue(),
                        ATTRIBUTE_MODIFIER_FORMAT.format(amountDisplay),
                        Component.translatable(attribute.getDescriptionId())).withStyle(ChatFormatting.BLUE));
            } else if (amount < 0.0D) {
                amountDisplay *= -1.0D;
                tooltip.add(Component.translatable("attribute.modifier.take." + modifier.getOperation().toValue(),
                        ATTRIBUTE_MODIFIER_FORMAT.format(amountDisplay),
                        Component.translatable(attribute.getDescriptionId())).withStyle(ChatFormatting.RED));
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private record BakedLine(Attribute attribute, AttributeModifier modifier) {
    }
}
