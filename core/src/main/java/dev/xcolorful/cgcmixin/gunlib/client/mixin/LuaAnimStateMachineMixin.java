package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.internal.EnhancedLuaStateMachine;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import org.luaj.vm2.LuaTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 给 CGC {@link LuaAnimStateMachine} 附加构建时使用的 Lua 脚本表，供 F27 HUD / 显示属性钩子调用
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LuaAnimStateMachine.class, remap = false)
public class LuaAnimStateMachineMixin implements EnhancedLuaStateMachine {

    @Unique
    private LuaTable cgcm$script;

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public LuaTable gunsmithlib$getScript() {
        return this.cgcm$script;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void gunsmithlib$setScript(LuaTable value) {
        this.cgcm$script = value;
    }
}
