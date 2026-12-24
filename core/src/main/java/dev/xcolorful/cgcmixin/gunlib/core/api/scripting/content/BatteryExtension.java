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

    default long energy_stored() {
        return this.get_energy_stored();
    }

    long get_energy_stored();

    long get_configured_battery_capacity();

    long get_configured_max_energy_input_speed();

    long get_configured_max_energy_output_speed();
}
