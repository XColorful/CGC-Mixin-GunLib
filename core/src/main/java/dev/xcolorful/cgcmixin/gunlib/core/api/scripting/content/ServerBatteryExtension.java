package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 服务端可写入的电池 API（对应上游 {@code ServerBatteryExtension}）
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface ServerBatteryExtension extends BatteryExtension {

    @NeedHumanReview
    @PureAiGenerated
    void set_energy_stored(long value);

    @NeedHumanReview
    @PureAiGenerated
    default long extract_energy(long wantedAmount) {
        return this.extract_energy(wantedAmount, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    long extract_energy(long wantedAmount, boolean simulate);

    @NeedHumanReview
    @PureAiGenerated
    default long receive_energy(long givenAmount) {
        return this.receive_energy(givenAmount, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    long receive_energy(long givenAmount, boolean simulate);

    @NeedHumanReview
    @PureAiGenerated
    default long privileged_extract_energy(long wantedAmount) {
        return this.privileged_extract_energy(wantedAmount, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    long privileged_extract_energy(long wantedAmount, boolean simulate);

    @NeedHumanReview
    @PureAiGenerated
    default long privileged_receive_energy(long givenAmount) {
        return this.privileged_receive_energy(givenAmount, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    long privileged_receive_energy(long givenAmount, boolean simulate);
}
