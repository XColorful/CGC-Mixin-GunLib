package dev.xcolorful.cgcmixin.gunlib.core.api.energy;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 枪械电池能量存储（对应上游 GunsmithLib {@code GunEnergyStorage}）
 * <p>
 * {@code privileged*} 方法忽略充放电速度上限，供脚本用于开火消耗等场景。
 */
@NeedHumanReview
@PureAiGenerated
public interface GunEnergyStorage extends MutableLongEnergyStorage {

    /**
     * 无视充电速度上限存入能量
     */
    @NeedHumanReview
    @PureAiGenerated
    long privilegedReceiveEnergyL(long maxReceive, boolean simulate);

    /**
     * 无视放电速度上限抽取能量
     */
    @NeedHumanReview
    @PureAiGenerated
    long privilegedExtractEnergyL(long maxExtract, boolean simulate);
}
