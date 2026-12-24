package dev.xcolorful.cgcmixin.gunlib.forgeclient;

import dev.xcolorful.cgcmixin.gunlib.client.CgcmGunLibClient;
import dev.xcolorful.customgun.forge.config.ForgeModConfigSpecBuilder;

public class CgcmGunLibForgeClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        CgcmGunLibClient.init(new ForgeModConfigSpecBuilder());
        initialized = true;
    }
}
