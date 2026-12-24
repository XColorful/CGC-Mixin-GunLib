package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoHitEntityEvent;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.EntityStatesImpl;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.BaseShooterStatesImpl;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.projectile.IGunProjectileDataAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * 脚本侧 {@code ammo_hit_entity_event} 包装（对应上游 {@code AmmoHitEntityEventLua}）
 * <p>
 * 包装 CGC 的 {@link AmmoHitEntityEvent}；Pre 回调中可修改基础伤害、爆头倍率与爆头标记。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：上游包装 TaCZ EntityHurtByGunEvent，这里包装 F24 AmmoHitEntityEvent"})
public final class AmmoHitEntityEventLua {

    private final AmmoHitEntityEvent impl;
    private final boolean writeable;

    public AmmoHitEntityEventLua(AmmoHitEntityEvent impl, boolean writeable) {
        this.impl = impl;
        this.writeable = writeable;
    }

    @NeedHumanReview
    @PureAiGenerated
    public EntityStates get_bullet() {
        return EntityStates.of(this.get_bullet_entity());
    }

    @NeedHumanReview
    @PureAiGenerated
    public Entity get_bullet_entity() {
        return this.impl.getAmmo();
    }

    @NeedHumanReview
    @PureAiGenerated
    public float get_base_damage() {
        return this.impl.getBaseDamage();
    }

    @NeedHumanReview
    @PureAiGenerated
    public float get_headshot_multiplier() {
        return this.impl.getHeadshotMultiplier();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation get_gun_display_id() {
        Entity bullet = this.impl.getAmmo();
        if (bullet instanceof IGunProjectileDataAccess access) {
            return access.getGunDisplayLocation(bullet);
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ShooterStates get_shooter() {
        LivingEntity shooter = this.get_shooter_entity();
        return shooter != null ? new BaseShooterStatesImpl(shooter) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity get_shooter_entity() {
        Entity bullet = this.impl.getAmmo();
        if (bullet instanceof net.minecraft.world.entity.projectile.Projectile projectile
                && projectile.getOwner() instanceof LivingEntity living) {
            return living;
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float get_total_damage() {
        return this.get_base_damage() * (this.impl.isHeadshot() ? this.get_headshot_multiplier() : 1.0F);
    }

    @NeedHumanReview
    @PureAiGenerated
    public EntityStates get_victim() {
        Entity victim = this.get_victim_entity();
        return victim != null ? new EntityStatesImpl(victim) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Entity get_victim_entity() {
        return this.impl.getHitTarget() != null ? this.impl.getHitTarget() : this.impl.getHitResult().getEntity();
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean is_headshot() {
        return this.impl.isHeadshot();
    }

    @NeedHumanReview
    @PureAiGenerated
    public void set_base_damage(float amount) {
        this.ensureWriteAccess().setBaseDamage(amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void set_headshot_multiplier(float amount) {
        this.ensureWriteAccess().setHeadshotMultiplier(amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void set_is_headshot(boolean isHeadshot) {
        this.ensureWriteAccess().setHeadshot(isHeadshot);
    }

    @NeedHumanReview
    @PureAiGenerated
    private AmmoHitEntityEvent ensureWriteAccess() {
        if (!this.writeable) {
            throw new UnsupportedOperationException("This event is not writeable");
        }
        return this.impl;
    }
}
