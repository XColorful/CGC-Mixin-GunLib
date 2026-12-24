package dev.xcolorful.cgcmixin.gunlib.client.feature.energy.laser;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.LaserInstance;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.LaserType;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;

/**
 * F10 客户端激光管理器（对应上游 GunsmithLib {@code LaserManager}）
 * <p>
 * 在 CGC {@code RENDER_LEVEL_STAGE_EVENT} 的 {@code AFTER_ENTITIES} 阶段渲染客户端激光实例。
 * 与上游 {@code ENABLED = false} 一致，本管理器不自动接入开火事件；扩展 / 脚本可调用
 * {@link #spawnPulse(Entity, Vec3, Vec3, double)} 添加激光。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游 LaserManager 仅在 DEV_ENV 且 ENABLED=false 时监听客户端子弹创建，本实现保留相同「不自动触发」策略并公开 spawnPulse",
        "CGC IRenderLevelStageEvent 仅提供模型视图矩阵与相机坐标，需自建 PoseStack 后交给 EntityRenderDispatcher 渲染本地 MagicLaser 载体",
        "未做运行时验证：渲染矩阵、线宽与光影兼容性待游戏内测试"
})
public final class LaserManager implements IEventHandler {

    private static final LaserManager INSTANCE = new LaserManager();
    private static final Deque<LaserInstance> INSTANCES = new LinkedList<>();
    private static boolean registered;

    private LaserManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.RENDER_LEVEL_STAGE_EVENT);
    }

    /**
     * 添加一发脉冲激光（客户端本地显示），从起点沿方向射线裁剪到命中点或最大射程
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void spawnPulse(Entity shooter, Vec3 startPos, Vec3 direction, double range) {
        MagicLaserUtils.clip(LaserType.PULSE, shooter, startPos, direction, range).ifPresent(INSTANCES::add);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":laser_manager";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.RENDER_LEVEL_STAGE_EVENT && event instanceof IRenderLevelStageEvent renderEvent) {
            onRenderLevelStage(renderEvent);
        } else {
            onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onRenderLevelStage(IRenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStage.AFTER_ENTITIES || INSTANCES.isEmpty()) {
            return;
        }
        Vec3 cameraPosition = event.getCamera_getPosition();
        float partialTick = event.getPartialTick();
        PoseStack poseStack = new PoseStack();
        poseStack.mulPoseMatrix(event.getModelViewMatrix());
        long now = System.nanoTime();
        for (Iterator<LaserInstance> iterator = INSTANCES.iterator(); iterator.hasNext(); ) {
            LaserInstance instance = iterator.next();
            if ((now - instance.localSpawnTime) * MagicLaserUtils.NANO_TO_SECOND >= 0.5D) {
                iterator.remove();
                continue;
            }
            poseStack.pushPose();
            try {
                MagicLaserUtils.stickLaserToMuzzle(instance, partialTick, poseStack);
                MagicLaserUtils.render(instance, cameraPosition, partialTick, poseStack);
            } finally {
                poseStack.popPose();
            }
        }
    }
}
