package dev.xcolorful.cgcmixin.gunlib.core.init;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.ricochet.RicochetSyncKey;

@NeedHumanReview
@PureAiGenerated
public class CommonSetup {

    private static final CommonSetup INSTANCE = new CommonSetup();

    public static CommonSetup get() {
        return INSTANCE;
    }

    private CommonSetup() {
    }

    public void onCommonSetup() {
        RicochetSyncKey.register();
    }
}
