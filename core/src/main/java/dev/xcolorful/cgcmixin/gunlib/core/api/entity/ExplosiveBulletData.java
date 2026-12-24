package dev.xcolorful.cgcmixin.gunlib.core.api.entity;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunExplosiveData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F13 爆炸弹药随 {@link dev.xcolorful.customgun.core.entity.projectile.GunProjectile} 存活的可变运行时状态。
 * <p>
 * 字段由服务端维护，不参与 CGC 原有 NBT 同步字段；需要持久化的字段由混入类写入独立 NBT 键。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"上游把空爆 / 近炸 / 安全距离写入子弹 PersistentData，CGC 对应为构造时缓存并在 NBT 存档恢复"})
public final class ExplosiveBulletData {

    public @Nullable GunExplosiveData gunExplosive;
    public boolean airburstActive;
    public double airburstRemaining;
    public double proximityFuseDistance;
    public boolean proximityAffectedBySafety;
    public double safetyDistance;
    public boolean safetyPreventsExplosion;
    public double movedDistance;
    public @Nullable Vec3 lastTracePos;
}
