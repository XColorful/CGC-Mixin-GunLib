package dev.xcolorful.cgcmixin.gunlib.client.feature.screenshake;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.mixin.CameraAccessor;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.screenshake.S2CMessageScreenShake;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.event.IComputeCameraAnglesEvent;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.world.phys.Vec3;

/**
 * 屏幕震动客户端：接收网络消息、逐 tick 模拟并在相机事件中应用旋转与位移
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "旋转震动通过 CGC IComputeCameraAnglesEvent 叠加到 yaw / pitch / roll",
        "平移震动通过 CameraAccessor 调用原版 Camera#move(forward, up, left)，传入顺序与上游一致为 (z, y, x)"
})
public final class ScreenShakeSystemClient implements IEventHandler {

    private static final ScreenShakeSystemClient INSTANCE = new ScreenShakeSystemClient();
    private static boolean registered;

    private ScreenShakeSystemClient() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.CLIENT_TICK_EVENT);
        register.register(INSTANCE, EventType.COMPUTE_CAMERA_ANGLES_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":screen_shake_client";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case CLIENT_TICK_EVENT -> ScreenShakeHandlers.tickAll();
            case COMPUTE_CAMERA_ANGLES_EVENT -> {
                if (event instanceof IComputeCameraAnglesEvent cameraEvent) {
                    applyCameraShake(cameraEvent);
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void receiveShake(S2CMessageScreenShake message) {
        ScreenShakeHandler handler = ScreenShakeHandlers.next();
        handler.bindData(message.intensity(), message.restitution(), message.drag());
        double power = message.power() * message.intensity();
        handler.addEffect(
                message.yawMagnitude() * power,
                message.pitchMagnitude() * power,
                message.rollMagnitude() * power,
                message.translationX() * power,
                message.translationY() * power,
                message.translationZ() * power);
        CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] screen shake received trigger={} power={} pos=({}, {}, {})",
                message.trigger().name(), power, message.x(), message.y(), message.z());
    }

    private static void applyCameraShake(IComputeCameraAnglesEvent event) {
        double partialTick = event.getPartialTick();
        double yaw = 0.0D;
        double pitch = 0.0D;
        double roll = 0.0D;
        double translationX = 0.0D;
        double translationY = 0.0D;
        double translationZ = 0.0D;
        for (ScreenShakeHandler handler : ScreenShakeHandlers.all()) {
            if (!handler.isActive()) {
                continue;
            }
            Vec3 rotation = handler.getRotation(partialTick);
            yaw += rotation.x;
            pitch += rotation.y;
            roll += rotation.z;
            Vec3 translation = handler.getTranslation(partialTick);
            translationX += translation.x;
            translationY += translation.y;
            translationZ += translation.z;
        }
        if (yaw != 0.0D) {
            event.setYaw(event.getYaw() + (float) yaw);
        }
        if (pitch != 0.0D) {
            event.setPitch(event.getPitch() + (float) pitch);
        }
        if (roll != 0.0D) {
            event.setRoll(event.getRoll() + (float) roll);
        }
        if ((translationX != 0.0D || translationY != 0.0D || translationZ != 0.0D)
                && event.getCamera() instanceof CameraAccessor camera) {
            camera.cgcm$move(translationZ, translationY, translationX);
        }
    }
}
