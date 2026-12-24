package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
 * 访问 1.20.1 {@code ItemCooldowns#cooldowns} 以读取冷却总时长
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CooldownInstance 为包私有内部类，字段值通过 CooldownInstanceAccessor 读取"})
@Mixin(ItemCooldowns.class)
public interface ItemCooldownsAccessor {

    @NeedHumanReview
    @PureAiGenerated
    @Accessor("cooldowns")
    Map<Item, ?> cgcm$getCooldowns();
}
