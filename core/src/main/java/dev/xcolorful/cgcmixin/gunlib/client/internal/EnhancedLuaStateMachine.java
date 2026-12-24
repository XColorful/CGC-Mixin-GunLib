package dev.xcolorful.cgcmixin.gunlib.client.internal;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.animation.statemachine.AnimStateMachine;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import net.minecraft.world.item.ItemStack;
import org.luaj.vm2.LuaTable;

import java.util.Optional;

/**
 * 由 Mixin 在 CGC {@code LuaAnimStateMachine} 上实现的脚本表访问接口
 * <p>
 * 对应上游 GunsmithLib {@code EnhancedLuaStateMachine}，用于在状态机外部取得构建状态机时使用的
 * Lua 脚本表，从而调用 HUD 与显示属性扩展钩子。
 */
@NeedHumanReview
@PureAiGenerated
public interface EnhancedLuaStateMachine {

    @NeedHumanReview
    @PureAiGenerated
    LuaTable gunsmithlib$getScript();

    @NeedHumanReview
    @PureAiGenerated
    void gunsmithlib$setScript(LuaTable value);

    @NeedHumanReview
    @PureAiGenerated
    static Optional<LuaTable> getScript(AnimStateMachine<?> asm) {
        return asm instanceof EnhancedLuaStateMachine enhanced
                ? Optional.ofNullable(enhanced.gunsmithlib$getScript())
                : Optional.empty();
    }

    @NeedHumanReview
    @PureAiGenerated
    static Optional<LuaTable> getScript(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(ClientResourceApi.getGunDisplayInstance(stack))
                .map(GunDisplayInstance::getAnimStateMachine)
                .flatMap(EnhancedLuaStateMachine::getScript);
    }
}
