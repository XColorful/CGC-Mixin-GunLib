package dev.xcolorful.cgcmixin.gunlib.core.feature.damage;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.damage.InjectedDamageSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

/**
 * 自建伤害来源标签注入封装（对应上游 {@code DamageSources.injectIs / injectIsNot}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"通过 DamageSourceMixin 在 DamageSource#is(TagKey) 入口覆盖判定结果"})
public final class DamageSourceTags {

    private DamageSourceTags() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void injectIs(DamageSource source, TagKey<DamageType> tag) {
        if (source instanceof InjectedDamageSource injected) {
            injected.cgcm$injectIs(tag);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void injectIsNot(DamageSource source, TagKey<DamageType> tag) {
        if (source instanceof InjectedDamageSource injected) {
            injected.cgcm$injectIsNot(tag);
        }
    }
}
