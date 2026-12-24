package dev.xcolorful.cgcmixin.gunlib.core.api.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.luaj.vm2.LuaValue;

/**
 * 基于游戏刻的异步 API（v1）
 * <p>
 * 对应上游 {@code BetterAsyncAPI}。
 */
@NeedHumanReview
@PureAiGenerated
public interface BetterAsyncAPI {

    @NeedHumanReview
    @PureAiGenerated
    void gunsmith_asyncRunDelayed(LuaValue callback, int delayTicks, Object... params);

    @NeedHumanReview
    @PureAiGenerated
    void gunsmith_asyncRunCycled(LuaValue callback, int period, int count, Object... params);
}
