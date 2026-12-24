package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.luaj.vm2.LuaValue;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 脚本回调注册与查询入口（F24）
 * <p>
 * 脚本可通过全局函数 {@code gunsmithlib_register_callback(name, fn)} /
 * {@code gunsmithlib_get_callback(name)} 注册与查询回调；Java 侧也通过本类注册与触发，
 * 为 F26 弹药 / 配件脚本提供基础容器。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "回调表为进程级全局表，按名称唯一；同名注册会覆盖旧回调",
        "未做运行时验证：Lua 沙箱内全局函数注入与跨脚本回调调用待实测"
})
public final class ScriptCallbackRegistry {

    private static final Map<String, LuaValue> CALLBACKS = new ConcurrentHashMap<>();

    private ScriptCallbackRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(String name, LuaValue callback) {
        if (name == null || name.isEmpty() || callback == null || !callback.isfunction()) {
            return;
        }
        CALLBACKS.put(name, callback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unregister(String name) {
        return name != null && CALLBACKS.remove(name) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LuaValue get(String name) {
        return name != null ? CALLBACKS.get(name) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LuaValue invoke(String name, Object... args) {
        LuaValue callback = get(name);
        if (callback == null) {
            return LuaValue.NIL;
        }
        return callback.invoke(ScriptLuaUtil.varargsOf(args)).arg1();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int size() {
        return CALLBACKS.size();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        CALLBACKS.clear();
    }
}
