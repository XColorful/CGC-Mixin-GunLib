package dev.xcolorful.cgcmixin.gunlib.client.feature.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.HitParticleData;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.compat.aaap.AaaParticleProxy;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.renderer.item.GunItemRenderer;
import dev.xcolorful.customgun.client.util.ClientRenderHelper;
import dev.xcolorful.customgun.client.util.ClientRenderUtils;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.gun.GunFireEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/**
 * F17 客户端开火粒子（仅 AAA Particles）：监听客户端 {@link GunFireEvent}，
 * 按第一人称枪口偏移 / 第三人称固定偏移与实体朝向生成粒子。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 ShootParticleSystem；通过 CGC 客户端 GunFireEvent（本地开火与 S2CMessageGunFire 均触发）驱动",
        "第一人称偏移复用 CGC GunItemRenderer.State.muzzleRenderOffset，并按 GunProjectileRenderer 第一人称曳光的相同相机旋转还原到世界轴",
        "第三人称 / 其他射手使用上游固定局部偏移 (0.06, -0.08, 0.8) 与基于偏航角和视线方向的模型基矩阵",
        "仅处理 is_aaa_particle == true 的条目；AAA 未安装或 API 不兼容时整项跳过"
})
public final class ShootParticleClientSystem implements ICustomEventHandler {

    private static final ShootParticleClientSystem INSTANCE = new ShootParticleClientSystem();
    private static final Vector3f THIRD_PERSON_OFFSET = new Vector3f(0.06F, -0.08F, 0.8F);
    private static boolean registered;

    private ShootParticleClientSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CustomGun.getEventRegister().register(INSTANCE, GunFireEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":shoot_particle_client";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof GunFireEvent fireEvent) {
            onClientGunFire(fireEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onClientGunFire(GunFireEvent event) {
        if (!event.getLogicalSide().isClient() || !AaaParticleProxy.isInstalled()) {
            return;
        }
        ItemStack gunItem = event.getGunItem();
        GunInfo gunInfo = Gunsmith.getGunInfo(gunItem).orElse(null);
        if (gunInfo == null) {
            return;
        }
        HitParticleData[] configured = GunsmithLibExtensions.getShootParticles(gunInfo.index().getGunData());
        if (configured == null || configured.length == 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        @Nullable LivingEntity shooter = event.getLivingShooter();
        @Nullable Entity cameraEntity = minecraft.cameraEntity;
        if (cameraEntity == null && shooter == null) {
            return;
        }
        Entity user = shooter != null ? shooter : cameraEntity;
        if (user == null) {
            return;
        }
        float partial = minecraft.getFrameTime();
        Vec3 front = user.getViewVector(partial);
        Vector3f worldOffset = cameraEntity == shooter
                && minecraft.options.getCameraType() == CameraType.FIRST_PERSON
                ? firstPersonOffset(minecraft)
                : thirdPersonOffset(partial, user, front);
        Vec3 spawnPos = user.getEyePosition().add(worldOffset.x, worldOffset.y, worldOffset.z);
        for (HitParticleData entry : configured) {
            if (entry == null || !Boolean.TRUE.equals(entry.isAaaParticle())) {
                continue;
            }
            var particleLocation = entry.getParticleId();
            if (particleLocation == null) {
                continue;
            }
            AaaParticleProxy.addParticleZP(user.level(), false, particleLocation, spawnPos, front, 1.0F,
                    entry.getAaaParticleData());
        }
    }

    /**
     * 与 CGC 第一人称曳光相同的视图空间 -> 世界轴转换
     */
    @NeedHumanReview
    @PureAiGenerated
    private static Vector3f firstPersonOffset(Minecraft minecraft) {
        Camera camera = ClientRenderUtils.getMainCamera(minecraft);
        float cameraXRot = ClientRenderUtils.getCameraXRot(camera);
        float cameraYRot = ClientRenderUtils.getCameraYRot(camera);
        PoseStack poseStack = new PoseStack();
        ClientRenderHelper.rotate(poseStack, Axis.YN.rotationDegrees(cameraYRot + 180.0F));
        ClientRenderHelper.rotate(poseStack, Axis.XN.rotationDegrees(cameraXRot));
        return poseStack.last().pose().transformPosition(new Vector3f(GunItemRenderer.State.muzzleRenderOffset));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vector3f thirdPersonOffset(float partial, Entity user, Vec3 front) {
        float yRot = Mth.lerp(partial, user.yRotO, user.getYRot());
        Vector3f localX = new Vector3f(1.0F, 0.0F, 0.0F)
                .rotateY((float) -Math.toRadians(180.0F + yRot));
        Vector3f localZ = new Vector3f((float) front.x, (float) front.y, (float) front.z);
        Vector3f localY = new Vector3f(localX).cross(localZ);
        Matrix3f modelMatrix = new Matrix3f();
        modelMatrix.setColumn(0, localX);
        modelMatrix.setColumn(1, localY);
        modelMatrix.setColumn(2, localZ);
        return new Vector3f(THIRD_PERSON_OFFSET).mul(modelMatrix);
    }
}
