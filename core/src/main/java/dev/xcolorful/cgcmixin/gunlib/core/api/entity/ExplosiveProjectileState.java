package dev.xcolorful.cgcmixin.gunlib.core.api.entity;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 实现该接口的 CGC 枪射物可保存 F13 爆炸弹药运行时状态
 */
@NeedHumanReview
@PureAiGenerated
public interface ExplosiveProjectileState {

    @NeedHumanReview
    @PureAiGenerated
    ExplosiveBulletData cgcm$getExplosiveBulletData();
}
