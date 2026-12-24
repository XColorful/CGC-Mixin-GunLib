package dev.xcolorful.cgcmixin.gunlib.client.api.display;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import org.jetbrains.annotations.Nullable;

/**
 * 由 Mixin 在 CGC {@code GunDisplayInstance} 上实现的显示实例扩展接口
 * <p>
 * 对应上游 GunsmithLib {@code EnhancedGunDisplayInstance}：除扩展字段外支持变体家族覆盖
 * 模型 / 动画状态机（供 F08 变体系统通过 {@link GunDisplayExtensionApi} 共用）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 EnhancedGunDisplayInstance 的 gunsmith$acceptOverride"})
public interface EnhancedGunDisplayInstance extends EnhancedGunDisplay {

    @NeedHumanReview
    @PureAiGenerated
    void cgcm$acceptOverride(@Nullable GunDisplayInstance override);
}
