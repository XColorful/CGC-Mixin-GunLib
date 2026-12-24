package dev.xcolorful.cgcmixin.gunlib.core.api.energy;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 可写入的 64 位能量存储（对应上游 GunsmithLib {@code MutableLongEnergyStorage}）
 */
@NeedHumanReview
@PureAiGenerated
public interface MutableLongEnergyStorage extends LongEnergyStorage {

    /**
     * 覆盖当前存储能量
     */
    @NeedHumanReview
    @PureAiGenerated
    void setEnergyStoredL(long value);
}
