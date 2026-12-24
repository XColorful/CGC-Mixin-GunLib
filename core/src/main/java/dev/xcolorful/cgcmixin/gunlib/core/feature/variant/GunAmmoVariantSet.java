package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 武器变体集合（F08，对应上游 {@code GunAmmoVariantSet}）
 *
 * @param parts       部位列表
 * @param priority    集合优先级
 * @param masterLocation    主枪械 ID（决定模型与动画）
 * @param allGunLocations   集合内所有枪械 ID
 * @param partByName  按名称索引的部位
 * @param partToIndex 按部位实例索引的下标
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "数据包路径 data/<namespace>/gunsmithlib/gun_ammo_variant_sets/<name>.json",
        "variants 每项为枪械 ID 字符串（与开火模式无关）或 auto/semi/burst 映射；CGC 用 FireModeType.DEFAULT 表示未指定",
        "partToIndex 使用 IdentityHashMap 维持与上游 Object2IntMap<Part> 相同的部位实例身份语义"
})
public record GunAmmoVariantSet(
        List<Part> parts,
        String priority,
        @Nullable ResourceLocation masterLocation,
        Set<ResourceLocation> allGunLocations,
        Map<String, Part> partByName,
        Map<Part, Integer> partToIndex
) implements GunVariantSorting.Prioritized {

    @NeedHumanReview
    @PureAiGenerated(comments = {"与上游一致使用对象身份相等，避免内容相同的不同变体集合在合并集合中被错误去重"})
    @Override
    public boolean equals(Object obj) {
        return this == obj;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    public GunAmmoVariantSet(List<Part> parts, String priority, @Nullable ResourceLocation masterLocation) {
        this(List.copyOf(parts), priority, masterLocation,
                mergeGunLocations(parts), gatherPartByName(parts), index(parts));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunAmmoVariantSet> of(ItemStack gun) {
        return Gunsmith.getGunInfo(gun).flatMap(GunAmmoVariantSet::of);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunAmmoVariantSet> of(GunInfo gun) {
        return Optional.ofNullable(GunVariantRegistry.getByGunLocation(gun.gunLocation()));
    }

    /**
     * 解析数据包 JSON；类型错误抛出 {@link IllegalArgumentException}，由加载器按文件记录错误并跳过
     */
    @NeedHumanReview
    @PureAiGenerated
    public static GunAmmoVariantSet parse(JsonElement root) {
        if (root == null || !root.isJsonObject()) {
            throw new IllegalArgumentException("Variant set root must be a JSON object");
        }
        JsonObject object = root.getAsJsonObject();
        String priority = optionalString(object, "priority", "");
        @Nullable ResourceLocation masterLocation = null;
        if (hasValue(object, "master")) {
            masterLocation = parseResourceLocation(requiredString(object, "master"), "master");
        }
        if (!object.has("parts") || !object.get("parts").isJsonArray()) {
            throw new IllegalArgumentException("Variant set must contain a parts array");
        }
        JsonArray partsJson = object.getAsJsonArray("parts");
        List<Part> parts = new ArrayList<>(partsJson.size());
        for (JsonElement partElement : partsJson) {
            parts.add(parsePart(partElement));
        }
        return new GunAmmoVariantSet(parts, priority, masterLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunAmmoVariantSet parse(String json) {
        return parse(JsonParser.parseString(json));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Part parsePart(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("Variant part must be a JSON object");
        }
        JsonObject object = element.getAsJsonObject();
        String name = requiredString(object, "name");
        String priority = optionalString(object, "priority", "");
        if (!object.has("variants")) {
            throw new IllegalArgumentException("Variant part " + name + " must contain variants");
        }
        JsonElement variantsElement = object.get("variants");
        List<Variant> variants = new ArrayList<>();
        if (variantsElement.isJsonArray()) {
            for (JsonElement variantElement : variantsElement.getAsJsonArray()) {
                variants.add(parseVariant(variantElement));
            }
        } else {
            variants.add(parseVariant(variantsElement));
        }
        return new Part(name, priority, List.copyOf(variants));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Variant parseVariant(JsonElement element) {
        if (element == null) {
            throw new IllegalArgumentException("Variant must not be null");
        }
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            return new FireModeInvariantVariant(parseResourceLocation(element.getAsString(), "variant"));
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            Map<FireModeType, ResourceLocation> map = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                FireModeType fireMode = parseFireMode(entry.getKey());
                var gunLocation = parseResourceLocation(entry.getValue(), "variant." + entry.getKey());
                if (map.containsValue(gunLocation)) {
                    throw new IllegalArgumentException(
                            "Duplicate gun id " + gunLocation + " in fire-mode variant");
                }
                map.put(fireMode, gunLocation);
            }
            return new FireModeVariantVariant(map);
        }
        throw new IllegalArgumentException("Variant must be a gun id string or fire-mode object");
    }

    @NeedHumanReview
    @PureAiGenerated
    private static FireModeType parseFireMode(String raw) {
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "auto" -> FireModeType.AUTO;
            case "semi" -> FireModeType.SEMI;
            case "burst" -> FireModeType.BURST;
            default -> throw new IllegalArgumentException(
                    "Unsupported fire mode in variant: " + raw + " (expected auto, semi or burst)");
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasValue(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String requiredString(JsonObject object, String key) {
        if (!hasValue(object, key)) {
            throw new IllegalArgumentException("Missing required string field: " + key);
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(key + " must be a string");
        }
        return element.getAsString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String optionalString(JsonObject object, String key, String defaultValue) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        return requiredString(object, key);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ResourceLocation parseResourceLocation(JsonElement element, String field) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a resource location string");
        }
        return parseResourceLocation(element.getAsString(), field);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ResourceLocation parseResourceLocation(String raw, String field) {
        var location = ResourceLocation.tryParse(raw);
        if (location == null) {
            throw new IllegalArgumentException(field + " is not a valid resource location: " + raw);
        }
        return location;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getPartIndex(Part part) {
        return this.partToIndex.getOrDefault(part, -1);
    }

    /**
     * 单个武器部位
     */
    @NeedHumanReview
    @PureAiGenerated
    public record Part(
            String name,
            String priority,
            List<Variant> variants,
            Map<ResourceLocation, Integer> gunLocationToIndex
    ) implements GunVariantSorting.Prioritized {

        public Part(String name, String priority, List<Variant> variants) {
            this(name, priority, List.copyOf(variants), expandVariantIndexToGunLocationIndex(indexVariants(variants)));
        }

        @NeedHumanReview
        @PureAiGenerated(comments = {"与上游一致使用对象身份相等，配合 partToIndex 的 IdentityHashMap 语义"})
        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }

        @NeedHumanReview
        @PureAiGenerated
        public Variant getVariantFromGunLocation(ResourceLocation gunLocation) {
            if (this.variants.isEmpty()) {
                return new FireModeInvariantVariant(gunLocation);
            }
            int index = Mth.clamp(this.gunLocationToIndex.getOrDefault(gunLocation, -1), 0, this.variants.size() - 1);
            return this.variants.get(index);
        }
    }

    /**
     * 变体：固定枪械 ID 或按开火模式分派枪械 ID
     */
    @NeedHumanReview
    @PureAiGenerated
    public sealed interface Variant {
        @Nullable ResourceLocation getGunLocation(@Nullable FireModeType fireMode);

        Collection<ResourceLocation> getGunLocations();

        default @Nullable ResourceLocation getGunLocationOrFallback(@Nullable FireModeType fireMode) {
            var gunLocation = getGunLocation(fireMode);
            return gunLocation != null ? gunLocation : getGunLocations().stream().findFirst().orElse(null);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public record FireModeInvariantVariant(ResourceLocation gunLocation) implements Variant {

        @NeedHumanReview
        @PureAiGenerated(comments = {"与上游一致使用对象身份相等"})
        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public ResourceLocation getGunLocation(@Nullable FireModeType fireMode) {
            return this.gunLocation;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public Collection<ResourceLocation> getGunLocations() {
            return List.of(this.gunLocation);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public record FireModeVariantVariant(Map<FireModeType, ResourceLocation> gunLocations) implements Variant {

        public FireModeVariantVariant {
            gunLocations = Collections.unmodifiableMap(new LinkedHashMap<>(gunLocations));
        }

        @NeedHumanReview
        @PureAiGenerated(comments = {"与上游一致使用对象身份相等"})
        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public ResourceLocation getGunLocation(@Nullable FireModeType fireMode) {
            return fireMode == null ? null : this.gunLocations.get(fireMode);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public Collection<ResourceLocation> getGunLocations() {
            return Collections.unmodifiableSet(new LinkedHashSet<>(this.gunLocations.values()));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Set<ResourceLocation> mergeGunLocations(List<Part> parts) {
        LinkedHashSet<ResourceLocation> ids = new LinkedHashSet<>();
        for (Part part : parts) {
            for (Variant variant : part.variants()) {
                ids.addAll(variant.getGunLocations());
            }
        }
        return Collections.unmodifiableSet(ids);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Map<String, Part> gatherPartByName(List<Part> parts) {
        Map<String, Part> map = new LinkedHashMap<>();
        for (Part part : parts) {
            map.put(part.name(), part);
        }
        return Collections.unmodifiableMap(map);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <T> Map<T, Integer> index(List<T> objects) {
        Map<T, Integer> map = new IdentityHashMap<>();
        for (int i = 0; i < objects.size(); i++) {
            map.put(objects.get(i), i);
        }
        return Collections.unmodifiableMap(map);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Map<Variant, Integer> indexVariants(List<Variant> variants) {
        Map<Variant, Integer> map = new IdentityHashMap<>();
        for (int i = 0; i < variants.size(); i++) {
            map.put(variants.get(i), i);
        }
        return map;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Map<ResourceLocation, Integer> expandVariantIndexToGunLocationIndex(
            Map<Variant, Integer> variantIndex) {
        Map<ResourceLocation, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<Variant, Integer> entry : variantIndex.entrySet()) {
            for (var gunLocation : entry.getKey().getGunLocations()) {
                result.put(gunLocation, entry.getValue());
            }
        }
        return Collections.unmodifiableMap(result);
    }
}
