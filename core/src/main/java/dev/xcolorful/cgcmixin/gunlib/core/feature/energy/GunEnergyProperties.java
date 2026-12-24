package dev.xcolorful.cgcmixin.gunlib.core.feature.energy;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F10 / F25 能量武器 V2 动态属性修改接线点。
 * <p>
 * 对应上游 {@code modifiable_properties.md} 中的 Long 属性；F25 脚本系统接入后可通过
 * {@link #setModifier(Modifier)} 替换为脚本解析结果，当前默认恒等。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "属性名沿用上游 gunsmithlib_energy_capacity / gunsmithlib_max_energy_input_speed / gunsmithlib_max_energy_output_speed",
        "F25 脚本系统未实现，默认返回未修改的 base 值"
})
public final class GunEnergyProperties {

    public static final String ENERGY_CAPACITY = "gunsmithlib_energy_capacity";
    public static final String MAX_ENERGY_INPUT_SPEED = "gunsmithlib_max_energy_input_speed";
    public static final String MAX_ENERGY_OUTPUT_SPEED = "gunsmithlib_max_energy_output_speed";

    private static volatile Modifier modifier = (stack, shooter, property, base) -> base;

    private GunEnergyProperties() {
    }

    /**
     * 脚本属性修改回调
     */
    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    public interface Modifier {

        /**
         * @param stack    枪械物品栈
         * @param shooter  射手，可为 null（对应上游假玩家 / 无上下文场景）
         * @param property 属性名，见本类常量
         * @param base     数据文件中的原始值
         * @return 修改后的值
         */
        long modify(ItemStack stack, @Nullable LivingEntity shooter, String property, long base);
    }

    /**
     * 替换脚本属性修改回调；传入 null 恢复恒等实现
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setModifier(@Nullable Modifier newModifier) {
        modifier = newModifier != null ? newModifier : (stack, shooter, property, base) -> base;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long resolve(ItemStack stack, @Nullable LivingEntity shooter, String property, long base) {
        Modifier current = modifier;
        return current != null ? current.modify(stack, shooter, property, base) : base;
    }
}
