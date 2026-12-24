package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

import java.util.Optional;

/**
 * 屏幕震动触发时机
 */
@NeedHumanReview
@PureAiGenerated
public enum ScreenShakeType {
    SHOOT,
    HIT,
    IMPACT,
    EXPLOSION;

    @NeedHumanReview
    @PureAiGenerated
    public Optional<ScreenShakeEntryData> get(ScreenShakeData data) {
        if (data == null) {
            return Optional.empty();
        }
        return switch (this) {
            case SHOOT -> data.getOnShoot();
            case HIT -> data.getOnHit();
            case IMPACT -> data.getOnImpact();
            case EXPLOSION -> data.getOnExplosion();
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ScreenShakeType fromNetworkId(int id) {
        ScreenShakeType[] values = values();
        return id >= 0 && id < values.length ? values[id] : SHOOT;
    }
}
