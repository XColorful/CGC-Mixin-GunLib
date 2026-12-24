package dev.xcolorful.cgcmixin.gunlib.core.feature.particle;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.HitParticleData;
import dev.xcolorful.cgcmixin.gunlib.core.compat.aaap.AaaParticleProxy;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.SafetyDistanceSystem;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitBlockEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * F17 命中粒子与爆炸替换粒子（服务端）。
 * <p>
 * 对应上游 GunsmithLib {@code HitParticleSystem}：在命中方块 / 实体以及枪射物自爆时按配置生成原版或
 * AAA Particles 粒子；配置 {@code explosive_particle_alternate} 时隐藏原版爆炸粒子。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游监听 TaCZ AmmoHitAnything 事件；CGC 对应 ProjectileHitBlockEvent / ProjectileHitEntityEvent（直接命中）与 _TempExplode 成功爆炸（自爆 / 空爆 / 引信）",
        "直接命中事件会先于爆炸触发，按枪射物记录 handled 标记，自爆钩子据此避免重复生成爆炸粒子",
        "爆炸替换粒子在 F13 安全距离阻止爆炸时跳过（对应上游 isVanillaExplosionInSafeDistance）；AAA 粒子按爆炸半径比例缩放",
        "未做运行时验证：粒子位置 / 法线偏移、爆炸包替换与 AAA 反射调用待按 TESTING.md 验证"
})
public final class HitParticleSystem implements ICustomEventHandler {

    private static final HitParticleSystem INSTANCE = new HitParticleSystem();
    private static final Map<Entity, Boolean> HIT_HANDLED = Collections.synchronizedMap(new WeakHashMap<>());

