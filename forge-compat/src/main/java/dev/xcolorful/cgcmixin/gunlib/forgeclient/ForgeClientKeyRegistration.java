package dev.xcolorful.cgcmixin.gunlib.forgeclient;

import dev.xcolorful.cgcmixin.gunlib.client.input.GunLibInputKeys;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * F14 客户端按键的平台接线：向 Forge 注册 GunLib 自定义 KeyMapping
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC ClientKeyMappingRegistry 只注册 CGC 自身按键，扩展模组按键需自行监听 RegisterKeyMappingsEvent",
        "在模组构造阶段注册监听器；事件触发时实例化 GunLibInputKeys，BallisticComputerKey 构造器完成 CGC InputKeyManager 注册"
})
public final class ForgeClientKeyRegistration {

    private static boolean registered;

    private ForgeClientKeyRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(ForgeClientKeyRegistration::onRegisterKeyMappings);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(GunLibInputKeys.getBallisticComputerKey().getKeyMapping().get());
        event.register(GunLibInputKeys.getSwitchPartOrAmmoTypeKey().getKeyMapping().get());
    }
}
