package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.luaj.vm2.LuaValue;

/**
 * 异步执行扩展（对应上游 {@code BetterAsyncExtension}）
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface BetterAsyncExtension {

    @NeedHumanReview
    @PureAiGenerated
    void async_run_delayed(LuaValue callback, int delayTicks, Object... params);

    @NeedHumanReview
    @PureAiGenerated
    void async_run_cycled(LuaValue callback, int period, int count, Object... params);
}
