package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * {@code gunsmithlib_extension} 内部使用的严格 JSON 字段读取工具
 */
@NeedHumanReview
@PureAiGenerated
final class ExtensionJson {

    private ExtensionJson() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static @Nullable String getString(JsonObject object, String key, @Nullable String defaultValue) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(key + " must be a string");
        }
        return element.getAsString();
    }

    @NeedHumanReview
    @PureAiGenerated
    static float getFloat(JsonObject object, String key, float defaultValue) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(key + " must be a number");
        }
        return element.getAsFloat();
    }

    static boolean hasValue(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull();
    }

    static String[] getStringArray(JsonObject object, String key, String[] defaultValue) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException(key + " must be an array of strings");
        }
        JsonArray array = element.getAsJsonArray();
        String[] result = new String[array.size()];
        for (int i = 0; i < result.length; i++) {
            JsonElement item = array.get(i);
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException(key + "[" + i + "] must be a string");
            }
            result[i] = item.getAsString();
        }
        return result;
    }

    static double getDouble(JsonObject object, String key, double defaultValue) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(key + " must be a number");
        }
        return element.getAsDouble();
    }

    static int getInt(JsonObject object, String key, int defaultValue) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(key + " must be a number");
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        double value = primitive.getAsDouble();
        if (value != Math.rint(value) || value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(key + " must be an integer");
        }
        return (int) value;
    }

    @NeedHumanReview
    @PureAiGenerated
    static long getLong(JsonObject object, String key, long defaultValue) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(key + " must be a number");
        }
        double value = element.getAsDouble();
        if (value != Math.rint(value) || value < Long.MIN_VALUE || value > Long.MAX_VALUE) {
            throw new IllegalArgumentException(key + " must be an integer");
        }
        return (long) value;
    }

    static boolean getBoolean(JsonObject object, String key, boolean defaultValue) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(key + " must be a boolean");
        }
        return element.getAsBoolean();
    }
}
