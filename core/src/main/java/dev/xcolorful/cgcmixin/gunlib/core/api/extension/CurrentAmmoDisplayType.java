package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * 客户端枪械显示扩展 {@code current_ammo_display_type} 的取值
 * <p>
 * 对应上游 GunsmithLib {@code CurrentAmmoDisplayType}：{@code default} 时充电武器显示电池，
 * 否则显示计数器；{@code battery} 强制电池；{@code counter} 强制计数器。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 GunsmithLib CurrentAmmoDisplayType 枚举"})
public enum CurrentAmmoDisplayType {
    DEFAULT("default"),
    BATTERY("battery"),
    COUNTER("counter");

    private final String jsonName;

    CurrentAmmoDisplayType(String jsonName) {
        this.jsonName = jsonName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getJsonName() {
        return this.jsonName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CurrentAmmoDisplayType fromString(@Nullable String name) {
        if (name == null) {
            return null;
        }
        String normalized = name.toLowerCase(Locale.ROOT);
        for (CurrentAmmoDisplayType type : values()) {
            if (type.jsonName.equals(normalized)) {
                return type;
            }
        }
        return null;
    }
}
