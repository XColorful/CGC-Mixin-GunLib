package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.cgcmixin.gunlib.core.feature.behavior.SpecialHurtable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * F31 {@code enable_special_hurt}：为标签 {@code gunsmithlib:use_special_hurt} 中的 Mob 提供
 * 通过 {@code super} 调用绕过重写方法的受伤实现。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinMob：使用 super.hurt / super.actuallyHurt / super.setHealth 绕过子类重写；异常时加入 UNSUPPORTED_TYPES 并回退普通调用",
        "usingSpecialHurt 同时检查 enable_special_hurt 配置、不支持类型集合与实体类型标签"
})
@Mixin(Mob.class)
public abstract class MobSpecialHurtMixin extends LivingEntity implements SpecialHurtable {

    protected MobSpecialHurtMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean cgcm$usingSpecialHurt() {
        EntityType<?> type = this.getType();
        return GunLibConfig.isSpecialHurtEnabled()
                && !UNSUPPORTED_TYPES.contains(type)
                && type.is(USE_SPECIAL_HURT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public SpecialHurtable.HurtFunction1 getSpecialHurtFunction1() {
        return this::cgcm$specialHurt1Wrapper;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public SpecialHurtable.HurtFunction2 getSpecialHurtFunction2() {
        return this::cgcm$specialHurt2Wrapper;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public SpecialHurtable.FloatConsumer getSpecialSetHealthFunction() {
        return this::cgcm$specialSetHealthWrapper;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    private boolean cgcm$specialHurt1Wrapper(DamageSource source, float amount) {
        try {
            this.cgcm$beginSpecialHurt();
            try {
                return super.hurt(source, amount);
            } catch (Exception ex) {
                this.cgcm$addUnsupportedTypeForSpecialHurt(this.getType(), ex);
                return this.hurt(source, amount);
            }
        } finally {
            this.cgcm$endSpecialHurt();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    private void cgcm$specialHurt2Wrapper(DamageSource source, float amount) {
        try {
            super.actuallyHurt(source, amount);
        } catch (Exception ex) {
            this.cgcm$addUnsupportedTypeForSpecialHurt(this.getType(), ex);
            this.actuallyHurt(source, amount);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    private void cgcm$specialSetHealthWrapper(float value) {
        try {
            super.setHealth(value);
        } catch (Exception ex) {
            this.cgcm$addUnsupportedTypeForSpecialHurt(this.getType(), ex);
            this.setHealth(value);
        }
    }
}
