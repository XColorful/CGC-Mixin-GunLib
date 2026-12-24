package dev.xcolorful.cgcmixin.gunlib.core.api.minecraft.input;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class CustomInputKeyTag {

    // 保持上游 gunsmithlib 键位名以兼容既有按键配置
    public static final String PREFIX = "key." + CgcmGunLib.MOD_ID_OLD1 + ".";

    public static final String BALLISTIC_COMPUTER = "ballistic_computer";
    public static final String SWITCH_PART_OR_AMMO_TYPE = "switch_part_or_ammo_type";

    private CustomInputKeyTag() {
    }
}
