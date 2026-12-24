package dev.xcolorful.cgcmixin.gunlib;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public class CgcmGunLib {
    public static final String MOD_ID = "cgcmgunlib";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
    }
}
