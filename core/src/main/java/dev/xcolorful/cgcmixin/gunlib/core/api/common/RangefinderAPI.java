package dev.xcolorful.cgcmixin.gunlib.core.api.common;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 测距 API（对应上游 {@code mod.chloeprime.gunsmithlib.api.common.RangefinderAPI}）。
 * <p>
 * 供脚本系统（F24 / F25）包装对象实现；CGC 尚未实现脚本上下文，本接口先保留公共形状。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"上游接口形状；具体脚本绑定由 F24 / F25 提供，底层调用 RangefinderSupport#getEstimatedRange"})
public interface RangefinderAPI {

    /**
     * 获取这把武器预估的射程（按当前子弹穿透数量）
     */
    @NeedHumanReview
    @PureAiGenerated
    double gunsmith_getEstimatedRange();

    /**
     * 获取这把武器在指定穿透数量下预估的射程
     *
     * @param pierce 能穿透多少个敌人，1 = 能穿透一个或击中两个敌人
     */
    @NeedHumanReview
    @PureAiGenerated
    double gunsmith_getEstimatedRange(int pierce);
}
