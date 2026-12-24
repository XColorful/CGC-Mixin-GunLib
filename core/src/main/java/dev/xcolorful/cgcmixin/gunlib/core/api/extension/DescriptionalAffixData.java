package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * gun display 扩展中的 {@code descriptional_affixes} 配置：
 * {@code before} / {@code after} / {@code replace} 文本行（本地化键或字面量）。
 */
@NeedHumanReview
@PureAiGenerated
public final class DescriptionalAffixData {

    private final @Nullable List<String> before;
    private final @Nullable List<String> after;
    private final @Nullable List<String> replace;

    private DescriptionalAffixData(@Nullable List<String> before,
                                   @Nullable List<String> after,
                                   @Nullable List<String> replace) {
        this.before = before;
        this.after = after;
        this.replace = replace;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DescriptionalAffixData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.descriptional_affixes must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        return new DescriptionalAffixData(
                readLines(object, "before"),
                readLines(object, "after"),
                readLines(object, "replace"));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable List<String> readLines(JsonObject object, String key) {
        String[] array = ExtensionJson.getStringArray(object, key, null);
        return array == null ? null : List.of(array);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<List<String>> getBefore() {
        return Optional.ofNullable(this.before);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<List<String>> getAfter() {
        return Optional.ofNullable(this.after);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<List<String>> getReplace() {
        return Optional.ofNullable(this.replace);
    }
}
