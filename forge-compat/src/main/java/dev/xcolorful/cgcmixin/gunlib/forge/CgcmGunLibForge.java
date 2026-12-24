package dev.xcolorful.cgcmixin.gunlib.forge;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.forge.event.events.*;
import dev.xcolorful.cgcmixin.gunlib.forgeclient.CgcmGunLibForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.forge.CustomGunForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CgcmGunLib.MOD_ID)
public class CgcmGunLibForge {

    public CgcmGunLibForge() {
        var dist = CustomGunForge.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        CgcmGunLib.init(mcSide);

        ForgeConfigRegistration.register();

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeContentRegistration.register(modEventBus);
        ForgeRecipeLootRegistration.register(modEventBus);
        ForgeScreenShakeRegistration.register(modEventBus);
        ForgeDamageSourceRegistration.register(modEventBus);
        ForgePotionRegistration.register(modEventBus);
        ForgeParticleRegistration.register(modEventBus);
        ForgeClientFeatureRegistration.register(modEventBus);
        ForgeAttributeRegistration.register(modEventBus);
        ForgeEffectRegistration.register(modEventBus);
        ForgeDurabilityRegistration.register(modEventBus);
        ForgeShieldRegistration.register(modEventBus);
        ForgeExplosiveRegistration.register(modEventBus);
        ForgeRangefinderRegistration.register(modEventBus);
        ForgeEnergyRegistration.register(modEventBus);
        ForgeFireControlRegistration.register(modEventBus);
        ForgeScriptRegistration.register(modEventBus);
        ForgeVariantRegistration.register(modEventBus);

        if (mcSide == McSide.CLIENT) {
            _CgcmGunLibForgeClient.init();
        }
    }

    private static class _CgcmGunLibForgeClient {
        public static void init() {
            CgcmGunLibForgeClient.init();
        }
    }
}
