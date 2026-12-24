package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * F21：读取原版 action bar 剩余显示时间，用于弹药类型图标与文字同步淡出
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 的 access transformer 仅公开 overlayMessageString，此处通过 Mixin Accessor 读取 protected overlayMessageTime",
        "未做运行时验证：1.20.1 字段映射（overlayMessageTime）待游戏内确认"
})
@Mixin(Gui.class)
public interface GuiOverlayMessageAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("overlayMessageTime")
    int cgcm$getOverlayMessageTime();
}
