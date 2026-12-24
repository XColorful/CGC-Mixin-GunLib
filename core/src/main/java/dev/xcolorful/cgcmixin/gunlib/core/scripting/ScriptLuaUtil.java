package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.CoerceLuaToJava;

import java.util.ArrayList;
import java.util.List;

/**
 * Lua 值转换与 varargs 辅助（对应上游 {@code LuaUtil} / {@code GsScriptingUtil}）
 */
@NeedHumanReview
@PureAiGenerated
public final class ScriptLuaUtil {

    private ScriptLuaUtil() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LuaValue[] coerceArray(Object... objects) {
        if (objects == null) {
            return new LuaValue[0];
        }
        LuaValue[] values = new LuaValue[objects.length];
        for (int i = 0; i < objects.length; i++) {
            values[i] = CoerceJavaToLua.coerce(objects[i]);
        }
        return values;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Varargs varargsOf(Object... objects) {
        return LuaValue.varargsOf(coerceArray(objects));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Varargs varargsWithPrefix(Object prefix, Object... params) {
        if (params == null || params.length == 0) {
            return CoerceJavaToLua.coerce(prefix);
        }
        LuaValue[] values = new LuaValue[params.length + 1];
        values[0] = CoerceJavaToLua.coerce(prefix);
        for (int i = 0; i < params.length; i++) {
            values[i + 1] = CoerceJavaToLua.coerce(params[i]);
        }
        return LuaValue.varargsOf(values);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Varargs varargsWithPrefixAndCounter(Object prefix, int counter, Object... params) {
        if (params == null || params.length == 0) {
            return LuaValue.varargsOf(new LuaValue[]{CoerceJavaToLua.coerce(prefix), LuaValue.valueOf(counter)});
        }
        LuaValue[] values = new LuaValue[params.length + 2];
        values[0] = CoerceJavaToLua.coerce(prefix);
        values[1] = LuaValue.valueOf(counter);
        for (int i = 0; i < params.length; i++) {
            values[i + 2] = CoerceJavaToLua.coerce(params[i]);
        }
        return LuaValue.varargsOf(values);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LuaFunction checkFunction(LuaValue value) {
        if (value == null || !value.isfunction()) {
            return null;
        }
        return value.checkfunction();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static JsonElement lua2json(LuaValue value) {
        if (value == null || value.isnil()) {
            return JsonNull.INSTANCE;
        }
        if (value.isboolean()) {
            return new JsonPrimitive(value.toboolean());
        }
        if (value.isnumber()) {
            return new JsonPrimitive(value.todouble());
        }
        if (value.isstring()) {
            return new JsonPrimitive(value.tojstring());
        }
        if (value.istable()) {
            LuaTable table = value.checktable();
            if (isArray(table)) {
                JsonArray array = new JsonArray();
                List<Integer> indices = new ArrayList<>();
                LuaValue[] keys = table.keys();
                for (LuaValue key : keys) {
                    if (key.isint()) {
                        indices.add(key.toint());
                    }
                }
                for (int i = 0; i < indices.size(); i++) {
                    for (int j = i + 1; j < indices.size(); j++) {
                        if (indices.get(j) < indices.get(i)) {
                            int tmp = indices.get(i);
                            indices.set(i, indices.get(j));
                            indices.set(j, tmp);
                        }
                    }
                }
                int lastIndex = 1;
                for (Integer index : indices) {
                    while (lastIndex < index) {
                        array.add(JsonNull.INSTANCE);
                        lastIndex++;
                    }
                    array.add(lua2json(table.get(index)));
                    lastIndex = index + 1;
                }
                return array;
            }
            JsonObject object = new JsonObject();
            for (LuaValue key : table.keys()) {
                object.add(key.tojstring(), lua2json(table.get(key)));
            }
            return object;
        }
        return JsonNull.INSTANCE;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isArray(LuaTable table) {
        for (LuaValue key : table.keys()) {
            if (!key.isint()) {
                return false;
            }
        }
        return true;
    }

    /**
     * 把 Lua 表转为 JSON 数组：数组表直接转换，单个对象表包装为单元素数组
     */
    @NeedHumanReview
    @PureAiGenerated
    public static JsonArray luaToJsonArray(LuaValue value) {
        JsonElement element = lua2json(value);
        if (element.isJsonArray()) {
            return element.getAsJsonArray();
        }
        JsonArray array = new JsonArray();
        if (!element.isJsonNull()) {
            array.add(element);
        }
        return array;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LuaTable tableOf(Object... keyValues) {
        LuaTable table = new LuaTable();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            table.set(String.valueOf(keyValues[i]), CoerceJavaToLua.coerce(keyValues[i + 1]));
        }
        return table;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Object luaToJava(LuaValue value, Class<?> type) {
        return CoerceLuaToJava.coerce(value, type);
    }

    /**
     * F26 将脚本返回值转换为指定 Java 类型；转换失败时返回 fallback
     */
    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static <T> T coerceResult(LuaValue result, Class<T> type, T fallback) {
        if (result == null || result.isnil()) {
            return fallback;
        }
        try {
            Object coerced = CoerceLuaToJava.coerce(result, type);
            if (type.isInstance(coerced)) {
                return type.cast(coerced);
            }
        } catch (Exception ignored) {
        }
        if (result.isnumber()) {
            double number = result.todouble();
            if (type == Float.class) {
                return (T) Float.valueOf((float) number);
            }
            if (type == Double.class) {
                return (T) Double.valueOf(number);
            }
            if (type == Integer.class) {
                return (T) Integer.valueOf((int) number);
            }
            if (type == Long.class) {
                return (T) Long.valueOf((long) number);
            }
            if (type == Short.class) {
                return (T) Short.valueOf((short) number);
            }
            if (type == Byte.class) {
                return (T) Byte.valueOf((byte) number);
            }
        }
        if (result.isboolean() && type == Boolean.class) {
            return (T) Boolean.valueOf(result.toboolean());
        }
        return fallback;
    }
}
