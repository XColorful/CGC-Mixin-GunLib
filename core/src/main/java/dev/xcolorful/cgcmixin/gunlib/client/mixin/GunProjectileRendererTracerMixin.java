package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.gunlib.client.feature.tracer.TracerStartPositionFixClient;
import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.IClientGunProjectile;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.renderer.entity.GunProjectileRenderer;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.jetbrains.annotations.Nullable;

/**
 * F31 曳光起点修正：在 {@link GunProjectileRenderer#_renderTracer} 应用第一人称偏移前，
 * 按 F14 测距缓存修正近距离偏移缩减，并在开镜瞄准时把起点下移到瞄具下方。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 TracerStartPosFixMixin：测距常量 50 改为 min(缓存射程, 50)；开镜瞄准时 offset.y 按瞄准进度 lerp 到 -0.75",
        "CGC 的 muzzleRenderOffset 已经是视图空间量并在渲染器中乘以 offsetReducer；本实现通过重定向 offset 的 PoseStack.translate(ordinal=0) 调整最终平移量",
        "配置 improve_tracer_start_position_when_aiming 关闭时整项补偿不生效（上游测距常量修正本身常开，这里按 F31 配置开关统一关闭）",
        "未做运行时验证：第一人称开镜时的实际视觉效果与叠加 FOV 缩放后的起点偏移待游戏内确认"
})
@Mixin(GunProjectileRenderer.class)
public abstract class GunProjectileRendererTracerMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "_renderTracer",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V",
                    ordinal = 0
            )
    )
    private void cgcm$adjustTracerStartTranslation(
            PoseStack translateStack, double x, double y, double z,
            PoseStack poseStack, MultiBufferSource buffer,
            float entityYaw, float entityPitch, float partialTicks, int packedLight,
            IClientGunProjectile iClientGunProjectile, GunProjectile gunProjectile, float[] tracerColor) {
        if (!GunLibClientConfig.isImproveTracerStartPositionWhenAimingEnabled()) {
            translateStack.translate(x, y, z);
            return;
        }
        Entity shooter = gunProjectile.getOwner();
        if (shooter == null) {
            translateStack.translate(x, y, z);
            return;
        }
        double distanceToEye = gunProjectile.getPosition(partialTicks).distanceTo(shooter.getEyePosition(partialTicks));
        double originalReducer = Math.max(0.0D, 50.0D - distanceToEye) / 50.0D;
        double range = TracerStartPositionFixClient.getRange(gunProjectile);
        double rangeReducer = Math.max(0.0D, Math.min(range, 50.0D) - distanceToEye) / 50.0D;
        if (originalReducer <= 1.0E-9D) {
            translateStack.translate(0.0D, 0.0D, 0.0D);
            return;
        }
        double factor = rangeReducer / originalReducer;
        double outX = x * factor;
        double outY = y * factor;
        double outZ = z * factor;
        if (shooter instanceof LocalPlayer localPlayer && hasScope(localPlayer)) {
            double aimingProgress = ILocalShooterGetter.fromLocalPlayer(localPlayer)
                    .cgc$getRenderAimingProgress(partialTicks);
            double originalOffsetY = y / originalReducer;
            double adjustedOffsetY = Mth.lerp(aimingProgress, originalOffsetY, -0.75D);
            outY = adjustedOffsetY * rangeReducer;
        }
        translateStack.translate(outX, outY, outZ);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasScope(LocalPlayer player) {
        ItemStack gunItem = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return false;
        }
        var scopeLocation = iGun.getAttachmentLocation(gunItem, AttachmentCategory.SCOPE);
        if (ResourceTag.NULL_LOCATION.equals(scopeLocation)) {
            scopeLocation = iGun.getBuiltinAttachmentLocation(gunItem, AttachmentCategory.SCOPE);
        }
        return scopeLocation != null && !ResourceTag.NULL_LOCATION.equals(scopeLocation);
    }
}
