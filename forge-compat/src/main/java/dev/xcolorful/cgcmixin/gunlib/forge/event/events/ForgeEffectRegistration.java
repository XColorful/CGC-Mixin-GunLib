package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.effect.GunEffects;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * F07 状态效果的平台接线：通过 CGC IRegistrar.registerAll 挂接 Forge mod event bus
 */
@NeedHumanReview
@PureAiGenerated
public final class ForgeEffectRegistration {

    private ForgeEffectRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        GunEffects.registerAll(modEventBus);
    }
}
