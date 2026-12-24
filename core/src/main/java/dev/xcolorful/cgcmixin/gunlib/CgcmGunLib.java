package dev.xcolorful.cgcmixin.gunlib;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;
import org.slf4j.Logger;

@NeedHumanReview
@PureAiGenerated
public class CgcmGunLib {
    public static final String MOD_ID = "cgcmgunlib";
    public static final String MOD_ID_OLD1 = "gunsmithlib";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;
    protected static McSide mcSide = McSide.CLIENT;

    public static void init(McSide mcSide, IModConfigSpecBuilder configBuilder) {
        if (initialized) return;

        CgcmGunLib.mcSide = mcSide;

        GunLibConfig.init(configBuilder);
        configBuilder.buildAndRegister(ModConfigType.COMMON);

        initialized = true;
    }

    public static McSide getMcSide() {
        return mcSide;
    }
}
