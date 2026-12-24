package dev.xcolorful.cgcmixin.gunlib.core.api.damage;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

/**
 * 由 Mixin 在 {@code DamageSource} 上实现的运行时伤害类型标签注入接口
 */
@NeedHumanReview
@PureAiGenerated(comments = {"非传递性：仅覆盖被显式注入的 tag，不改写其它 tag 的判定"})
public interface InjectedDamageSource {

    @NeedHumanReview
    @PureAiGenerated
    void cgcm$injectIs(TagKey<DamageType> tag);

    @NeedHumanReview
    @PureAiGenerated
    void cgcm$injectIsNot(TagKey<DamageType> tag);
}
