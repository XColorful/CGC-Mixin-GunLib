package dev.xcolorful.cgcmixin.gunlib.client.feature.energy.laser;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.LaserInstance;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.LaserType;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.Rangefinder;
import dev.xcolorful.cgcmixin.gunlib.core.entity.MagicLaser;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * 客户端激光工具（对应上游 GunsmithLib {@code MagicLaserUtils}）
 * <p>
 * 激光渲染使用本地 {@link MagicLaser} 实体作为渲染载体，由 {@link MagicLaserRenderer} 用无贴图线段绘制。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MagicLaserUtils；CGC 渲染阶段事件不直接提供 Camera，render 改为接收相机坐标",
        "未实现上游 getPreciseMuzzleOffset（依赖 TaCZ GunDisplayInstance 枪模路径），第一人称激光起点使用 CGC 近似枪口位置",
        "未做运行时验证：激光渲染、枪口附着与射线裁剪待游戏内测试"
})
public final class MagicLaserUtils {

    public static final double NANO_TO_SECOND = 1e-9D;
    private static final Minecraft MC = Minecraft.getInstance();
    private static MagicLaser theChosenOne;

    private MagicLaserUtils() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<MagicLaser> getInstance() {
        var localLevel = MC.level;
        if (localLevel == null) {
            theChosenOne = null;
        } else if (theChosenOne == null || theChosenOne.level() != localLevel) {
            theChosenOne = new MagicLaser(localLevel);
        }
        return Optional.ofNullable(theChosenOne);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<LaserInstance> clip(LaserType type, Entity shooter, Vec3 pos, Vec3 direction, double range) {
        if (shooter == null || direction.lengthSqr() <= 1.0E-8D) {
            return Optional.empty();
        }
        Rangefinder.Result result = Rangefinder.clip(shooter, pos, direction.normalize(), 0, range);
        return Optional.of(new LaserInstance(type, result.asHitResult().getLocation(), result.getLength(), pos, shooter));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(LaserInstance instance, Vec3 cameraPosition, float partial, PoseStack pose) {
        MagicLaser marker = getInstance().orElse(null);
        if (marker == null) {
            return;
        }
        marker.beginRendering(instance);
        EntityRenderDispatcher dispatcher = MC.getEntityRenderDispatcher();
        double x = instance.startPos.x - cameraPosition.x;
        double y = instance.startPos.y - cameraPosition.y;
        double z = instance.startPos.z - cameraPosition.z;
        float yaw = Mth.lerp(partial, marker.yRotO, marker.getYRot());
        MultiBufferSource.BufferSource buffer = MC.renderBuffers().bufferSource();
        int light = dispatcher.getPackedLightCoords(marker, partial);
        dispatcher.render(marker, x, y, z, yaw, partial, pose, buffer, light);
        buffer.endBatch(RenderType.lines());
        marker.endRendering();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void stickLaserToMuzzle(LaserInstance instance, float partialTicks, PoseStack poseStack) {
        Entity shooter = instance.getShooter().orElse(null);
        if (shooter instanceof LivingEntity living) {
            // 第一人称与第三人称均使用 CGC 近似枪口位置（上游第一人称也回退到同一实现）
            instance.startPos = Gunsmith.getProximityMuzzlePos(living, partialTicks);
        }
    }
}
