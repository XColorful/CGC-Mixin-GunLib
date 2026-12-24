package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.io.IOException;

/**
 * 允许在 GunData 混入中调用受保护的 {@code readCustomKey}
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC GunData.fromJsonReader 将 readCustomKey 调在了静态 PARSER 上，F12 混入需要把调用转发到新建 pojo"})
@Mixin(value = GunData.class, remap = false)
public interface GunDataReadCustomKeyInvoker {

    @NeedHumanReview
    @PureAiGenerated
    @Invoker(value = "readCustomKey", remap = false)
    boolean cgcm$invokeReadCustomKey(com.google.gson.stream.JsonReader reader, String key) throws IOException;
}
