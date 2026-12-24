package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.common.base.Suppliers;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AmmoInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptBakery;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 挂载到 CGC {@code ResourcePojo} 上的 {@code gunsmithlib_extension} 数据。
 * <p>
 * 原始 JSON 完整保留以便后续功能读取未建模字段；已建模字段在解析时校验并缓存。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：统一使用该类承载枪械 / 弹药 / 配件 / 显示的扩展数据，不再拆分 TaCZ 专用包装接口"})
public class GunsmithLibSharedDataExtension {

    private final JsonObject rawJson;
    private final @Nullable RaytraceControlData raytraceControlData;
    private final @Nullable RicochetData ricochetData;
    private final @Nullable ScreenShakeData screenShakeData;
    private final @Nullable DescriptionalAffixData descriptionalAffixData;
    private final @Nullable GunDisplayExtensionData gunDisplayExtensionData;
    private final @Nullable DamageSourceControlData damageSourceControlData;
    private final List<AttributeModifierData> attributeModifiers;
    private final List<PotionEffectData> potionEffects;
    private final int areaEffectCloudDuration;
    private final float areaEffectCloudMinSizeRate;
    private final @Nullable DurabilityData durabilityData;
    private final @Nullable ShieldData shieldData;
    private final @Nullable GunExplosiveData gunExplosiveData;
    private final @Nullable FireControlData fireControlData;
    private final @Nullable EnergyWeaponData batteryData;
    private final @Nullable EnergyWeaponV2Data batteryV2Data;
    private final @Nullable HitParticleData[] hitParticles;
    private final @Nullable HitParticleData[] shootParticles;
    private final @Nullable HitParticleData[] bulletTrails;
    private final boolean hideVanillaBulletTrails;
    private final boolean enableOverheatFeedback;
    private final @Nullable ResourceLocation scriptLocation;
    private final @Nullable Map<String, Object> scriptParam;
    private final Supplier<ScriptBakery.BakedScript> bakedScript;

    protected GunsmithLibSharedDataExtension(JsonObject rawJson) {
        this.rawJson = rawJson;
        this.raytraceControlData = RaytraceControlData.fromJson(rawJson.get("raytrace_control"));
        this.ricochetData = RicochetData.fromJson(rawJson.get("ricochet"));
        this.screenShakeData = ScreenShakeData.fromJson(rawJson.get("screen_shake"));
        this.descriptionalAffixData = DescriptionalAffixData.fromJson(rawJson.get("descriptional_affixes"));
        this.gunDisplayExtensionData = GunDisplayExtensionData.fromJson(rawJson);
        this.damageSourceControlData = DamageSourceControlData.fromJson(rawJson.get("damage_source_control"));
        this.attributeModifiers = AttributeModifierData.fromJsonArray(rawJson.get("attribute_modifiers"));
        this.potionEffects = PotionEffectData.fromJsonArray(rawJson.get("potion_effects"));
        this.areaEffectCloudDuration = ExtensionJson.getInt(rawJson, "area_effect_cloud_duration", 600);
        this.areaEffectCloudMinSizeRate = ExtensionJson.getFloat(rawJson, "area_effect_cloud_min_size_rate", 0.0F);
        this.durabilityData = DurabilityData.fromJson(rawJson.get("durability"));
        this.shieldData = ShieldData.fromJson(rawJson.get("shield"));
        this.gunExplosiveData = GunExplosiveData.fromJson(rawJson.get("gun_explosive"));
        this.fireControlData = FireControlData.fromJson(rawJson.get("fire_control"));
        this.batteryData = EnergyWeaponData.fromJson(rawJson.get("battery"));
        this.batteryV2Data = EnergyWeaponV2Data.fromJson(rawJson.get("battery_v2"));
        this.hitParticles = HitParticleData.fromJsonArray(rawJson.get("hit_particles"),
                "gunsmithlib_extension.hit_particles");
        this.shootParticles = HitParticleData.fromJsonArray(rawJson.get("shoot_particles"),
                "gunsmithlib_extension.shoot_particles");
        this.bulletTrails = HitParticleData.fromJsonArray(rawJson.get("bullet_trails"),
                "gunsmithlib_extension.bullet_trails");
        this.hideVanillaBulletTrails = ExtensionJson.getBoolean(rawJson, "hide_vanilla_bullet_trails", true);
        this.enableOverheatFeedback = ExtensionJson.getBoolean(rawJson, "enable_overheat_feedback", false);
        this.scriptLocation = parseScript(rawJson);
        this.scriptParam = parseScriptParam(rawJson);
        this.bakedScript = Suppliers.memoize(() -> ScriptBakery
                .bake(this.scriptLocation, this.scriptParam)
                .orElseGet(ScriptBakery::createDefault));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ResourceLocation parseScript(JsonObject rawJson) {
        String raw = ExtensionJson.getString(rawJson, "script", null);
        if (raw == null) {
            return null;
        }
        var location = ResourceLocation.tryParse(raw);
        if (location == null) {
            throw new IllegalArgumentException(
                    "gunsmithlib_extension.script must be a valid resource location, got: " + raw);
        }
        return location;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Map<String, Object> parseScriptParam(JsonObject rawJson) {
        if (!ExtensionJson.hasValue(rawJson, "script_param")) {
            return null;
        }
        JsonElement element = rawJson.get("script_param");
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.script_param must be an object");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            result.put(entry.getKey(), toJavaValue(entry.getValue()));
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Object toJavaValue(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
                return primitive.getAsBoolean();
            }
            if (primitive.isNumber()) {
                return primitive.getAsDouble();
            }
            return primitive.getAsString();
        }
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            List<Object> list = new ArrayList<>(array.size());
            for (JsonElement item : array) {
                list.add(toJavaValue(item));
            }
            return list;
        }
        if (element.isJsonObject()) {
            Map<String, Object> map = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                map.put(entry.getKey(), toJavaValue(entry.getValue()));
            }
            return map;
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunsmithLibSharedDataExtension parse(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension must be an object");
        }
        return new GunsmithLibSharedDataExtension(element.getAsJsonObject());
    }

