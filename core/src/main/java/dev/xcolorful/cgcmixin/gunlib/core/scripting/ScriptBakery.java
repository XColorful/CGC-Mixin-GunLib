package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.script.DataScript;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 脚本烘焙器（对应上游 {@code ScriptBakery}）
 * <p>
 * 从 CGC 数据脚本管理器取出 {@code data/<ns>/scripts/*.lua} 的结果表，并把
 * {@code gunsmithlib_extension.script_param} 烘焙成 Lua 表。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 版：脚本读取使用 ResourceApi.getDataScript（仅服务端数据管理器持有脚本），客户端拿不到数据脚本时返回空",
        "脚本参数按 Map<String, Object> 烘焙；number 统一转为 Double，嵌套数组/对象转为 List/Map"
})
public final class ScriptBakery {

    public static final String MARKER_NAME = "GunsmithLib Script Bakery";

    private ScriptBakery() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record BakedScript(@Nullable LuaTable clazz, @NotNull LuaTable parameters) {
        public BakedScript {
            Objects.requireNonNull(parameters, "parameters");
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BakedScript createDefault() {
        return new BakedScript(null, new LuaTable());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<BakedScript> bake(@Nullable ResourceLocation scriptLocation,
                                             @Nullable Map<String, Object> parameters) {
        if (scriptLocation == null) {
            return Optional.empty();
        }
        DataScript script = ResourceApi.getDataScript(scriptLocation);
        if (script == null) {
            CgcmGunLib.LOGGER.warn("[{}] Script {} not found", MARKER_NAME, scriptLocation);
            return Optional.empty();
        }
        if (!script.isValid()) {
            CgcmGunLib.LOGGER.warn("[{}] Script {} is not valid", MARKER_NAME, scriptLocation);
            return Optional.empty();
        }
        LuaTable clazz = script.getResultTable();
        if (clazz == null) {
            CgcmGunLib.LOGGER.warn("[{}] Script {} produced no result table", MARKER_NAME, scriptLocation);
            return Optional.empty();
        }
        LuaTable luaParams = bakeParameters(parameters);
        return Optional.of(new BakedScript(clazz, luaParams));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static LuaTable bakeParameters(@Nullable Map<String, Object> javaParams) {
        LuaTable luaParams = new LuaTable();
        if (javaParams == null || javaParams.isEmpty()) {
            return luaParams;
        }
        for (Map.Entry<String, Object> entry : javaParams.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            LuaValue coerced = CoerceJavaToLua.coerce(entry.getValue());
            luaParams.set(entry.getKey(), coerced);
        }
        return luaParams;
    }
}
