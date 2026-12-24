package dev.xcolorful.cgcmixin.gunlib.client;

public class CgcmGunLibClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
    }
}
