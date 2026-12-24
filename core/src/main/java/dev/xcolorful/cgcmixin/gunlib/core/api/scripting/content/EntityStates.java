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

    static EntityStates of(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return ShooterStates.of(living);
        }
        if (entity instanceof dev.xcolorful.customgun.core.api.entity.IGunProjectile) {
            return BulletEntityAPI.of(entity);
        }
        return new dev.xcolorful.cgcmixin.gunlib.core.scripting.content.EntityStatesImpl(entity);
    }

    Vector3d position();

    Vector3d eye_position();

    Vector3d center_position();

    default Vector2f rotation() {
        return this.rotation_degrees().mul(Mth.PI / 180.0F, new Vector2f());
    }

    Vector2f rotation_degrees();

    default Vector3d size() {
        return this.bounding_box().size();
    }

    default double referential_size() {
        return this.bounding_box().referential_size();
    }

    AABB bounding_box();

    Vector3d velocity_per_tick();

    default Vector3d velocity_per_second() {
        return this.velocity_per_tick().mul(20.0D, new Vector3d());
    }

    Vector3d get_look_direction();

    default String get_entity_pose() {
        return this.get_entity_pose_object().name();
    }

    Pose get_entity_pose_object();

    RandomGenerator get_random_generator();

    boolean is_alive();

    boolean is_removed();

    default boolean exists() {
        return !this.is_removed();
    }

    boolean is_moving();

    boolean is_sprinting();

    boolean is_crouching();

    boolean is_crawling();

    boolean is_swimming();

    boolean is_on_ground();

    boolean is_silent();

    boolean is_affected_by_gravity();

    boolean is_fire_immune();

    boolean is_in_water();

    boolean is_in_rain();

    boolean is_in_bubble();

    boolean is_in_water_or_rain();

    boolean is_in_water_or_bubble();

    boolean is_in_water_or_rain_or_bubble();

    boolean is_under_water();

    boolean is_in_lava();

    boolean is_on_fire();

    long remaining_fire_ticks();

    default double remaining_fire_time_seconds() {
        return this.remaining_fire_ticks() / 20.0D;
    }

    int light_level_at_body();

    int light_level_at_head();

    default int light_level() {
        return Math.max(this.light_level_at_body(), this.light_level_at_head());
    }

    int block_light_level_at_body();

    int block_light_level_at_head();

    default int block_light_level() {
        return Math.max(this.block_light_level_at_body(), this.block_light_level_at_head());
    }

    int sky_light_level_at_body();

    int sky_light_level_at_head();

    default int sky_light_level() {
        return Math.max(this.sky_light_level_at_body(), this.sky_light_level_at_head());
    }

    int realtime_sky_light_level_at_body();

    int realtime_sky_light_level_at_head();

    default int realtime_sky_light_level() {
        return Math.max(this.realtime_sky_light_level_at_body(), this.realtime_sky_light_level_at_head());
    }

    int theoretical_light_level_at_body();

    int theoretical_light_level_at_head();

    default int theoretical_light_level() {
        return Math.max(this.theoretical_light_level_at_body(), this.theoretical_light_level_at_head());
    }
}
