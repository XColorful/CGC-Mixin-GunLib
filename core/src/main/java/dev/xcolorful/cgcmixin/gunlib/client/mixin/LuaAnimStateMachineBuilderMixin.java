package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.internal.EnhancedLuaStateMachine;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import org.luaj.vm2.LuaTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 捕获 {@code LuaAnimStateMachine.Builder#setLuaScripts} 传入的脚本表，并在 {@code build()} 后附加到状态机
 * <p>
 * 对应上游 GunsmithLib {@code MixinLuaStateMachineFactory}。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LuaAnimStateMachine.Builder.class, remap = false)
public abstract class LuaAnimStateMachineBuilderMixin {

    @Unique
    private LuaTable cgcm$script;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "setLuaScripts", at = @At("HEAD"), remap = false)
    private void cgcm$captureScript(LuaTable table, CallbackInfoReturnable<LuaAnimStateMachine.Builder<?>> cir) {
        this.cgcm$script = table;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "build", at = @At("RETURN"), remap = false)
    private void cgcm$attachScript(CallbackInfoReturnable<LuaAnimStateMachine<?>> cir) {
        if (cir.getReturnValue() instanceof EnhancedLuaStateMachine enhanced) {
            enhanced.gunsmithlib$setScript(this.cgcm$script);
        }
    }
}
