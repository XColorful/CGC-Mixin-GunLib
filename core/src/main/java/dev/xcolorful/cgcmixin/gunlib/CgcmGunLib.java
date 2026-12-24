package dev.xcolorful.cgcmixin.gunlib;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.common.McSide;
import org.slf4j.Logger;

@NeedHumanReview
@PureAiGenerated
public class CgcmGunLib {
    public static final String MOD_ID = "cgcmgunlib";
    public static final String MOD_ID_OLD1 = "gunsmithlib";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;
    protected static McSide mcSide = McSide.CLIENT;

    public static void init(McSide mcSide) {
        if (initialized) return;

        CgcmGunLib.mcSide = mcSide;
        initialized = true;
    }

    public static McSide getMcSide() {
        return mcSide;
    }
}
