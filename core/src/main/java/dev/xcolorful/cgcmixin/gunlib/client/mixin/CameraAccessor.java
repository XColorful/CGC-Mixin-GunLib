package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 暴露原版 {@code Camera#move} 以便应用屏幕震动位移
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 CameraAccessor，用于在 IComputeCameraAnglesEvent 中调用 Camera#move(z, y, x)"})
@Mixin(Camera.class)
public interface CameraAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Invoker("move")
    void cgcm$move(double forward, double up, double left);
}
