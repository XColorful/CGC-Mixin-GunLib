package dev.xcolorful.cgcmixin.gunlib.client.config;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * F21 弹药类型 HUD（名称 / 图标）显示模式
 * <p>
 * 对应上游 GunsmithLib {@code GunsmithClientConfig.AmmoTypeHudMode}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 GunsmithClientConfig.AmmoTypeHudMode"})
public enum AmmoTypeHudMode {
    DISABLE,
    ENABLE,
    STYLED,
}
