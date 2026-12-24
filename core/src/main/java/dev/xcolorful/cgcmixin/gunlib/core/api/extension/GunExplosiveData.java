package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * {@code gunsmithlib_extension.gun_explosive} 数据（仅枪械 data 支持，配件不支持）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLib GunExplosiveData",
        "安全距离标记保留上游拼写 prevents_airburst_rangefindinng；未知标记保留在集合中但不会被任何功能匹配"
})
public final class GunExplosiveData {

    private final double[] airburstDistances;
    private final double airburstDistancesDistribution;
    private final @Nullable Double airburstRangefinderMaxDistance;
    private final double proximityFuseDistance;
    private final boolean preventDestroyingLootItems;
    private final @Nullable GunExplosiveFragData fragData;
    private final double safetyDistance;
    private final Set<SafetyDistanceFlag> safetyDistanceFlags;

    private GunExplosiveData(double[] airburstDistances,
                             double airburstDistancesDistribution,
                             @Nullable Double airburstRangefinderMaxDistance,
                             double proximityFuseDistance,
                             boolean preventDestroyingLootItems,
                             @Nullable GunExplosiveFragData fragData,
                             double safetyDistance,
                             Set<SafetyDistanceFlag> safetyDistanceFlags) {
        this.airburstDistances = airburstDistances;
        this.airburstDistancesDistribution = airburstDistancesDistribution;
        this.airburstRangefinderMaxDistance = airburstRangefinderMaxDistance;
        this.proximityFuseDistance = proximityFuseDistance;
        this.preventDestroyingLootItems = preventDestroyingLootItems;
        this.fragData = fragData;
        this.safetyDistance = safetyDistance;
        this.safetyDistanceFlags = safetyDistanceFlags;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunExplosiveData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.gun_explosive must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        double[] airburstDistances = parseDoubleArray(object, "airburst_distances");
        double distribution = ExtensionJson.getDouble(object, "airburst_distances_distribution", 0.0D);
        Double rangefinderMax = ExtensionJson.hasValue(object, "airburst_rangefinder_max_distance")
                ? ExtensionJson.getDouble(object, "airburst_rangefinder_max_distance", 0.0D)
                : null;
        double proximityFuseDistance = ExtensionJson.getDouble(object, "proximity_fuse_distance", 0.0D);
        boolean preventLoot = ExtensionJson.getBoolean(object, "prevent_destroying_loot_items", false);
        GunExplosiveFragData fragData = parseFragData(object);
        double safetyDistance = ExtensionJson.getDouble(object, "safety_distance", 0.0D);
        Set<SafetyDistanceFlag> flags = parseSafetyFlags(object);
        return new GunExplosiveData(airburstDistances, distribution, rangefinderMax, proximityFuseDistance,
                preventLoot, fragData, safetyDistance, flags);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double[] parseDoubleArray(JsonObject object, String key) {
        if (!ExtensionJson.hasValue(object, key)) {
            return new double[0];
        }
        JsonElement element = object.get(key);
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException("gunsmithlib_extension.gun_explosive." + key + " must be an array of numbers");
        }
        JsonArray array = element.getAsJsonArray();
        double[] result = new double[array.size()];
        for (int i = 0; i < result.length; i++) {
            JsonElement item = array.get(i);
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("gunsmithlib_extension.gun_explosive." + key + "[" + i + "] must be a number");
            }
            result[i] = item.getAsDouble();
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable GunExplosiveFragData parseFragData(JsonObject object) {
        if (!ExtensionJson.hasValue(object, "fragments")) {
            return null;
        }
        JsonElement element = object.get("fragments");
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.gun_explosive.fragments must be an object");
        }
        return GunExplosiveFragData.fromJson(element.getAsJsonObject(),
                "gunsmithlib_extension.gun_explosive.fragments");
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Set<SafetyDistanceFlag> parseSafetyFlags(JsonObject object) {
        if (!ExtensionJson.hasValue(object, "safety_distance_flags")) {
            return Set.of(SafetyDistanceFlag.PREVENTS_PROXIMITY_FUSE);
        }
        String[] rawFlags = ExtensionJson.getStringArray(object, "safety_distance_flags", new String[0]);
        Set<SafetyDistanceFlag> result = new LinkedHashSet<>();
        for (int i = 0; i < rawFlags.length; i++) {
            String raw = rawFlags[i];
            if (raw == null || raw.isEmpty()) {
                throw new IllegalArgumentException(
                        "gunsmithlib_extension.gun_explosive.safety_distance_flags[" + i + "] must be a non-empty string");
            }
            result.add(SafetyDistanceFlag.fromName(raw));
        }
        return Set.copyOf(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    public double[] getAirburstDistances() {
        return this.airburstDistances.clone();
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getAirburstDistanceCount() {
        return this.airburstDistances.length;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getAirburstDistancesDistribution() {
        return this.airburstDistancesDistribution;
    }

    @NeedHumanReview
    @PureAiGenerated
    public OptionalDouble getAirburstRangefinderMaxDistance() {
        return this.airburstRangefinderMaxDistance == null
                ? OptionalDouble.empty()
                : OptionalDouble.of(this.airburstRangefinderMaxDistance);
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getProximityFuseDistance() {
        return this.proximityFuseDistance;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean willPreventDestroyingLootItems() {
        return this.preventDestroyingLootItems;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable GunExplosiveFragData getFragData() {
        return this.fragData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getSafetyDistance() {
        return this.safetyDistance;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Set<SafetyDistanceFlag> getSafetyDistanceFlags() {
        return this.safetyDistanceFlags;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean hasSafetyDistanceFlag(SafetyDistanceFlag flag) {
        return this.safetyDistanceFlags.contains(flag);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunExplosiveData> fromGun(GunInfo gun) {
        return Optional.ofNullable(GunsmithLibExtensions.getGunExplosive(gun.index().getGunData()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunExplosiveData> fromGun(ItemStack stack) {
        return Gunsmith.getGunInfo(stack).flatMap(GunExplosiveData::fromGun);
    }
}
