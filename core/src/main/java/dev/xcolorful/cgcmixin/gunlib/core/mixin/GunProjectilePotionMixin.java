package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.PotionEffectHolder;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.PotionEffectData;
import dev.xcolorful.cgcmixin.gunlib.core.feature.potion.PotionEffectAggregator;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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

import java.util.ArrayList;
import java.util.List;

/**
 * 在 CGC {@link GunProjectile} 上缓存发射时汇总的药水效果与药水云参数，并支持 NBT 保存 / 读取
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "构造完成时按射手主手枪械 + 已安装配件 + 弹药扩展汇总效果（仅服务端）",
        "NBT 键使用 cgcmgunlib_potion_* 前缀，不修改 CGC 原有 extraDataTag / extraStateTag"
})
@Mixin(GunProjectile.class)
public abstract class GunProjectilePotionMixin implements PotionEffectHolder {

    @Unique
    private List<PotionEffectData> cgcm$potionEffects = List.of();
    @Unique
    private int cgcm$potionCloudDuration;
    @Unique
    private float cgcm$potionCloudMinSizeRate;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;)V",
            at = @At("TAIL"),
            remap = false
    )
    private void cgcm$cachePotionEffects(EntityType<? extends Projectile> entityType,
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
        PotionEffectAggregator.Result result = PotionEffectAggregator.collect(self, self, livingShooter);
        this.cgcm$potionEffects = result.effects();
        this.cgcm$potionCloudDuration = result.areaEffectCloudDuration();
        this.cgcm$potionCloudMinSizeRate = result.areaEffectCloudMinSizeRate();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void cgcm$savePotionEffects(CompoundTag tag, CallbackInfo ci) {
        if (this.cgcm$potionEffects.isEmpty()) {
            return;
        }
        ListTag list = new ListTag();
        for (PotionEffectData data : this.cgcm$potionEffects) {
            list.add(data.save());
        }
        tag.put("cgcmgunlib_potion_effects", list);
        tag.putInt("cgcmgunlib_potion_cloud_duration", this.cgcm$potionCloudDuration);
        tag.putFloat("cgcmgunlib_potion_cloud_min_size_rate", this.cgcm$potionCloudMinSizeRate);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void cgcm$loadPotionEffects(CompoundTag tag, CallbackInfo ci) {
        if (!tag.contains("cgcmgunlib_potion_effects", Tag.TAG_LIST)) {
            return;
        }
        ListTag list = tag.getList("cgcmgunlib_potion_effects", Tag.TAG_COMPOUND);
        List<PotionEffectData> loaded = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            @Nullable PotionEffectData data = PotionEffectData.load(list.getCompound(i));
            if (data != null) {
                loaded.add(data);
            }
        }
        this.cgcm$potionEffects = List.copyOf(loaded);
        this.cgcm$potionCloudDuration = tag.getInt("cgcmgunlib_potion_cloud_duration");
        this.cgcm$potionCloudMinSizeRate = tag.getFloat("cgcmgunlib_potion_cloud_min_size_rate");
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public List<PotionEffectData> cgcm$getPotionEffects() {
        return this.cgcm$potionEffects;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$setPotionEffects(List<PotionEffectData> effects) {
        this.cgcm$potionEffects = effects;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int cgcm$getPotionCloudDuration() {
        return this.cgcm$potionCloudDuration;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$setPotionCloudDuration(int duration) {
        this.cgcm$potionCloudDuration = duration;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float cgcm$getPotionCloudMinSizeRate() {
        return this.cgcm$potionCloudMinSizeRate;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void cgcm$setPotionCloudMinSizeRate(float rate) {
        this.cgcm$potionCloudMinSizeRate = rate;
    }
}
