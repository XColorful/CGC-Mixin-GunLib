package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.client.feature.energy.laser.MagicLaserRenderer;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.ChargeableTriggerSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.EnergyWeaponSystem;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * F09 / F10 能量武器的平台接线：注册 CGC 事件处理器、Forge Energy 物品能力与激光实体渲染器
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "AttachCapabilitiesEvent<ItemStack> 监听注册在 Forge EVENT_BUS 上，与 CGC 能力设施保持独立",
        "CGC 事件处理器延迟到 FMLCommonSetupEvent 中 enqueueWork 注册，确保 CGC 已完成构造",
        "激光渲染器通过内部类延迟加载，避免专用服务端加载客户端类",
        "未做运行时验证：能力挂接、充放电、事件触发与激光渲染待游戏内测试"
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
        modEventBus.addListener(ForgeEnergyRegistration::onClientSetup);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            EnergyWeaponSystem.register();
            ChargeableTriggerSystem.register();
        });
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(_ClientSetup::init);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class _ClientSetup {

        private _ClientSetup() {
        }

        @NeedHumanReview
        @PureAiGenerated
        private static void init() {
            EntityRenderers.register(ModEntities.MAGIC_LASER.get(), MagicLaserRenderer::new);
        }
    }
}
