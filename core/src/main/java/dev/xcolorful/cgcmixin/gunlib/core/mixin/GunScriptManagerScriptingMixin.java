package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptGunModifierHook;
import dev.xcolorful.customgun.core.api.item.gun.modifier.GunModifierType;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import dev.xcolorful.customgun.core.gun.script.GunScriptManager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F26：在 CGC 枪械逻辑脚本计算运行时属性后，继续链式调用弹药 / 配件脚本
 * <p>
 * 对应上游 TaCZ {@code ModernKineticGunItem#modifyProperty} 的弹药与配件修改挂钩。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 的 evalByScript 使用 GunModifierType 常量名（如 armor_ignore_percent），F26 的弹药 / 配件脚本按上游 id（armor_ignore 等）映射",
        "仅处理标量运行时属性：ARMOR_IGNORE_PERCENT / HEADSHOT_MULTIPLIER / PIERCE_COUNT / KNOCKBACK_STRENGTH；复杂修饰器保持原值",
        "未做运行时验证：与 GunScriptManager 自身脚本异常处理、缓存事件链路的叠加顺序待测试"
})
@Mixin(value = GunScriptManager.class, remap = false)
public abstract class GunScriptManagerScriptingMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "evalByScript", at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcm$modifyRuntimeValue(ItemStack gunItem, GunScriptApi scriptApi,
                                         GunModifierType modifierType, Object value,
                                         CallbackInfoReturnable<Object> cir) {
        Object original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        Object modified = ScriptGunModifierHook.modifyRuntimeValue(gunItem, scriptApi, modifierType, original);
        if (modified != null && modified != original) {
            cir.setReturnValue(modified);
        }
    }
}
