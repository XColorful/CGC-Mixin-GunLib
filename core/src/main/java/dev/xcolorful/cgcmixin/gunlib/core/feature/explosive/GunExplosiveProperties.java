package dev.xcolorful.cgcmixin.gunlib.core.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * F13 / F25 爆炸弹药属性修改接线点。
 * <p>
 * 当前仅提供恒等实现与结构常量；F25 脚本系统接入后可通过 {@link #setModifier(Modifier)} 替换为脚本解析结果。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLibGunProperties 中爆炸弹药相关属性名",
        "脚本系统（F25）尚未实现，默认返回未修改的 base 值"
})
public final class GunExplosiveProperties {

    public static final String MEASURED_AIRBURST_DISTANCE = "gunsmithlib_measured_airburst_distance";
    public static final String PROGRAMMED_AIRBURST_DISTANCE = "programmed_airburst_distance";
    public static final String PROXIMITY_FUSE_DISTANCE = "proximity_fuse_distance";
    public static final String FRAG_COUNT = "frag_count";
    public static final String SAFETY_DISTANCE = "safety_distance";

    private static volatile Modifier modifier = (bullet, shooter, property, base) -> base;

    private GunExplosiveProperties() {
    }

    /**
     * 脚本属性修改回调
     */
    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    public interface Modifier {

        /**
         * @param bullet   枪射物实体，发射前或无实体时为 null
         * @param shooter  射手，可为 null
         * @param property 属性名，见本类常量
         * @param base     数据文件中的原始值
         * @return 修改后的值
         */
        double modify(@Nullable Entity bullet, @Nullable LivingEntity shooter, String property, double base);
    }

    /**
     * 替换脚本属性修改回调；传入 null 恢复恒等实现
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setModifier(@Nullable Modifier newModifier) {
        modifier = newModifier != null ? newModifier : (bullet, shooter, property, base) -> base;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double resolve(@Nullable Entity bullet, @Nullable LivingEntity shooter, String property, double base) {
        Modifier current = modifier;
        return current != null ? current.modify(bullet, shooter, property, base) : base;
    }
}
