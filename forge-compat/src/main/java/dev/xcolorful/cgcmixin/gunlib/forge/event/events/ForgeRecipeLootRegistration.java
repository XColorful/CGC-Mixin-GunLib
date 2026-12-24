package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.loot.GunLootFunctions;
import dev.xcolorful.cgcmixin.gunlib.core.api.recipe.GunRecipeSerializers;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * F29 配方序列化器与战利品函数 / 条件注册的平台接线
 */
@NeedHumanReview
@PureAiGenerated(comments = {"通过 CGC IRegistrar.registerAll 挂接 Forge mod event bus"})
public final class ForgeRecipeLootRegistration {

    private ForgeRecipeLootRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        GunRecipeSerializers.registerAll(modEventBus);
        GunLootFunctions.registerAll(modEventBus);
    }
}
