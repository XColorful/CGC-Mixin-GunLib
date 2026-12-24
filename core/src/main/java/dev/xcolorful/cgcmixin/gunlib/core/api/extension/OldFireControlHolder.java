package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 由 Mixin 在 CGC {@code GunData} 上实现的旧版火控数据访问接口
 */
@NeedHumanReview
@PureAiGenerated
public interface OldFireControlHolder {

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    OldFireControlData cgcm$getOldFireControlData();

    @NeedHumanReview
    @PureAiGenerated
    void cgcm$setOldFireControlData(@Nullable OldFireControlData data);
}
