package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 暴露原版 {@code GuiGraphics#innerBlit}，供 {@code GuiGraphicsAPI} 实现自定义 UV 贴图绘制
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(GuiGraphics.class)
public interface GuiGraphicsAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Invoker("innerBlit")
    void invokeInnerBlit(ResourceLocation pAtlasLocation, int pX1, int pX2, int pY1, int pY2,
                         int pBlitOffset, float pMinU, float pMaxU, float pMinV, float pMaxV);
}
