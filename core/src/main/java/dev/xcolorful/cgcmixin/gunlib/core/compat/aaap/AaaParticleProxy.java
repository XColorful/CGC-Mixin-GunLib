package dev.xcolorful.cgcmixin.gunlib.core.compat.aaap;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.AAAParticleData;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.minecraft.IMcRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * AAA Particles（Effekseer 粒子）可选兼容代理。
 * <p>
 * 不引入编译期依赖，仅在 {@code aaa_particles} 已加载且反射解析其公开 API 成功时启用；
 * 未安装或 API 结构不符时 {@link #isInstalled()} 返回 {@code false}，调用方回退原版粒子逻辑。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 AaaParticleProxy / AaaParticleProxyImpl，改为纯反射调用以遵守 core 零第三方依赖约束",
        "反射签名依据上游 GunsmithLib 7.3.0 编译所用的 AAA Particles 2.2.3 公开 API（mod.chloeprime.aaaparticles.api.common.AAALevel / ParticleEmitterInfo）",
        "模块未安装或反射解析失败时熔断为未安装；调用期异常只记录一次 warn 并跳过本次生成，不传播到游戏逻辑",
        "未做运行时验证：AAA Particles 实际版本方法签名与粒子朝向换算需按 TESTING.md 验证"
})
public final class AaaParticleProxy {

    public static final String MOD_ID = "aaa_particles";
    private static final String EMITTER_INFO_CLASS = "mod.chloeprime.aaaparticles.api.common.ParticleEmitterInfo";
    private static final String AAA_LEVEL_CLASS = "mod.chloeprime.aaaparticles.api.common.AAALevel";

    private static volatile @Nullable Boolean resolvedInstalled;
    private static volatile @Nullable Api api;
    private static final AtomicBoolean INVOCATION_ERROR_LOGGED = new AtomicBoolean(false);

