package dev.xcolorful.cgcmixin.gunlib.core.entity;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModEntities;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * 3D 球形药水云：按球体距离判定影响目标，并在客户端生成球形粒子
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLib AreaEffectCloud3D；构造时取消等待时间并让碰撞箱以云中心为中心",
        "客户端粒子数量使用 (1/6)πr³（上游修正系数），与半径 6 的 2D 云粒子量相当",
        "对 2D 粒子生成的屏蔽与球体距离判定由 core/mixin/AreaEffectCloudMixin 完成"
})
public class AreaEffectCloud3D extends AreaEffectCloud {

    public AreaEffectCloud3D(EntityType<? extends AreaEffectCloud> entityType, Level level) {
        super(entityType, level);
        super.setRadius(0.0F);
        this.setWaitTime(0);
    }

    public AreaEffectCloud3D(Level level, double x, double y, double z) {
        this(ModEntities.AREA_EFFECT_CLOUD_3D.get(), level);
        this.setPos(x, y, z);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AreaEffectCloud3D createAtCenter(Level level, double x, double y, double z, float radius) {
        AreaEffectCloud3D cloud = new AreaEffectCloud3D(level, x, y, z);
        cloud.setRadius(radius);
        return cloud;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pose) {
        float length = this.getRadius() * 2.0F;
        return EntityDimensions.scalable(length, length);
    }

    @NeedHumanReview
    @PureAiGenerated
    public RandomSource getRandom() {
        return this.random;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void setRadius(float value) {
        float delta = value - this.getRadius();
        super.setRadius(value);
        // 让半径变化时以碰撞体中心为中心，而不是原版以底部为中心
        this.setPos(this.getX(), this.getY() - delta, this.getZ());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            return;
        }

        boolean waiting = this.isWaiting();
        float dataRadius = this.getRadius();
        if (waiting && this.random.nextBoolean()) {
            return;
        }

        ParticleOptions particle = this.getParticle();
        int count;
        float radius;
        if (waiting) {
            count = 2;
            radius = 0.2F;
        } else {
            count = Mth.ceil((1.0D / 6.0D) * Math.PI * dataRadius * dataRadius * dataRadius);
            radius = dataRadius;
        }

        for (int i = 0; i < count; ++i) {
            double nx = this.random.nextGaussian();
            double ny = this.random.nextGaussian();
            double nz = this.random.nextGaussian();
            double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (length > 0.0D) {
                nx /= length;
                ny /= length;
                nz /= length;
            }
            double distance = Math.pow(this.random.nextFloat(), 0.7D) * radius;
            double x = this.getX() + nx * distance;
            double y = this.getY() + ny * distance + this.getBbHeight() / 2.0D;
            double z = this.getZ() + nz * distance;

            double dx;
            double dy;
            double dz;
            if (particle.getType() == ParticleTypes.ENTITY_EFFECT) {
                int color = waiting && this.random.nextBoolean() ? 0xFFFFFFFF : this.getColor();
                dx = (color >> 16 & 255) / 255.0F;
                dy = (color >> 8 & 255) / 255.0F;
                dz = (color & 255) / 255.0F;
            } else if (waiting) {
                dx = 0.0D;
                dy = 0.0D;
                dz = 0.0D;
            } else {
                dx = (0.5D - this.random.nextDouble()) * 0.15D;
                dy = 0.01D;
                dz = (0.5D - this.random.nextDouble()) * 0.15D;
            }
            this.level().addAlwaysVisibleParticle(particle, x, y, z, dx, dy, dz);
        }
    }
}
