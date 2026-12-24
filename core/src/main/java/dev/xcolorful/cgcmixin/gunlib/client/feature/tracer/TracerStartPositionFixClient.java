package dev.xcolorful.cgcmixin.gunlib.client.feature.tracer;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.Rangefinder;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEntityJoinLevelEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * F31 曳光起点修正：客户端枪射物创建时按子弹速度 / 寿命与穿透数调用
 * {@link Rangefinder#clip} 缓存射程，供渲染阶段修正近距离曳光起点偏移。
 * <p>
 * 对应上游 GunsmithLib {@code TracerStartPosFixStatics}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游监听 TaCZ BulletCreateEvent；CGC 使用 IEntityJoinLevelEvent 的客户端侧等价时机（Forge EntityJoinLevelEvent 在 IEntityAdditionalSpawnData 读取完成后触发）",
        "缓存 key 为弱引用枪射物实体，值为测距结果长度；未缓存时渲染阶段按默认 50 处理（等效上游默认行为）"
})
public final class TracerStartPositionFixClient implements IEventHandler {

    public static final double DEFAULT_RANGE_REFERENCE = 50.0D;

    private static final TracerStartPositionFixClient INSTANCE = new TracerStartPositionFixClient();
    private static final Map<Entity, Double> CLIENT_RANGES = Collections.synchronizedMap(new WeakHashMap<>());
    private static boolean registered;

    private TracerStartPositionFixClient() {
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
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":tracer_start_position_fix_client";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.ENTITY_JOIN_LEVEL_EVENT && event instanceof IEntityJoinLevelEvent joinEvent) {
            onEntityJoinLevel(joinEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onEntityJoinLevel(IEntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()
                || !GunLibClientConfig.isImproveTracerStartPositionWhenAimingEnabled()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof IGunProjectile iGunProjectile)) {
            return;
        }
        Entity shooter = entity instanceof Projectile projectile ? projectile.getOwner() : null;
        if (shooter == null) {
            return;
        }
        Vec3 deltaMovement = entity.getDeltaMovement();
        if (deltaMovement.lengthSqr() <= 1.0E-8D) {
            return;
        }
        int pierce = iGunProjectile.getPierce(entity);
        int lifetimeTicks = iGunProjectile.getLifetimeTicks(entity);
        int effectiveLifetime = lifetimeTicks > 0 ? lifetimeTicks : 10;
        double maxRange = deltaMovement.length() * effectiveLifetime;
        if (!(maxRange > 0.0D)) {
            maxRange = deltaMovement.length() * 10.0D;
        }
        double range = Rangefinder.clip(shooter, entity.position(), deltaMovement.normalize(), pierce, maxRange)
                .getLengthOrDefault(maxRange);
        CLIENT_RANGES.put(entity, range);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getRange(Entity projectile) {
        Double range = CLIENT_RANGES.get(projectile);
        return range != null ? range : DEFAULT_RANGE_REFERENCE;
    }
}
