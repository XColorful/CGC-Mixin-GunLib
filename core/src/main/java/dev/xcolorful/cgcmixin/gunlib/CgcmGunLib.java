package dev.xcolorful.cgcmixin.gunlib;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.gunlib.core.feature.ricochet.RicochetSyncKey;
import org.slf4j.Logger;

public class CgcmGunLib {
    public static final String MOD_ID = "cgcmgunlib";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview(comments = {"已有入口方法：新增 F15 跳弹同步数据键注册"})
    public static void init() {
        if (initialized) return;

        initialized = true;
        RicochetSyncKey.register();
    }
}
