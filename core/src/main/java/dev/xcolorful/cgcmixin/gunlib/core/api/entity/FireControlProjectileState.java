package dev.xcolorful.cgcmixin.gunlib.core.api.entity;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 实现该接口的 CGC 枪射物可保存 F12 火控运行时状态
 */
@NeedHumanReview
@PureAiGenerated
public interface FireControlProjectileState {

    @NeedHumanReview
    @PureAiGenerated
    FireControlBulletData cgcm$getFireControlData();
}
