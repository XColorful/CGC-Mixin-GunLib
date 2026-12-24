package dev.xcolorful.cgcmixin.gunlib.core.api.entity;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.PotionEffectData;

import java.util.List;

/**
 * 由 Mixin 在 CGC {@code GunProjectile} 上实现的药水效果缓存访问接口
 */
@NeedHumanReview
@PureAiGenerated(comments = {"在子弹发射创建时由 PotionEffectAggregator 汇总枪械 / 配件 / 弹药效果后写入，并随 NBT 保存 / 读取"})
public interface PotionEffectHolder {

    @NeedHumanReview
    @PureAiGenerated
    List<PotionEffectData> cgcm$getPotionEffects();

    @NeedHumanReview
    @PureAiGenerated
    void cgcm$setPotionEffects(List<PotionEffectData> effects);

    @NeedHumanReview
    @PureAiGenerated
    int cgcm$getPotionCloudDuration();

    @NeedHumanReview
    @PureAiGenerated
    void cgcm$setPotionCloudDuration(int duration);

    @NeedHumanReview
    @PureAiGenerated
    float cgcm$getPotionCloudMinSizeRate();

    @NeedHumanReview
    @PureAiGenerated
    void cgcm$setPotionCloudMinSizeRate(float rate);
}
