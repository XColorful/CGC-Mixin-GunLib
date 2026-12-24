package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.compat.aaap.AaaParticleProxy;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * {@code gunsmithlib_extension.hit_particles} / {@code shoot_particles} / {@code bullet_trails} 的单个粒子条目
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 HitParticleData；同一条目类型同时用于命中粒子、开火粒子与弹道轨迹",
        "particle_id 保留原始字符串以支持带元数据的原版粒子（如 minecraft:item minecraft:apple）；AAA 粒子 id 由 getParticleId 解析为 ResourceLocation",
        "is_adaptive_block_particle / is_aaa_particle 为三态（缺省 null）：adaptive 缺省按原粒子播放，aaa 缺省按原版粒子且不受 AAA 安装状态影响"
})
public final class HitParticleData {

    private final String particleId;
    private final double dx;
    private final double dy;
    private final double dz;
    private final double speed;
    private final int count;
    private final boolean explosiveParticleAlternate;
    private final @Nullable Boolean adaptiveBlockParticle;
    private final @Nullable Boolean aaaParticle;
    private final @Nullable AAAParticleData aaaParticleData;

    private HitParticleData(String particleId, double dx, double dy, double dz, double speed, int count,
                            boolean explosiveParticleAlternate, @Nullable Boolean adaptiveBlockParticle,
                            @Nullable Boolean aaaParticle, @Nullable AAAParticleData aaaParticleData) {
        this.particleId = particleId;
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
        this.speed = speed;
        this.count = count;
        this.explosiveParticleAlternate = explosiveParticleAlternate;
        this.adaptiveBlockParticle = adaptiveBlockParticle;
        this.aaaParticle = aaaParticle;
        this.aaaParticleData = aaaParticleData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable HitParticleData[] fromJsonArray(@Nullable JsonElement element, String path) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException(path + " must be an array");
        }
        var array = element.getAsJsonArray();
        HitParticleData[] result = new HitParticleData[array.size()];
        for (int i = 0; i < result.length; i++) {
            String entryPath = path + "[" + i + "]";
            JsonElement entry = array.get(i);
            if (!entry.isJsonObject()) {
                throw new IllegalArgumentException(entryPath + " must be an object");
            }
            result[i] = fromJsonObject(entry.getAsJsonObject(), entryPath);
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static HitParticleData fromJsonObject(JsonObject object, String path) {
        String particleId = ExtensionJson.getString(object, "particle_id", "minecraft:explosion");
        double dx = ExtensionJson.getDouble(object, "dx", 0.0D);
        double dy = ExtensionJson.getDouble(object, "dy", 0.0D);
        double dz = ExtensionJson.getDouble(object, "dz", 0.0D);
        double speed = ExtensionJson.getDouble(object, "speed", 0.0D);
        int count = ExtensionJson.getInt(object, "count", 0);
        boolean explosiveParticleAlternate = ExtensionJson.getBoolean(object, "explosive_particle_alternate", false);
        @Nullable Boolean adaptiveBlockParticle = ExtensionJson.hasValue(object, "is_adaptive_block_particle")
                ? ExtensionJson.getBoolean(object, "is_adaptive_block_particle", false)
                : null;
        @Nullable Boolean aaaParticle = ExtensionJson.hasValue(object, "is_aaa_particle")
                ? ExtensionJson.getBoolean(object, "is_aaa_particle", false)
                : null;
        @Nullable AAAParticleData aaaParticleData = ExtensionJson.hasValue(object, "aaa_particle_data")
                ? AAAParticleData.fromJson(object.get("aaa_particle_data"), path + ".aaa_particle_data")
                : null;
        return new HitParticleData(particleId, dx, dy, dz, speed, count, explosiveParticleAlternate,
                adaptiveBlockParticle, aaaParticle, aaaParticleData);
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getParticleId() {
        return ResourceLocation.tryParse(this.particleId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ParticleOptions getParticle() {
        if (this.particle == null && !this.particleError) {
            try {
                this.particle = ParticleArgument.readParticle(new StringReader(this.particleId),
                        BuiltInRegistries.PARTICLE_TYPE.asLookup());
            } catch (CommandSyntaxException ex) {
                CgcmGunLib.LOGGER.warn("Failed to decode particle type string {}", this.particleId, ex);
                this.particleError = true;
                return null;
            }
        }
        return this.particle;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getDX() {
        return this.dx;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getDY() {
        return this.dy;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getDZ() {
        return this.dz;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getSpeed() {
        return this.speed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getCount() {
        return this.count;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isExplosiveParticleAlternate() {
        return this.explosiveParticleAlternate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Boolean isAdaptiveBlockParticle() {
        return this.adaptiveBlockParticle;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Boolean isAaaParticle() {
        return this.aaaParticle;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable AAAParticleData getAaaParticleData() {
        return this.aaaParticleData;
    }

    /**
     * 该条目在当前 AAA Particles 安装状态与实际事件下是否生效
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean isActivated(boolean isExplosionEvent) {
        Boolean isAaa = this.aaaParticle;
        boolean installed = AaaParticleProxy.isInstalled();
        if (Boolean.TRUE.equals(isAaa) && !installed) {
            return false;
        }
        if (Boolean.FALSE.equals(isAaa) && installed) {
            return false;
        }
        return isExplosionEvent || !this.explosiveParticleAlternate;
    }

    private @Nullable ParticleOptions particle;
    private boolean particleError;
}
