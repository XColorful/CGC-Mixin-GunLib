package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.effect.MobEffectForceApplicable;
import dev.xcolorful.cgcmixin.gunlib.core.entity.AreaEffectCloud3D;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * {@code gunsmithlib_extension.potion_effects} 中的单个药水效果条目
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：效果按 ResourceLocation 经 IMcRegistry.getMobEffect 解析，1.20.1 为 MobEffect 而非 Holder",
        "force 通过 MobEffectForceApplicable 强制添加接口绕过 Forge canBeAffected 抗性 / 免疫判定",
        "支持随 GunProjectile NBT 保存 / 读取（save / load）"
})
public final class PotionEffectData {

    private final ResourceLocation effectLocation;
    private final int duration;
    private final int level;
    private final boolean ambient;
    private final boolean visible;
    private final boolean showIcon;
    private final float chance;
    private final int maxStackLevel;
    private final boolean force;
    private final @Nullable Integer areaCloudLevel;
    private final @Nullable Float areaCloudChance;

    private PotionEffectData(ResourceLocation effectLocation,
                             int duration,
                             int level,
                             boolean ambient,
                             boolean visible,
                             boolean showIcon,
                             float chance,
                             int maxStackLevel,
                             boolean force,
                             @Nullable Integer areaCloudLevel,
                             @Nullable Float areaCloudChance) {
        this.effectLocation = effectLocation;
        this.duration = duration;
        this.level = level;
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
        this.chance = chance;
        this.maxStackLevel = maxStackLevel;
        this.force = force;
        this.areaCloudLevel = areaCloudLevel;
        this.areaCloudChance = areaCloudChance;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<PotionEffectData> fromJsonArray(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return List.of();
        }
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException("gunsmithlib_extension.potion_effects must be an array");
        }
        var array = element.getAsJsonArray();
        List<PotionEffectData> result = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            String path = "gunsmithlib_extension.potion_effects[" + i + "]";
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
    private static PotionEffectData fromJsonObject(JsonObject object, String path) {
        String effectIdRaw = ExtensionJson.getString(object, "effect_id", null);
        if (effectIdRaw == null) {
            throw new IllegalArgumentException(path + ".effect_id is required");
        }
        var effectLocation = ResourceLocation.tryParse(effectIdRaw);
        if (effectLocation == null) {
            throw new IllegalArgumentException(path + ".effect_id must be a valid resource location");
        }
        int duration = ExtensionJson.getInt(object, "duration", 20);
        int level = ExtensionJson.getInt(object, "level", 1);
        boolean ambient = ExtensionJson.getBoolean(object, "is_ambient", false);
        boolean visible = ExtensionJson.getBoolean(object, "visible", true);
        boolean showIcon = ExtensionJson.getBoolean(object, "show_icon", true);
        float chance = ExtensionJson.getFloat(object, "chance", 1.0F);
        int maxStackLevel = ExtensionJson.getInt(object, "max_stack_level", 0);
        boolean force = ExtensionJson.getBoolean(object, "force", false);
        @Nullable Integer areaCloudLevel = ExtensionJson.hasValue(object, "area_cloud_level")
                ? ExtensionJson.getInt(object, "area_cloud_level", level)
                : null;
        @Nullable Float areaCloudChance = ExtensionJson.hasValue(object, "area_cloud_chance")
                ? ExtensionJson.getFloat(object, "area_cloud_chance", chance)
                : null;
        return new PotionEffectData(effectLocation, duration, level, ambient, visible, showIcon, chance,
                maxStackLevel, force, areaCloudLevel, areaCloudChance);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable PotionEffectData load(CompoundTag tag) {
        if (!tag.contains("effect_id", Tag.TAG_STRING)) {
            return null;
        }
        var effectLocation = ResourceLocation.tryParse(tag.getString("effect_id"));
        if (effectLocation == null) {
            return null;
        }
        return new PotionEffectData(
                effectLocation,
                tag.getInt("duration"),
                tag.getInt("level"),
                tag.getBoolean("is_ambient"),
                tag.getBoolean("visible"),
                tag.getBoolean("show_icon"),
                tag.getFloat("chance"),
                tag.getInt("max_stack_level"),
                tag.getBoolean("force"),
                tag.contains("area_cloud_level") ? tag.getInt("area_cloud_level") : null,
                tag.contains("area_cloud_chance") ? tag.getFloat("area_cloud_chance") : null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("effect_id", this.effectLocation.toString());
        tag.putInt("duration", this.duration);
        tag.putInt("level", this.level);
        tag.putBoolean("is_ambient", this.ambient);
        tag.putBoolean("visible", this.visible);
        tag.putBoolean("show_icon", this.showIcon);
        tag.putFloat("chance", this.chance);
        tag.putInt("max_stack_level", this.maxStackLevel);
        tag.putBoolean("force", this.force);
        if (this.areaCloudLevel != null) {
            tag.putInt("area_cloud_level", this.areaCloudLevel);
        }
        if (this.areaCloudChance != null) {
            tag.putFloat("area_cloud_chance", this.areaCloudChance);
        }
        return tag;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getEffectId() {
        return this.effectLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable MobEffect getEffect() {
        return CustomGun.getMcRegistry().getMobEffect(this.effectLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getDuration() {
        return this.duration;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getLevel() {
        return this.level;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isAmbient() {
        return this.ambient;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isVisible() {
        return this.visible;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean willShowIcon() {
        return this.showIcon;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getChance() {
        return this.chance;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getMaxStackLevel() {
        return this.maxStackLevel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isUsingForceApplyMethod() {
        return this.force;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getAreaCloudLevel() {
        return Objects.requireNonNullElse(this.areaCloudLevel, this.level);
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getAreaCloudChance() {
        return Objects.requireNonNullElse(this.areaCloudChance, this.chance);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void applyTo(LivingEntity target, @Nullable Entity owner) {
        applyTo(target.getRandom(), target::getEffect, target::addEffect,
                (instance, cause) -> {
                    if (target instanceof MobEffectForceApplicable applicable) {
                        applicable.cgcm$forceAddEffectPrime(instance, cause);
                    } else {
                        target.forceAddEffect(instance, cause);
                    }
                },
                owner, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean applyTo(AreaEffectCloud3D cloud) {
        BiConsumer<MobEffectInstance, @Nullable Entity> applyMethod = (instance, entity) -> cloud.addEffect(instance);
        return applyTo(cloud.getRandom(), effect -> null, applyMethod, applyMethod, null, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean applyTo(RandomSource random,
                            Function<MobEffect, @Nullable MobEffectInstance> current,
                            BiConsumer<MobEffectInstance, @Nullable Entity> applyMethod,
                            BiConsumer<MobEffectInstance, @Nullable Entity> forceApplyMethod,
                            @Nullable Entity cause,
                            boolean isCloud) {
        float applyChance = isCloud ? getAreaCloudChance() : getChance();
        if (applyChance <= 0.0F) {
            return false;
        }
        @Nullable MobEffect effect = this.getEffect();
        if (effect == null) {
            return false;
        }
        if (applyChance < 1.0F && random.nextFloat() > applyChance) {
            return false;
        }
        int applyLevel = isCloud ? getAreaCloudLevel() : getLevel();
        int newLevel;
        if (this.maxStackLevel > 0) {
            int existLevel = 0;
            @Nullable MobEffectInstance existing = current.apply(effect);
            if (existing != null) {
                existLevel = existing.getAmplifier() + 1;
            }
            newLevel = Mth.clamp(existLevel + applyLevel, 1, this.maxStackLevel);
        } else {
            newLevel = applyLevel;
        }
        if (newLevel > 0) {
            (isUsingForceApplyMethod() ? forceApplyMethod : applyMethod)
                    .accept(createInstance(effect, newLevel), cause);
            return true;
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private MobEffectInstance createInstance(MobEffect effect, int level) {
        return new MobEffectInstance(effect, this.duration, Math.max(0, level - 1),
                this.ambient, this.visible, this.showIcon);
    }
}
