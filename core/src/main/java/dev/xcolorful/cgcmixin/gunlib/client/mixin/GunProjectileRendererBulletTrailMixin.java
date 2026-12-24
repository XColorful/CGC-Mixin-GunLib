package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.gunlib.client.feature.particle.BulletTrailClientSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.IClientGunProjectile;
import dev.xcolorful.customgun.client.renderer.entity.GunProjectileRenderer;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F18 隐藏 CGC 自带弹道曳光：配置了 AAA {@code bullet_trails} 且 {@code hide_vanilla_bullet_trails}
 * 为 true（默认）且安装了 AAA Particles 时跳过 {@code GunProjectileRenderer#_renderTracer}。
 * <p>
 * 与 F31 {@code GunProjectileRendererTracerMixin}（重定向 _renderTracer 内第一人称平移）通过
 * HEAD 取消自然共存：取消时不执行内部重定向，未取消时 F31 照常生效。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinAmmoParticleSpawner 的取消原版轨迹；CGC 曳光由 GunProjectileRenderer#_renderTracer 绘制",
        "仅在 AAA Particles 已安装且解析成功时由 BulletTrailClientSystem 返回 true；否则保持原版曳光",
        "未做运行时验证：需确认注入方法签名与 F31 Mixin 同时启用时无冲突"
})
@Mixin(GunProjectileRenderer.class)
public abstract class GunProjectileRendererBulletTrailMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_renderTracer", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcm$hideVanillaBulletTrail(PoseStack poseStack,
                                             MultiBufferSource buffer,
                                             float entityYaw, float entityPitch, float partialTicks,
                                             int packedLight,
                                             IClientGunProjectile iClientGunProjectile,
                                             GunProjectile gunProjectile,
                                             float[] tracerColor,
                                             CallbackInfo ci) {
        if (BulletTrailClientSystem.hideVanillaTrailCached(gunProjectile)) {
            ci.cancel();
        }
    }
}
