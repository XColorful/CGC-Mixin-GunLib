package dev.xcolorful.cgcmixin.gunlib.client;

import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;

@NeedHumanReview
@PureAiGenerated
public class CgcmGunLibClient {

    protected static boolean initialized;

    public static void init(IModConfigSpecBuilder configBuilder) {
        if (initialized) return;

        GunLibClientConfig.init(configBuilder);
        configBuilder.buildAndRegister(ModConfigType.CLIENT);

        initialized = true;
    }
}
