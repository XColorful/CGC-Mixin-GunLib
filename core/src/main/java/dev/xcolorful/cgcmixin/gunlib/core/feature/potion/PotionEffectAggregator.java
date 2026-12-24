package dev.xcolorful.cgcmixin.gunlib.core.feature.potion;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.PotionEffectData;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.instance.data.AmmoIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 汇总枪械 / 已安装配件 / 弹药扩展中的 {@code potion_effects} 与药水云参数
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与上游 allOf(gun) 相比按任务要求额外纳入弹药索引扩展",
        "药水云持续时间与最小大小比例按各扩展取最大值（上游语义，每个扩展缺省 600 / 0）"
})
public final class PotionEffectAggregator {

    private PotionEffectAggregator() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record Result(List<PotionEffectData> effects, int areaEffectCloudDuration, float areaEffectCloudMinSizeRate) {

        public static final Result EMPTY = new Result(List.of(), 0, 0.0F);
    }

    /**
     * 收集投射物关联的枪械、已安装配件与弹药扩展数据
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Result collect(IGunProjectile projectile, Entity gunProjectile, @Nullable LivingEntity shooter) {
        Accumulator accumulator = new Accumulator();

        @Nullable GunIndexInstance gunIndex = projectile.getGunIndexInstanceCache();
        if (gunIndex == null) {
            gunIndex = ResourceApi.getGunIndexInstance(projectile.getGunLocation(gunProjectile));
        }
        if (gunIndex != null) {
            accumulator.add(GunsmithLibExtensions.get(gunIndex.getGunData()));
        }

        @Nullable GunInfo gunInfo = null;
        if (shooter != null) {
            ItemStack gunStack = shooter.getMainHandItem();
            gunInfo = Gunsmith.getGunInfo(gunStack).orElse(null);
            if (gunInfo != null) {
                ResourceLocation projectileGun = projectile.getGunLocation(gunProjectile);
                if (gunIndex == null) {
                    accumulator.add(GunsmithLibExtensions.get(gunInfo.index().getGunData()));
                }
                if (gunInfo.gunId().equals(projectileGun)) {
                    collectAttachments(gunInfo, accumulator);
                }
            }
        }

        @Nullable AmmoIndexInstance ammoIndex = projectile.getAmmoIndexInstanceCache();
        if (ammoIndex == null) {
            ammoIndex = ResourceApi.getAmmoIndexInstance(projectile.getAmmoLocation(gunProjectile));
        }
        if (ammoIndex != null) {
            accumulator.add(GunsmithLibExtensions.get(ammoIndex.getPojo()));
        }

        return accumulator.build();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void collectAttachments(GunInfo gunInfo, Accumulator accumulator) {
        ItemStack gunStack = gunInfo.gunStack();
        for (AttachmentCategory category : AttachmentCategory.values()) {
            if (category == AttachmentCategory.NONE) {
                continue;
            }
            ResourceLocation attachmentLocation = gunInfo.gunItem().getAttachmentLocation(gunStack, category);
            if (ResourceTag.NULL_LOCATION.equals(attachmentLocation)) {
                attachmentLocation = gunInfo.gunItem().getBuiltinAttachmentLocation(gunStack, category);
            }
            if (ResourceTag.NULL_LOCATION.equals(attachmentLocation)) {
                continue;
            }
            @Nullable AttachmentIndexInstance attachmentIndex = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
            if (attachmentIndex == null) {
                continue;
            }
            accumulator.add(GunsmithLibExtensions.get(attachmentIndex.getAttachmentData()));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class Accumulator {
        private final List<PotionEffectData> effects = new ArrayList<>();
        private int areaEffectCloudDuration = 0;
        private float areaEffectCloudMinSizeRate = 0.0F;

        @NeedHumanReview
        @PureAiGenerated
        void add(@Nullable GunsmithLibSharedDataExtension extension) {
            if (extension == null) {
                return;
            }
            this.effects.addAll(extension.getPotionEffects());
            if (extension.getAreaEffectCloudDuration() > this.areaEffectCloudDuration) {
                this.areaEffectCloudDuration = extension.getAreaEffectCloudDuration();
            }
            if (extension.getAreaEffectCloudMinSizeRate() > this.areaEffectCloudMinSizeRate) {
                this.areaEffectCloudMinSizeRate = extension.getAreaEffectCloudMinSizeRate();
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        Result build() {
            if (this.effects.isEmpty()) {
                return Result.EMPTY;
            }
            return new Result(List.copyOf(this.effects), this.areaEffectCloudDuration,
                    this.areaEffectCloudMinSizeRate);
        }
    }
}
