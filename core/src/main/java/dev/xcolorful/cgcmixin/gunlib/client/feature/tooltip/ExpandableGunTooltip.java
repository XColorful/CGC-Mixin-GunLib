package dev.xcolorful.cgcmixin.gunlib.client.feature.tooltip;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * 可展开的枪械 Tooltip 描述：超过默认行数时限 3 行，按住 Shift 展开全部
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：作用于 CGC GunDescriptionPart 生成的描述行列表，保留上游本地化键与颜色"})
public final class ExpandableGunTooltip {

    public static final int DEFAULT_MAX_LINES = 3;
    public static final Component EXPAND_HINT = Component
            .translatable("gunsmithlib.message.press_sheft_to_expand_tooltip")
            .withStyle(ChatFormatting.LIGHT_PURPLE);

    private ExpandableGunTooltip() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<FormattedCharSequence> expand(List<FormattedCharSequence> raw) {
        if (raw.size() <= DEFAULT_MAX_LINES) {
            return raw;
        }
        if (Screen.hasShiftDown()) {
            return raw;
        }
        List<FormattedCharSequence> result = new ArrayList<>(DEFAULT_MAX_LINES + 1);
        result.addAll(raw.subList(0, DEFAULT_MAX_LINES));
        result.add(EXPAND_HINT.getVisualOrderText());
        return result;
    }
}
