package dev.xcolorful.cgcmixin.gunlib.client.feature.screenshake;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * 单个屏幕震动处理器：弹簧-阻尼模拟旋转与相机位移震动
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "自实现弹簧阻尼积分（不依赖 Ritchie's Projectile Library）",
        "修复上游旋转 / 平移约束中 z 轴误判为 y 轴的问题，并对 0 分量不做随机冲量"
})
public final class ScreenShakeHandler {

    private static final int INTEGRATION_ITERATIONS = 10;
    private static final double MAX_ROTATION = 45.0D;
    private static final double MAX_TRANSLATION_OFFSET = 1.8D;
    private static final double MIN_SPRING = 0.005D;
    private static final double SETTLE_EPSILON = 1.0E-4D;

    private final RandomSource random = RandomSource.create();

    private double intensity = 1.0D;
    private double restitution = 0.08D;
    private double drag = 0.3D;

    private Vec3 rotationDisplacement = Vec3.ZERO;
    private Vec3 rotationVelocity = Vec3.ZERO;
    private Vec3 rotationAcceleration = Vec3.ZERO;
    private boolean rotationActive;

    private Vec3 translationDisplacement = Vec3.ZERO;
    private Vec3 translationVelocity = Vec3.ZERO;
    private Vec3 translationAcceleration = Vec3.ZERO;
    private boolean translationActive;

