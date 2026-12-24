package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 由 Mixin 在 CGC {@code ResourcePojo} 上实现的扩展数据访问接口
 */
@NeedHumanReview
@PureAiGenerated
public interface GunsmithLibExtensionHolder {

    @NeedHumanReview
    @PureAiGenerated
    @Nullable GunsmithLibSharedDataExtension getGunsmithLibExtension();

    @NeedHumanReview
    @PureAiGenerated
    void setGunsmithLibExtension(@Nullable GunsmithLibSharedDataExtension extension);
}
