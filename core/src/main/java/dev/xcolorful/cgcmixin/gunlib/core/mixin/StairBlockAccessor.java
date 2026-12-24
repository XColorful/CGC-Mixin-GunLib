package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 暴露 Forge 为楼梯方块添加的 {@code getModelBlock}，供交互键推断委托模型方块使用
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 GunsmithLib StairBlockAccessor；getModelBlock 为 Forge 补丁方法，remap = false"})
@Mixin(StairBlock.class)
public interface StairBlockAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Invoker(value = "getModelBlock", remap = false)
    Block cgcm$getModelBlock();
}
