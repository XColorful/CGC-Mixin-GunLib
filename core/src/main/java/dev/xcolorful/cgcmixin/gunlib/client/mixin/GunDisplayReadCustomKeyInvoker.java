package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.resource.assets.display.GunDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.io.IOException;

/**
 * 允许在 GunDisplay 混入中调用受保护的 {@code readCustomKey}
 */
@NeedHumanReview
@PureAiGenerated(comments = {"修复 F20 fire_control_hud_version 等显示扩展字段实际未落到新 GunDisplay 的 CGC 解析缺陷"})
@Mixin(value = GunDisplay.class, remap = false)
public interface GunDisplayReadCustomKeyInvoker {

    @NeedHumanReview
    @PureAiGenerated
    @Invoker(value = "readCustomKey", remap = false)
    boolean cgcm$invokeReadCustomKey(com.google.gson.stream.JsonReader reader, String key) throws IOException;
}
