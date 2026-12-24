package dev.xcolorful.cgcmixin.gunlib.client.scripting;

import dev.xcolorful.cgcmixin.gunlib.client.internal.InanimatableContext;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;

/**
 * 无可动画模型时传递给显示属性脚本的枪械脚本上下文
 * <p>
 * 对应上游 GunsmithLib {@code ClientGunScriptingAPI}。此类没有绑定状态机，
 * 调用动画相关方法会由 {@code AnimStateContextInanimatableMixin} 抛出
 * {@link UnsupportedOperationException}。
 */
@NeedHumanReview
@PureAiGenerated
public class ClientGunScriptingAPI extends GunAnimStateContext implements InanimatableContext {
}
