package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.AmmoVariantSystem;
import dev.xcolorful.customgun.core.item.gun.GunItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * F08 变体切换渲染连续性：同一变体集合内枪械 ID 变化时不触发 CGC 收枪 / 拔枪重置
 * <p>
 * 对应上游 {@code MixinAbstractGunItem#isSame}；CGC 的实际调用点为
 * {@code IAnimationItem#switchItemNeedReset}（LocalShooterDraw / FirstPersonRender / AnimateGeoItemRenderer）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在 GunItem 上覆写接口默认方法 switchItemNeedReset，避免 Mixin 0.8 无法注入接口默认方法的问题",
        "同一合并变体集合（AmmoVariantSystem.hasVariantConnection）返回 false；其余情况复制 IAnimationItem 默认逻辑",
        "未做运行时验证：变体切换瞬间第一人称 / 第三人称模型与状态机连续性待游戏内测试"
})
@Mixin(value = GunItem.class, remap = false)
public abstract class GunItemVariantMixin {

    @NeedHumanReview
    @PureAiGenerated
    public boolean switchItemNeedReset(ItemStack oldItem, ItemStack newItem) {
        if (AmmoVariantSystem.hasVariantConnection(oldItem, newItem)) {
            return false;
        }
        return AmmoVariantSystem.defaultSwitchItemNeedReset(oldItem, newItem);
    }
}
