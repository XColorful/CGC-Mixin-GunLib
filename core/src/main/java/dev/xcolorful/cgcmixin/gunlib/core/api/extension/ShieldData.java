package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * {@code gunsmithlib_extension.shield} 数据（枪械与配件通用）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLib 3.4.0+ 枪盾数据；角度字段单位为角度（°），运行时转换为单侧半角弧度",
        "condition 仅支持 when_aiming / when_not_aiming / always；上游 custom 脚本条件（F24/F25 脚本）暂不支持，加载时报错"
})
public final class ShieldData {

    public enum Condition {
        WHEN_AIMING,
        WHEN_NOT_AIMING,
        ALWAYS
    }

    private final double blockVanillaDamageAngle;
    private final double blockBulletDamageAngle;
    private final Condition condition;
    private final boolean disableShieldWhenReloading;
    private final boolean undisableableByAxes;

    private ShieldData(double blockVanillaDamageAngle,
                       double blockBulletDamageAngle,
                       Condition condition,
                       boolean disableShieldWhenReloading,
                       boolean undisableableByAxes) {
        this.blockVanillaDamageAngle = blockVanillaDamageAngle;
        this.blockBulletDamageAngle = blockBulletDamageAngle;
        this.condition = condition;
        this.disableShieldWhenReloading = disableShieldWhenReloading;
        this.undisableableByAxes = undisableableByAxes;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ShieldData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.shield must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        double vanillaAngle = ExtensionJson.getDouble(object, "block_vanilla_damage_angle", 0.0D);
        double bulletAngle = ExtensionJson.getDouble(object, "block_bullet_damage_angle", 0.0D);
        Condition condition = parseCondition(ExtensionJson.getString(object, "condition", null));
        boolean disableWhenReloading = ExtensionJson.getBoolean(object, "disable_shield_when_reloading", true);
        boolean undisableableByAxes = ExtensionJson.getBoolean(object, "undisableable_by_axes", false);
        return new ShieldData(vanillaAngle, bulletAngle, condition, disableWhenReloading, undisableableByAxes);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Condition parseCondition(@Nullable String raw) {
        if (raw == null) {
            return Condition.WHEN_AIMING;
        }
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "when_aiming" -> Condition.WHEN_AIMING;
            case "when_not_aiming" -> Condition.WHEN_NOT_AIMING;
            case "always" -> Condition.ALWAYS;
            default -> throw new IllegalArgumentException("gunsmithlib_extension.shield.condition must be one of "
                    + "when_aiming, when_not_aiming, always, got '" + raw + "'");
        };
    }

    /**
     * @return 格挡原版伤害的单侧范围（半角），单位为弧度
     */
    @NeedHumanReview
    @PureAiGenerated
    public double blockVanillaDamageAngle() {
        return Math.toRadians(this.blockVanillaDamageAngle / 2.0D);
    }

    /**
     * @return 格挡子弹伤害的单侧范围（半角），单位为弧度
     */
    @NeedHumanReview
    @PureAiGenerated
    public double blockBulletDamageAngle() {
        return Math.toRadians(this.blockBulletDamageAngle / 2.0D);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Condition getCondition() {
        return this.condition;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean disableShieldWhenReloading() {
        return this.disableShieldWhenReloading;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean canBeDisabledByAxes() {
        return !this.undisableableByAxes;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ShieldData fromGun(GunInfo gun) {
        GunsmithLibSharedDataExtension extension = GunsmithLibExtensions.get(gun.index().getGunData());
        return extension != null ? extension.getShieldData() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ShieldData fromAttachment(AttachmentInfo attachment) {
        GunsmithLibSharedDataExtension extension = GunsmithLibExtensions.get(attachment.index().getAttachmentData());
        return extension != null ? extension.getShieldData() : null;
    }
}
