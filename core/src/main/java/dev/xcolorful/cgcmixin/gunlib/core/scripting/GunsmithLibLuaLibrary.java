package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.GunsmithLibScriptingConstants;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

import java.util.HashMap;
import java.util.Map;

/**
 * 向 CGC Lua 沙箱安装 GunsmithLib 脚本常量与扩展标准库
 * <p>
 * 对应上游 {@code MixinScriptManager} / {@code GunsmithLuaLib}；由
 * {@code ScriptManagerScriptingMixin} 在非严格沙箱创建后调用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "F24 阶段只安装常量与回调注册全局函数；F25 在同一入口追加 gunsmithlib 标准库表",
        "由 ScriptManager.secureGlobals（服务端与客户端共用）注入，双端脚本都可读取常量"
})
public final class GunsmithLibLuaLibrary {

    private static final Map<String, Object> CONSTANTS = buildConstants();

    private GunsmithLibLuaLibrary() {
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Map<String, Object> buildConstants() {
        Map<String, Object> map = new HashMap<>();
        map.put("GUNSMITHLIB_INSTALLED", GunsmithLibScriptingConstants.GUNSMITHLIB_INSTALLED);
        map.put("GUNSMITHLIB_MAJOR_VERSION", GunsmithLibScriptingConstants.GUNSMITHLIB_MAJOR_VERSION);
        map.put("GUNSMITHLIB_MINOR_VERSION", GunsmithLibScriptingConstants.GUNSMITHLIB_MINOR_VERSION);
        map.put("GUNSMITHLIB_PATCH_VERSION", GunsmithLibScriptingConstants.GUNSMITHLIB_PATCH_VERSION);
        map.put("GUNSMITHLIB_GAME_MAJOR_VERSION", GunsmithLibScriptingConstants.GUNSMITHLIB_GAME_MAJOR_VERSION);
        map.put("GUNSMITHLIB_GAME_MINOR_VERSION", GunsmithLibScriptingConstants.GUNSMITHLIB_GAME_MINOR_VERSION);
        map.put("GUNSMITHLIB_GAME_PATCH_VERSION", GunsmithLibScriptingConstants.GUNSMITHLIB_GAME_PATCH_VERSION);
        map.put("GUNSMITHLIB_INPUT_COOLDOWN_START", GunsmithLibScriptingConstants.GUNSMITHLIB_INPUT_COOLDOWN_START);
        map.put("GUNSMITHLIB_INPUT_SHIELD_BLOCKS_DAMAGE", GunsmithLibScriptingConstants.GUNSMITHLIB_INPUT_SHIELD_BLOCKS_DAMAGE);
        map.put("GUNSMITHLIB_INPUT_SHIELD_BLOCKS_BULLET", GunsmithLibScriptingConstants.GUNSMITHLIB_INPUT_SHIELD_BLOCKS_BULLET);
        map.put("GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED", GunsmithLibScriptingConstants.GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED);
        map.put("GUNSMITHLIB_INPUT_VARIANT_SWITCHED", GunsmithLibScriptingConstants.GUNSMITHLIB_INPUT_VARIANT_SWITCHED);
        map.put("GUNSMITHLIB_INPUT_BEGIN_CHARGING", GunsmithLibScriptingConstants.GUNSMITHLIB_INPUT_BEGIN_CHARGING);
        return map;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void install(LuaValue env) {
        if (env == null) {
            return;
        }
        for (Map.Entry<String, Object> entry : CONSTANTS.entrySet()) {
            env.set(entry.getKey(), CoerceJavaToLua.coerce(entry.getValue()));
        }
        installCallbackFunctions(env);
        GunsmithLibStdlib.install(env);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void installCallbackFunctions(LuaValue env) {
        installCallbackFunction(env, "gunsmithlib_register_callback", args -> {
            String name = args.checkjstring(1);
            LuaValue callback = args.arg(2);
            if (!callback.isfunction()) {
                throw new LuaError("gunsmithlib_register_callback: callback must be a function");
            }
            ScriptCallbackRegistry.register(name, callback);
            return LuaValue.TRUE;
        });
        installCallbackFunction(env, "gunsmithlib_unregister_callback", args -> {
            ScriptCallbackRegistry.unregister(args.checkjstring(1));
            return LuaValue.TRUE;
        });
        installCallbackFunction(env, "gunsmithlib_get_callback", args -> {
            LuaValue callback = ScriptCallbackRegistry.get(args.checkjstring(1));
            return callback != null ? callback : LuaValue.NIL;
        });
    }

    private interface CallbackBody {
        LuaValue invoke(Varargs args);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void installCallbackFunction(LuaValue env, String name, CallbackBody body) {
        env.set(name, new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                return body.invoke(args);
            }
        });
    }
}
