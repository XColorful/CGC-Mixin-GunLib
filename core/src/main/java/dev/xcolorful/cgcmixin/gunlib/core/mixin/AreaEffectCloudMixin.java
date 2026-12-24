package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.entity.AreaEffectCloud3D;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为 {@link AreaEffectCloud3D} 取消原版 2D 粒子生成，并将服务端距离判定改为球体距离
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "客户端在 Entity.tick() 之后取消原版 tick 剩余逻辑，由 AreaEffectCloud3D#tick 自行生成 3D 粒子",
        "服务端重定向 LivingEntity#getX() 使原版 dx²+dz² <= r² 等价于 dx²+dy²+dz² <= r²（dy 以云中心为基准）"
})
@Mixin(AreaEffectCloud.class)
public abstract class AreaEffectCloudMixin extends Entity {

    public AreaEffectCloudMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V", shift = At.Shift.AFTER),
            cancellable = true
    )
    private void cgcm$cancel2DParticlesFor3DCloud(CallbackInfo ci) {
        if (this.level().isClientSide && (Object) this instanceof AreaEffectCloud3D) {
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getX()D")
    )
    private double cgcm$use3DDistance(LivingEntity victim) {
        if ((Object) this instanceof AreaEffectCloud3D) {
            double dx = victim.getX() - this.getX();
            double dy = victim.getY() - (this.getY() + this.getBbHeight() / 2.0D);
            return this.getX() + Math.sqrt(dx * dx + dy * dy);
        }
        return victim.getX();
    }
}
