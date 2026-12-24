package dev.xcolorful.cgcmixin.gunlib.core.feature.attribute;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.AttributeModifierData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.util.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 读取枪械与已安装配件 {@code gunsmithlib_extension.attribute_modifiers}，按属性格式合并后供物品属性事件使用
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：枪械数据取 GunData 扩展，配件数据取 AttachmentData 索引扩展；与上游一样按 (属性, 运算模式) 合并",
        "支持枪械物品 NBT AttributeModifiers 覆盖原版属性（与上游一致）；配件不再读取 TaCZ 运行时 AttachmentAttributeModifiers NBT"
})
public final class GunAttributeModifierAggregator {

    private GunAttributeModifierAggregator() {
    }

    /**
     * 收集主手枪械与全部已安装 / 内置配件合并后的属性修饰器
     */
    @NeedHumanReview
    @PureAiGenerated
    public static List<BakedModifier> collectForGun(ItemStack gunStack) {
        if (gunStack == null || gunStack.isEmpty()) {
            return List.of();
        }
        @Nullable GunInfo gunInfo = Gunsmith.getGunInfo(gunStack).orElse(null);
        if (gunInfo == null) {
            return List.of();
        }
        Map<ModifierKey, AttributeModifier> merged = new LinkedHashMap<>();
        CompoundTag customData = NBTUtils.getCustomData(gunStack);
        boolean hasOverride = customData != null && customData.contains("AttributeModifiers", Tag.TAG_LIST);
        if (!hasOverride) {
            @Nullable GunsmithLibSharedDataExtension extension = GunsmithLibExtensions.get(gunInfo.index().getGunData());
            if (extension != null) {
                addModifiers(extension, merged);
            }
        }
        for (AttachmentCategory category : AttachmentCategory.values()) {
            if (category == AttachmentCategory.NONE) {
                continue;
            }
            ResourceLocation attachmentLocation = gunInfo.gunItem().getAttachmentLocation(gunStack, category);
            if (ResourceTag.NULL_LOCATION.equals(attachmentLocation)) {
                attachmentLocation = gunInfo.gunItem().getBuiltinAttachmentLocation(gunStack, category);
            }
            if (ResourceTag.NULL_LOCATION.equals(attachmentLocation)) {
                continue;
            }
            @Nullable AttachmentIndexInstance attachmentIndex = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
            if (attachmentIndex == null) {
                continue;
            }
            @Nullable GunsmithLibSharedDataExtension extension = GunsmithLibExtensions.get(attachmentIndex.getAttachmentData());
            if (extension != null) {
                addModifiers(extension, merged);
            }
        }
        List<BakedModifier> result = new ArrayList<>(merged.size());
        for (Map.Entry<ModifierKey, AttributeModifier> entry : merged.entrySet()) {
            result.add(new BakedModifier(entry.getKey().attribute(), entry.getValue()));
        }
        return List.copyOf(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void addModifiers(GunsmithLibSharedDataExtension extension,
                                     Map<ModifierKey, AttributeModifier> merged) {
        for (AttributeModifierData data : extension.getAttributeModifiers()) {
            @Nullable Attribute attribute = data.resolveAttribute();
            if (attribute == null) {
                continue;
            }
            putMerge(merged, attribute, data.createModifier());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void putMerge(Map<ModifierKey, AttributeModifier> merged,
                                 Attribute attribute, AttributeModifier modifier) {
        AttributeModifier.Operation operation = modifier.getOperation();
        ModifierKey key = new ModifierKey(attribute, operation);
        @Nullable AttributeModifier current = merged.get(key);
        if (current == null) {
            merged.put(key, modifier);
            return;
        }
        double amount = switch (operation) {
            case ADDITION, MULTIPLY_BASE -> current.getAmount() + modifier.getAmount();
            case MULTIPLY_TOTAL -> (1.0D + current.getAmount()) * (1.0D + modifier.getAmount()) - 1.0D;
        };
        merged.put(key, new AttributeModifier(current.getId(), current.getName(), amount, operation));
    }

    @NeedHumanReview
    @PureAiGenerated
    public record BakedModifier(Attribute attribute, AttributeModifier modifier) {
    }

    @NeedHumanReview
    @PureAiGenerated
    private record ModifierKey(Attribute attribute, AttributeModifier.Operation operation) {
    }
}
