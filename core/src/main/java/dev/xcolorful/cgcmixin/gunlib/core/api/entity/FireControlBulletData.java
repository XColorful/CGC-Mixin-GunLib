package dev.xcolorful.cgcmixin.gunlib.core.api.entity;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * F12 火控 / 制导弹丸随 {@link dev.xcolorful.customgun.core.entity.projectile.GunProjectile} 存活的运行时状态。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"字段由服务端与客户端各自维护；制导目标与扭矩由 S2C 同步包在客户端还原，不写入 CGC 原有 extraDataTag"})
public final class FireControlBulletData {

    public boolean fireControlActive;
    public boolean homing;
    public double torque;
    public double torqueLerpRate;
    public @Nullable UUID targetUuid;
    public int targetEntityId = -1;
    public @Nullable Vec3 relativePos;
}
