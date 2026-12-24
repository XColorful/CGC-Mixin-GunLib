package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

/**
 * {@code gunsmithlib_extension.gun_explosive.fragments} 数据
 */
@NeedHumanReview
@PureAiGenerated
public final class GunExplosiveFragData {

    public static final int DEFAULT_COUNT = 64;
    public static final double DEFAULT_MIN_FRAG_VELOCITY = 1.0D;
    public static final double DEFAULT_MAX_FRAG_VELOCITY = 1.0D;

    private final @Nullable ResourceLocation configLocation;
    private final int count;
    private final double minFragVelocity;
    private final double maxFragVelocity;
    private final FragDistribution distribution;

    private GunExplosiveFragData(@Nullable ResourceLocation configLocation, int count, double minFragVelocity,
                                 double maxFragVelocity, FragDistribution distribution) {
        this.configLocation = configLocation;
        this.count = count;
        this.minFragVelocity = minFragVelocity;
        this.maxFragVelocity = maxFragVelocity;
        this.distribution = distribution;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunExplosiveFragData fromJson(com.google.gson.JsonObject object, String path) {
        String rawConfigId = ExtensionJson.getString(object, "config_id", null);
        @Nullable ResourceLocation configLocation = null;
        if (rawConfigId != null && !rawConfigId.isBlank()) {
            configLocation = ResourceLocation.tryParse(rawConfigId);
            if (configLocation == null) {
                throw new IllegalArgumentException(path + ".config_id must be a valid resource location, got '"
                        + rawConfigId + "'");
            }
        }
        int count = ExtensionJson.getInt(object, "count", DEFAULT_COUNT);
        if (count < 0) {
            throw new IllegalArgumentException(path + ".count must be >= 0");
        }
        double minVelocity = ExtensionJson.getDouble(object, "min_frag_velocity", DEFAULT_MIN_FRAG_VELOCITY);
        double maxVelocity = ExtensionJson.getDouble(object, "max_frag_velocity", DEFAULT_MAX_FRAG_VELOCITY);
        FragDistribution distribution = FragDistribution.fromJson(
                ExtensionJson.getString(object, "distribution", null), path + ".distribution");
        return new GunExplosiveFragData(configLocation, count, minVelocity, maxVelocity, distribution);
    }

    /**
     * @return 破片发射使用的完整枪械 ID（未配置时为 null）
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getConfigId() {
        return this.configLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getCount() {
        return this.count;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getMinFragVelocity() {
        return this.minFragVelocity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getMaxFragVelocity() {
        return this.maxFragVelocity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public FragDistribution getDistribution() {
        return this.distribution;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double sampleFragVelocity(RandomSource rng) {
        return Mth.lerp(rng.nextDouble(), this.minFragVelocity, this.maxFragVelocity);
    }
}
