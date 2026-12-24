package dev.xcolorful.cgcmixin.gunlib.core.init;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.attribute.GunAttributeCombatSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.damage.DamageSourceControlSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.durability.DurabilitySystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.ChargeableTriggerSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.AirburstSelectSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.TargetSearcherCache;
import dev.xcolorful.cgcmixin.gunlib.core.feature.particle.HitParticleSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.potion.PotionEffectSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.ricochet.RicochetSyncKey;
import dev.xcolorful.cgcmixin.gunlib.core.feature.screenshake.ScreenShakeSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.shield.ShieldBulletSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.shield.ShieldVanillaDamageSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.GunVariantSyncSystem;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptAsyncScheduler;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptEventBridge;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptGunModifierHook;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptPropertyModification;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ammo.AmmoScripting;

/**
 * 通用侧（服务端 / 双端共享）核心事件处理器与同步键的统一注册入口，由平台侧 FMLCommonSetupEvent 调用
 */
@NeedHumanReview
@PureAiGenerated
public class CommonSetup {

    private static final CommonSetup INSTANCE = new CommonSetup();

    public static CommonSetup get() {
        return INSTANCE;
    }

    private CommonSetup() {
    }

    public void onCommonSetup() {
        RicochetSyncKey.register();

        GunAttributeCombatSystem.register();
        DamageSourceControlSystem.register();
        DurabilitySystem.register();
        EnergyWeaponSystem.register();
        ChargeableTriggerSystem.register();
        AirburstSelectSystem.register();
        TargetSearcherCache.registerServer();
        HitParticleSystem.register();
        PotionEffectSystem.register();
        ScreenShakeSystem.register();
        ShieldBulletSystem.register();
        ShieldVanillaDamageSystem.register();
        GunVariantSyncSystem.register();

        ScriptEventBridge.register();
        ScriptAsyncScheduler.registerServer();
        ScriptPropertyModification.register();
        AmmoScripting.register();
        ScriptGunModifierHook.register();
    }
}
