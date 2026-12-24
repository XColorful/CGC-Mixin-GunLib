package dev.xcolorful.cgcmixin.gunlib.forge.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.effect.MobEffectForceApplicable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;

/**
 * 为 {@link LivingEntity} 提供绕过 Forge {@code canBeAffected} 判定的强制添加效果路径
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "Forge 1.20.1 对 forceAddEffect 也附加了 canBeAffected 检查，因此仿照上游直接操作 activeEffects 并发布 MobEffectEvent.Added",
        "放在 forge 平台层以发布 Forge 事件，避免 core 模块引入 net.minecraftforge import"
})
@Mixin(LivingEntity.class)
public abstract class LivingEntityForceEffectMixin implements MobEffectForceApplicable {

    @Shadow
    @Final
    private Map<MobEffect, MobEffectInstance> activeEffects;

    @Shadow
    protected abstract void onEffectAdded(MobEffectInstance effect, @Nullable Entity cause);

    @Shadow
    protected abstract void onEffectUpdated(MobEffectInstance effect, boolean forced, @Nullable Entity cause);

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$forceAddEffectPrime(MobEffectInstance effect, @Nullable Entity cause) {
        LivingEntity self = (LivingEntity) (Object) this;
        MobEffectInstance existing = this.activeEffects.get(effect.getEffect());
        MinecraftForge.EVENT_BUS.post(new MobEffectEvent.Added(self, existing, effect, cause));
        if (existing == null) {
            this.activeEffects.put(effect.getEffect(), effect);
            this.onEffectAdded(effect, cause);
        } else if (existing.update(effect)) {
            this.onEffectUpdated(existing, true, cause);
        }
    }
}
