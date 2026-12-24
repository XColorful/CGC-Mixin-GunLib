package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.scripting.hooks.ModifyDisplayPropertyHook;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 将动画脚本的耐久条显示属性接入 F04 枪械 / 配件耐久条
 * <p>
 * 仅列入客户端 Mixin 配置：专用服务端不加载，因此脚本不会在服务端执行。
 * 注入 {@link ItemStack} 而不是 {@code Item}，避免与 F04 对 {@code Item#getBarColor}
 * 的 HEAD 取消注入发生先后顺序问题。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "客户端专属 Mixin（cgcmgunlibclient.mixins.json），服务端自动跳过脚本",
        "耐久条长度 / 颜色由 ModifyDisplayPropertyHook 每帧缓存；脚本未提供长度时保持原版耐久条表现",
        "未做运行时验证：F04 自定义耐久条颜色与脚本颜色叠加顺序、物品栏 / 手持渲染下的显示待游戏内测试"
})
@Mixin(ItemStack.class)
public abstract class ItemStackDisplayPropertyMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "isBarVisible", at = @At("RETURN"), cancellable = true)
    private void cgcm$scriptBarVisible(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        cir.setReturnValue(ModifyDisplayPropertyHook.modifyIsBarVisible(cir.getReturnValueZ(), self));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getBarWidth", at = @At("RETURN"), cancellable = true)
    private void cgcm$scriptBarWidth(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        cir.setReturnValue(ModifyDisplayPropertyHook.modifyBarWidth(cir.getReturnValueI(), self));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getBarColor", at = @At("RETURN"), cancellable = true)
    private void cgcm$scriptBarColor(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        cir.setReturnValue(ModifyDisplayPropertyHook.modifyBarColor(cir.getReturnValueI(), self));
    }
}
