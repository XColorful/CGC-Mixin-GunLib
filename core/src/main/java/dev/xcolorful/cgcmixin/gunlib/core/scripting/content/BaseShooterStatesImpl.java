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

    @Override
    public Vector2f get_head_rotation() {
        return new Vector2f(this.shooter.getXRot(), this.shooter.getYHeadRot());
    }

    @Override
    public Vector2f get_body_rotation() {
        return new Vector2f(0.0F, this.shooter.yBodyRot);
    }

    @Override
    public double get_attribute_value(String attribute_id) {
        Attribute attribute = findAttribute(attribute_id);
        return attribute != null ? this.shooter.getAttributeValue(attribute) : 0.0D;
    }

    @Override
    public double get_attribute_base_value(String attribute_id) {
        Attribute attribute = findAttribute(attribute_id);
        return attribute != null ? this.shooter.getAttributeBaseValue(attribute) : 0.0D;
    }

    private static Attribute findAttribute(String id) {
        var location = ResourceLocation.tryParse(id);
        if (location == null) {
            return null;
        }
        return BuiltInRegistries.ATTRIBUTE.getOptional(location).orElse(null);
    }

    @Override
    public PotionEffectInstanceView get_potion_effect(String effect_id) {
        var location = ResourceLocation.tryParse(effect_id);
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

    @Override
    public float get_health() {
        return this.shooter.getHealth();
    }

    @Override
    public float get_max_health() {
        return this.shooter.getMaxHealth();
    }

    @Override
    public double get_armor() {
        return this.shooter.getAttributeValue(Attributes.ARMOR);
    }

    @Override
    public double get_movement_speed() {
        return this.shooter.getSpeed();
    }

    @Override
    public double get_armor_toughness() {
        return this.shooter.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
    }

    @Override
    public boolean is_baby() {
        return this.shooter.isBaby();
    }

    @Override
    public boolean is_on_climbable() {
        return this.shooter.onClimbable();
    }

    @Override
    public float get_scale() {
        return this.shooter.getScale();
    }

    @Override
    public boolean is_elytra_flying() {
        return this.shooter.isFallFlying();
    }

    @Override
    public int get_elytra_flying_ticks() {
        return this.shooter.getFallFlyingTicks();
    }

    @Override
    public Vector3d get_movement_input() {
        return new Vector3d(this.shooter.xxa, this.shooter.yya, this.shooter.zza);
    }

    @Override
    public boolean is_bolting() {
        return this.livingShooter.cgc$getSynIsBolting();
    }

    @Override
    public String reload_state() {
        return this.livingShooter.cgc$getSynReloadState().getStateType().name();
    }

    @Override
    public long reload_countdown_millis() {
        return this.livingShooter.cgc$getSynReloadState().getCountDown();
    }

    @Override
    public boolean is_aiming() {
        return this.livingShooter.cgc$getSynIsAiming();
    }

    @Override
    public float aiming_progress() {
        return this.livingShooter.cgc$getSynAimingProgress();
    }

    @Override
    public float sprint_time() {
        return this.livingShooter.cgc$getSynSprintTime();
    }

    @Override
    public long shoot_cooldown_millis() {
        return this.livingShooter.cgc$getSynShootCooldown();
    }

    @Override
    public long melee_cooldown_millis() {
        return this.livingShooter.cgc$getSynMeleeCooldown();
    }

    @Override
    public long draw_cooldown_millis() {
        return this.livingShooter.cgc$getSynDrawCooldown();
    }
}
