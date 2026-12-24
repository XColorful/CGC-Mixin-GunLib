package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

import java.util.Objects;

/**
 * 枪械同步数据只读视图（对应上游 {@code SyncedDataView}）
 * <p>
 * 数据存放在当前枪械物品 NBT 的 {@code gunsmithlib:synced_ints/doubles/strings} 子标签中。
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface SyncedDataView {

    @NeedHumanReview
    @PureAiGenerated
    default int get_int(String key) {
        return Objects.requireNonNull(this.optional_get_int(key), () -> "Int key " + key + " does not exist");
    }

    @NeedHumanReview
    @PureAiGenerated
    default double get_number(String key) {
        return Objects.requireNonNull(this.optional_get_number(key), () -> "Number key " + key + " does not exist");
    }

    @NeedHumanReview
    @PureAiGenerated
    default String get_string(String key) {
        return Objects.requireNonNull(this.optional_get_string(key), () -> "String key " + key + " does not exist");
    }

    @NeedHumanReview
    @PureAiGenerated
    Integer optional_get_int(String key);

    @NeedHumanReview
    @PureAiGenerated
    Double optional_get_number(String key);

    @NeedHumanReview
    @PureAiGenerated
    String optional_get_string(String key);
}
