package dev.xcolorful.cgcmixin.gunlib.client.feature.particle;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.HitParticleData;
import dev.xcolorful.cgcmixin.gunlib.core.compat.aaap.AaaParticleProxy;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEntityJoinLevelEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Queue;

/**
 * F18 客户端弹道轨迹（AAA Particles）：
 * <ul>
 *     <li>枪射物加入客户端世界时读取 {@code bullet_trails} 配置并缓存，在后续客户端 tick 通过 AAA 代理绑定到子弹实体</li>
 *     <li>供 {@code GunProjectileRenderer} Mixin 查询 {@code hide_vanilla_bullet_trails}，按扩展配置跳过 CGC 自带曳光</li>
 * </ul>
 * AAA Particles 未安装时全部功能静默跳过，保留 CGC 原版曳光。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 BulletTrailSystem + MixinAmmoParticleSpawner；CGC 无 TaCZ AmmoParticleSpawner，原版轨迹隐藏改为在 GunProjectileRenderer#_renderTracer 头部取消",
        "上游 BulletCreateEvent 对应 CGC 客户端 IEntityJoinLevelEvent（CGC 在 spawn 数据读取后触发），延迟到下一个 CLIENT_TICK_EVENT 绑定粒子",
        "hide_vanilla_bullet_trails 仅在安装 AAA Particles 且该枪械 / 弹药扩展配置了 bullet_trails 时生效（与上游 forGunOrAmmo 语义一致）",
        "未做运行时验证：AAA 反射绑定、粒子随高速子弹移动的表现与隐藏曳光后的渲染效果待按 TESTING.md 验证"
})
public final class BulletTrailClientSystem implements IEventHandler {

    private static final BulletTrailClientSystem INSTANCE = new BulletTrailClientSystem();
    private static final Map<Entity, Boolean> HIDE_VANILLA_CACHE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Entity, List<HitParticleData>> TRAIL_CACHE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Queue<PendingBind> PENDING_BINDS = new ConcurrentLinkedQueue<>();
    private static boolean registered;

    private BulletTrailClientSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.ENTITY_JOIN_LEVEL_EVENT);
        register.register(INSTANCE, EventType.CLIENT_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":bullet_trail_client";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.ENTITY_JOIN_LEVEL_EVENT && event instanceof IEntityJoinLevelEvent joinEvent) {
            onEntityJoinLevel(joinEvent);
        } else if (eventType == EventType.CLIENT_TICK_EVENT) {
            processPendingBinds();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onEntityJoinLevel(IEntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() || !AaaParticleProxy.isInstalled()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof IGunProjectile projectile)) {
            return;
        }
        HitParticleData[] configured = GunsmithLibExtensions.getBulletTrails(projectile, entity);
        if (configured == null || configured.length == 0) {
            return;
        }
        List<HitParticleData> trails = new ArrayList<>();
        for (HitParticleData entry : configured) {
            if (entry == null || !Boolean.TRUE.equals(entry.isAaaParticle()) || entry.getParticleId() == null) {
                continue;
            }
            trails.add(entry);
        }
        if (trails.isEmpty()) {
            return;
        }
        List<HitParticleData> cached = List.copyOf(trails);
        TRAIL_CACHE.put(entity, cached);
        for (HitParticleData trail : cached) {
            PENDING_BINDS.offer(new PendingBind(entity, trail));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void processPendingBinds() {
        if (!AaaParticleProxy.isInstalled()) {
            PENDING_BINDS.clear();
            return;
        }
        PendingBind pending;
        while ((pending = PENDING_BINDS.poll()) != null) {
            Entity entity = pending.entity();
            if (!entity.isAlive() || entity.isRemoved() || !entity.level().isClientSide()) {
                continue;
            }
            var particleLocation = pending.trail().getParticleId();
            if (particleLocation == null) {
                continue;
            }
            AaaParticleProxy.bindParticleZP(entity, particleLocation, Vec3.ZERO, 1.0F, pending.trail().getAaaParticleData());
        }
    }

    /**
     * 由 {@code GunProjectileRenderer} Mixin 在渲染曳光前调用：按枪射物缓存是否隐藏 CGC 原版曳光
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean hideVanillaTrailCached(Entity gunProjectile) {
        if (!AaaParticleProxy.isInstalled()) {
            return false;
        }
        Boolean cached = HIDE_VANILLA_CACHE.get(gunProjectile);
        if (cached != null) {
            return cached;
        }
        boolean hide = computeHideVanillaTrail(gunProjectile);
        HIDE_VANILLA_CACHE.put(gunProjectile, hide);
        return hide;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean computeHideVanillaTrail(Entity entity) {
        if (!(entity instanceof IGunProjectile projectile)) {
            return false;
        }
        return GunsmithLibExtensions.hideVanillaBulletTrails(projectile, entity);
    }

    /**
     * 待绑定的轨迹粒子（实体弱引用语义由队列短暂持有，下一个客户端 tick 消费）
     */
    @NeedHumanReview
    @PureAiGenerated
    private record PendingBind(Entity entity, HitParticleData trail) {
    }
}
