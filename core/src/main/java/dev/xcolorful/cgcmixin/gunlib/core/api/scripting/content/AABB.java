package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.joml.Vector3d;

/**
 * 原版 {@link net.minecraft.world.phys.AABB} 的包装器（对应上游 {@code AABB}）
 */
@NeedHumanReview
@PureAiGenerated
public record AABB(net.minecraft.world.phys.AABB impl) {

    @NeedHumanReview
    @PureAiGenerated
    public Vector3d center() {
        return toJoml(this.impl.getCenter());
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean has_nan() {
        return this.impl.hasNaN();
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vector3d max_pos() {
        return new Vector3d(this.impl.maxX, this.impl.maxY, this.impl.maxZ);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vector3d min_pos() {
        return new Vector3d(this.impl.minX, this.impl.minY, this.impl.minZ);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vector3d size() {
        return new Vector3d(this.impl.getXsize(), this.impl.getYsize(), this.impl.getZsize());
    }

    @NeedHumanReview
    @PureAiGenerated
    public double x_size() {
        return this.impl.getXsize();
    }

    @NeedHumanReview
    @PureAiGenerated
    public double y_size() {
        return this.impl.getYsize();
    }

    @NeedHumanReview
    @PureAiGenerated
    public double z_size() {
        return this.impl.getZsize();
    }

    @NeedHumanReview
    @PureAiGenerated
    public double referential_size() {
        return this.impl.getSize();
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vector3d clip(Vector3d from, Vector3d to) {
        return this.impl.clip(toMojang(from), toMojang(to)).map(AABB::toJoml).orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean contains(Vector3d vec) {
        return this.impl.contains(toMojang(vec));
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean contains(double x, double y, double z) {
        return this.impl.contains(x, y, z);
    }

    @NeedHumanReview
    @PureAiGenerated
    public double distance_to_sqr(Vector3d target) {
        return this.impl.distanceToSqr(toMojang(target));
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean intersects(AABB other) {
        return this.impl.intersects(other.impl);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean intersects(double x1, double y1, double z1, double x2, double y2, double z2) {
        return this.impl.intersects(x1, y1, z1, x2, y2, z2);
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB with_min_x(double value) {
        return new AABB(this.impl.setMinX(value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB with_min_y(double value) {
        return new AABB(this.impl.setMinY(value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB with_min_z(double value) {
        return new AABB(this.impl.setMinZ(value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB with_max_x(double value) {
        return new AABB(this.impl.setMaxX(value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB with_max_y(double value) {
        return new AABB(this.impl.setMaxY(value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB with_max_z(double value) {
        return new AABB(this.impl.setMaxZ(value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB contract(double x, double y, double z) {
        return new AABB(this.impl.contract(x, y, z));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB expand_towards(Vector3d delta) {
        return new AABB(this.impl.expandTowards(toMojang(delta)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB expand_towards(double dx, double dy, double dz) {
        return new AABB(this.impl.expandTowards(dx, dy, dz));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB inflate(double x, double y, double z) {
        return new AABB(this.impl.inflate(x, y, z));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB inflate(double value) {
        return new AABB(this.impl.inflate(value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB deflate(double x, double y, double z) {
        return new AABB(this.impl.deflate(x, y, z));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB deflate(double value) {
        return new AABB(this.impl.deflate(value));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB intersect(AABB other) {
        return new AABB(this.impl.intersect(other.impl));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB minmax(AABB other) {
        return new AABB(this.impl.minmax(other.impl));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB move(double x, double y, double z) {
        return new AABB(this.impl.move(x, y, z));
    }

    @NeedHumanReview
    @PureAiGenerated
    public AABB move(Vector3d vec) {
        return new AABB(this.impl.move(toMojang(vec)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vector3d toJoml(net.minecraft.world.phys.Vec3 vec) {
        return new Vector3d(vec.x, vec.y, vec.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static net.minecraft.world.phys.Vec3 toMojang(Vector3d vec) {
        return new net.minecraft.world.phys.Vec3(vec.x, vec.y, vec.z);
    }
}
