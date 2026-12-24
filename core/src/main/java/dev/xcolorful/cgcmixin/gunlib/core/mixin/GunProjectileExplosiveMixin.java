package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.ExplosiveBulletData;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.ExplosiveProjectileState;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.ExplosiveProjectileSystem;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC {@link GunProjectile} 上缓存 F13 爆炸弹药运行时状态并支持 NBT 保存 / 读取
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与 GunProjectilePotionMixin 同目标，使用独立的 cgcm$explosiveBulletData 字段与 NBT 键，不修改 CGC 原有 extraDataTag / extraStateTag",
        "NBT 键使用 cgcmgunlib_explosive_* 前缀"
})
@Mixin(GunProjectile.class)
public abstract class GunProjectileExplosiveMixin implements ExplosiveProjectileState {

    @Unique
    private final ExplosiveBulletData cgcm$explosiveBulletData = new ExplosiveBulletData();

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;)V",
            at = @At("TAIL"),
            remap = false
    )
    private void cgcm$initExplosiveData(EntityType<? extends Projectile> entityType,
                                        Level level,
                                        @Nullable Vec3 spawnPos,
                                        @Nullable LivingEntity livingShooter,
                                        ResourceLocation gunLocation,
                                        ResourceLocation gunDisplayLocation,
                                        ResourceLocation ammoLocation,
                                        CallbackInfo ci) {
        if (level.isClientSide) {
            return;
        }
        GunProjectile self = (GunProjectile) (Object) this;
        ExplosiveProjectileSystem.init(self, livingShooter, gunLocation, this.cgcm$explosiveBulletData);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void cgcm$saveExplosiveData(CompoundTag tag, CallbackInfo ci) {
        ExplosiveProjectileSystem.saveNbt(tag, this.cgcm$explosiveBulletData);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void cgcm$loadExplosiveData(CompoundTag tag, CallbackInfo ci) {
        GunProjectile self = (GunProjectile) (Object) this;
        ExplosiveProjectileSystem.loadNbt(self, tag, this.cgcm$explosiveBulletData);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ExplosiveBulletData cgcm$getExplosiveBulletData() {
        return this.cgcm$explosiveBulletData;
    }
}
