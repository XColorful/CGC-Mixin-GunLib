package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.ricochet.RicochetSyncKey;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端应用服务端同步的跳弹位置 / 速度 / 重力
 */
@NeedHumanReview
@PureAiGenerated(comments = {"在 GunProjectile.tick 结尾应用更高版本号的跳弹同步数据"})
@Mixin(GunProjectile.class)
public abstract class GunProjectileClientMixin {

    @Unique
    private int cgcm$ricochetRevision;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tick", at = @At("TAIL"))
    private void cgcm$applyRicochetSync(CallbackInfo ci) {
        GunProjectile self = (GunProjectile) (Object) this;
        RicochetSyncKey.Data data = RicochetSyncKey.read(self);
        if (data == null || data.revision() <= this.cgcm$ricochetRevision) {
            return;
        }
        this.cgcm$ricochetRevision = data.revision();
        Vec3 position = data.position();
        Vec3 velocity = data.velocity();
        self.setPos(position.x, position.y, position.z);
        self.setDeltaMovement(velocity);
        if (velocity.lengthSqr() > 1.0E-8D) {
            self.lookAt(EntityAnchorArgument.Anchor.FEET, position.add(velocity));
        }
        self.setGravity(self, data.gravity());
    }
}
