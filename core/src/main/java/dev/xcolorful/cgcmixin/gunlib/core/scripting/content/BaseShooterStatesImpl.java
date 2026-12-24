package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.PotionEffectInstanceView;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ShooterStates;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.joml.Vector2f;
import org.joml.Vector3d;

/**
 * 射手状态实现（对应上游 {@code BaseShooterStatesImpl}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "1.20.1 属性与药水效果通过 BuiltInRegistries 查找，而非 1.20.5+ 的 registryAccess/Holder",
        "TaCZ IGunOperator 同步状态映射到 CGC ILivingShooter 的 cgc$getSyn* 方法"
})
public class BaseShooterStatesImpl extends EntityStatesImpl implements ShooterStates {

    protected final LivingEntity shooter;
    protected final ILivingShooter livingShooter;

    public BaseShooterStatesImpl(LivingEntity shooter) {
        super(shooter);
        this.shooter = shooter;
        this.livingShooter = ILivingShooterGetter.cgc$fromLivingEntity(shooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector2f get_head_rotation() {
        return new Vector2f(this.shooter.getXRot(), this.shooter.getYHeadRot());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector2f get_body_rotation() {
        return new Vector2f(0.0F, this.shooter.yBodyRot);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public double get_attribute_value(String attribute_id) {
        Attribute attribute = findAttribute(attribute_id);
        return attribute != null ? this.shooter.getAttributeValue(attribute) : 0.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public double get_attribute_base_value(String attribute_id) {
        Attribute attribute = findAttribute(attribute_id);
        return attribute != null ? this.shooter.getAttributeBaseValue(attribute) : 0.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Attribute findAttribute(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            return null;
        }
        return BuiltInRegistries.ATTRIBUTE.getOptional(location).orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public PotionEffectInstanceView get_potion_effect(String effect_id) {
        ResourceLocation location = ResourceLocation.tryParse(effect_id);
        if (location == null) {
            return null;
        }
        MobEffect effect = BuiltInRegistries.MOB_EFFECT.getOptional(location).orElse(null);
        if (effect == null) {
            return null;
        }
        var instance = this.shooter.getEffect(effect);
        return instance != null ? new MobEffectInstanceWrapper(instance) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float get_health() {
        return this.shooter.getHealth();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float get_max_health() {
        return this.shooter.getMaxHealth();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public double get_armor() {
        return this.shooter.getAttributeValue(Attributes.ARMOR);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public double get_movement_speed() {
        return this.shooter.getSpeed();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public double get_armor_toughness() {
        return this.shooter.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_baby() {
        return this.shooter.isBaby();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_on_climbable() {
        return this.shooter.onClimbable();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float get_scale() {
        return this.shooter.getScale();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_elytra_flying() {
        return this.shooter.isFallFlying();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int get_elytra_flying_ticks() {
        return this.shooter.getFallFlyingTicks();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector3d get_movement_input() {
        return new Vector3d(this.shooter.xxa, this.shooter.yya, this.shooter.zza);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_bolting() {
        return this.livingShooter.cgc$getSynIsBolting();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String reload_state() {
        return this.livingShooter.cgc$getSynReloadState().getStateType().name();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long reload_countdown_millis() {
        return this.livingShooter.cgc$getSynReloadState().getCountDown();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_aiming() {
        return this.livingShooter.cgc$getSynIsAiming();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float aiming_progress() {
        return this.livingShooter.cgc$getSynAimingProgress();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float sprint_time() {
        return this.livingShooter.cgc$getSynSprintTime();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long shoot_cooldown_millis() {
        return this.livingShooter.cgc$getSynShootCooldown();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long melee_cooldown_millis() {
        return this.livingShooter.cgc$getSynMeleeCooldown();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long draw_cooldown_millis() {
        return this.livingShooter.cgc$getSynDrawCooldown();
    }
}
