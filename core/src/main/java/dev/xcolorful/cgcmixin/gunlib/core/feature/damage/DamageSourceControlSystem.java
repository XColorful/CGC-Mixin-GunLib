package dev.xcolorful.cgcmixin.gunlib.core.feature.damage;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.DamageSourceControlData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * F05 伤害来源控制：覆盖子弹 / 穿甲 / 爆炸伤害类型并注入伤害类型标签
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "命中段通过 CGC 公开事件 ProjectileHitEntityEvent 的可变 Context 替换 bulletDamage / piercerDamage，无需 Mixin _ProjectileHit",
        "爆炸段由 TempExplodeProjectileExplosionMixin 在 CGC _TempExplode$ProjectileExplosion 构造后替换 DamageSource 并注入标签",
        "标签注入经 DamageSourceTags + DamageSourceMixin 覆盖 DamageSource#is(TagKey)；创造模式目标跳过 bypasses_invulnerability 注入",
        "master_type_ap 与上游一致保留支持（上游自 6.4 标记弃用），且穿甲段标签注入不再依赖 alternative_armor_piercing_formula 配置"
})
public final class DamageSourceControlSystem implements ICustomEventHandler {

    private static final DamageSourceControlSystem INSTANCE = new DamageSourceControlSystem();

    private DamageSourceControlSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ProjectileHitEntityEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":damage_source_control";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ProjectileHitEntityEvent hitEvent) {
            onProjectileHitEntity(hitEvent);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onProjectileHitEntity(ProjectileHitEntityEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        @Nullable IGunProjectile projectile = event.getIGunProjectile();
        @Nullable Entity gunProjectile = event.getGunProjectile();
        if (projectile == null || gunProjectile == null) {
            return;
        }
        @Nullable DamageSourceControlData data = GunsmithLibExtensions.getForProjectile(projectile, gunProjectile,
                GunsmithLibSharedDataExtension::getDamageSourceControlData);
        if (data == null) {
            return;
        }
        ProjectileHitEntityEvent.Context context = event.context;
        RegistryAccess registryAccess = gunProjectile.level().registryAccess();

        DamageSource bulletSource = context.getBulletDamage();
        if (bulletSource != null && data.getMasterType() != null) {
            @Nullable DamageSource replaced = replaceDamageSource(registryAccess, bulletSource, data.getMasterType());
            if (replaced != null) {
                context.setBulletDamage(replaced);
                bulletSource = replaced;
            }
        }

        DamageSource pierceSource = context.getPiercerDamage();
        if (pierceSource != null && data.getMasterApType() != null) {
            @Nullable DamageSource replaced = replaceDamageSource(registryAccess, pierceSource, data.getMasterApType());
            if (replaced != null) {
                context.setPiercerDamage(replaced);
                pierceSource = replaced;
            }
        }

        Entity victim = context.getVictimEntity();
        boolean creativeVictim = victim instanceof Player player && player.isCreative();
        if (bulletSource != null) {
            injectHitTags(bulletSource, data, creativeVictim);
        }
        if (pierceSource != null) {
            injectHitTags(pierceSource, data, creativeVictim);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable DamageSource replaceDamageSource(RegistryAccess registryAccess,
                                                              DamageSource original, ResourceLocation damageTypeLocation) {
        @Nullable Holder<DamageType> holder = resolveDamageType(registryAccess, damageTypeLocation);
        if (holder == null) {
            CgcmGunLib.LOGGER.error("Unknown damage type in gunsmithlib_extension.damage_source_control: {}",
                    damageTypeLocation);
            return null;
        }
        return new DamageSource(holder, original.getDirectEntity(), original.getEntity(),
                original.sourcePositionRaw());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Holder<DamageType> resolveDamageType(RegistryAccess registryAccess,
                                                                  ResourceLocation damageTypeLocation) {
        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, damageTypeLocation);
        return registryAccess.registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key).orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void injectHitTags(DamageSource source, DamageSourceControlData data, boolean creativeVictim) {
        for (TagKey<DamageType> tag : data.getIsTags()) {
            if (creativeVictim && DamageTypeTags.BYPASSES_INVULNERABILITY.equals(tag)) {
                continue;
            }
            DamageSourceTags.injectIs(source, tag);
        }
        for (TagKey<DamageType> tag : data.getIsNotTags()) {
            DamageSourceTags.injectIsNot(source, tag);
        }
    }

    /**
     * 由 {@code TempExplodeProjectileExplosionMixin} 在爆炸构造后调用
     *
     * @return 替换后的伤害源；未配置或无法解析时返回 {@code null}
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DamageSource modifyExplosionDamageSource(@Nullable Entity owner, Entity exploder,
                                                                     @Nullable DamageSource original) {
        if (!(exploder instanceof IGunProjectile projectile)) {
            return null;
        }
        @Nullable DamageSourceControlData data = GunsmithLibExtensions.getForProjectile(projectile, exploder,
                GunsmithLibSharedDataExtension::getDamageSourceControlData);
        if (data == null || data.getExplosionMasterType() == null) {
            return null;
        }
        var damageTypeLocation = data.getExplosionMasterType();
        @Nullable Holder<DamageType> holder = resolveDamageType(exploder.level().registryAccess(), damageTypeLocation);
        if (holder == null) {
            CgcmGunLib.LOGGER.error("Unknown explosion damage type in gunsmithlib_extension.damage_source_control: {}",
                    damageTypeLocation);
            return null;
        }
        Entity direct = original == null ? exploder : original.getDirectEntity();
        Entity actual = original == null ? owner : original.getEntity();
        return new DamageSource(holder, direct, actual, null);
    }

    /**
     * 由 {@code TempExplodeProjectileExplosionMixin} 在爆炸构造后调用
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void injectExplosionDamageSource(Entity exploder, DamageSource source) {
        if (!(exploder instanceof IGunProjectile projectile)) {
            return;
        }
        @Nullable DamageSourceControlData data = GunsmithLibExtensions.getForProjectile(projectile, exploder,
                GunsmithLibSharedDataExtension::getDamageSourceControlData);
        if (data != null) {
            for (TagKey<DamageType> tag : data.getIsTags()) {
                DamageSourceTags.injectIs(source, tag);
            }
            for (TagKey<DamageType> tag : data.getIsNotTags()) {
                DamageSourceTags.injectIsNot(source, tag);
            }
        }
        if (GunLibConfig.isRemoveExplosionIframeEnabled()) {
            DamageSourceTags.injectIs(source, DamageTypeTags.BYPASSES_COOLDOWN);
        }
    }
}
