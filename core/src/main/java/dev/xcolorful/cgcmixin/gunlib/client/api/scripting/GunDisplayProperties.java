package dev.xcolorful.cgcmixin.gunlib.client.api.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;


import java.awt.*;

/**
 * 可被状态脚本 modify_display_property 修改的属性列表。
 *
 * @since 6.2
 */
@NeedHumanReview
@PureAiGenerated
public final class GunDisplayProperties {
    /**
     * 这个属性在渲染右下角 HUD 和枪械 Tooltip 时都会触发。
     * <p>
     * {@code "gunsmithlib_displayed_ammo_amount"}
     */
    @MaybeInanimatable
    public static final String AMMO_AMOUNT = "gunsmithlib_displayed_ammo_amount";

    /**
     * 耐久条长度。
     * 默认值为 {@code -1}，如果返回值小于 {@code 0} 则不修改耐久条。
     * <p>
     * {@code "gunsmithlib_durability_bar_length"}
     */
    @MaybeInanimatable
    public static final String DUR_BAR_LENGTH = "gunsmithlib_durability_bar_length";

    /**
     * 耐久条颜色。
     * <p>
     * {@code "gunsmithlib_durability_bar_color"}
     */
    @MaybeInanimatable
    public static final String DUR_BAR_COLOR = "gunsmithlib_durability_bar_color";

    private GunDisplayProperties() {
    }
}
