package dev.xcolorful.cgcmixin.gunlib.core.scripting.ammo;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoHitEntityEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AmmoInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.AmmoHitEntityEventLua;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.AmmoScriptingAPI;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptEventBridge;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptLuaUtil;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityFinishEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileKillEntityEvent;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.projectile.physics.IProjectilePhysicsRuntime;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

/**
 * F26 弹药脚本（对应上游 {@code AmmoScripting}）
 * <p>
 * 在枪械读取属性时调用弹药脚本的 {@code gunsmithlib_ammo_<method>}，并在命中实体前 / 后与击杀时
 * 调用 {@code gunsmithlib_ammo_pre_hit_entity} / {@code gunsmithlib_ammo_post_hit_entity}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：弹药脚本来自 AmmoIndex 的 gunsmithlib_extension.script / script_param，由 ScriptBakery 延迟烘焙",
        "属性修改方法名沿用上游 gunsmithlib_ammo_<luaMethodName>；CGC 缓存事件与 GunScriptManager#evalByScript 均走这里",
        "命中事件复用 F24/F25 AmmoHitEntityEvent / AmmoHitEntityEventLua，写入 context 的 baseDamage / headshotMultiplier / isHeadshot",
        "脚本缺失 / 异常 / 返回 nil 时一律回退原值；未做运行时验证：命中事件时序与脚本写回效果待实物测试"
})
@SuppressWarnings("unused")
public final class AmmoScripting implements ICustomEventHandler {

    private static final AmmoScripting INSTANCE = new AmmoScripting();
    private static boolean registered;

    private AmmoScripting() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        // 注意：CGC 自定义事件按精确事件类分发，父类监听器收不到子类事件
        register.register(INSTANCE, ProjectileHitEntityEvent.class, EventPriority.LOWEST, false);
        register.register(INSTANCE, ProjectileHitEntityFinishEvent.class, EventPriority.NORMAL, false);
        register.register(INSTANCE, ProjectileKillEntityEvent.class, EventPriority.NORMAL, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":ammo_scripting";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (!(event instanceof ProjectileHitEntityEvent hitEvent)) {
            onReceiveWrongEvent(eventType);
            return;
        }
        if (event instanceof ProjectileKillEntityEvent) {
            onAmmoHitEntity(hitEvent, "gunsmithlib_ammo_post_hit_entity", false);
        } else if (event instanceof ProjectileHitEntityFinishEvent) {
            onAmmoHitEntity(hitEvent, "gunsmithlib_ammo_post_hit_entity", false);
        } else {
            onAmmoHitEntity(hitEvent, "gunsmithlib_ammo_pre_hit_entity", true);
        }
    }

    /**
     * 调用弹药脚本修改枪械属性；没有弹药脚本、函数缺失或异常时返回原值
     */
    @NeedHumanReview
    @PureAiGenerated
    public static <T> T modifyProperty(ItemStack gunItem,
                                       @Nullable ILivingShooter iLivingShooter,
                                       @Nullable LivingEntity shooter,
                                       @Nullable IGun iGun,
                                       String gunLuaMethodName,
                                       String id,
                                       Class<T> type,
                                       T original) {
        if (gunItem == null || gunItem.isEmpty()) {
            return original;
        }
        if (shooter != null && shooter.level().isClientSide) {
            return original;
        }
        IGun gunInterface = iGun != null ? iGun : IGunGetter.fromItemStack(gunItem);
        if (gunInterface == null) {
            return original;
        }
        GunScriptApi gunApi = GunScriptApi.of(iLivingShooter, shooter, gunInterface, gunItem);
        GunIndexInstance gunIndex = gunApi.getGunIndexInstance();
        if (gunIndex == null) {
            return original;
        }
        AmmoInfo ammoInfo = resolveAmmoInfo(gunIndex);
        if (ammoInfo == null) {
            return original;
        }
        GunsmithLibSharedDataExtension data = GunsmithLibExtensions.get(ammoInfo.index().getPojo());
        if (data == null) {
            return original;
        }
        LuaTable script = data.getScript().orElse(null);
        if (script == null) {
            return original;
        }
        String luaMethodName = "gunsmithlib_ammo_" + gunLuaMethodName;
        LuaValue function = script.get(luaMethodName);
        if (!function.isfunction()) {
            return original;
        }
        try {
            AmmoScriptingAPI ammoApi = new AmmoScriptingAPI(gunApi, ammoInfo, data.getScriptParams());
            LuaValue result = function.call(
                    CoerceJavaToLua.coerce(ammoApi),
                    LuaValue.valueOf(id),
                    CoerceJavaToLua.coerce(original));
            if (result == null || result.isnil()) {
                return original;
            }
            return ScriptLuaUtil.coerceResult(result, type, original);
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("Ammo {} failed to modify gun property {}={}",
                    ammoInfo.ammoId(), id, original, exception);
            return original;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable AmmoInfo resolveAmmoInfo(GunIndexInstance gunIndex) {
        GunData gunData = gunIndex.getGunData();
        ResourceLocation ammoLocation = gunData != null ? gunData.getAmmoLocation() : null;
        if (ammoLocation == null) {
            return null;
        }
        return Gunsmith.getAmmoInfo(Gunsmith.createAmmoItemFromId(ammoLocation)).orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onAmmoHitEntity(ProjectileHitEntityEvent event, String luaMethodName, boolean pre) {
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
        LivingEntity shooter = resolveShooter(event, bullet);
        GunInfo gun = resolveGun(event, bullet, shooter);
        if (gun == null) {
            return;
        }
        AmmoInfo ammoInfo = resolveAmmoInfo(gun.index());
        if (ammoInfo == null) {
            return;
        }
        GunsmithLibSharedDataExtension data = GunsmithLibExtensions.get(ammoInfo.index().getPojo());
        if (data == null) {
            return;
        }
        LuaTable script = data.getScript().orElse(null);
        if (script == null) {
            return;
        }
        LuaValue function = script.get(luaMethodName);
        if (!function.isfunction()) {
            return;
        }

        IProjectilePhysicsRuntime.EntityHitResult hitResult = event.getEntityHitResult();
        Entity hitEntity = hitResult.entity();
        Vec3 hitPos = hitResult.hitPos() != null ? hitResult.hitPos() : hitEntity.position();
        EntityHitResult mcHit = new EntityHitResult(hitEntity, hitPos);
        Entity hitTarget = event.context.getVictimEntity() != null ? event.context.getVictimEntity() : hitEntity;
        boolean headshot = hitResult.headshot() || event.context.isHeadshot();
        AmmoHitEntityEvent backing = new AmmoHitEntityEvent(level, mcHit, hitTarget, bullet, headshot);
        backing.setBaseDamage(event.context.getBaseDamage());
        backing.setHeadshotMultiplier(event.context.getHeadshotMultiplier());
        AmmoHitEntityEventLua luaEvent = new AmmoHitEntityEventLua(backing, pre);

        try {
            ILivingShooter iLivingShooter = shooter != null
                    ? ILivingShooterGetter.cgc$fromLivingEntity(shooter) : null;
            GunScriptApi gunApi = GunScriptApi.of(iLivingShooter, shooter, gun.gunItem(), gun.gunStack());
            AmmoScriptingAPI ammoApi = new AmmoScriptingAPI(gunApi, ammoInfo, data.getScriptParams());
            function.call(CoerceJavaToLua.coerce(ammoApi), CoerceJavaToLua.coerce(luaEvent));
            if (pre) {
                event.context.setBaseDamage(backing.getBaseDamage());
                event.context.setHeadshotMultiplier(backing.getHeadshotMultiplier());
                event.context.setHeadshot(backing.isHeadshot());
            }
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("Ammo {} failed to handle event {}", ammoInfo.ammoId(), luaMethodName, exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable LivingEntity resolveShooter(ProjectileHitEntityEvent event, Entity bullet) {
        Entity causing = event.context.getCausingEntity();
        if (causing instanceof LivingEntity living) {
            return living;
        }
        if (bullet instanceof Projectile projectile && projectile.getOwner() instanceof LivingEntity owner) {
            return owner;
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable GunInfo resolveGun(ProjectileHitEntityEvent event, Entity bullet,
                                                @Nullable LivingEntity shooter) {
        ResourceLocation gunLocation = event.context.getGunLocation();
        if (shooter != null) {
            GunInfo handGun = Gunsmith.getGunInfo(shooter.getMainHandItem()).orElse(null);
            if (handGun != null && (gunLocation == null || gunLocation.equals(handGun.gunId()))) {
                return handGun;
            }
        }
        return ScriptEventBridge.gunInfoFromBullet(bullet).orElse(null);
    }
}
