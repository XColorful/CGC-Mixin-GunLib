package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端枪械显示 JSON 的 {@code gunsmithlib_extension} 中的显示字段
 * <p>
 * 对应上游 GunsmithLib {@code GunsmithLibGunDisplayExtension}；仅在存在任一显示字段时创建。
 * {@code descriptional_affixes} 由 {@link DescriptionalAffixData} 单独解析，但同属显示扩展。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：字段由 ResourcePojoMixin 在各 ResourcePojo（含 GunDisplay）上统一解析",
        "variant_icon 保持原始资源位置，约定包含 textures/ 目录与 .png 后缀（与上游文档一致）"
})
public final class GunDisplayExtensionData {

    public static final int DEFAULT_FIRE_CONTROL_HUD_VERSION = 2;

    private final boolean hideHeatBarOverlay;
    private final CurrentAmmoDisplayType currentAmmoDisplayType;
    private final @Nullable String variantName;
    private final @Nullable ResourceLocation variantIconLocation;
    private final boolean unlockTransparency;
    private final int fireControlHudVersion;

    private GunDisplayExtensionData(boolean hideHeatBarOverlay,
                                    CurrentAmmoDisplayType currentAmmoDisplayType,
                                    @Nullable String variantName,
                                    @Nullable ResourceLocation variantIconLocation,
                                    boolean unlockTransparency,
                                    int fireControlHudVersion) {
        this.hideHeatBarOverlay = hideHeatBarOverlay;
        this.currentAmmoDisplayType = currentAmmoDisplayType;
        this.variantName = variantName;
        this.variantIconLocation = variantIconLocation;
        this.unlockTransparency = unlockTransparency;
        this.fireControlHudVersion = fireControlHudVersion;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunDisplayExtensionData fromJson(JsonObject rawJson) {
        if (!hasAnyDisplayKey(rawJson)) {
            return null;
        }
        boolean hideHeatBarOverlay = ExtensionJson.getBoolean(rawJson, "hide_heat_bar_overlay", false);
        String displayTypeRaw = ExtensionJson.getString(rawJson, "current_ammo_display_type", null);
        CurrentAmmoDisplayType displayType = CurrentAmmoDisplayType.DEFAULT;
        if (displayTypeRaw != null) {
            displayType = CurrentAmmoDisplayType.fromString(displayTypeRaw);
            if (displayType == null) {
                throw new IllegalArgumentException(
                        "gunsmithlib_extension.current_ammo_display_type must be one of default, battery, counter");
            }
        }
        String variantName = ExtensionJson.getString(rawJson, "variant_name", null);
        String variantIconRaw = ExtensionJson.getString(rawJson, "variant_icon", null);
        @Nullable ResourceLocation variantIconLocation = null;
        if (variantIconRaw != null) {
            variantIconLocation = ResourceLocation.tryParse(variantIconRaw);
            if (variantIconLocation == null) {
                throw new IllegalArgumentException(
                        "gunsmithlib_extension.variant_icon must be a valid resource location");
            }
        }
        boolean unlockTransparency = ExtensionJson.getBoolean(rawJson, "unlock_transparency", false);
        int fireControlHudVersion = ExtensionJson.getInt(rawJson, "fire_control_hud_version",
                DEFAULT_FIRE_CONTROL_HUD_VERSION);
        return new GunDisplayExtensionData(hideHeatBarOverlay, displayType, variantName, variantIconLocation,
                unlockTransparency, fireControlHudVersion);
    }

    private static boolean hasAnyDisplayKey(JsonObject rawJson) {
        return ExtensionJson.hasValue(rawJson, "hide_heat_bar_overlay")
                || ExtensionJson.hasValue(rawJson, "current_ammo_display_type")
                || ExtensionJson.hasValue(rawJson, "variant_name")
                || ExtensionJson.hasValue(rawJson, "variant_icon")
                || ExtensionJson.hasValue(rawJson, "unlock_transparency")
                || ExtensionJson.hasValue(rawJson, "fire_control_hud_version")
                || ExtensionJson.hasValue(rawJson, "descriptional_affixes");
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean hideHeatBarOverlay() {
        return this.hideHeatBarOverlay;
    }

    @NeedHumanReview
    @PureAiGenerated
    public CurrentAmmoDisplayType getCurrentAmmoDisplayType() {
        return this.currentAmmoDisplayType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable String getVariantName() {
        return this.variantName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getVariantIcon() {
        return this.variantIconLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean unlocksTransparency() {
        return this.unlockTransparency;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getFireControlHudVersion() {
        return this.fireControlHudVersion;
    }
}
