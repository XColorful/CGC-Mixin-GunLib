package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 访问 1.20.1 {@link Entity} 的随机源与私有淋雨 / 气泡柱判定方法
 * <p>
 * 对应上游 {@code EntityAccessor}，供 {@code EntityStatesImpl} 与脚本随机数生成器使用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"isInRain / isInBubbleColumn 在 1.20.1 中为 private，通过 Invoker 调用"})
@Mixin(Entity.class)
public interface EntityAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("random")
    RandomSource cgcm$getRandom();

    @NeedHumanReview
    @PureAiGenerated
    @Invoker("isInRain")
    boolean cgcm$invokeIsInRain();

    @NeedHumanReview
    @PureAiGenerated
    @Invoker("isInBubbleColumn")
    boolean cgcm$invokeIsInBubbleColumn();
}
