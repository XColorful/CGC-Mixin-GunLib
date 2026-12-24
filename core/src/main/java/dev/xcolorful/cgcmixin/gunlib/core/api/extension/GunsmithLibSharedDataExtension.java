package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.List;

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
}
