package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.api.display.EnhancedGunDisplayInstance;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunDisplayExtensionData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import dev.xcolorful.customgun.client.model.GunModelObject;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F20 显示实例扩展：暴露显示字段，并支持变体家族覆盖模型 / 动画状态机
 * <p>
 * 对应上游 GunsmithLib {@code MixinGunDisplayInstance}；覆盖数据由
 * {@link dev.xcolorful.cgcmixin.gunlib.client.feature.display.GunDisplayRedirection} 维护。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinGunDisplayInstance：getGunModel / getAnimStateMachine 返回 override 实例",
        "未做运行时验证：覆盖后的模型与动画状态机复用待 F08 / 游戏内测试"
})
@Mixin(value = GunDisplayInstance.class, remap = false)
public abstract class GunDisplayInstanceMixin implements EnhancedGunDisplayInstance {

    @Unique
    private @Nullable GunDisplayInstance cgcm$override;

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public GunDisplayExtensionData getGunsmithLibDisplayExtension() {
        return GunsmithLibExtensions.getGunDisplayExtensionData(((GunDisplayInstance) (Object) this).getPojo());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$acceptOverride(@Nullable GunDisplayInstance override) {
        this.cgcm$override = override == (Object) this ? null : override;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getGunModel", at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcm$overrideGunModel(CallbackInfoReturnable<GunModelObject> cir) {
        if (this.cgcm$override != null) {
            cir.setReturnValue(this.cgcm$override.getGunModel());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getAnimStateMachine", at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcm$overrideAnimStateMachine(
            CallbackInfoReturnable<LuaAnimStateMachine<GunAnimStateContext>> cir) {
        if (this.cgcm$override != null) {
            cir.setReturnValue(this.cgcm$override.getAnimStateMachine());
        }
    }
}