    @NeedHumanReview
    @PureAiGenerated
    public void bindData(double intensity, double restitution, double drag) {
        this.intensity = intensity;
        this.restitution = restitution;
        this.drag = drag;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void clear() {
        this.rotationDisplacement = Vec3.ZERO;
        this.rotationVelocity = Vec3.ZERO;
        this.rotationAcceleration = Vec3.ZERO;
        this.rotationActive = false;
        this.translationDisplacement = Vec3.ZERO;
        this.translationVelocity = Vec3.ZERO;
        this.translationAcceleration = Vec3.ZERO;
        this.translationActive = false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isActive() {
        return this.rotationActive || this.translationActive;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void addEffect(double yawMagnitude, double pitchMagnitude, double rollMagnitude,
                          double translationX, double translationY, double translationZ) {
        if (Math.abs(yawMagnitude) + Math.abs(pitchMagnitude) + Math.abs(rollMagnitude) > 3.0E-6D) {
            this.rotationVelocity = new Vec3(
                    this.rotationVelocity.x + this.impulse(yawMagnitude),
                    this.rotationVelocity.y + this.impulse(pitchMagnitude),
                    this.rotationVelocity.z + this.impulse(rollMagnitude));
            this.rotationActive = true;
        }
        if (Math.abs(translationX) + Math.abs(translationY) + Math.abs(translationZ) > 3.0E-6D) {
            this.translationVelocity = new Vec3(
                    this.translationVelocity.x + this.impulse(translationX),
                    this.translationVelocity.y + this.impulse(translationY),
                    this.translationVelocity.z + this.impulse(translationZ));
            this.translationActive = true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void tick() {
        if (!this.rotationActive && !this.translationActive) {
            return;
        }
        if (this.rotationActive) {
            this.tickRotation();
        }
        if (this.translationActive) {
            this.tickTranslation();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vec3 getRotation(double partialTick) {
        if (!this.rotationActive) {
            return Vec3.ZERO;
        }
        return this.rotationDisplacement
                .add(this.rotationVelocity.scale(partialTick))
                .add(this.rotationAcceleration.scale(partialTick * partialTick * 0.5D));
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vec3 getTranslation(double partialTick) {
        if (!this.translationActive) {
            return Vec3.ZERO;
        }
        return this.translationDisplacement
                .add(this.translationVelocity.scale(partialTick))
                .add(this.translationAcceleration.scale(partialTick * partialTick * 0.5D));
    }

    @NeedHumanReview
    @PureAiGenerated
    private double impulse(double magnitude) {
        if (magnitude == 0.0D) {
            return 0.0D;
        }
        return magnitude * this.random.nextDouble() - this.random.nextDouble() * 0.5D;
    }

    @NeedHumanReview
    @PureAiGenerated
    private void tickRotation() {
        double dt = 1.0D / INTEGRATION_ITERATIONS;
        double spring = Math.max(MIN_SPRING, this.restitution);
        double damping = Math.max(MIN_SPRING, this.drag);
        for (int i = 0; i < INTEGRATION_ITERATIONS; i++) {
            Vec3 newDisplacement = this.rotationDisplacement
                    .add(this.rotationVelocity.scale(dt))
                    .add(this.rotationAcceleration.scale(0.5D * dt * dt));
            Vec3 newAcceleration = this.rotationDisplacement.scale(-spring)
                    .add(this.rotationVelocity.scale(-damping));
            Vec3 newVelocity = this.rotationVelocity
                    .add(this.rotationAcceleration.add(newAcceleration).scale(0.5D * dt));
            this.rotationDisplacement = newDisplacement;
            this.rotationVelocity = newVelocity;
            this.rotationAcceleration = newAcceleration;
            this.applyRotationConstraints();
        }
        if (this.rotationDisplacement.lengthSqr() < SETTLE_EPSILON
                && this.rotationVelocity.lengthSqr() < SETTLE_EPSILON
                && this.rotationAcceleration.lengthSqr() < SETTLE_EPSILON) {
            this.rotationDisplacement = Vec3.ZERO;
            this.rotationVelocity = Vec3.ZERO;
            this.rotationAcceleration = Vec3.ZERO;
            this.rotationActive = false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private void tickTranslation() {
        double dt = 1.0D / INTEGRATION_ITERATIONS;
        double spring = Math.max(MIN_SPRING, this.restitution);
        double damping = Math.max(MIN_SPRING, this.drag);
        for (int i = 0; i < INTEGRATION_ITERATIONS; i++) {
            Vec3 newDisplacement = this.translationDisplacement
                    .add(this.translationVelocity.scale(dt))
                    .add(this.translationAcceleration.scale(0.5D * dt * dt));
            Vec3 newAcceleration = this.translationDisplacement.scale(-spring)
                    .add(this.translationVelocity.scale(-damping));
            Vec3 newVelocity = this.translationVelocity
                    .add(this.translationAcceleration.add(newAcceleration).scale(0.5D * dt));
            this.translationDisplacement = newDisplacement;
            this.translationVelocity = newVelocity;
            this.translationAcceleration = newAcceleration;
            this.applyTranslationConstraints();
        }
        if (this.translationDisplacement.lengthSqr() < SETTLE_EPSILON
                && this.translationVelocity.lengthSqr() < SETTLE_EPSILON
                && this.translationAcceleration.lengthSqr() < SETTLE_EPSILON) {
            this.translationDisplacement = Vec3.ZERO;
            this.translationVelocity = Vec3.ZERO;
            this.translationAcceleration = Vec3.ZERO;
            this.translationActive = false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private void applyRotationConstraints() {
        double maxRotation = MAX_ROTATION * this.intensity;
        if (Math.abs(this.rotationDisplacement.x) > maxRotation) {
            this.rotationDisplacement = new Vec3(
                    Math.copySign(maxRotation, this.rotationDisplacement.x),
                    this.rotationDisplacement.y,
                    this.rotationDisplacement.z);
            this.rotationVelocity = new Vec3(0.0D, this.rotationVelocity.y, this.rotationVelocity.z);
        }
        if (Math.abs(this.rotationDisplacement.y) > maxRotation) {
            this.rotationDisplacement = new Vec3(
                    this.rotationDisplacement.x,
                    Math.copySign(maxRotation, this.rotationDisplacement.y),
                    this.rotationDisplacement.z);
            this.rotationVelocity = new Vec3(this.rotationVelocity.x, 0.0D, this.rotationVelocity.z);
        }
        if (Math.abs(this.rotationDisplacement.z) > maxRotation) {
            this.rotationDisplacement = new Vec3(
                    this.rotationDisplacement.x,
                    this.rotationDisplacement.y,
                    Math.copySign(maxRotation, this.rotationDisplacement.z));
            this.rotationVelocity = new Vec3(this.rotationVelocity.x, this.rotationVelocity.y, 0.0D);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private void applyTranslationConstraints() {
        double maxOffset = MAX_TRANSLATION_OFFSET * this.intensity;
        if (Math.abs(this.translationDisplacement.x) > maxOffset) {
            this.translationDisplacement = new Vec3(
                    Math.copySign(maxOffset, this.translationDisplacement.x),
                    this.translationDisplacement.y,
                    this.translationDisplacement.z);
            this.translationVelocity = new Vec3(0.0D, this.translationVelocity.y, this.translationVelocity.z);
        }
        if (Math.abs(this.translationDisplacement.y) > maxOffset) {
            this.translationDisplacement = new Vec3(
                    this.translationDisplacement.x,
                    Math.copySign(maxOffset, this.translationDisplacement.y),
                    this.translationDisplacement.z);
            this.translationVelocity = new Vec3(this.translationVelocity.x, 0.0D, this.translationVelocity.z);
        }
        if (Math.abs(this.translationDisplacement.z) > maxOffset) {
            this.translationDisplacement = new Vec3(
                    this.translationDisplacement.x,
                    this.translationDisplacement.y,
                    Math.copySign(maxOffset, this.translationDisplacement.z));
            this.translationVelocity = new Vec3(this.translationVelocity.x, this.translationVelocity.y, 0.0D);
        }
    }
}
