package dev.xcolorful.cgcmixin.gunlib.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.entity.RangefinderMarker;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * F14 测距标记渲染器：使用 {@link RenderType#lines()} 在标记位置绘制无贴图十字准星
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "不引入任何贴图 / 音频资产，仅用线段绘制准星",
        "标记实体尺寸极小（0.0625），覆写 shouldRender 跳过原版按碰撞箱尺寸计算的渲染距离限制"
})
public class RangefinderMarkerRenderer extends EntityRenderer<RangefinderMarker> {

    private static final float SIZE = 0.25F;

    public RangefinderMarkerRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void render(RangefinderMarker entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        line(consumer, pose, normal, -SIZE, 0.0F, 0.0F, SIZE, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F);
        line(consumer, pose, normal, 0.0F, -SIZE, 0.0F, 0.0F, SIZE, 0.0F, 0.0F, 1.0F, 0.0F);
        line(consumer, pose, normal, 0.0F, 0.0F, -SIZE, 0.0F, 0.0F, SIZE, 1.0F, 0.0F, 0.0F);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void line(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float nx, float ny, float nz) {
        consumer.vertex(pose, x1, y1, z1).color(255, 64, 64, 255).normal(normal, nx, ny, nz).endVertex();
        consumer.vertex(pose, x2, y2, z2).color(255, 64, 64, 255).normal(normal, nx, ny, nz).endVertex();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean shouldRender(RangefinderMarker entity, Frustum frustum, double camX, double camY, double camZ) {
        AABB box = entity.getBoundingBox().inflate(0.5D);
        if (box.getSize() <= 0.0D) {
            box = new AABB(entity.getX() - 1.0D, entity.getY() - 1.0D, entity.getZ() - 1.0D,
                    entity.getX() + 1.0D, entity.getY() + 1.0D, entity.getZ() + 1.0D);
        }
        return frustum.isVisible(box);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ResourceLocation getTextureLocation(RangefinderMarker entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
