package dev.xcolorful.cgcmixin.gunlib.core.api.energy;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.lang.ref.WeakReference;
import java.util.Optional;
import java.util.Random;

/**
 * 客户端激光实例数据（对应上游 GunsmithLib {@code LaserInstance}），不包含客户端专用类型
 */
@NeedHumanReview
@PureAiGenerated(comments = {"time 基准与上游一致使用 System.nanoTime()；localSpawnTime 预加 0.9s 延迟以复刻上游淡出曲线"})
public final class LaserInstance {

    private static final java.util.Random RNG = new Random();

    public final LaserType type;
    public Vec3 hitLocation;
    public Vec3 startPos;
    public float length;
    public final float roll;
    public final long localSpawnTime;
    public final WeakReference<Entity> shooter;

    public LaserInstance(LaserType type, Vec3 hitLocation, double length, Vec3 startPos, Entity shooter) {
        this.type = type;
        this.length = (float) length;
        this.hitLocation = hitLocation;
        this.startPos = startPos;
        this.roll = Mth.TWO_PI * RNG.nextFloat();
        this.localSpawnTime = System.nanoTime() + 900_000_000L;
        this.shooter = new WeakReference<>(shooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<Entity> getShooter() {
        return Optional.ofNullable(this.shooter.get());
    }

    @NeedHumanReview
    @PureAiGenerated
    public void updateEndpoints(Vec3 hitLocation, float length, Vec3 startPos) {
        this.hitLocation = hitLocation;
        this.length = length;
        this.startPos = startPos;
    }
}
