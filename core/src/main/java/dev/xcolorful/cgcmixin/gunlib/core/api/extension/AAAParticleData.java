package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * {@code hit_particles} / {@code shoot_particles} / {@code bullet_trails} 条目中的
 * {@code aaa_particle_data}（AAA Particles / Effekseer 粒子附加数据）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 AAAParticleData",
        "parameters 为传给 Effekseer 粒子的动态输入（通常 4 个），triggers 为粒子生成时触发的 Effekseer 触发器"
})
public final class AAAParticleData {

    private final float scale;
    private final float[] parameters;
    private final int[] triggers;

    private AAAParticleData(float scale, float[] parameters, int[] triggers) {
        this.scale = scale;
        this.parameters = parameters;
        this.triggers = triggers;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable AAAParticleData fromJson(@Nullable JsonElement element, String path) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException(path + " must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        float scale = ExtensionJson.getFloat(object, "scale", 1.0F);
        float[] parameters = parseFloatArray(object, "parameters", path);
        int[] triggers = parseIntArray(object, "triggers", path);
        return new AAAParticleData(scale, parameters, triggers);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float[] parseFloatArray(JsonObject object, String key, String path) {
        if (!ExtensionJson.hasValue(object, key)) {
            return new float[0];
        }
        JsonElement element = object.get(key);
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException(path + "." + key + " must be an array of numbers");
        }
        JsonArray array = element.getAsJsonArray();
        float[] result = new float[array.size()];
        for (int i = 0; i < result.length; i++) {
            JsonElement item = array.get(i);
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException(path + "." + key + "[" + i + "] must be a number");
            }
            result[i] = item.getAsFloat();
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int[] parseIntArray(JsonObject object, String key, String path) {
        if (!ExtensionJson.hasValue(object, key)) {
            return new int[0];
        }
        JsonElement element = object.get(key);
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException(path + "." + key + " must be an array of integers");
        }
        JsonArray array = element.getAsJsonArray();
        int[] result = new int[array.size()];
        for (int i = 0; i < result.length; i++) {
            JsonElement item = array.get(i);
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException(path + "." + key + "[" + i + "] must be an integer");
            }
            double value = item.getAsDouble();
            if (value != Math.rint(value) || value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
                throw new IllegalArgumentException(path + "." + key + "[" + i + "] must be an integer");
            }
            result[i] = (int) value;
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getScale() {
        return this.scale;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float[] getParameters() {
        return this.parameters.clone();
    }

    @NeedHumanReview
    @PureAiGenerated
    public int[] getTriggers() {
        return this.triggers.clone();
    }
}
