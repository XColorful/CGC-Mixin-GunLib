package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.feature.tooltip.TooltipEventHooks;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.gui.tooltip.BaseTooltipContext;
import dev.xcolorful.customgun.client.api.item.gun.GunTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.client.gui.tooltip.gun.GunTooltipPart;
import dev.xcolorful.customgun.core.gui.tooltip.gun.GunTooltip;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.EnumSet;

/**
 * 在 CGC {@code ClientGunTooltip} 的构造、尺寸计算与部件渲染节点转发 GunLib Tooltip 事件
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "复用 CGC GunTooltipMask / TooltipPart 渲染循环，不复制 TaCZ Tooltip 内部实现",
        "redirect 部件 renderText / measureHeight 以插入阶段事件、额外文本渲染与可取消语义",
        "gather width / height 事件与上游同名事件保持同构 API"
})
@Mixin(ClientGunTooltip.class)
public abstract class ClientGunTooltipMixin {

    @Shadow(remap = false)
    @Final
    private ClientGunTooltip.Context context;

    @Unique
    private int cgcm$renderStartX;
    @Unique
    private int cgcm$renderStartY;
    @Unique
    private int cgcm$consumedHeight;
    @Unique
    private int cgcm$pendingExtraHeight;
    @Unique
    private boolean cgcm$currentCanceled;
    @Unique
    private final EnumSet<GunTooltipMask> cgcm$hiddenMasks = EnumSet.noneOf(GunTooltipMask.class);

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "<init>(Ldev/xcolorful/customgun/core/gui/tooltip/gun/GunTooltip;)V", at = @At("TAIL"), remap = false)
    private void cgcm$fireInitialize(GunTooltip gunTooltip, CallbackInfo ci) {
        ClientGunTooltip self = (ClientGunTooltip) (Object) this;
        TooltipEventHooks.fireInitialize(self, this.context);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getWidth(Lnet/minecraft/client/gui/Font;)I", at = @At("RETURN"), cancellable = true)
    private void cgcm$fireComputeWidth(Font font, CallbackInfoReturnable<Integer> cir) {
        ClientGunTooltip self = (ClientGunTooltip) (Object) this;
        cir.setReturnValue(TooltipEventHooks.fireComputeWidth(self, this.context, cir.getReturnValueI()));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getHeight(Lnet/minecraft/client/gui/Font;)I", at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcm$fireComputeHeight(Font font, CallbackInfoReturnable<Integer> cir) {
        ClientGunTooltip self = (ClientGunTooltip) (Object) this;
        cir.setReturnValue(TooltipEventHooks.fireComputeHeight(self, this.context, cir.getReturnValueI()));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderText(II)V", at = @At("HEAD"), remap = false)
    private void cgcm$beforeRenderText(int x, int y, CallbackInfo ci) {
        this.cgcm$renderStartX = x;
        this.cgcm$renderStartY = y;
        this.cgcm$consumedHeight = 0;
        this.cgcm$pendingExtraHeight = 0;
        this.cgcm$currentCanceled = false;
        this.cgcm$hiddenMasks.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "renderText(II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/gui/tooltip/gun/GunTooltipPart;renderText(Ldev/xcolorful/customgun/client/api/gui/tooltip/BaseTooltipContext;II)V"
            ),
            remap = false
    )
    private void cgcm$renderPartText(GunTooltipPart part, BaseTooltipContext<?> rawContext, int x, int y) {
        ClientGunTooltip.Context gunContext = (ClientGunTooltip.Context) rawContext;
        ClientGunTooltip self = (ClientGunTooltip) (Object) this;
        GunTooltipMask mask = TooltipEventHooks.maskOf(part);
        TooltipEventHooks.StageResult result = TooltipEventHooks.fireTextStage(mask, self, gunContext, x, y);
        this.cgcm$pendingExtraHeight = result.extraHeight();
        this.cgcm$currentCanceled = result.canceled();
        if (result.canceled()) {
            if (mask != null) {
                this.cgcm$hiddenMasks.add(mask);
            }
            return;
        }
        part.renderText(gunContext, x, y + result.extraHeight());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "renderText(II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/gui/tooltip/gun/GunTooltipPart;measureHeight(Ldev/xcolorful/customgun/client/api/gui/tooltip/BaseTooltipContext;)I"
            ),
            remap = false
    )
    private int cgcm$measureAfterRenderText(GunTooltipPart part, BaseTooltipContext<?> rawContext) {
        int extraHeight = this.cgcm$pendingExtraHeight;
        boolean canceled = this.cgcm$currentCanceled;
        this.cgcm$pendingExtraHeight = 0;
        this.cgcm$currentCanceled = false;
        if (canceled) {
            return 0;
        }
        int height = part.measureHeight((ClientGunTooltip.Context) rawContext) + extraHeight;
        this.cgcm$consumedHeight += height;
        return height;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderText(II)V", at = @At("TAIL"), remap = false)
    private void cgcm$afterRenderText(int x, int y, CallbackInfo ci) {
        ClientGunTooltip self = (ClientGunTooltip) (Object) this;
        int endY = this.cgcm$renderStartY + this.cgcm$consumedHeight;
        TooltipEventHooks.fireAfterPackInfo(self, this.context, this.cgcm$renderStartX, endY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "renderImage(II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/gui/tooltip/gun/GunTooltipPart;renderImage(Ldev/xcolorful/customgun/client/api/gui/tooltip/BaseTooltipContext;II)V"
            ),
            remap = false
    )
    private void cgcm$renderPartImage(GunTooltipPart part, BaseTooltipContext<?> rawContext, int x, int y) {
        GunTooltipMask mask = TooltipEventHooks.maskOf(part);
        if (mask != null && this.cgcm$hiddenMasks.contains(mask)) {
            return;
        }
        part.renderImage((ClientGunTooltip.Context) rawContext, x, y);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "renderImage(II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/gui/tooltip/gun/GunTooltipPart;measureHeight(Ldev/xcolorful/customgun/client/api/gui/tooltip/BaseTooltipContext;)I"
            ),
            remap = false
    )
    private int cgcm$measureAfterRenderImage(GunTooltipPart part, BaseTooltipContext<?> rawContext) {
        GunTooltipMask mask = TooltipEventHooks.maskOf(part);
        if (mask != null && this.cgcm$hiddenMasks.contains(mask)) {
            return 0;
        }
        return part.measureHeight((ClientGunTooltip.Context) rawContext);
    }
}
