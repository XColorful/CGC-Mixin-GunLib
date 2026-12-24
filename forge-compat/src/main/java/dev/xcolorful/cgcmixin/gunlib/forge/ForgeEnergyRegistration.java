package dev.xcolorful.cgcmixin.gunlib.forge;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.ChargeableTriggerSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponSystem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F09 旧版能量武器的平台接线：注册 CGC 事件处理器与 Forge Energy 物品能力挂接
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "AttachCapabilitiesEvent<ItemStack> 监听注册在 Forge EVENT_BUS 上，与 CGC 能力设施保持独立",
        "CGC 事件处理器延迟到 FMLCommonSetupEvent 中 enqueueWork 注册，确保 CGC 已完成构造",
        "未做运行时验证：能力挂接、充放电与事件触发时机待游戏内测试"
})
public final class ForgeEnergyRegistration {

    private static final ForgeEnergyEvents ENERGY_EVENTS = new ForgeEnergyEvents();

    private ForgeEnergyRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(IEventBus modEventBus) {
        MinecraftForge.EVENT_BUS.register(ENERGY_EVENTS);
        modEventBus.addListener(ForgeEnergyRegistration::onCommonSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            EnergyWeaponSystem.register();
            ChargeableTriggerSystem.register();
        });
    }
}
