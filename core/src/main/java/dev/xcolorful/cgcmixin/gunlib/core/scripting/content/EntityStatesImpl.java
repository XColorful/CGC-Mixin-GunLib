package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.AABB;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.EntityStates;
import dev.xcolorful.cgcmixin.gunlib.core.mixin.EntityAccessor;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.LightHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import org.joml.Vector3d;

import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * {@link EntityStates} 的实现（对应上游 {@code EntityStatesImpl}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "partialTicks 固定按 1.0 处理：CGC core 无法访问客户端帧内插值，服务端本身也无插值",
        "is_moving 使用 walkDist 差值；不再区分玩家与普通实体"
})
public class EntityStatesImpl implements EntityStates {

    protected final Entity entity;

    public EntityStatesImpl(Entity entity) {
        this.entity = Objects.requireNonNull(entity);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector3d position() {
        return toJoml(this.entity.position());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector3d eye_position() {
        return toJoml(this.entity.getEyePosition());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector3d center_position() {
        return toJoml(this.entity.getBoundingBox().getCenter());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector2f rotation_degrees() {
        return new Vector2f(this.entity.getXRot(), this.entity.getYRot());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector2f rotation() {
        return this.rotation_degrees().mul(Mth.PI / 180.0F, new Vector2f());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public AABB bounding_box() {
        return new AABB(this.entity.getBoundingBox());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector3d velocity_per_tick() {
        return toJoml(this.entity.getDeltaMovement());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector3d get_look_direction() {
        return toJoml(this.entity.getLookAngle());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Pose get_entity_pose_object() {
        return this.entity.getPose();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public RandomGenerator get_random_generator() {
        return new MojangRandomGenerator(((EntityAccessor) this.entity).cgcm$getRandom());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_alive() {
        return this.entity.isAlive();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_removed() {
        return this.entity.isRemoved();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_moving() {
        return Math.abs(this.entity.walkDist - this.entity.walkDistO) > 0.05D;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_sprinting() {
        return this.entity.isSprinting();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_crouching() {
        return this.entity.isCrouching();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_crawling() {
        return !this.entity.isSwimming() && this.entity.getPose() == Pose.SWIMMING;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_swimming() {
        return this.entity.isSwimming();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_on_ground() {
        return this.entity.onGround();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_silent() {
        return this.entity.isSilent();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_affected_by_gravity() {
        return !this.entity.isNoGravity();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_fire_immune() {
        return this.entity.fireImmune();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_in_water() {
        return this.entity.isInWater();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_in_rain() {
        return ((EntityAccessor) this.entity).cgcm$invokeIsInRain();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_in_bubble() {
        return ((EntityAccessor) this.entity).cgcm$invokeIsInBubbleColumn();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_in_water_or_rain() {
        return this.entity.isInWaterOrRain();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_in_water_or_bubble() {
        return this.entity.isInWaterOrBubble();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_in_water_or_rain_or_bubble() {
        return this.entity.isInWaterRainOrBubble();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_under_water() {
        return this.entity.isUnderWater();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_in_lava() {
        return this.entity.isInLava();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean is_on_fire() {
        return this.entity.isOnFire();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long remaining_fire_ticks() {
        return this.entity.getRemainingFireTicks();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int light_level_at_body() {
        return lightAt(this.entity.getPosition(1.0F), LightHelper.LightType.REALTIME);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int light_level_at_head() {
        return lightAt(this.entity.getLightProbePosition(1.0F), LightHelper.LightType.REALTIME);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int block_light_level_at_body() {
        return lightAt(this.entity.getPosition(1.0F), LightHelper.LightType.BLOCK);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int block_light_level_at_head() {
        return lightAt(this.entity.getLightProbePosition(1.0F), LightHelper.LightType.BLOCK);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int sky_light_level_at_body() {
        return lightAt(this.entity.getPosition(1.0F), LightHelper.LightType.SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int sky_light_level_at_head() {
        return lightAt(this.entity.getLightProbePosition(1.0F), LightHelper.LightType.SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int realtime_sky_light_level_at_body() {
        return lightAt(this.entity.getPosition(1.0F), LightHelper.LightType.REALTIME_SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int realtime_sky_light_level_at_head() {
        return lightAt(this.entity.getLightProbePosition(1.0F), LightHelper.LightType.REALTIME_SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int theoretical_light_level_at_body() {
        return lightAt(this.entity.getPosition(1.0F), LightHelper.LightType.THEORETICAL);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int theoretical_light_level_at_head() {
        return lightAt(this.entity.getLightProbePosition(1.0F), LightHelper.LightType.THEORETICAL);
    }

    @NeedHumanReview
    @PureAiGenerated
    private int lightAt(Vec3 pos, LightHelper.LightType type) {
        return LightHelper.getLightAt(this.entity.level(), BlockPos.containing(pos), type).orElse(0);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Vector3d toJoml(Vec3 vec) {
        return new Vector3d(vec.x, vec.y, vec.z);
    }

    /**
     * Mojang {@code RandomSource} 到 {@code java.util.random.RandomGenerator} 的适配器
     */
    @NeedHumanReview
    @PureAiGenerated
    public record MojangRandomGenerator(net.minecraft.util.RandomSource source) implements RandomGenerator {
        @Override
        public boolean nextBoolean() {
            return this.source.nextBoolean();
        }

        @Override
        public int nextInt() {
            return this.source.nextInt();
        }

        @Override
        public long nextLong() {
            return this.source.nextLong();
        }

        @Override
        public float nextFloat() {
            return this.source.nextFloat();
        }

        @Override
        public double nextDouble() {
            return this.source.nextDouble();
        }

        @Override
        public double nextGaussian() {
            return this.source.nextGaussian();
        }
    }
}
