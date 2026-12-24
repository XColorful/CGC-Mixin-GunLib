package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.damage.InjectedDamageSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

/**
 * 支持在运行时对 {@link DamageSource} 注入 / 屏蔽 {@code DamageTypeTags} 判定
 * <p>
 * 覆盖 {@code DamageSource#is(TagKey)}；{@code inject_is_not} 优先于 {@code inject_is}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"原版 1.20.1 的 DamageSource#is(TagKey) 直接查询 DamageType Holder 的标签，这里在 HEAD 覆盖结果"})
@Mixin(DamageSource.class)
public abstract class DamageSourceMixin implements InjectedDamageSource {

    @Unique
    private Set<TagKey<DamageType>> cgcm$injectedIs;
    @Unique
    private Set<TagKey<DamageType>> cgcm$injectedIsNot;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "is(Lnet/minecraft/tags/TagKey;)Z", at = @At("HEAD"), cancellable = true)
    private void cgcm$checkInjectedTag(TagKey<DamageType> tag, CallbackInfoReturnable<Boolean> cir) {
        if (this.cgcm$injectedIsNot != null && this.cgcm$injectedIsNot.contains(tag)) {
            cir.setReturnValue(false);
            return;
        }
        if (this.cgcm$injectedIs != null && this.cgcm$injectedIs.contains(tag)) {
            cir.setReturnValue(true);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$injectIs(TagKey<DamageType> tag) {
        if (this.cgcm$injectedIs == null) {
            this.cgcm$injectedIs = new HashSet<>();
        }
        this.cgcm$injectedIs.add(tag);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$injectIsNot(TagKey<DamageType> tag) {
        if (this.cgcm$injectedIsNot == null) {
            this.cgcm$injectedIsNot = new HashSet<>();
        }
        this.cgcm$injectedIsNot.add(tag);
    }
}
