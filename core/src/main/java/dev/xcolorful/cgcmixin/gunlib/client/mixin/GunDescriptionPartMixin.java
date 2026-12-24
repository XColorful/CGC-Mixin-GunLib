package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.client.feature.tooltip.ExpandableGunTooltip;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.client.gui.tooltip.gun.GunDescriptionPart;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 对 CGC 枪械描述行应用默认 3 行限制与 Shift 展开
 */
@NeedHumanReview
@PureAiGenerated(comments = {"在 CGC GunDescriptionPart.build 完成后处理 context.view.desc，保留 CGC 原有换行与宽度计算"})
@Mixin(value = GunDescriptionPart.class, remap = false)
public abstract class GunDescriptionPartMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "build", at = @At("TAIL"), remap = false)
    private void cgcm$expandDescription(ClientGunTooltip.Context context, Font font, CallbackInfo ci) {
        List<FormattedCharSequence> raw = context.view.desc;
        if (raw == null) {
            return;
        }
        List<FormattedCharSequence> expanded = ExpandableGunTooltip.expand(raw);
        if (expanded == raw) {
            return;
        }
        context.view.desc = expanded;
        for (FormattedCharSequence sequence : expanded) {
            context.widenMaxWidth(font.width(sequence));
        }
    }
}
