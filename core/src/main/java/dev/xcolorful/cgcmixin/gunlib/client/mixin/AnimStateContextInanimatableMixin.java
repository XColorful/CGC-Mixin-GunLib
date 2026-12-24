package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.internal.InanimatableContext;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.animation.statemachine.AnimStateContext;
import dev.xcolorful.customgun.client.api.animation.statemachine.AnimStateMachine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 禁止在 {@link InanimatableContext} 上执行动画相关方法
 * <p>
 * 对应上游 GunsmithLib {@code MixinAnimationStateContext}。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AnimStateContext.class, remap = false)
public abstract class AnimStateContextInanimatableMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "checkStateMachine", at = @At("HEAD"), remap = false)
    private void cgcm$throwForInanimatableContext(CallbackInfoReturnable<AnimStateMachine<?>> cir) {
        if ((Object) this instanceof InanimatableContext) {
            throw new UnsupportedOperationException("This context does not support animating");
        }
    }
}
