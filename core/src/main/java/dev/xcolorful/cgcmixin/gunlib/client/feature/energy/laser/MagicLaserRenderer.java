package dev.xcolorful.cgcmixin.gunlib.client.feature.energy.laser;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.entity.MagicLaser;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * F10 激光实体渲染器（对应上游 GunsmithLib {@code MagicLaserRenderer}）
 * <p>
 * 上游使用带贴图光照的 {@code MagicLaserModel} 盒体渲染；本模组不引入原美术贴图，
 * 改为使用无贴图 {@link RenderType#lines()} 绘制带寿命淡出的激光线段。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "不引入上游 textures/entity/magic_laser.png（受 CC-BY-NC-ND-4.0 限制），改用线段绘制",
        "沿用上游渲染变换：按实体 yaw / pitch 旋转，滚转仅用于几何朝向；寿命从 localSpawnTime 起 0.9s 后按 4^(-20t) 缩放淡出",
        "未做运行时验证：线段外观、淡出曲线与第一人称视角表现待游戏内测试"
})
public class MagicLaserRenderer extends EntityRenderer<MagicLaser> {

    private static final int RED = 120;
    private static final int GREEN = 220;
    private static final int BLUE = 255;
    private static final float BEAM_RADIUS = 0.06F;

    public MagicLaserRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void render(MagicLaser entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float length = entity.getLength();
        if (length <= 0.0F) {
            return;
        }
        float lifetime = (float) ((System.nanoTime() - entity.getLocalSpawnTime()) * MagicLaserUtils.NANO_TO_SECOND);
        float sizeFactor = Math.max(0.0F, lifetime);
        float scale = (float) Math.pow(4.0D, -20.0D * sizeFactor);
        float alpha = (float) Math.pow(4.0D, -15.0D * sizeFactor);
        int alphaByte = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));
        if (alphaByte <= 0) {
            return;
        }

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getViewYRot(partialTicks)));
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getViewXRot(partialTicks)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getRoll() * (180.0F / (float) Math.PI)));

        float radius = BEAM_RADIUS * Math.max(scale, 0.001F);
        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        // 四条平行线组成菱形束，避免依赖贴图与自定义着色器
        line(consumer, pose, normal, radius, 0.0F, 0.0F, radius, 0.0F, length, alphaByte, 0.0F, 1.0F, 0.0F);
        line(consumer, pose, normal, -radius, 0.0F, 0.0F, -radius, 0.0F, length, alphaByte, 0.0F, 1.0F, 0.0F);
        line(consumer, pose, normal, 0.0F, radius, 0.0F, 0.0F, radius, length, alphaByte, 1.0F, 0.0F, 0.0F);
        line(consumer, pose, normal, 0.0F, -radius, 0.0F, 0.0F, -radius, length, alphaByte, 1.0F, 0.0F, 0.0F);
        poseStack.popPose();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void line(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             int alpha, float nx, float ny, float nz) {
        consumer.vertex(pose, x1, y1, z1).color(RED, GREEN, BLUE, alpha).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x2, y2, z2).color(RED, GREEN, BLUE, alpha).normal(normal, nx, ny, nz).endVertex();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ResourceLocation getTextureLocation(MagicLaser entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
