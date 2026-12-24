package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoHitAnythingEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoHitEntityEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoSelfExplodeEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.BulletCreateEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.GunReloadFeedEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McLogicalSide;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEntityJoinLevelEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitBlockEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityFinishEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterDrawEvent;
import dev.xcolorful.customgun.core.api.projectile.physics.IProjectilePhysicsRuntime;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

import java.util.Optional;

/**
 * CGC 事件到 GunsmithLib 脚本事件 / 脚本回调桥接（服务端）
 * <p>
 * 对应上游 {@code BulletCreateEventDistributor}、{@code AmmoHitAnythingEventPoster}、
 * {@code DrawPutAwayHooks} 与 {@code GsHooks#onReloadFeed}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 自定义事件按精确事件类分发，因此自爆事件额外同时发布 AmmoHitAnythingEvent 实例，让父类监听者也能收到",
        "除 Java 事件外，还通过 ScriptCallbackRegistry 调用全局 Lua 回调（gunsmithlib_on_*）",
        "未做运行时验证：ENTITY_JOIN_LEVEL_EVENT 触发阶段、命中取消语义与回调参数传递待实测"
})
public final class ScriptEventBridge implements ICustomEventHandler {

    private static final ScriptEventBridge INSTANCE = new ScriptEventBridge();
    private static final EntityJoinHandler ENTITY_JOIN_HANDLER = new EntityJoinHandler();
    private static boolean registered;

    private ScriptEventBridge() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ProjectileHitEntityEvent.class, EventPriority.HIGHEST, false);
        register.register(INSTANCE, ProjectileHitEntityFinishEvent.class, EventPriority.LOWEST, false);
        register.register(INSTANCE, ProjectileHitBlockEvent.class, EventPriority.HIGHEST, false);
        register.register(INSTANCE, ShooterDrawEvent.class);
        register.register(ENTITY_JOIN_HANDLER, EventType.ENTITY_JOIN_LEVEL_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":script_event_bridge";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ProjectileHitEntityFinishEvent finishEvent) {
            onHitEntityFinish(finishEvent);
        } else if (event instanceof ProjectileHitEntityEvent hitEvent) {
            onHitEntity(hitEvent);
        } else if (event instanceof ProjectileHitBlockEvent blockEvent) {
            onHitBlock(blockEvent);
        } else if (event instanceof ShooterDrawEvent drawEvent) {
            onShooterDraw(drawEvent);
        } else {
            onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onJoinLevel(IEntityJoinLevelEvent joinEvent) {
        if (joinEvent.getLevel().isClientSide) {
            return;
        }
        Entity entity = joinEvent.getEntity();
        if (!(entity instanceof Projectile bullet)) {
            return;
        }
        if (!(bullet.getOwner() instanceof LivingEntity shooter)) {
            return;
        }
        GunInfo gunInfo = gunInfoFromBullet(bullet).orElse(null);
        if (gunInfo == null) {
            return;
        }
        BulletCreateEvent event = new BulletCreateEvent(bullet, shooter, gunInfo);
        CustomGun.getEventPoster().postCustomEvent(event);
        invokeCallbacks("gunsmithlib_on_bullet_create", event);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onHitEntity(ProjectileHitEntityEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        Entity bullet = event.getGunProjectile();
        if (bullet == null) {
            return;
        }
        Level level = bullet.level();
        if (level.isClientSide) {
            return;
        }
        IProjectilePhysicsRuntime.EntityHitResult hitResult = event.getEntityHitResult();
        Entity hitEntity = hitResult.entity();
        Vec3 hitPos = hitResult.hitPos() != null ? hitResult.hitPos() : hitEntity.position();
        ScriptBulletContext.setHitPos(bullet, hitPos);
        EntityHitResult mcHit = new EntityHitResult(hitEntity, hitPos);
        Entity hitTarget = event.context.getVictimEntity() != null ? event.context.getVictimEntity() : hitEntity;
        boolean headshot = hitResult.headshot() || event.context.isHeadshot();
        AmmoHitAnythingEvent.Pre anyPre = new AmmoHitAnythingEvent.Pre(level, mcHit, bullet);
        AmmoHitEntityEvent entityEvent = new AmmoHitEntityEvent(level, mcHit, hitTarget, bullet, headshot);
        entityEvent.setBaseDamage(event.context.getBaseDamage());
        entityEvent.setHeadshotMultiplier(event.context.getHeadshotMultiplier());
        boolean anyCanceled = postAndCheck(anyPre);
        boolean entityCanceled = postAndCheck(entityEvent);
        invokeCallbacks("gunsmithlib_on_ammo_hit_anything_pre", anyPre);
        invokeCallbacks("gunsmithlib_on_ammo_hit_entity_pre", entityEvent);
        event.context.setBaseDamage(entityEvent.getBaseDamage());
        event.context.setHeadshotMultiplier(entityEvent.getHeadshotMultiplier());
        event.context.setHeadshot(entityEvent.isHeadshot());
        if (anyCanceled || entityCanceled || anyPre.isCanceled() || entityEvent.isCanceled()) {
            event.setCanceled(true);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onHitEntityFinish(ProjectileHitEntityFinishEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        Entity bullet = event.getGunProjectile();
        if (bullet == null) {
            return;
        }
        Level level = bullet.level();
        if (level.isClientSide) {
            return;
        }
        IProjectilePhysicsRuntime.EntityHitResult hitResult = event.getEntityHitResult();
        Entity hitEntity = hitResult.entity();
        Vec3 hitPos = hitResult.hitPos() != null ? hitResult.hitPos() : hitEntity.position();
        EntityHitResult mcHit = new EntityHitResult(hitEntity, hitPos);
        AmmoHitAnythingEvent.Post anyPost = new AmmoHitAnythingEvent.Post(level, mcHit, bullet);
        CustomGun.getEventPoster().postCustomEvent(anyPost);
        invokeCallbacks("gunsmithlib_on_ammo_hit_anything_post", anyPost);
        AmmoHitEntityEvent entityEvent = new AmmoHitEntityEvent(level, mcHit,
                event.context.getVictimEntity() != null ? event.context.getVictimEntity() : hitEntity,
                bullet, hitResult.headshot() || event.context.isHeadshot());
        entityEvent.setBaseDamage(event.context.getBaseDamage());
        entityEvent.setHeadshotMultiplier(event.context.getHeadshotMultiplier());
        invokeCallbacks("gunsmithlib_on_ammo_hit_entity_post", entityEvent);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onHitBlock(ProjectileHitBlockEvent event) {
        Entity bullet = event.getGunProjectile();
        if (bullet == null || bullet.level().isClientSide) {
            return;
        }
        Level level = bullet.level();
        BlockHitResult blockHit = event.getBlockHitResult();
        ScriptBulletContext.setHitPos(bullet, blockHit.getLocation());
        AmmoHitAnythingEvent.Pre pre = new AmmoHitAnythingEvent.Pre(level, blockHit, bullet);
        boolean canceled = postAndCheck(pre);
        invokeCallbacks("gunsmithlib_on_ammo_hit_anything_pre", pre);
        if (canceled || pre.isCanceled()) {
            event.setCanceled(true);
            return;
        }
        AmmoHitAnythingEvent.Post post = new AmmoHitAnythingEvent.Post(level, blockHit, bullet);
        CustomGun.getEventPoster().postCustomEvent(post);
        invokeCallbacks("gunsmithlib_on_ammo_hit_anything_post", post);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onShooterDraw(ShooterDrawEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        LivingEntity shooter = event.getLivingShooter();
        if (shooter == null || shooter.level().isClientSide) {
            return;
        }
        runDrawHook(event, event.getPreviousItem(), "gunsmithlib_on_put_away");
        runDrawHook(event, event.getCurrentItem(), "gunsmithlib_on_draw");
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void runDrawHook(ShooterDrawEvent event, ItemStack item, String hookName) {
        LivingEntity shooter = event.getLivingShooter();
        if (shooter == null || item == null || item.isEmpty()) {
            return;
        }
        GunInfo gun = Gunsmith.getGunInfo(item).orElse(null);
        if (gun == null || gun.index().getScript() == null) {
            return;
        }
        LuaValue function = gun.index().getScript().get(hookName);
        if (!function.isfunction()) {
            return;
        }
        try {
            GunScriptApi api = GunScriptApi.of(event.getILivingShooter(), shooter, gun.gunItem(), gun.gunStack());
            function.call(CoerceJavaToLua.coerce(api));
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("Script hook {} failed for gun {}", hookName, gun.gunId(), exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean postGunReloadFeedPre(GunReloadFeedEvent.Pre event, Level level) {
        boolean canceled = postAndCheck(event);
        invokeCallbacks("gunsmithlib_on_gun_reload_feed_pre", event);
        return canceled;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void postGunReloadFeedPost(GunReloadFeedEvent.Post event, Level level) {
        CustomGun.getEventPoster().postCustomEvent(event);
        invokeCallbacks("gunsmithlib_on_gun_reload_feed_post", event);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean postSelfExplodePre(AmmoHitAnythingEvent.Pre anyPre, Level level) {
        Entity ammo = anyPre.getAmmo();
        AmmoSelfExplodeEvent.Pre selfPre = new AmmoSelfExplodeEvent.Pre(level, ammo);
        boolean anyCanceled = postAndCheck(anyPre);
        boolean selfCanceled = postAndCheck(selfPre);
        invokeCallbacks("gunsmithlib_on_ammo_hit_anything_pre", anyPre);
        invokeCallbacks("gunsmithlib_on_ammo_self_explode_pre", selfPre);
        return anyCanceled || selfCanceled || anyPre.isCanceled() || selfPre.isCanceled();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void postSelfExplodePost(AmmoSelfExplodeEvent.Post selfPost, Level level) {
        AmmoHitAnythingEvent.Post anyPost = new AmmoHitAnythingEvent.Post(level, selfPost.getHitResult(), selfPost.getAmmo());
        CustomGun.getEventPoster().postCustomEvent(anyPost);
        CustomGun.getEventPoster().postCustomEvent(selfPost);
        invokeCallbacks("gunsmithlib_on_ammo_hit_anything_post", anyPost);
        invokeCallbacks("gunsmithlib_on_ammo_self_explode_post", selfPost);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void invokeCallbacks(String name, Object... args) {
        try {
            if (ScriptCallbackRegistry.get(name) != null) {
                Entity previousBullet = ScriptExecutionContext.swapBullet(null);
                AmmoHitEntityEvent previousEvent = ScriptExecutionContext.swapHitEvent(null);
                try {
                    if (args.length > 0 && args[0] != null) {
                        Object first = args[0];
                        if (first instanceof AmmoHitEntityEvent hitEntity) {
                            ScriptExecutionContext.swapBullet(hitEntity.getAmmo());
                            ScriptExecutionContext.swapHitEvent(hitEntity);
                        } else if (first instanceof AmmoHitAnythingEvent hitAnything) {
                            ScriptExecutionContext.swapBullet(hitAnything.getAmmo());
                        } else if (first instanceof BulletCreateEvent create) {
                            ScriptExecutionContext.swapBullet(create.getBullet());
                        }
                    }
                    ScriptCallbackRegistry.invoke(name, args);
                } finally {
                    ScriptExecutionContext.swapBullet(previousBullet);
                    ScriptExecutionContext.swapHitEvent(previousEvent);
                }
            }
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("Script callback {} failed", name, exception);
        }
    }

    private static boolean postAndCheck(ICustomEvent event) {
        CustomGun.getEventPoster().postCustomEvent(event);
        return event.isCanceled();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunInfo> gunInfoFromBullet(Entity bullet) {
        if (!(bullet instanceof IGunProjectile projectile)) {
            return Optional.empty();
        }
        ResourceLocation gunLocation = projectile.getGunLocation(bullet);
        if (gunLocation == null) {
            return Optional.empty();
        }
        if (bullet instanceof Projectile entityProjectile
                && entityProjectile.getOwner() instanceof LivingEntity shooter) {
            GunInfo handGun = Gunsmith.getGunInfo(shooter.getMainHandItem()).orElse(null);
            if (handGun != null && gunLocation.equals(handGun.gunId())) {
                return Optional.of(handGun);
            }
        }
        return Gunsmith.getGunInfo(Gunsmith.createGunItemFromId(gunLocation));
    }

    private static final class EntityJoinHandler implements IEventHandler {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public String getEventHandlerName() {
            return CgcmGunLib.MOD_ID + ":script_entity_join_bridge";
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void handleEvent(EventType eventType, IEvent event) {
            if (eventType == EventType.ENTITY_JOIN_LEVEL_EVENT && event instanceof IEntityJoinLevelEvent joinEvent) {
                ScriptEventBridge.onJoinLevel(joinEvent);
            } else {
                onReceiveWrongEvent(eventType);
            }
        }
    }
}
