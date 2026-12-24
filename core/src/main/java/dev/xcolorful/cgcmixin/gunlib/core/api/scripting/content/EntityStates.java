package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.joml.Vector2f;
import org.joml.Vector3d;

import java.util.random.RandomGenerator;

/**
 * 实体状态只读视图（对应上游 {@code EntityStates}）
 * <p>
 * 用脚本友好的方法名暴露实体常用状态；Lua 中不直接调用混淆后的原版 getter。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 EntityStates；由 EntityStatesImpl / ShooterStatesImpl / BulletEntityImpl 实现"})
@SuppressWarnings("unused")
public interface EntityStates {

    @NeedHumanReview
    @PureAiGenerated
    static EntityStates of(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return ShooterStates.of(living);
        }
        if (entity instanceof dev.xcolorful.customgun.core.api.entity.IGunProjectile) {
            return BulletEntityAPI.of(entity);
        }
        return new dev.xcolorful.cgcmixin.gunlib.core.scripting.content.EntityStatesImpl(entity);
    }

    @NeedHumanReview
    @PureAiGenerated
    Vector3d position();

    @NeedHumanReview
    @PureAiGenerated
    Vector3d eye_position();

    @NeedHumanReview
    @PureAiGenerated
    Vector3d center_position();

    @NeedHumanReview
    @PureAiGenerated
    default Vector2f rotation() {
        return this.rotation_degrees().mul(Mth.PI / 180.0F, new Vector2f());
    }

    @NeedHumanReview
    @PureAiGenerated
    Vector2f rotation_degrees();

    @NeedHumanReview
    @PureAiGenerated
    default Vector3d size() {
        return this.bounding_box().size();
    }

    @NeedHumanReview
    @PureAiGenerated
    default double referential_size() {
        return this.bounding_box().referential_size();
    }

    @NeedHumanReview
    @PureAiGenerated
    AABB bounding_box();

    @NeedHumanReview
    @PureAiGenerated
    Vector3d velocity_per_tick();

    @NeedHumanReview
    @PureAiGenerated
    default Vector3d velocity_per_second() {
        return this.velocity_per_tick().mul(20.0D, new Vector3d());
    }

    @NeedHumanReview
    @PureAiGenerated
    Vector3d get_look_direction();

    @NeedHumanReview
    @PureAiGenerated
    default String get_entity_pose() {
        return this.get_entity_pose_object().name();
    }

    @NeedHumanReview
    @PureAiGenerated
    Pose get_entity_pose_object();

    @NeedHumanReview
    @PureAiGenerated
    RandomGenerator get_random_generator();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_alive();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_removed();

    @NeedHumanReview
    @PureAiGenerated
    default boolean exists() {
        return !this.is_removed();
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean is_moving();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_sprinting();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_crouching();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_crawling();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_swimming();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_on_ground();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_silent();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_affected_by_gravity();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_fire_immune();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_in_water();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_in_rain();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_in_bubble();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_in_water_or_rain();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_in_water_or_bubble();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_in_water_or_rain_or_bubble();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_under_water();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_in_lava();

    @NeedHumanReview
    @PureAiGenerated
    boolean is_on_fire();

    @NeedHumanReview
    @PureAiGenerated
    long remaining_fire_ticks();

    @NeedHumanReview
    @PureAiGenerated
    default double remaining_fire_time_seconds() {
        return this.remaining_fire_ticks() / 20.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    int light_level_at_body();

    @NeedHumanReview
    @PureAiGenerated
    int light_level_at_head();

    @NeedHumanReview
    @PureAiGenerated
    default int light_level() {
        return Math.max(this.light_level_at_body(), this.light_level_at_head());
    }

    @NeedHumanReview
    @PureAiGenerated
    int block_light_level_at_body();

    @NeedHumanReview
    @PureAiGenerated
    int block_light_level_at_head();

    @NeedHumanReview
    @PureAiGenerated
    default int block_light_level() {
        return Math.max(this.block_light_level_at_body(), this.block_light_level_at_head());
    }

    @NeedHumanReview
    @PureAiGenerated
    int sky_light_level_at_body();

    @NeedHumanReview
    @PureAiGenerated
    int sky_light_level_at_head();

    @NeedHumanReview
    @PureAiGenerated
    default int sky_light_level() {
        return Math.max(this.sky_light_level_at_body(), this.sky_light_level_at_head());
    }

    @NeedHumanReview
    @PureAiGenerated
    int realtime_sky_light_level_at_body();

    @NeedHumanReview
    @PureAiGenerated
    int realtime_sky_light_level_at_head();

    @NeedHumanReview
    @PureAiGenerated
    default int realtime_sky_light_level() {
        return Math.max(this.realtime_sky_light_level_at_body(), this.realtime_sky_light_level_at_head());
    }

    @NeedHumanReview
    @PureAiGenerated
    int theoretical_light_level_at_body();

    @NeedHumanReview
    @PureAiGenerated
    int theoretical_light_level_at_head();

    @NeedHumanReview
    @PureAiGenerated
    default int theoretical_light_level() {
        return Math.max(this.theoretical_light_level_at_body(), this.theoretical_light_level_at_head());
    }
}
