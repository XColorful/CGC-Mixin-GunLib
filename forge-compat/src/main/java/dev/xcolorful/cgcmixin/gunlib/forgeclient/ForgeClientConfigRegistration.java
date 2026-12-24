package dev.xcolorful.cgcmixin.gunlib.forgeclient;

import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;
import dev.xcolorful.customgun.forge.config.ForgeModConfigSpecBuilder;

/**
 * 通过 CGC 配置构建器注册 GunLib 客户端配置。
 * <p>
 * Forge 要求配置在模组构造阶段（CONFIG_LOAD 之前）注册，而模组构造阶段并行执行，
 * 不能安全读取 CGC 静态字段，因此直接实例化 CGC 的 Forge 配置构建器实现。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在模组构造阶段调用 ForgeModConfigSpecBuilder，避免依赖 CGC 构造函数完成的静态字段",
        "CLIENT 配置位于 config/cgcmgunlib-client.toml"
})
public final class ForgeClientConfigRegistration {

    private static boolean registered;

    private ForgeClientConfigRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        IModConfigSpecBuilder builder = new ForgeModConfigSpecBuilder();
        GunLibClientConfig.init(builder);
        builder.buildAndRegister(ModConfigType.CLIENT);
        registered = true;
    }
}
