package dev.xcolorful.cgcmixin.gunlib.core.feature.variant;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * 切换枪械 ID 时可选执行的行为（F08，对应上游 {@code ChangeGunLocationOption}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "INTERRUPTS_RELOADING：打断换弹（服务端重置换弹状态，并向本地玩家发送取消换弹表现包）",
        "UNLOAD_BULLETS：卸下弹匣与枪膛内全部子弹并返还玩家",
        "PRESERVE_DISPLAY_LOCATION：把切换前的显示位置写入枪械 NBT，使新枪械 ID 继续沿用原显示（模型 / 状态机）",
        "上游仅有前两个选项；PRESERVE_DISPLAY_LOCATION 为 CGC 适配补充，用于对应 F08 任务中「可选保留原枪 ID（显示）」的需求"
})
public interface ChangeGunLocationOption {
    ChangeGunLocationOption INTERRUPTS_RELOADING = new ChangeGunLocationOption() {};
    ChangeGunLocationOption UNLOAD_BULLETS = new ChangeGunLocationOption() {};
    ChangeGunLocationOption PRESERVE_DISPLAY_LOCATION = new ChangeGunLocationOption() {};
}
