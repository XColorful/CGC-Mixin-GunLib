package dev.xcolorful.cgcmixin.gunlib.client.api.display;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.CurrentAmmoDisplayType;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunDisplayExtensionData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.assets.display.GunDisplay;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F20 客户端显示扩展公共读取接口
 * <p>
 * 暴露 {@code variant_name} / {@code variant_icon} / {@code current_ammo_display_type} /
 * {@code fire_control_hud_version} 等字段，供 F08 变体、F12 火控 HUD 等复用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "variant_name 支持本地化键；variant_icon 为包含 textures/ 与 .png 的资源位置（保持原始值）",
        "fire_control_hud_version 仅在 F12 火控 HUD 实现前提供读取"
})
public final class GunDisplayExtensionApi {

    private GunDisplayExtensionApi() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunDisplayExtensionData get(@Nullable GunDisplay display) {
        return GunsmithLibExtensions.getGunDisplayExtensionData(display);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunDisplayExtensionData get(@Nullable GunDisplayInstance instance) {
        if (instance == null) {
            return null;
        }
        if ((Object) instance instanceof EnhancedGunDisplayInstance enhanced) {
            return enhanced.getGunsmithLibDisplayExtension();
        }
        return get(instance.getPojo());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunDisplayExtensionData get(@Nullable ItemStack gun) {
        if (gun == null || gun.isEmpty()) {
            return null;
        }
        return get(ClientResourceApi.getGunDisplayInstance(gun));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getVariantName(@Nullable ItemStack gun) {
        GunDisplayExtensionData data = get(gun);
        return data != null ? data.getVariantName() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation getVariantIcon(@Nullable ItemStack gun) {
        GunDisplayExtensionData data = get(gun);
        return data != null ? data.getVariantIcon() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CurrentAmmoDisplayType getCurrentAmmoDisplayType(@Nullable ItemStack gun) {
        GunDisplayExtensionData data = get(gun);
        return data != null ? data.getCurrentAmmoDisplayType() : CurrentAmmoDisplayType.DEFAULT;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getFireControlHudVersion(@Nullable ItemStack gun) {
        GunDisplayExtensionData data = get(gun);
        return data != null ? data.getFireControlHudVersion() : GunDisplayExtensionData.DEFAULT_FIRE_CONTROL_HUD_VERSION;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hideHeatBarOverlay(@Nullable ItemStack gun) {
        GunDisplayExtensionData data = get(gun);
        return data != null && data.hideHeatBarOverlay();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unlocksTransparency(@Nullable ItemStack gun) {
        GunDisplayExtensionData data = get(gun);
        return data != null && data.unlocksTransparency();
    }
}
