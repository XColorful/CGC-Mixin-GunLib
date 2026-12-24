package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.energy.GunEnergyProperties;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.GunExplosiveProperties;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ammo.AmmoScripting;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.attachment.AttachmentScripting;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.script.ScriptMethodType;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.CoerceLuaToJava;

/**
 * F25 脚本属性修改接线：将 {@link GunExplosiveProperties} / {@link GunEnergyProperties}
 * 的修改回调转发到枪械行为脚本的 {@code update_modifier_cache}（兼容上游 {@code modify_property}），
 * 并按 F26 顺序串联弹药脚本、枪械逻辑脚本与已安装配件脚本。
 * <p>
 * 属性 id 使用上游 {@code gunsmithlib_*} 命名；能量属性与爆炸属性常量见各自类。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 的 IGunModifier 脚本方法为 update_modifier_cache(api, property, value)；上游 v2 文档使用 modify_property，先找前者再回退后者",
        "F26 顺序：弹药 gunsmithlib_ammo_modify_property → 枪械逻辑脚本 update_modifier_cache/modify_property → 配件 gunsmithlib_attachment_modify_property",
        "脚本缺失 / 缓存无效 / 抛异常 / 返回 nil 时一律回退原值，避免破坏默认行为",
        "ThreadLocal 重入保护防止脚本内部读取同一属性时无限递归",
        "未做运行时验证：真实枪械脚本对扩展属性 id 的解析与类型转换语义待实测"
})
public final class ScriptPropertyModification {

    private static final ThreadLocal<Boolean> IN_MODIFIER = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static boolean registered;

    private ScriptPropertyModification() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        GunExplosiveProperties.setModifier(ScriptPropertyModification::modifyExplosiveValue);
        GunEnergyProperties.setModifier(ScriptPropertyModification::modifyEnergyValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long modifyEnergyValue(ItemStack stack, @Nullable LivingEntity shooter,
                                         String property, long base) {
        if (stack == null || stack.isEmpty()) {
            return base;
        }
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        if (gun == null) {
            return base;
        }
        Double value = invokeModifier(gun, shooter, property, (double) base, Double.class);
        if (value == null || !Double.isFinite(value)) {
            return base;
        }
        return Math.round(value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double modifyExplosiveValue(@Nullable Entity bullet, @Nullable LivingEntity shooter,
                                              String property, double base) {
        LivingEntity effectiveShooter = shooter;
        if (effectiveShooter == null && bullet instanceof Projectile projectile
                && projectile.getOwner() instanceof LivingEntity owner) {
            effectiveShooter = owner;
        }
        GunInfo gun = resolveGun(bullet, effectiveShooter);
        if (gun == null) {
            return base;
        }
        String scriptId = property.startsWith("gunsmithlib_") ? property : "gunsmithlib_" + property;
        Double value = invokeModifier(gun, effectiveShooter, scriptId, base, Double.class);
        return value != null && Double.isFinite(value) ? value : base;
    }

    /**
     * 供子弹控制面板的 {@code triggers_script_modification} 使用
     */
    @NeedHumanReview
    @PureAiGenerated
    public static double modifyGunDouble(@Nullable Entity bullet, @Nullable LivingEntity shooter,
                                         String scriptPropertyId, double base) {
        GunInfo gun = resolveGun(bullet, shooter);
        if (gun == null) {
            return base;
        }
        Double value = invokeModifier(gun, shooter, scriptPropertyId, base, Double.class);
        return value != null && Double.isFinite(value) ? value : base;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable GunInfo resolveGun(@Nullable Entity bullet, @Nullable LivingEntity shooter) {
        if (bullet != null) {
            GunInfo fromBullet = ScriptEventBridge.gunInfoFromBullet(bullet).orElse(null);
            if (fromBullet != null) {
                return fromBullet;
            }
        }
        if (shooter != null) {
            return Gunsmith.getGunInfo(shooter.getMainHandItem()).orElse(null);
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Double invokeModifier(GunInfo gun, @Nullable LivingEntity shooter,
                                                   String propertyId, double original, Class<?> resultType) {
        if (IN_MODIFIER.get()) {
            return null;
        }
        IN_MODIFIER.set(Boolean.TRUE);
        try {
            ILivingShooter livingShooter = shooter != null
                    ? ILivingShooterGetter.cgc$fromLivingEntity(shooter) : null;
            double current = original;

            Double ammoValue = AmmoScripting.modifyProperty(gun.gunStack(), livingShooter, shooter, gun.gunItem(),
                    "modify_property", propertyId, Double.class, current);
            if (ammoValue != null) {
                current = ammoValue;
            }

            GunScriptApi api = GunScriptApi.of(livingShooter, shooter, gun.gunItem(), gun.gunStack());
            if (api.isCacheValid()) {
                LuaTable script = api.getScript();
                LuaFunction function = ScriptMethodType.UPDATE_MODIFIER_CACHE.getFunction(script);
                if (function == null && script != null) {
                    LuaValue legacy = script.get("modify_property");
                    if (legacy.isfunction()) {
                        function = legacy.checkfunction();
                    }
                }
                if (function != null) {
                    LuaValue result = function.call(
                            CoerceJavaToLua.coerce(api),
                            LuaValue.valueOf(propertyId),
                            LuaValue.valueOf(current));
                    if (result != null && !result.isnil()) {
                        Object coerced = CoerceLuaToJava.coerce(result, resultType);
                        if (coerced instanceof Number number) {
                            current = number.doubleValue();
                        }
                    }
                }
            }

            Double attachValue = AttachmentScripting.modifyGunProperty(current, gun.gunItem(), livingShooter,
                    gun.gunStack(), shooter, "modify_property", propertyId, Double.class);
            if (attachValue != null) {
                current = attachValue;
            }
            return current == original ? null : current;
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("Script property modification failed for {}={}", propertyId, original, exception);
            return null;
        } finally {
            IN_MODIFIER.set(Boolean.FALSE);
        }
    }
}