    private HitParticleSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ProjectileHitBlockEvent.class);
        register.register(INSTANCE, ProjectileHitEntityEvent.class, EventPriority.LOWEST, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":hit_particle";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ProjectileHitBlockEvent hitBlockEvent) {
            onHitBlock(hitBlockEvent);
        } else if (event instanceof ProjectileHitEntityEvent hitEntityEvent) {
            onHitEntity(hitEntityEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onHitBlock(ProjectileHitBlockEvent event) {
        Entity bullet = event.getGunProjectile();
        IGunProjectile projectile = event.getIGunProjectile();
        if (bullet == null || projectile == null || !(bullet.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        markHitHandled(bullet);
        HitParticleData[] data = GunsmithLibExtensions.getHitParticles(projectile, bullet);
        if (data == null || data.length == 0) {
            return;
        }
        BlockHitResult blockHit = event.getBlockHitResult();
        Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getNormal());
        boolean explosionEvent = isExploding(projectile, bullet);
        spawnParticles(serverLevel, bullet, projectile, data, blockHit.getLocation(), normal, blockHit, explosionEvent);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onHitEntity(ProjectileHitEntityEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        Entity bullet = event.getGunProjectile();
        IGunProjectile projectile = event.getIGunProjectile();
        if (bullet == null || projectile == null || !(bullet.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        markHitHandled(bullet);
        HitParticleData[] data = GunsmithLibExtensions.getHitParticles(projectile, bullet);
        if (data == null || data.length == 0) {
            return;
        }
        Vec3 hitPos = event.getEntityHitResult().hitPos();
        if (hitPos == null) {
            hitPos = bullet.position();
        }
        Vec3 normal = bullet.getLookAngle().lengthSqr() > 1.0E-8D
                ? bullet.getLookAngle().normalize().scale(-1.0D)
                : new Vec3(0.0D, 1.0D, 0.0D);
        boolean explosionEvent = isExploding(projectile, bullet);
        spawnParticles(serverLevel, bullet, projectile, data, hitPos, normal, null, explosionEvent);
    }

    /**
     * 由 {@code _TempExplode#explode} 成功爆炸后调用（自爆 / 空爆 / 引信）；直接命中已在命中事件中生成过粒子
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onExplosion(Vec3 hitPos, @Nullable IGunProjectile projectile, Entity bullet) {
        if (consumeHitHandled(bullet)) {
            return;
        }
        if (projectile == null || !(bullet.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        HitParticleData[] data = GunsmithLibExtensions.getHitParticles(projectile, bullet);
        if (data == null || data.length == 0) {
            return;
        }
        Vec3 look = bullet.getLookAngle();
        Vec3 normal = look.lengthSqr() > 1.0E-8D
                ? look.normalize().scale(-1.0D)
                : new Vec3(0.0D, 1.0D, 0.0D);
        // 上游自爆事件使用 EntityHitResult（命中自身），因此按命中实体处理（adaptive block 粒子跳过）
        spawnParticles(serverLevel, bullet, projectile, data, hitPos, normal, null, true);
    }

    /**
     * 爆炸被安全距离阻止或未成功时清除直接命中标记，避免影响后续自爆
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void clearHitHandled(Entity bullet) {
        HIT_HANDLED.remove(bullet);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isHidingExplodeParticle(@Nullable Entity gunProjectile) {
        if (!(gunProjectile instanceof IGunProjectile projectile)) {
            return false;
        }
        Entity bullet = gunProjectile;
        HitParticleData[] data = GunsmithLibExtensions.getHitParticles(projectile, bullet);
        if (data == null) {
            return false;
        }
        for (HitParticleData entry : data) {
            if (entry == null || !entry.isActivated(true)) {
                continue;
            }
            if (entry.isExplosiveParticleAlternate()) {
                return true;
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void spawnParticles(ServerLevel serverLevel, Entity bullet, IGunProjectile projectile,
                                       HitParticleData[] entries, Vec3 hitLocation, Vec3 normal,
                                       @Nullable BlockHitResult blockHit, boolean explosionEvent) {
        Vec3 hitPos = hitLocation.add(normal.scale(0.25D));
        Vec3 delta = bullet.getDeltaMovement();
        Vec3 hitPosAaa = hitLocation.add(delta.lengthSqr() > 1.0E-8D
                ? delta.normalize().scale(-0.125D)
                : Vec3.ZERO);

        for (HitParticleData data : entries) {
            if (data == null || !data.isActivated(explosionEvent)) {
                continue;
            }
            boolean isFar = data.isExplosiveParticleAlternate();
            if (isFar && SafetyDistanceSystem.isExplosionBlockedBySafety(bullet, hitLocation)) {
                continue;
            }
            Boolean isAaa = data.isAaaParticle();
            if (Boolean.TRUE.equals(isAaa)) {
                var particleLocation = data.getParticleId();
                if (particleLocation == null) {
                    continue;
                }
                float scale = explosionEvent && isFar ? getExplodeScale(bullet, projectile) : 1.0F;
                AaaParticleProxy.addParticle(serverLevel, true, particleLocation, hitPosAaa, normal, scale,
                        data.getAaaParticleData());
                continue;
            }
            Boolean adaptive = data.isAdaptiveBlockParticle();
            ParticleOptions particle;
            if (blockHit != null && adaptive != null) {
                if (Boolean.FALSE.equals(adaptive)) {
                    continue;
                }
                particle = new BlockParticleOption(ParticleTypes.BLOCK, serverLevel.getBlockState(blockHit.getBlockPos()));
            } else {
                if (Boolean.TRUE.equals(adaptive)) {
                    continue;
                }
                particle = data.getParticle();
            }
            if (particle == null) {
                continue;
            }
            for (ServerPlayer player : serverLevel.players()) {
                serverLevel.sendParticles(player, particle, isFar, hitPos.x, hitPos.y, hitPos.z,
                        data.getCount(), data.getDX(), data.getDY(), data.getDZ(), data.getSpeed());
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isExploding(IGunProjectile projectile, Entity bullet) {
        _ExplosionData explosionData = projectile.getExplosionData(bullet);
        return explosionData != null && explosionData.getEnableExplode();
    }

    /**
     * 对应上游 getExplodeScale：实际爆炸半径 / 数据文件基础爆炸半径（由配件修饰器覆盖爆炸数据时可能不为 1）
     */
    @NeedHumanReview
    @PureAiGenerated
    private static float getExplodeScale(Entity bullet, IGunProjectile projectile) {
        _ExplosionData current = projectile.getExplosionData(bullet);
        if (current == null || !current.getEnableExplode()) {
            return 1.0F;
        }
        GunIndexInstance gunIndex = projectile.getGunIndexInstanceCache();
        if (gunIndex == null) {
            gunIndex = ResourceApi.getGunIndexInstance(projectile.getGunLocation(bullet));
        }
        if (gunIndex == null || gunIndex.getGunData() == null || gunIndex.getGunData().getBulletData() == null) {
            return 1.0F;
        }
        _ExplosionData base = gunIndex.getGunData().getBulletData().getExplosionData();
        if (base == null || base.getExplodeScale() <= 0.0F) {
            return 1.0F;
        }
        return current.getExplodeScale() / base.getExplodeScale();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void markHitHandled(Entity bullet) {
        HIT_HANDLED.put(bullet, Boolean.TRUE);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean consumeHitHandled(Entity bullet) {
        return HIT_HANDLED.remove(bullet) != null;
    }

    /**
     * 在指定位置生成单条数据配置的粒子（对应上游 {@code HitParticleSystem#spawnAt}），供脚本 spawn_particle 使用
     */
    @NeedHumanReview
    @PureAiGenerated(comments = {"仅服务端广播原版粒子；AAA 粒子按其代理可用性生成；normal 取数据 dx/dy/dz 归一化"})
    public static void spawnAt(Level level, Vector3d pos, HitParticleData data) {
        if (level == null || pos == null || data == null) {
            return;
        }
        Boolean isAaa = data.isAaaParticle();
        if (Boolean.FALSE.equals(isAaa) && AaaParticleProxy.isInstalled()) {
            return;
        }
        Vec3 mojPos = new Vec3(pos.x(), pos.y(), pos.z());
        if (Boolean.TRUE.equals(isAaa)) {
            var particleLocation = data.getParticleId();
            if (particleLocation == null) {
                return;
            }
            Vec3 normal = new Vec3(data.getDX(), data.getDY(), data.getDZ());
            if (normal.lengthSqr() <= 1.0E-12D) {
                normal = new Vec3(0.0D, 1.0D, 0.0D);
            } else {
                normal = normal.normalize();
            }
            AaaParticleProxy.addParticle(level, true, particleLocation, mojPos, normal, 1.0F, data.getAaaParticleData());
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        ParticleOptions particle = data.getParticle();
        if (particle == null) {
            return;
        }
        boolean isFar = data.isExplosiveParticleAlternate();
        for (ServerPlayer player : serverLevel.players()) {
            serverLevel.sendParticles(player, particle, isFar, pos.x(), pos.y(), pos.z(),
                    data.getCount(), data.getDX(), data.getDY(), data.getDZ(), data.getSpeed());
        }
    }
}
