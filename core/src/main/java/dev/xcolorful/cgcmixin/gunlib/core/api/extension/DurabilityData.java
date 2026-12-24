package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code gunsmithlib_extension.durability} 数据
 * <p>
 * 对应上游 GunsmithLib 7.2.0 耐久度系统；物品耐久直接复用原版 {@code ItemStack} damage 值与
 * {@code Item#isDamageable(ItemStack)} / {@code Item#getMaxDamage(ItemStack)} 体系。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：修复材料在 core 内解析常见原版材料格式（item / tag / 数组），不引入 Forge CraftingHelper",
        "max_durability_modifiable 字段已解析保留，脚本修改（F27）接入前 max_durability 固定为配置值",
        "颜色数组格式与上游一致：1 / 3 / 4 个 0-255 整数（灰度 / RGB / RGBA）"
})
public final class DurabilityData {

    public static final String CASE_SHOOT = "gunsmithlib:shoot";
    public static final String CASE_FIRE = "gunsmithlib:fire";
    public static final int DEFAULT_MAX_DURABILITY = 1500;
    public static final Map<String, Integer> DEFAULT_DAMAGE_CASES = Map.of(CASE_FIRE, 1);

    private final int maxDurability;
    private final boolean maxDurabilityModifiable;
    private final boolean breaksOnDurabilityExhausted;
    private final @Nullable ResourceLocation transformToOnDurabilityExhaustedLocation;
    private final float @Nullable [] minBarColor;
    private final float @Nullable [] maxBarColor;
    private final Map<String, Integer> damageCases;
    private final @Nullable RepairMaterial repairMaterial;

