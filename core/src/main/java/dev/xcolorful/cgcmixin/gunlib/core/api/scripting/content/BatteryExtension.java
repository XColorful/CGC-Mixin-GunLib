package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 新版电池只读 API（对应上游 {@code BatteryExtension}）
 * <p>
 * 数据来自 F10 {@code EnergyWeaponV2Storage}（NBT {@code gunsmithlib:energy_v2_stored}）。
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface BatteryExtension {

    @NeedHumanReview
    @PureAiGenerated
    default long energy_stored() {
        return this.get_energy_stored();
    }

    @NeedHumanReview
    @PureAiGenerated
    long get_energy_stored();

    @NeedHumanReview
    @PureAiGenerated
    long get_configured_battery_capacity();

    @NeedHumanReview
    @PureAiGenerated
    long get_configured_max_energy_input_speed();

    @NeedHumanReview
    @PureAiGenerated
    long get_configured_max_energy_output_speed();
}
