package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.BaseShooterStatesImpl;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.ServerShooterStatesImpl;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector2f;
import org.joml.Vector3d;

/**
 * 射手状态视图（对应上游 {@code ShooterStates}）
 * <p>
 * 映射 CGC {@code ILivingShooter} / {@code ShooterProperty} 的同步状态。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "reload_state 返回 CGC ReloadState.StateType.name()，与 TaCZ 状态名一致",
        "milisecond 冷却值直接取 ILivingShooter cgc$getSyn* 方法"
})
@SuppressWarnings("unused")
public interface ShooterStates extends EntityStates {

    @NeedHumanReview
    @PureAiGenerated
    static ShooterStates of(LivingEntity shooter) {
        if (shooter.level().isClientSide) {
            return new BaseShooterStatesImpl(shooter);
        }
        return new ServerShooterStatesImpl(shooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    Vector2f get_head_rotation();

    @NeedHumanReview
    @PureAiGenerated
    Vector2f get_body_rotation();

    @NeedHumanReview
    @PureAiGenerated
    double get_attribute_value(String attribute_id);

    @NeedHumanReview
    @PureAiGenerated
    double get_attribute_base_value(String attribute_id);

    @NeedHumanReview
    @PureAiGenerated
    PotionEffectInstanceView get_potion_effect(String effect_id);

    @NeedHumanReview
    @PureAiGenerated
    float get_health();

    @NeedHumanReview
    @PureAiGenerated
    float get_max_health();

    @NeedHumanReview
    @PureAiGenerated
    double get_armor();

    @NeedHumanReview
    @PureAiGenerated
    double get_movement_speed();

    @NeedHumanReview
    @PureAiGenerated
    double get_armor_toughness();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_baby();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_on_climbable();

    @NeedHumanReview
    @PureAiGenerated
    float get_scale();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_elytra_flying();

    @NeedHumanReview
    @PureAiGenerated
    int get_elytra_flying_ticks();

    @NeedHumanReview
    @PureAiGenerated
    default double get_elytra_flying_time_seconds() {
        return this.get_elytra_flying_ticks() / 20.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    Vector3d get_movement_input();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_bolting();

    @NeedHumanReview
    @PureAiGenerated
    String reload_state();

    @NeedHumanReview
    @PureAiGenerated
    long reload_countdown_millis();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_aiming();

    @NeedHumanReview
    @PureAiGenerated
    float aiming_progress();

    @NeedHumanReview
    @PureAiGenerated
    float sprint_time();

    @NeedHumanReview
    @PureAiGenerated
    long shoot_cooldown_millis();

    @NeedHumanReview
    @PureAiGenerated
    long melee_cooldown_millis();

    @NeedHumanReview
    @PureAiGenerated
    long draw_cooldown_millis();
}
