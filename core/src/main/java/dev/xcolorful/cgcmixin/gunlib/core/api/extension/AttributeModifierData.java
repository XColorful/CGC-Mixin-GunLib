package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.util.EntityUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * {@code gunsmithlib_extension.attribute_modifiers} 中的单个属性修饰器条目
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：属性 ID 解析复用 CGC EntityUtils._Attribute.resolveAttributeLocation，兼容 generic. 前缀差异",
        "amount 同时接受数字与数字字符串（上游文档示例为字符串），operation 不区分大小写",
        "未知属性 ID 不阻止资源加载，仅在烘焙时跳过（与上游一致）"
})
public final class AttributeModifierData {

    private static final String DEFAULT_NAME = "Gun / Attachment";

    private final ResourceLocation attributeLocation;
    private final UUID modifierId;
    private final String modifierName;
    private final double amount;
    private final AttributeModifier.Operation operation;

    private AttributeModifierData(ResourceLocation attributeLocation,
                                  UUID modifierId,
                                  String modifierName,
                                  double amount,
                                  AttributeModifier.Operation operation) {
        this.attributeLocation = attributeLocation;
        this.modifierId = modifierId;
        this.modifierName = modifierName;
        this.amount = amount;
        this.operation = operation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<AttributeModifierData> fromJsonArray(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return List.of();
        }
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException("gunsmithlib_extension.attribute_modifiers must be an array");
        }
        JsonArray array = element.getAsJsonArray();
        List<AttributeModifierData> result = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            String path = "gunsmithlib_extension.attribute_modifiers[" + i + "]";
            JsonElement entry = array.get(i);
            if (!entry.isJsonObject()) {
                throw new IllegalArgumentException(path + " must be an object");
            }
            result.add(fromJsonObject(entry.getAsJsonObject(), path));
        }
        return List.copyOf(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static AttributeModifierData fromJsonObject(JsonObject object, String path) {
        var attributeLocation = parseResourceLocation(requireString(object, "attribute", path), path + ".attribute");
        UUID modifierId = parseUuid(requireString(object, "id", path), path + ".id");
        String modifierName = optionalString(object, "name", DEFAULT_NAME, path + ".name");
        double amount = readAmount(object, path + ".amount");
        AttributeModifier.Operation operation = readOperation(object, path + ".operation");
        return new AttributeModifierData(attributeLocation, modifierId, modifierName, amount, operation);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String requireString(JsonObject object, String key, String path) {
        if (!ExtensionJson.hasValue(object, key)) {
            throw new IllegalArgumentException(path + "." + key + " is required");
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(path + "." + key + " must be a string");
        }
        return element.getAsString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String optionalString(JsonObject object, String key, String defaultValue, String path) {
        if (!ExtensionJson.hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(path + " must be a string");
        }
        return element.getAsString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double readAmount(JsonObject object, String path) {
        if (!ExtensionJson.hasValue(object, "amount")) {
            throw new IllegalArgumentException(path + " is required");
        }
        JsonElement element = object.get("amount");
        if (element.isJsonPrimitive()) {
            if (element.getAsJsonPrimitive().isNumber()) {
                return element.getAsDouble();
            }
            if (element.getAsJsonPrimitive().isString()) {
                try {
                    return Double.parseDouble(element.getAsString().trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(path + " must be a number", e);
                }
            }
        }
        throw new IllegalArgumentException(path + " must be a number");
    }

    @NeedHumanReview
    @PureAiGenerated
    private static AttributeModifier.Operation readOperation(JsonObject object, String path) {
        if (!ExtensionJson.hasValue(object, "operation")) {
            return AttributeModifier.Operation.ADDITION;
        }
        JsonElement element = object.get("operation");
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(path + " must be a string");
        }
        try {
            return AttributeModifier.Operation.valueOf(element.getAsString().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(path + " has unknown operation: " + element.getAsString(), e);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ResourceLocation parseResourceLocation(String value, String path) {
        var location = ResourceLocation.tryParse(value);
        if (location == null) {
            throw new IllegalArgumentException(path + " is not a valid resource location: " + value);
        }
        return location;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static UUID parseUuid(String value, String path) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(path + " is not a valid UUID: " + value, e);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAttributeId() {
        return this.attributeLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public UUID getModifierId() {
        return this.modifierId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getModifierName() {
        return this.modifierName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getAmount() {
        return this.amount;
    }

    @NeedHumanReview
    @PureAiGenerated
    public AttributeModifier.Operation getOperation() {
        return this.operation;
    }

    /**
     * 解析目标属性，未知属性返回 {@code null}
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Attribute resolveAttribute() {
        return EntityUtils._Attribute.resolveAttributeLocation(this.attributeLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public AttributeModifier createModifier() {
        return new AttributeModifier(this.modifierId, this.modifierName, this.amount, this.operation);
    }
}
