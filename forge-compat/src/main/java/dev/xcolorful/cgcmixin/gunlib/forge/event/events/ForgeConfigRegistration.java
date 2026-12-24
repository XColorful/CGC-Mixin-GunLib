package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;
import dev.xcolorful.customgun.forge.config.ForgeModConfigSpecBuilder;

/**
 * 通过 CGC 配置构建器注册 GunLib 通用配置
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在模组构造阶段调用 ForgeModConfigSpecBuilder，避免依赖 CGC 构造函数完成的静态字段",
        "COMMON 配置位于 config/cgcmgunlib-common.toml"
})
public final class ForgeConfigRegistration {

    private static boolean registered;

    private ForgeConfigRegistration() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        IModConfigSpecBuilder builder = new ForgeModConfigSpecBuilder();
        GunLibConfig.init(builder);
        builder.buildAndRegister(ModConfigType.COMMON);
        registered = true;
    }
}
