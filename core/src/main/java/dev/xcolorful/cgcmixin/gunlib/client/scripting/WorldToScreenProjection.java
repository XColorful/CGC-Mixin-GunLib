package dev.xcolorful.cgcmixin.gunlib.client.scripting;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3d;
import org.joml.Vector4f;

/**
 * 把世界坐标投影为 HUD 屏幕坐标
 * <p>
 * 对应上游 GunsmithLib {@code WorldToScreenProjection}。HUD 渲染时 {@code RenderSystem} 的投影矩阵
 * 已被切换为 GUI 正交投影，因此需要在关卡渲染期间缓存一份世界渲染实际使用的视图投影矩阵。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在 CGC RENDER_LEVEL_STAGE_EVENT 的 AFTER_ENTITIES 阶段捕获 RenderSystem#getProjectionMatrix * 事件模型视图矩阵",
        "1.20.1 Forge 事件不直接暴露投影矩阵，改用 RenderSystem.getProjectionMatrix()；相机位置取事件 getCamera_getPosition()",
        "未做运行时验证：投影矩阵捕获时机、FOV/缩放/视角摇晃同步待游戏内测试"
})
public final class WorldToScreenProjection {

    private static final Matrix4f VIEW_PROJECTION = new Matrix4f();
    private static final Vector3d CAMERA_POS = new Vector3d();
    private static boolean available = false;

    private WorldToScreenProjection() {
    }

    /**
     * 缓存关卡渲染实际使用的视图投影矩阵与相机位置
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void capture(IRenderLevelStageEvent event) {
        if (event == null || event.getStage() != RenderLevelStage.AFTER_ENTITIES) {
            return;
        }
        VIEW_PROJECTION.set(RenderSystem.getProjectionMatrix()).mul(event.getModelViewMatrix());
        Vec3 cameraPos = event.getCamera_getPosition();
        CAMERA_POS.set(cameraPos.x, cameraPos.y, cameraPos.z);
        available = true;
    }

    /**
     * 将世界坐标转换为 GUI 缩放后的屏幕坐标，与 {@code GuiGraphics} 使用的坐标系一致。
     *
     * @param worldPos 世界坐标
     * @return 屏幕坐标；相机尚未初始化，或该坐标位于相机背后时返回 {@code null}
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Vector2f worldToScreen(Vec3 worldPos) {
        if (!available || worldPos == null) {
            return null;
        }
        var window = Minecraft.getInstance().getWindow();
        var width = window.getGuiScaledWidth();
        var height = window.getGuiScaledHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }
        var clip = new Vector4f(
                (float) (worldPos.x - CAMERA_POS.x),
                (float) (worldPos.y - CAMERA_POS.y),
                (float) (worldPos.z - CAMERA_POS.z),
                1.0F);
        VIEW_PROJECTION.transform(clip);
        // w <= 0 说明该点在相机背后（或与相机平面重合），此时的投影结果没有意义
        if (!(clip.w > 1.0E-6F)) {
            return null;
        }
        var ndcX = clip.x / clip.w;
        var ndcY = clip.y / clip.w;
        return new Vector2f(
                (ndcX * 0.5F + 0.5F) * width,
                (0.5F - ndcY * 0.5F) * height);
    }

    /**
     * 计算世界坐标处 1 个方块在屏幕上对应的像素数。
     * <p>
     * 沿相机的上方向量取样，因此结果包含当前投影矩阵的全部效果（FOV 设置、瞄准缩放、疾跑/水下 FOV 变化）。
     *
     * @param worldPos 世界坐标
     * @return 1 个方块对应的屏幕像素数；相机尚未初始化，或该坐标位于相机背后时返回 {@code 0}
     */
    @NeedHumanReview
    @PureAiGenerated
    public static float screenPixelsPerBlock(Vec3 worldPos) {
        var origin = worldToScreen(worldPos);
        if (origin == null) {
            return 0;
        }
        var up = Minecraft.getInstance().gameRenderer.getMainCamera().getUpVector();
        var shifted = new Vec3(
                worldPos.x + up.x(),
                worldPos.y + up.y(),
                worldPos.z + up.z());
        var moved = worldToScreen(shifted);
        if (moved == null) {
            return 0;
        }
        return origin.distance(moved);
    }
}
