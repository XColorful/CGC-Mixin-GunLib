package dev.xcolorful.cgcmixin.gunlib.forgeclient;

import dev.xcolorful.cgcmixin.gunlib.client.CgcmGunLibClient;

public class CgcmGunLibForgeClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        CgcmGunLibClient.init();
        ForgeClientConfigRegistration.register();
        ForgeClientKeyRegistration.register();
        initialized = true;
    }
}
