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

    void set_energy_stored(long value);

    default long extract_energy(long wantedAmount) {
        return this.extract_energy(wantedAmount, false);
    }

    long extract_energy(long wantedAmount, boolean simulate);

    default long receive_energy(long givenAmount) {
        return this.receive_energy(givenAmount, false);
    }

    long receive_energy(long givenAmount, boolean simulate);

    default long privileged_extract_energy(long wantedAmount) {
        return this.privileged_extract_energy(wantedAmount, false);
    }

    long privileged_extract_energy(long wantedAmount, boolean simulate);

    default long privileged_receive_energy(long givenAmount) {
        return this.privileged_receive_energy(givenAmount, false);
    }

    long privileged_receive_energy(long givenAmount, boolean simulate);
}
