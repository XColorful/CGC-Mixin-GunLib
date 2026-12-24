package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.script.LuaLibrary;
import dev.xcolorful.customgun.core.resource.data.ScriptManager;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.GunsmithLibLuaLibrary;
import org.luaj.vm2.Globals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 向 CGC 标准 Lua 沙箱注入 GunsmithLib 常量、回调入口与标准库
 * <p>
 * 对应上游 {@code MixinScriptManager}；{@code ClientScriptManager.secureStandardGlobals}
 * 直接委托本方法，因此服务端逻辑脚本与客户端动画脚本都会注入。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "严格档（strict=true，仅表达式求值）不注入，避免污染表达式沙箱",
        "注入点在 secureGlobals RETURN，保证 CGC 原有 LuaLibrary 已安装完毕"
})
@Mixin(value = ScriptManager.class, remap = false)
public abstract class ScriptManagerScriptingMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "secureGlobals", at = @At("RETURN"))
    private static void cgcm$installGunsmithLibScripting(List<LuaLibrary> libraries, boolean strict,
                                                         CallbackInfoReturnable<Globals> cir) {
        if (strict) {
            return;
        }
        Globals globals = cir.getReturnValue();
        if (globals != null) {
            GunsmithLibLuaLibrary.install(globals);
        }
    }
}
