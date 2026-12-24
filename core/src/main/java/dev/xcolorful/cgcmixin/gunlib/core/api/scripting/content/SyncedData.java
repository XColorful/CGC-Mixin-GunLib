package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 枪械同步数据可写接口（对应上游 {@code SyncedData}）
 * <p>
 * 仅在服务端（逻辑脚本）可写；客户端调用写入方法会抛出异常。
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface SyncedData extends SyncedDataView {

    @NeedHumanReview
    @PureAiGenerated
    void set_int(String key, int value);

    @NeedHumanReview
    @PureAiGenerated
    void set_number(String key, double value);

    @NeedHumanReview
    @PureAiGenerated
    void set_string(String key, String value);
}
