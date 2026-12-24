package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.mixin.CooldownInstanceAccessor;
import dev.xcolorful.cgcmixin.gunlib.core.mixin.ItemCooldownsAccessor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;

/**
 * 原版物品冷却查询辅助（对应上游 {@code GsHelper#getCooldownDuration}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"1.20.1 冷却时长为 startTime/endTime 的 tick 差值，需要通过访问器读取包私有内部类"})
public final class CooldownHelper {

    private CooldownHelper() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getCooldownDuration(ItemCooldowns cooldowns, Item item) {
        if (cooldowns == null || item == null) {
            return 0.0F;
        }
        Object instance = ((ItemCooldownsAccessor) cooldowns).cgcm$getCooldowns().get(item);
        if (!(instance instanceof CooldownInstanceAccessor accessor)) {
            return 0.0F;
        }
        return accessor.cgcm$getEndTime() - accessor.cgcm$getStartTime();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getCooldownSeconds(ItemCooldowns cooldowns, Item item, float partialTick) {
        if (cooldowns == null || item == null) {
            return 0.0F;
        }
        float percent = cooldowns.getCooldownPercent(item, partialTick);
        if (percent <= 0.0F) {
            return 0.0F;
        }
        return percent * getCooldownDuration(cooldowns, item) / 20.0F;
    }
}
