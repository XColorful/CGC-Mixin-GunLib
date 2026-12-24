package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import com.google.gson.stream.JsonReader;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.resource.assets.display.GunDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;

/**
 * F20 / F12 客户端显示扩展解析修正：
 * CGC {@code GunDisplay.fromJsonReader} 把 {@code readCustomKey} 调用在静态 {@code PARSER} 上，
 * 导致 {@code gunsmithlib_extension}（含 {@code fire_control_hud_version}）无法落到新建 GunDisplay。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与 GunDataParsingMixin 相同的 ThreadLocal + Redirect 方案，仅修复 GunDisplay 解析；其他客户端资源 pojo 如仍有同缺陷需按需单独处理",
        "未做运行时验证：注入点与解析时序待游戏内确认"
})
@Mixin(value = GunDisplay.class, remap = false)
public abstract class GunDisplayParsingMixin {

    @Unique
    private static final ThreadLocal<GunDisplay> cgcm$PARSING_GUN_DISPLAY = new ThreadLocal<>();

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "<init>()V", at = @At("TAIL"), remap = false)
    private void cgcm$captureConstructedGunDisplay(CallbackInfo ci) {
        cgcm$PARSING_GUN_DISPLAY.set((GunDisplay) (Object) this);
    }

    private static final String FROM_JSON_READER_DESC =
            "fromJsonReader(Lcom/google/gson/stream/JsonReader;)Ldev/xcolorful/customgun/client/resource/assets/display/GunDisplay;";

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = FROM_JSON_READER_DESC, at = @At("RETURN"), remap = false)
    private void cgcm$clearParsingGunDisplay(JsonReader reader, CallbackInfoReturnable<GunDisplay> cir) {
        cgcm$PARSING_GUN_DISPLAY.remove();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = FROM_JSON_READER_DESC,
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/resource/assets/display/GunDisplay;readCustomKey(Lcom/google/gson/stream/JsonReader;Ljava/lang/String;)Z"
            ),
            remap = false
    )
    private boolean cgcm$redirectReadCustomKey(GunDisplay parser, JsonReader reader, String key) throws IOException {
        GunDisplay current = cgcm$PARSING_GUN_DISPLAY.get();
        GunDisplay target = current != null ? current : parser;
        return ((GunDisplayReadCustomKeyInvoker) (Object) target).cgcm$invokeReadCustomKey(reader, key);
    }
}
