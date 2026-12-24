package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 安全距离作用对象，对应上游 {@code SafetyDistanceFlag}。
 * <p>
 * 上游使用字符串包装类型以便数据包自由扩展未知标记；本实现仅识别三种已知标记，未知标记在解析时忽略。
 */
@NeedHumanReview
@PureAiGenerated
public record SafetyDistanceFlag(String name) {

    public static final SafetyDistanceFlag PREVENTS_AIRBURST_RANGEFINDING =
            new SafetyDistanceFlag("prevents_airburst_rangefindinng");
    public static final SafetyDistanceFlag PREVENTS_PROXIMITY_FUSE =
            new SafetyDistanceFlag("prevents_proximity_fuse");
    public static final SafetyDistanceFlag PREVENTS_EXPLOSION =
            new SafetyDistanceFlag("prevents_explosion");

    @NeedHumanReview
    @PureAiGenerated
    public static SafetyDistanceFlag fromName(String name) {
        if (PREVENTS_AIRBURST_RANGEFINDING.name.equals(name)) {
            return PREVENTS_AIRBURST_RANGEFINDING;
        }
        if (PREVENTS_PROXIMITY_FUSE.name.equals(name)) {
            return PREVENTS_PROXIMITY_FUSE;
        }
        if (PREVENTS_EXPLOSION.name.equals(name)) {
            return PREVENTS_EXPLOSION;
        }
        return new SafetyDistanceFlag(name);
    }
}
