package dev.xcolorful.cgcmixin.gunlib.client.api.display;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunDisplayExtensionData;
import org.jetbrains.annotations.Nullable;

/**
 * 由 Mixin 在 CGC {@code GunDisplay} 上实现的显示扩展访问接口
 * <p>
 * 对应上游 GunsmithLib {@code EnhancedGunDisplay}；扩展数据实际由 ResourcePojoMixin 解析挂载。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：对应上游 EnhancedGunDisplay，数据来源为 ResourcePojo 上的 gunsmithlib_extension"})
public interface EnhancedGunDisplay {

    @NeedHumanReview
    @PureAiGenerated
    @Nullable GunDisplayExtensionData getGunsmithLibDisplayExtension();
}
