package dev.xcolorful.cgcmixin.gunlib.client.api.tooltip;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 枪械 Tooltip 事件上下文
 *
 * @param instance CGC 枪械 Tooltip 实例
 * @param gunInfo  当前 Tooltip 对应的枪械信息，无法解析时为 {@code null}
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：持有 CGC ClientGunTooltip 实例与 GunLib GunInfo", "事件上下文只读，不复制 TaCZ Tooltip 内部状态"})
public record GunTooltipContext(ClientGunTooltip instance, @Nullable GunInfo gunInfo) {

    @NeedHumanReview
    @PureAiGenerated
    public Optional<GunInfo> getGunInfo() {
        return Optional.ofNullable(this.gunInfo);
    }
}
