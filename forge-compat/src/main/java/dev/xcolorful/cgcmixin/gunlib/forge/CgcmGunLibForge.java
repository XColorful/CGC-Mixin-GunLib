package dev.xcolorful.cgcmixin.gunlib.forge;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.attribute.GunAttributes;
import dev.xcolorful.cgcmixin.gunlib.core.api.effect.GunEffects;
import dev.xcolorful.cgcmixin.gunlib.core.api.loot.GunLootFunctions;
import dev.xcolorful.cgcmixin.gunlib.core.api.recipe.GunRecipeSerializers;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModBlocks;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModEntities;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModItems;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModSounds;
import dev.xcolorful.cgcmixin.gunlib.forgeclient.CgcmGunLibForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.forge.CustomGunForge;
import dev.xcolorful.customgun.forge.config.ForgeModConfigSpecBuilder;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CgcmGunLib.MOD_ID)
public class CgcmGunLibForge {

    public CgcmGunLibForge() {
        var dist = CustomGunForge.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        CgcmGunLib.init(mcSide, new ForgeModConfigSpecBuilder());

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModSounds.registerAll(modEventBus);
        ModBlocks.registerAll(modEventBus);
        ModItems.registerAll(modEventBus);
        ModEntities.registerAll(modEventBus);
        GunAttributes.registerAll(modEventBus);
        GunEffects.registerAll(modEventBus);
        GunRecipeSerializers.registerAll(modEventBus);
        GunLootFunctions.registerAll(modEventBus);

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
