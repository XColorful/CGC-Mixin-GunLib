package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.OldFireControlData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.OldFireControlHolder;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;

/**
 * F12 旧版火控数据解析与 CGC GunData 扩展解析修正
 * <p>
 * CGC {@code GunData.fromJsonReader} 在默认分支把 {@code readCustomKey} 调用在静态 {@code PARSER} 上，
 * 导致 {@code gunsmithlib_extension} 与其他自定义键被写到 PARSER 而不是新建 pojo；
 * 本混入把该调用转发到当前正在解析的 GunData，并解析旧版 TaCZ 火控顶层键。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "修正 CGC 已知缺陷：GunData.fromJsonReader 的 readCustomKey 接收者为 PARSER，现有扩展字段因此可能从未落到实际 GunData",
        "旧格式键 tacz_fire_control_extension:fire_control_system 仅读取 aim_cone_angle；其余旧字段忽略；不检测 TaCZ 模组冲突",
        "使用 ThreadLocal 记录当前构造的 GunData；解析异常时 ThreadLocal 会遗留到下次构造，不影响正确性但待运行时确认"
})
@Mixin(value = GunData.class, remap = false)
public abstract class GunDataParsingMixin implements OldFireControlHolder {

    public static final String OLD_FIRE_CONTROL_KEY = "tacz_fire_control_extension:fire_control_system";

    @Unique
    private static final ThreadLocal<GunData> cgcm$PARSING_GUN_DATA = new ThreadLocal<>();

    @Unique
    private @Nullable OldFireControlData cgcm$oldFireControlData;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "<init>()V", at = @At("TAIL"), remap = false)
    private void cgcm$captureConstructedGunData(CallbackInfo ci) {
        cgcm$PARSING_GUN_DATA.set((GunData) (Object) this);
    }

    private static final String FROM_JSON_READER_DESC =
            "fromJsonReader(Lcom/google/gson/stream/JsonReader;)Ldev/xcolorful/customgun/core/resource/data/data/GunData;";

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = FROM_JSON_READER_DESC, at = @At("RETURN"), remap = false)
    private void cgcm$clearParsingGunData(JsonReader reader, CallbackInfoReturnable<GunData> cir) {
        cgcm$PARSING_GUN_DATA.remove();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = FROM_JSON_READER_DESC,
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;readCustomKey(Lcom/google/gson/stream/JsonReader;Ljava/lang/String;)Z"
            ),
            remap = false
    )
    private boolean cgcm$redirectReadCustomKey(GunData parser, JsonReader reader, String key) throws IOException {
        GunData current = cgcm$PARSING_GUN_DATA.get();
        GunData target = current != null ? current : parser;
        return ((GunDataReadCustomKeyInvoker) (Object) target).cgcm$invokeReadCustomKey(reader, key);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "readCustomKey", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcm$readOldFireControlKey(JsonReader reader, String key, CallbackInfoReturnable<Boolean> cir) throws IOException {
        if (!OLD_FIRE_CONTROL_KEY.equals(key)) {
            return;
        }
        JsonElement element = JsonParser.parseReader(reader);
        try {
            this.cgcm$oldFireControlData = OldFireControlData.fromJson(element);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid " + OLD_FIRE_CONTROL_KEY + ": " + e.getMessage(), e);
        }
        cir.setReturnValue(true);
        cir.cancel();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @Nullable OldFireControlData cgcm$getOldFireControlData() {
        return this.cgcm$oldFireControlData;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$setOldFireControlData(@Nullable OldFireControlData data) {
        this.cgcm$oldFireControlData = data;
    }
}
