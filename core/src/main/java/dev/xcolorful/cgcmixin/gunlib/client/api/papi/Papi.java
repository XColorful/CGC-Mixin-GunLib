package dev.xcolorful.cgcmixin.gunlib.client.api.papi;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

/**
 * 占位符取值函数（CGC 占位符解析接口的取值部分）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"上游兼容形状：Function<ItemStack, String>"})
@FunctionalInterface
public interface Papi extends Function<ItemStack, String> {

    String FALLBACK_TEXT = "-";

    @NeedHumanReview
    @PureAiGenerated
    @Override
    String apply(ItemStack stack);
}
