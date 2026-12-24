package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * {@code gunsmithlib_extension.screen_shake} 数据
 */
@NeedHumanReview
@PureAiGenerated
public final class ScreenShakeData {

    private final @Nullable ScreenShakeEntryData onShoot;
    private final @Nullable ScreenShakeEntryData onHit;
    private final @Nullable ScreenShakeEntryData onImpact;
    private final @Nullable ScreenShakeEntryData onExplosion;

    private ScreenShakeData(@Nullable ScreenShakeEntryData onShoot,
                            @Nullable ScreenShakeEntryData onHit,
                            @Nullable ScreenShakeEntryData onImpact,
                            @Nullable ScreenShakeEntryData onExplosion) {
        this.onShoot = onShoot;
        this.onHit = onHit;
        this.onImpact = onImpact;
        this.onExplosion = onExplosion;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ScreenShakeData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.screen_shake must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        return new ScreenShakeData(
                ScreenShakeEntryData.fromJson(object.get("on_shoot"), "gunsmithlib_extension.screen_shake.on_shoot"),
                ScreenShakeEntryData.fromJson(object.get("on_hit"), "gunsmithlib_extension.screen_shake.on_hit"),
                ScreenShakeEntryData.fromJson(object.get("on_impact"), "gunsmithlib_extension.screen_shake.on_impact"),
                ScreenShakeEntryData.fromJson(object.get("on_explosion"), "gunsmithlib_extension.screen_shake.on_explosion"));
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<ScreenShakeEntryData> getOnShoot() {
        return Optional.ofNullable(this.onShoot);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<ScreenShakeEntryData> getOnHit() {
        return Optional.ofNullable(this.onHit);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<ScreenShakeEntryData> getOnImpact() {
        return Optional.ofNullable(this.onImpact);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<ScreenShakeEntryData> getOnExplosionRaw() {
        return Optional.ofNullable(this.onExplosion);
    }

    /**
     * 爆炸条目为空时回退到 {@link #getOnImpact()}
     */
    @NeedHumanReview
    @PureAiGenerated
    public Optional<ScreenShakeEntryData> getOnExplosion() {
        return getOnExplosionRaw().or(this::getOnImpact);
    }
}
