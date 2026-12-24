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

    static ShooterStates of(LivingEntity shooter) {
        if (shooter.level().isClientSide) {
            return new BaseShooterStatesImpl(shooter);
        }
        return new ServerShooterStatesImpl(shooter);
    }

    Vector2f get_head_rotation();

    Vector2f get_body_rotation();

    double get_attribute_value(String attribute_id);

    double get_attribute_base_value(String attribute_id);

    PotionEffectInstanceView get_potion_effect(String effect_id);

    float get_health();

    float get_max_health();

    double get_armor();

    double get_movement_speed();

    double get_armor_toughness();

    boolean is_baby();

    boolean is_on_climbable();

    float get_scale();

    boolean is_elytra_flying();

    int get_elytra_flying_ticks();

    default double get_elytra_flying_time_seconds() {
        return this.get_elytra_flying_ticks() / 20.0D;
    }

    Vector3d get_movement_input();

    boolean is_bolting();

    String reload_state();

    long reload_countdown_millis();

    boolean is_aiming();

    float aiming_progress();

    float sprint_time();

    long shoot_cooldown_millis();

    long melee_cooldown_millis();

    long draw_cooldown_millis();
}
