package dev.xcolorful.cgcmixin.gunlib.core.api.energy;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 64 位长整型能量存储接口（对应上游 GunsmithLib {@code LongEnergyStorage}）。
 * <p>
 * 为避免 core 引入平台 import，本接口仅声明 long 方法，不继承 Forge {@code IEnergyStorage}；
 * Forge Energy 适配由平台层能力包装完成，对 int 接口进行饱和转换。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：移除对 Forge IEnergyStorage 的继承，由 forge 模块包装暴露 int 接口"})
public interface LongEnergyStorage {

    /**
     * 存入能量，返回实际（或模拟时将会）接收的能量。
     */
    @NeedHumanReview
    @PureAiGenerated
    long receiveEnergyL(long maxReceive, boolean simulate);

    /**
     * 抽取能量，返回实际（或模拟时将会）抽取的能量。
     */
    @NeedHumanReview
    @PureAiGenerated
    long extractEnergyL(long maxExtract, boolean simulate);

    /**
     * 当前存储能量。
     */
    @NeedHumanReview
    @PureAiGenerated
    long getEnergyStoredL();

    /**
     * 最大可存储能量。
     */
    @NeedHumanReview
    @PureAiGenerated
    long getMaxEnergyStoredL();
}
