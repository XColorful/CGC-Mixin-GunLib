package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunExplosiveData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.util.EntityUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F13 {@code prevent_destroying_loot_items}：配置开启时跳过爆炸对掉落物实体的伤害
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinProjectileExplosion#explode 的 EntityHurtByGunEvent.Post 检查",
        "本实现在爆炸开始前读取枪射物枪械扩展的 prevent_destroying_loot_items，并在伤害调用处跳过 ItemEntity"
})
@Mixin(targets = "dev.xcolorful.customgun.core.projectile.impact._TempExplode$ProjectileExplosion", remap = false)
public abstract class TempExplodeMercyLootMixin {

    @Shadow
    @Final
    private Entity exploder;

    @Unique
    private boolean cgcm$preventDestroyingLootItems;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "<init>", at = @At("TAIL"))
    private void cgcm$cachePreventDestroyingLootItems(
            Level level, @Nullable Entity owner, Entity exploder, Vec3 hitPos,
            float explosionDamage, float radius, boolean knockback, Explosion.BlockInteraction mode,
            CallbackInfo ci) {
        this.cgcm$preventDestroyingLootItems = false;
        if (exploder instanceof IGunProjectile iGunProjectile) {
            GunExplosiveData data = GunsmithLibExtensions.getGunExplosive(iGunProjectile, exploder);
            this.cgcm$preventDestroyingLootItems = data != null && data.willPreventDestroyingLootItems();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "explode",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/util/EntityUtils;hurt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            )
    )
    private boolean cgcm$skipLootItemDamage(Entity entity, DamageSource damageSource, float amount) {
        if (this.cgcm$preventDestroyingLootItems && entity instanceof ItemEntity) {
            return false;
        }
        return EntityUtils.hurt(entity, damageSource, amount);
    }
}
