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

    public Vector3d center() {
        return toJoml(this.impl.getCenter());
    }

    public boolean has_nan() {
        return this.impl.hasNaN();
    }

    public Vector3d max_pos() {
        return new Vector3d(this.impl.maxX, this.impl.maxY, this.impl.maxZ);
    }

    public Vector3d min_pos() {
        return new Vector3d(this.impl.minX, this.impl.minY, this.impl.minZ);
    }

    public Vector3d size() {
        return new Vector3d(this.impl.getXsize(), this.impl.getYsize(), this.impl.getZsize());
    }

    public double x_size() {
        return this.impl.getXsize();
    }

    public double y_size() {
        return this.impl.getYsize();
    }

    public double z_size() {
        return this.impl.getZsize();
    }

    public double referential_size() {
        return this.impl.getSize();
    }

    public Vector3d clip(Vector3d from, Vector3d to) {
        return this.impl.clip(toMojang(from), toMojang(to)).map(AABB::toJoml).orElse(null);
    }

    public boolean contains(Vector3d vec) {
        return this.impl.contains(toMojang(vec));
    }

    public boolean contains(double x, double y, double z) {
        return this.impl.contains(x, y, z);
    }

    public double distance_to_sqr(Vector3d target) {
        return this.impl.distanceToSqr(toMojang(target));
    }

    public boolean intersects(AABB other) {
        return this.impl.intersects(other.impl);
    }

    public boolean intersects(double x1, double y1, double z1, double x2, double y2, double z2) {
        return this.impl.intersects(x1, y1, z1, x2, y2, z2);
    }

    public AABB with_min_x(double value) {
        return new AABB(this.impl.setMinX(value));
    }

    public AABB with_min_y(double value) {
        return new AABB(this.impl.setMinY(value));
    }

    public AABB with_min_z(double value) {
        return new AABB(this.impl.setMinZ(value));
    }

    public AABB with_max_x(double value) {
        return new AABB(this.impl.setMaxX(value));
    }

    public AABB with_max_y(double value) {
        return new AABB(this.impl.setMaxY(value));
    }

    public AABB with_max_z(double value) {
        return new AABB(this.impl.setMaxZ(value));
    }

    public AABB contract(double x, double y, double z) {
        return new AABB(this.impl.contract(x, y, z));
    }

    public AABB expand_towards(Vector3d delta) {
        return new AABB(this.impl.expandTowards(toMojang(delta)));
    }

    public AABB expand_towards(double dx, double dy, double dz) {
        return new AABB(this.impl.expandTowards(dx, dy, dz));
    }

    public AABB inflate(double x, double y, double z) {
        return new AABB(this.impl.inflate(x, y, z));
    }

    public AABB inflate(double value) {
        return new AABB(this.impl.inflate(value));
    }

    public AABB deflate(double x, double y, double z) {
        return new AABB(this.impl.deflate(x, y, z));
    }

    public AABB deflate(double value) {
        return new AABB(this.impl.deflate(value));
    }

    public AABB intersect(AABB other) {
        return new AABB(this.impl.intersect(other.impl));
    }

    public AABB minmax(AABB other) {
        return new AABB(this.impl.minmax(other.impl));
    }

    public AABB move(double x, double y, double z) {
        return new AABB(this.impl.move(x, y, z));
    }

    public AABB move(Vector3d vec) {
        return new AABB(this.impl.move(toMojang(vec)));
    }

    private static Vector3d toJoml(net.minecraft.world.phys.Vec3 vec) {
        return new Vector3d(vec.x, vec.y, vec.z);
    }

    private static net.minecraft.world.phys.Vec3 toMojang(Vector3d vec) {
        return new net.minecraft.world.phys.Vec3(vec.x, vec.y, vec.z);
    }
}