    private AaaParticleProxy() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInstalled() {
        Boolean cached = resolvedInstalled;
        if (cached != null) {
            return cached;
        }
        synchronized (AaaParticleProxy.class) {
            if (resolvedInstalled != null) {
                return resolvedInstalled;
            }
            IMcRegistry registry = CustomGun.getMcRegistry();
            if (registry == null) {
                return false;
            }
            boolean installed;
            if (!registry.isModLoaded(MOD_ID)) {
                installed = false;
            } else {
                try {
                    api = resolveApi();
                    installed = true;
                } catch (Throwable t) {
                    CgcmGunLib.LOGGER.warn("AAA Particles is installed but its API could not be resolved; AAA particle compatibility disabled", t);
                    api = null;
                    installed = false;
                }
            }
            resolvedInstalled = installed;
            return installed;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Api resolveApi() throws ReflectiveOperationException {
        Class<?> emitterClass = Class.forName(EMITTER_INFO_CLASS);
        Class<?> levelClass = Class.forName(AAA_LEVEL_CLASS);
        return new Api(
                emitterClass.getMethod("create", Level.class, ResourceLocation.class),
                emitterClass.getMethod("position", Vec3.class),
                emitterClass.getMethod("rotation", float.class, float.class, float.class),
                emitterClass.getMethod("scale", float.class),
                emitterClass.getMethod("parameter", int.class, float.class),
                emitterClass.getMethod("trigger", int.class),
                emitterClass.getMethod("bindOnEntity", Entity.class),
                emitterClass.getMethod("entitySpaceRelativePosition", Vec3.class),
                emitterClass.getMethod("useEntityVelocityAsRotation"),
                levelClass.getMethod("addParticle", Level.class, boolean.class, emitterClass)
        );
    }

    /**
     * 生成粒子；法线方向约定为 Effekseer 编辑器内的 Y 轴正上方（与上游 addParticle 一致）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void addParticle(Level level, boolean force, ResourceLocation particleLocation, Vec3 pos, Vec3 normal,
                                   float scale, @Nullable AAAParticleData aaaParticleData) {
        Api current = currentApi();
        if (current == null || level == null || pos == null) {
            return;
        }
        try {
            Vec2 rotation = rotationFromYUp(normal);
            Object emitter = current.create.invoke(null, level, particleLocation);
            emitter = invokeChain(emitter, current.position, pos);
            emitter = invokeChain(emitter, current.rotation, rotation.x, rotation.y, 0.0F);
            emitter = applyScaleAndData(current, emitter, scale, aaaParticleData);
            current.addParticle.invoke(null, level, force, emitter);
        } catch (Throwable t) {
            logInvocationFailure("addParticle", particleLocation, t);
        }
    }

    /**
     * 生成粒子；法线方向约定为 Effekseer 编辑器内的 +Z 正方向（与上游 addParticleZP 一致）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void addParticleZP(Level level, boolean force, ResourceLocation particleLocation, Vec3 pos, Vec3 normal,
                                     float scale, @Nullable AAAParticleData aaaParticleData) {
        Api current = currentApi();
        if (current == null || level == null || pos == null) {
            return;
        }
        try {
            Vec2 rotation = rotationFromForward(normal);
            Object emitter = current.create.invoke(null, level, particleLocation);
            emitter = invokeChain(emitter, current.position, pos);
            emitter = invokeChain(emitter, current.rotation, rotation.x, rotation.y, 0.0F);
            emitter = applyScaleAndData(current, emitter, scale, aaaParticleData);
            current.addParticle.invoke(null, level, force, emitter);
        } catch (Throwable t) {
            logInvocationFailure("addParticleZP", particleLocation, t);
        }
    }

    /**
     * 把粒子绑定到实体（随实体移动，使用实体速度作为朝向）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void bindParticleZP(Entity entity, ResourceLocation particleLocation, Vec3 pos, float scale,
                                      @Nullable AAAParticleData aaaParticleData) {
        Api current = currentApi();
        if (current == null || entity == null || pos == null) {
            return;
        }
        try {
            Object emitter = current.create.invoke(null, entity.level(), particleLocation);
            emitter = invokeChain(emitter, current.bindOnEntity, entity);
            emitter = invokeChain(emitter, current.entitySpaceRelativePosition, pos);
            emitter = invokeChain(emitter, current.useEntityVelocityAsRotation);
            emitter = applyScaleAndData(current, emitter, scale, aaaParticleData);
            current.addParticle.invoke(null, entity.level(), true, emitter);
        } catch (Throwable t) {
            logInvocationFailure("bindParticleZP", particleLocation, t);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Api currentApi() {
        if (!isInstalled()) {
            return null;
        }
        return api;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Object invokeChain(Object target, Method method, Object... args) throws ReflectiveOperationException {
        Object result = method.invoke(target, args);
        return result != null ? result : target;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Object applyScaleAndData(Api current, Object emitter, float scale,
                                            @Nullable AAAParticleData data) throws ReflectiveOperationException {
        if (data != null) {
            emitter = invokeChain(emitter, current.scale, data.getScale() * scale);
            float[] parameters = data.getParameters();
            for (int i = 0; i < parameters.length; i++) {
                emitter = invokeChain(emitter, current.parameter, i, parameters[i]);
            }
            int[] triggers = data.getTriggers();
            for (int i = 0; i < triggers.length; i++) {
                emitter = invokeChain(emitter, current.trigger, triggers[i]);
            }
        } else {
            emitter = invokeChain(emitter, current.scale, scale);
        }
        return emitter;
    }

    /**
     * 法线约定为 Effekseer Y 轴正上方（上游 addParticle 的换算）
     */
    @NeedHumanReview
    @PureAiGenerated
    private static Vec2 rotationFromYUp(@Nullable Vec3 normal) {
        Vec3 n = normalizeOrUp(normal);
        double xz = Math.sqrt(n.x * n.x + n.z * n.z);
        double rx = wrapRadians(Mth.atan2(n.y, xz) - Math.PI / 2);
        double ry = wrapRadians(Mth.atan2(n.z, n.x) - Math.PI / 2);
        return new Vec2((float) -rx, (float) -ry);
    }

    /**
     * 法线约定为 Effekseer +Z 正方向（上游 addParticleZP 的换算）
     */
    @NeedHumanReview
    @PureAiGenerated
    private static Vec2 rotationFromForward(@Nullable Vec3 forward) {
        Vec2 rot = forward2rot(normalizeOrUp(forward));
        return new Vec2(wrapRadians(-Math.PI / 2 - rot.x), wrapRadians(rot.y + Math.PI));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec2 forward2rot(Vec3 forward) {
        double xz = Math.sqrt(forward.x * forward.x + forward.z * forward.z);
        double rx = -wrapRadians(Mth.atan2(forward.y, xz) - Math.PI / 2);
        double ry = -wrapRadians(Mth.atan2(forward.z, forward.x) - Math.PI / 2);
        return new Vec2((float) rx, (float) ry);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 normalizeOrUp(@Nullable Vec3 vector) {
        if (vector == null || vector.lengthSqr() <= 1.0E-12D) {
            return new Vec3(0.0D, 1.0D, 0.0D);
        }
        return vector.normalize();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float wrapRadians(double radians) {
        return (float) Math.toRadians(Mth.wrapDegrees(Math.toDegrees(radians)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void logInvocationFailure(String action, @Nullable ResourceLocation particleLocation, Throwable throwable) {
        if (INVOCATION_ERROR_LOGGED.compareAndSet(false, true)) {
            CgcmGunLib.LOGGER.warn("AAA Particles call {} failed for id {}; further failures are suppressed",
                    action, particleLocation, throwable);
        }
    }

    /**
     * 反射解析后的 AAA Particles API 方法集合
     */
    @NeedHumanReview
    @PureAiGenerated
    private record Api(
            Method create,
            Method position,
            Method rotation,
            Method scale,
            Method parameter,
            Method trigger,
            Method bindOnEntity,
            Method entitySpaceRelativePosition,
            Method useEntityVelocityAsRotation,
            Method addParticle
    ) {
    }
}
