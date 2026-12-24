package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensionHolder;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.customgun.core.resource.ResourcePojo;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * 让所有 CGC {@code ResourcePojo}（含客户端的 GunDisplay）支持 {@code gunsmithlib_extension}
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(ResourcePojo.class)
public abstract class ResourcePojoMixin implements GunsmithLibExtensionHolder {

    @Unique
    private @Nullable GunsmithLibSharedDataExtension cgcm$gunsmithLibExtension;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "readCustomKey", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcm$readGunsmithLibExtension(JsonReader reader, String key, CallbackInfoReturnable<Boolean> cir) throws IOException {
        if (!GunsmithLibExtensions.EXTENSION_KEY.equals(key)) {
            return;
        }
        JsonElement element = JsonParser.parseReader(reader);
        try {
            this.cgcm$gunsmithLibExtension = GunsmithLibSharedDataExtension.parse(element);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid " + GunsmithLibExtensions.EXTENSION_KEY + ": " + e.getMessage(), e);
        }
        cir.setReturnValue(true);
        cir.cancel();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "writeCustomValue", at = @At("TAIL"), remap = false)
    private void cgcm$writeGunsmithLibExtension(JsonWriter writer, CallbackInfo ci) {
        GunsmithLibSharedDataExtension extension = this.cgcm$gunsmithLibExtension;
        if (extension == null) {
            return;
        }
        try {
            writer.name(GunsmithLibExtensions.EXTENSION_KEY);
            writer.jsonValue(extension.getRawJson().toString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @Nullable GunsmithLibSharedDataExtension getGunsmithLibExtension() {
        return this.cgcm$gunsmithLibExtension;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void setGunsmithLibExtension(@Nullable GunsmithLibSharedDataExtension extension) {
        this.cgcm$gunsmithLibExtension = extension;
    }
}