    @NeedHumanReview
    @PureAiGenerated
    public JsonObject getRawJson() {
        return this.rawJson;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable RaytraceControlData getRaytraceControlData() {
        return this.raytraceControlData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable RicochetData getRicochetData() {
        return this.ricochetData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ScreenShakeData getScreenShakeData() {
        return this.screenShakeData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable DescriptionalAffixData getDescriptionalAffixData() {
        return this.descriptionalAffixData;
    }

    /**
     * 客户端显示 JSON 扩展字段；未配置任何显示字段时返回 null
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable GunDisplayExtensionData getGunDisplayExtensionData() {
        return this.gunDisplayExtensionData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable DamageSourceControlData getDamageSourceControlData() {
        return this.damageSourceControlData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<PotionEffectData> getPotionEffects() {
        return this.potionEffects;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getAreaEffectCloudDuration() {
        return this.areaEffectCloudDuration;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getAreaEffectCloudMinSizeRate() {
        return this.areaEffectCloudMinSizeRate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable DurabilityData getDurabilityData() {
        return this.durabilityData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ShieldData getShieldData() {
        return this.shieldData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable GunExplosiveData getGunExplosiveData() {
        return this.gunExplosiveData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable FireControlData getFireControlData() {
        return this.fireControlData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable EnergyWeaponData getBatteryData() {
        return this.batteryData;
    }

    /**
     * 是否存在 {@code battery_v2} 扩展（用于让旧版 {@code battery} 让路）
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean hasBatteryV2() {
        return this.batteryV2Data != null || ExtensionJson.hasValue(this.rawJson, "battery_v2");
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable EnergyWeaponV2Data getBatteryV2Data() {
        return this.batteryV2Data;
    }

    /**
     * 命中粒子列表；未配置（字段缺失或为 null）时返回 null，空数组表示显式覆盖为空
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable HitParticleData[] getHitParticles() {
        return this.hitParticles;
    }

    /**
     * 开火粒子列表（仅 AAA 粒子）；未配置时返回 null，空数组表示显式覆盖为空
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable HitParticleData[] getShootParticles() {
        return this.shootParticles;
    }

    /**
     * 弹道轨迹列表（仅 AAA 粒子）；未配置时返回 null，空数组表示显式覆盖为空
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable HitParticleData[] getBulletTrails() {
        return this.bulletTrails;
    }

    /**
     * 配置了子弹轨迹时是否隐藏 CGC 原版弹道曳光，默认 true；仅在安装 AAA Particles 时生效
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean hideVanillaBulletTrails() {
        return this.hideVanillaBulletTrails;
    }

    /**
     * F21 是否开启过热视听反馈，默认 false（仅枪械 data 生效）
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean enableOverheatFeedback() {
        return this.enableOverheatFeedback;
    }

    /**
     * 枪械 / 配件扩展中的属性修饰器条目（不包含 {@code ammo_index} 等无该字段的资源）
     */
    @NeedHumanReview
    @PureAiGenerated
    public List<AttributeModifierData> getAttributeModifiers() {
        return this.attributeModifiers;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isHidden() {
        return ExtensionJson.getBoolean(this.rawJson, "hidden", false);
    }

    /**
     * 读取任意原始扩展字段，供后续功能（脚本、耐久、属性等）使用
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable JsonElement getProperty(String key) {
        return ExtensionJson.hasValue(this.rawJson, key) ? this.rawJson.get(key) : null;
    }

    /**
     * F26 扩展中配置的逻辑脚本 ID
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getScriptId() {
        return this.scriptLocation;
    }

    /**
     * F26 扩展中配置的逻辑脚本参数原始 Map
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Map<String, Object> getRawScriptParam() {
        return this.scriptParam;
    }

    /**
     * F26 延迟烘焙后的脚本结果表；未配置 script 或脚本不可用时返回空
     */
    @NeedHumanReview
    @PureAiGenerated
    public Optional<LuaTable> getScript() {
        return Optional.ofNullable(this.bakedScript.get().clazz());
    }

    /**
     * F26 延迟烘焙后的脚本参数 Lua 表；未配置 script_param 时为空表
     */
    @NeedHumanReview
    @PureAiGenerated
    public LuaTable getScriptParams() {
        return this.bakedScript.get().parameters();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunsmithLibSharedDataExtension> forGun(@Nullable GunInfo gun) {
        return gun != null ? GunsmithLibExtensions.getOptional(gun.index().getGunData()) : Optional.empty();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunsmithLibSharedDataExtension> forAmmo(@Nullable AmmoInfo ammo) {
        return ammo != null ? GunsmithLibExtensions.getOptional(ammo.index().getPojo()) : Optional.empty();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunsmithLibSharedDataExtension> forAttachment(@Nullable AttachmentInfo attachment) {
        return attachment != null
                ? GunsmithLibExtensions.getOptional(attachment.index().getAttachmentData())
                : Optional.empty();
    }
}
