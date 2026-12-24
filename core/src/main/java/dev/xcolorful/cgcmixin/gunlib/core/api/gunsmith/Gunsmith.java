package dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.AmmoProperty;
import dev.xcolorful.customgun.core.api.item.AttachmentProperty;
import dev.xcolorful.customgun.core.api.item.GunProperty;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.builder.AmmoBuilder;
import dev.xcolorful.customgun.core.api.item.builder.AttachmentBuilder;
import dev.xcolorful.customgun.core.api.item.builder.GunBuilder;
import dev.xcolorful.customgun.core.api.item.gun.AmmoFeedType;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.AmmoIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * CGC 版 Gunsmith 工具 API
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：物品构造复用 GunBuilder / AmmoBuilder / AttachmentBuilder，数据查询复用 ResourceApi，magicReload 走 CGC 供弹语义"})
public final class Gunsmith {

    private static final Vec3 UP = new Vec3(0.0D, 1.0D, 0.0D);

    private Gunsmith() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<GunInfo> getGunInfo(ItemStack gun) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gun);
        if (iGun == null) {
            return Optional.empty();
        }
        var gunLocation = iGun.getGunLocation(gun);
        @Nullable GunIndexInstance index = ResourceApi.getGunIndexInstance(gunLocation);
        if (index == null) {
            return Optional.empty();
        }
        return Optional.of(new GunInfo(gun, iGun, gunLocation, index));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<AmmoInfo> getAmmoInfo(ItemStack ammo) {
        @Nullable IAmmo iAmmo = IAmmoGetter.fromItemStack(ammo);
        if (iAmmo == null) {
            return Optional.empty();
        }
        var ammoLocation = iAmmo.getAmmoLocation(ammo);
        @Nullable AmmoIndexInstance index = ResourceApi.getAmmoIndexInstance(ammoLocation);
        if (index == null) {
            return Optional.empty();
        }
        return Optional.of(new AmmoInfo(ammo, iAmmo, ammoLocation, index));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<AttachmentInfo> getAttachmentInfo(ItemStack attachment) {
        @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(attachment);
        if (iAttachment == null) {
            return Optional.empty();
        }
        var attachmentLocation = iAttachment.getAttachmentLocation(attachment);
        @Nullable AttachmentIndexInstance index = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
        if (index == null) {
            return Optional.empty();
        }
        return Optional.of(new AttachmentInfo(attachment, iAttachment, attachmentLocation, index));
    }

    /**
     * 构造仅用于查询数据的枪械物品，可能不具备实际射击所需数据
     */
    @NeedHumanReview
    @PureAiGenerated
    public static ItemStack createGunItemFromId(ResourceLocation contentLocation) {
        return GunBuilder.create(ModItems.GUN.get())
                .setProperty(GunProperty.GUN_LOCATION, ResourceLocation.class, contentLocation)
                .build();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ItemStack createAmmoItemFromId(ResourceLocation contentLocation) {
        return createAmmoItemFromId(contentLocation, 1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ItemStack createAmmoItemFromId(ResourceLocation contentLocation, int count) {
        return AmmoBuilder.create(ModItems.AMMO.get())
                .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, contentLocation)
                .setProperty(AmmoProperty.AMMO_COUNT, Integer.class, count)
                .build();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ItemStack createAttachmentItemFromId(ResourceLocation contentLocation) {
        return AttachmentBuilder.create(ModItems.ATTACHMENT.get())
                .setProperty(AttachmentProperty.ATTACHMENT_LOCATION, ResourceLocation.class, contentLocation)
                .build();
    }

    /**
     * 立即从背包 / 虚拟备弹向枪内装填弹药，仅对 {@link AmmoFeedType#MAGAZINE} 生效
     *
     * @return 实际装填的弹药数
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int magicReload(LivingEntity shooter, ItemStack gun, int reloadCount, MagicReloadOptions... options) {
        if (shooter == null || gun == null || reloadCount <= 0) {
            return 0;
        }
        @Nullable IGun iGun = IGunGetter.fromItemStack(gun);
        if (iGun == null) {
            return 0;
        }
        @Nullable GunIndexInstance index = ResourceApi.getGunIndexInstance(iGun.getGunLocation(gun));
        if (index == null) {
            return 0;
        }
        GunData gunData = index.getGunData();
        if (gunData.getReloadData().getAmmoFeedType() != AmmoFeedType.MAGAZINE) {
            return 0;
        }

        ILivingShooter shooterState = ILivingShooterGetter.cgc$fromLivingEntity(shooter);
        if (gun == shooter.getMainHandItem()) {
            if (shooterState.cgc$getSynReloadState().getCountDown() > 0
                    || shooterState.cgc$getSynDrawCooldown() > 0
                    || shooterState.cgc$getSynIsBolting()) {
                return 0;
            }
        }

        boolean allowOverflow = false;
        if (options != null) {
            for (MagicReloadOptions option : options) {
                if (option == MagicReloadOptions.ALLOW_OVERFLOW) {
                    allowOverflow = true;
                    break;
                }
            }
        }
        int requested = allowOverflow
                ? reloadCount
                : Math.min(reloadCount, Math.max(0, iGun.getMagAmmoLimit(gun) - iGun.getMagAmmoCount(gun)));
        if (requested <= 0) {
            return 0;
        }

        int extracted = extractAmmo(shooter, shooterState, iGun, gun, requested);
        if (extracted <= 0) {
            return 0;
        }
        int needToRefill = extracted;
        BoltType boltType = gunData.getBoltType();
        if (boltType == BoltType.CLOSED_BOLT && !iGun.hasBarrelAmmo(gun)) {
            iGun.setBarrelAmmoCount(gun, 1);
            needToRefill--;
        }
        if (needToRefill > 0) {
            iGun.setMagAmmoCount(gun, iGun.getMagAmmoCount(gun) + needToRefill);
        }
        return extracted;
    }

    private static int extractAmmo(LivingEntity shooter, ILivingShooter shooterState,
                                   IGun iGun, ItemStack gun, int requested) {
        if (shooterState.cgc$bypassGunFireConsumption()) {
            return requested;
        }
        if (iGun.useDummyAmmo(gun)) {
            return iGun.findAndExtractDummyAmmo(iGun, gun, requested);
        }
        @Nullable IInventoryCapability inventory = CustomGun.getCapabilityProvider().getItemHandler(shooter, null);
        if (inventory == null) {
            return 0;
        }
        return iGun.findAndExtractInventoryAmmo(inventory, iGun, gun, requested);
    }

    @NeedHumanReview
    @PureAiGenerated(comments = {"未包含上游客户端 bob 补偿，CGC core 侧无等价客户端相机偏移接口"})
    public static Vec3 getProximityMuzzlePos(LivingEntity shooter) {
        return getProximityMuzzlePos(shooter, shooter.getEyePosition());
    }

    @NeedHumanReview
    @PureAiGenerated(comments = {"未包含上游客户端 bob 补偿，CGC core 侧无等价客户端相机偏移接口"})
    public static Vec3 getProximityMuzzlePos(LivingEntity shooter, float partial) {
        return getProximityMuzzlePos(shooter, shooter.getEyePosition(partial));
    }

    private static Vec3 getProximityMuzzlePos(LivingEntity shooter, Vec3 eyePosition) {
        ILivingShooter shooterState = ILivingShooterGetter.cgc$fromLivingEntity(shooter);
        float adsProgress = shooterState.cgc$getSynAimingProgress();

        Vec3 axisZ = shooter.getLookAngle();
        Vec3 axisX = axisZ.cross(UP);
        Vec3 axisY = axisX.cross(axisZ);

        float x = Mth.lerp(adsProgress, 0.06F, 0.0F);
        float y = Mth.lerp(adsProgress, -0.08F, hasScope(shooter) ? -0.2F : 0.0F);
        float z = Mth.lerp(adsProgress, 0.8F, 0.6F);

        return eyePosition.add(axisX.scale(x).add(axisY.scale(y)).add(axisZ.scale(z)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasScope(LivingEntity shooter) {
        @Nullable GunInfo info = getGunInfo(shooter.getMainHandItem()).orElse(null);
        if (info == null) {
            return false;
        }
        return !info.iGun().getAttachment(info.gunItem(), AttachmentCategory.SCOPE).isEmpty();
    }
}