    private DurabilityData(int maxDurability,
                           boolean maxDurabilityModifiable,
                           boolean breaksOnDurabilityExhausted,
                           @Nullable ResourceLocation transformToOnDurabilityExhaustedLocation,
                           float @Nullable [] minBarColor,
                           float @Nullable [] maxBarColor,
                           Map<String, Integer> damageCases,
                           @Nullable RepairMaterial repairMaterial) {
        this.maxDurability = maxDurability;
        this.maxDurabilityModifiable = maxDurabilityModifiable;
        this.breaksOnDurabilityExhausted = breaksOnDurabilityExhausted;
        this.transformToOnDurabilityExhaustedLocation = transformToOnDurabilityExhaustedLocation;
        this.minBarColor = minBarColor;
        this.maxBarColor = maxBarColor;
        this.damageCases = damageCases;
        this.repairMaterial = repairMaterial;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DurabilityData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.durability must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        int maxDurability = ExtensionJson.getInt(object, "max_durability", DEFAULT_MAX_DURABILITY);
        if (maxDurability < 1) {
            throw new IllegalArgumentException("gunsmithlib_extension.durability.max_durability must be at least 1");
        }
        boolean maxDurabilityModifiable = ExtensionJson.getBoolean(object, "max_durability_modifiable", false);
        boolean breaksOnExhausted = ExtensionJson.getBoolean(object, "breaks_on_durability_exhausted", false);
        @Nullable var transformToLocation = parseTransformTarget(object);
        float @Nullable [] minColor = parseColor(object, "bar_color_at_min");
        float @Nullable [] maxColor = parseColor(object, "bar_color_at_max");
        Map<String, Integer> damageCases = parseDamageCases(object);
        @Nullable RepairMaterial repairMaterial = parseRepairMaterial(object);
        return new DurabilityData(maxDurability, maxDurabilityModifiable, breaksOnExhausted, transformToLocation,
                minColor, maxColor, damageCases, repairMaterial);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ResourceLocation parseTransformTarget(JsonObject object) {
        String raw = ExtensionJson.getString(object, "transform_to_on_durability_exhausted", null);
        if (raw == null) {
            return null;
        }
        var location = ResourceLocation.tryParse(raw);
        if (location == null) {
            CgcmGunLib.LOGGER.error(
                    "Invalid content id in gunsmithlib_extension.durability.transform_to_on_durability_exhausted: {}",
                    raw);
            return null;
        }
        return location;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float @Nullable [] parseColor(JsonObject object, String key) {
        if (!ExtensionJson.hasValue(object, key)) {
            return null;
        }
        JsonElement element = object.get(key);
        String path = "gunsmithlib_extension.durability." + key;
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException(path + " must be an array of numbers");
        }
        JsonArray array = element.getAsJsonArray();
        int[] values = new int[array.size()];
        for (int i = 0; i < values.length; i++) {
            JsonElement item = array.get(i);
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException(path + "[" + i + "] must be a number");
            }
            values[i] = item.getAsInt();
        }
        return switch (values.length) {
            case 1 -> toRgba(values[0], values[0], values[0], 255);
            case 3 -> toRgba(values[0], values[1], values[2], 255);
            case 4 -> toRgba(values[0], values[1], values[2], values[3]);
            default -> throw new IllegalArgumentException(
                    path + " must contain 1, 3 or 4 elements, given array has " + values.length + " elements");
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float[] toRgba(int r, int g, int b, int a) {
        return new float[]{
                clamp01(r / 255.0F),
                clamp01(g / 255.0F),
                clamp01(b / 255.0F),
                clamp01(a / 255.0F)
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Map<String, Integer> parseDamageCases(JsonObject object) {
        if (!ExtensionJson.hasValue(object, "damage_cases")) {
            return DEFAULT_DAMAGE_CASES;
        }
        JsonElement element = object.get("damage_cases");
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.durability.damage_cases must be an object");
        }
        Map<String, Integer> result = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            String path = "gunsmithlib_extension.durability.damage_cases." + entry.getKey();
            if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException(path + " must be an integer");
            }
            double number = value.getAsDouble();
            if (number != Math.rint(number) || number < Integer.MIN_VALUE || number > Integer.MAX_VALUE) {
                throw new IllegalArgumentException(path + " must be an integer");
            }
            result.put(entry.getKey(), (int) number);
        }
        return Map.copyOf(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable RepairMaterial parseRepairMaterial(JsonObject object) {
        if (!ExtensionJson.hasValue(object, "repair_material")) {
            return null;
        }
        return RepairMaterial.parse(object.get("repair_material"));
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getMaxDurability() {
        return this.maxDurability;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isMaxDurabilityModifiable() {
        return this.maxDurabilityModifiable;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean breaksOnDurabilityExhausted() {
        return this.breaksOnDurabilityExhausted;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getTransformToOnDurabilityExhausted() {
        return this.transformToOnDurabilityExhaustedLocation;
    }

    /**
     * @param durabilityPercent 当前耐久百分比，范围 0~1（1 为满耐久）
     * @return ARGB 颜色；未同时配置两端颜色时返回 {@code null}（沿用原版耐久条颜色）
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Integer getBarColor(float durabilityPercent) {
        if (this.minBarColor == null || this.maxBarColor == null) {
            return null;
        }
        float t = clamp01(durabilityPercent);
        int r = Math.round(lerp(this.minBarColor[0], this.maxBarColor[0], t) * 255.0F);
        int g = Math.round(lerp(this.minBarColor[1], this.maxBarColor[1], t) * 255.0F);
        int b = Math.round(lerp(this.minBarColor[2], this.maxBarColor[2], t) * 255.0F);
        int a = Math.round(lerp(this.minBarColor[3], this.maxBarColor[3], t) * 255.0F);
        return (clampByte(a) << 24) | (clampByte(r) << 16) | (clampByte(g) << 8) | clampByte(b);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float lerp(float from, float to, float delta) {
        return from + (to - from) * delta;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clampByte(int value) {
        return Math.max(0, Math.min(255, value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public Map<String, Integer> getDamageCases() {
        return this.damageCases;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable RepairMaterial getRepairMaterial() {
        return this.repairMaterial;
    }

    /**
     * 修理材料匹配器（对应上游 {@code Ingredient}）；支持 {@code item} / {@code tag} / 数组形式的原版材料
     */
    @NeedHumanReview
    @PureAiGenerated(comments = {"未实现 Forge 自定义 ingredient type，遇到时资源加载阶段报错并忽略该条修理材料"})
    public static final class RepairMaterial {

        private final List<ResourceLocation> items;
        private final List<TagKey<Item>> tags;

        private RepairMaterial(List<ResourceLocation> items, List<TagKey<Item>> tags) {
            this.items = List.copyOf(items);
            this.tags = List.copyOf(tags);
        }

        @NeedHumanReview
        @PureAiGenerated
        public static @Nullable RepairMaterial parse(@Nullable JsonElement element) {
            if (element == null || element.isJsonNull()) {
                return null;
            }
            List<ResourceLocation> items = new ArrayList<>();
            List<TagKey<Item>> tags = new ArrayList<>();
            collectEntries(element, "gunsmithlib_extension.durability.repair_material", items, tags);
            return new RepairMaterial(items, tags);
        }

        @NeedHumanReview
        @PureAiGenerated
        private static void collectEntries(JsonElement element, String path,
                                           List<ResourceLocation> items, List<TagKey<Item>> tags) {
            if (element.isJsonArray()) {
                JsonArray array = element.getAsJsonArray();
                for (int i = 0; i < array.size(); i++) {
                    collectEntries(array.get(i), path + "[" + i + "]", items, tags);
                }
                return;
            }
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                items.add(parseResourceLocation(element.getAsString(), path));
                return;
            }
            if (!element.isJsonObject()) {
                throw new IllegalArgumentException(path + " must be an ingredient object or array");
            }
            JsonObject object = element.getAsJsonObject();
            String itemRaw = ExtensionJson.getString(object, "item", null);
            if (itemRaw != null) {
                items.add(parseResourceLocation(itemRaw, path + ".item"));
                return;
            }
            String tagRaw = ExtensionJson.getString(object, "tag", null);
            if (tagRaw != null) {
                tags.add(TagKey.create(Registries.ITEM, parseResourceLocation(tagRaw, path + ".tag")));
                return;
            }
            throw new IllegalArgumentException(path + " must specify 'item' or 'tag' "
                    + "(custom Forge ingredient types are not supported)");
        }

        @NeedHumanReview
        @PureAiGenerated
        private static ResourceLocation parseResourceLocation(String raw, String path) {
            var location = ResourceLocation.tryParse(raw);
            if (location == null) {
                throw new IllegalArgumentException(path + " must be a valid resource location");
            }
            return location;
        }

        @NeedHumanReview
        @PureAiGenerated
        public boolean matches(ItemStack material) {
            if (material.isEmpty()) {
                return false;
            }
            for (TagKey<Item> tag : this.tags) {
                if (material.is(tag)) {
                    return true;
                }
            }
            if (!this.items.isEmpty()) {
                var itemLocation = BuiltInRegistries.ITEM.getKey(material.getItem());
                for (var expectedLocation : this.items) {
                    if (expectedLocation.equals(itemLocation)) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
}
