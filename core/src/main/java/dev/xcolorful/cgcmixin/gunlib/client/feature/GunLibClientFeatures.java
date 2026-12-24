package dev.xcolorful.cgcmixin.gunlib.client.feature;

import dev.xcolorful.cgcmixin.gunlib.client.feature.energy.laser.LaserManager;
import dev.xcolorful.cgcmixin.gunlib.client.feature.behavior.CantAimWhenGunItemIsInCooldownClient;
import dev.xcolorful.cgcmixin.gunlib.client.feature.display.AmmoTypeHudClient;
import dev.xcolorful.cgcmixin.gunlib.client.feature.explosive.AirburstHudClient;
import dev.xcolorful.cgcmixin.gunlib.client.feature.explosive.AirburstSelectClientSystem;
import dev.xcolorful.cgcmixin.gunlib.client.feature.firecontrol.FireControlVisuals;
import dev.xcolorful.cgcmixin.gunlib.client.feature.overheat.OverheatFeedbackClient;
import dev.xcolorful.cgcmixin.gunlib.client.feature.papi.ClientPlaceholders;
import dev.xcolorful.cgcmixin.gunlib.client.feature.particle.BulletTrailClientSystem;
import dev.xcolorful.cgcmixin.gunlib.client.feature.particle.ShootParticleClientSystem;
import dev.xcolorful.cgcmixin.gunlib.client.feature.papi.PapiTargetCache;
import dev.xcolorful.cgcmixin.gunlib.client.feature.scripting.ClientScriptingFeature;
import dev.xcolorful.cgcmixin.gunlib.client.feature.tooltip.AmmoTooltipNewLineFix;
import dev.xcolorful.cgcmixin.gunlib.client.feature.tooltip.DescriptionalGunAffix;
import dev.xcolorful.cgcmixin.gunlib.client.feature.tracer.TracerStartPositionFixClient;
import dev.xcolorful.cgcmixin.gunlib.client.feature.variant.GunVariantClientSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptAsyncScheduler;

/**
 * 客户端特性入口：注册 Tooltip 与占位符相关的 CGC 事件处理器
 */
@NeedHumanReview
@PureAiGenerated
public final class GunLibClientFeatures {

    protected static boolean initialized;

    private GunLibClientFeatures() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        AmmoTooltipNewLineFix.register();
        DescriptionalGunAffix.register();
        PapiTargetCache.register();
        ClientPlaceholders.register();
        AirburstHudClient.register();
        AirburstSelectClientSystem.register();
        LaserManager.register();
        TracerStartPositionFixClient.register();
        CantAimWhenGunItemIsInCooldownClient.register();
        ShootParticleClientSystem.register();
        BulletTrailClientSystem.register();
        AmmoTypeHudClient.register();
        OverheatFeedbackClient.register();
        FireControlVisuals.register();
        ScriptAsyncScheduler.registerClient();
        ClientScriptingFeature.register();
        GunVariantClientSystem.register();
    }
}
