package dev.xcolorful.cgcmixin.gunlib.core.feature.ricochet;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.entity.sync.Serializers;
import dev.xcolorful.customgun.core.entity.sync.SyncedClassKey;
import dev.xcolorful.customgun.core.entity.sync.SyncedDataKey;
import dev.xcolorful.customgun.core.entity.sync.SyncedEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 通过 CGC {@code SyncedEntityData} 同步跳弹后的位置、速度与重力
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC 既有 SyncedEntityData 同步链路，不另建网络通道"})
public final class RicochetSyncKey {

    private static final String TAG_REVISION = "Rev";
    private static final String TAG_POS_X = "PosX";
    private static final String TAG_POS_Y = "PosY";
    private static final String TAG_POS_Z = "PosZ";
    private static final String TAG_VEL_X = "VelX";
    private static final String TAG_VEL_Y = "VelY";
    private static final String TAG_VEL_Z = "VelZ";
    private static final String TAG_GRAVITY = "Gravity";

    public static final SyncedClassKey<GunProjectile> GUN_PROJECTILE_CLASS_KEY = new SyncedClassKey<>(
            GunProjectile.class,
            Objects.requireNonNull(ResourceLocation.tryParse(CgcmGunLib.MOD_ID + ":gun_projectile")));

    public static final SyncedDataKey<GunProjectile, CompoundTag> RICOCHET_SYNC_KEY =
            SyncedDataKey.<GunProjectile, CompoundTag>builder(GUN_PROJECTILE_CLASS_KEY, Serializers.TAG_COMPOUND)
                    .id(Objects.requireNonNull(ResourceLocation.tryParse(CgcmGunLib.MOD_ID + ":ricochet_sync")))
                    .defaultValueSupplier(CompoundTag::new)
                    .syncMode(SyncedDataKey.SyncMode.ALL)
                    .build();

    private static final AtomicInteger NEXT_REVISION = new AtomicInteger();

    private RicochetSyncKey() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        SyncedEntityData.instance().registerDataKey(RICOCHET_SYNC_KEY);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void sync(GunProjectile projectile, Vec3 position, Vec3 velocity, float gravity) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_REVISION, NEXT_REVISION.incrementAndGet());
        tag.putDouble(TAG_POS_X, position.x);
        tag.putDouble(TAG_POS_Y, position.y);
        tag.putDouble(TAG_POS_Z, position.z);
        tag.putDouble(TAG_VEL_X, velocity.x);
        tag.putDouble(TAG_VEL_Y, velocity.y);
        tag.putDouble(TAG_VEL_Z, velocity.z);
        tag.putFloat(TAG_GRAVITY, gravity);
        RICOCHET_SYNC_KEY.setValue(projectile, tag);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Data read(GunProjectile projectile) {
        CompoundTag tag = RICOCHET_SYNC_KEY.getValue(projectile);
        if (tag == null || !tag.contains(TAG_REVISION)) {
            return null;
        }
        return new Data(
                tag.getInt(TAG_REVISION),
                new Vec3(tag.getDouble(TAG_POS_X), tag.getDouble(TAG_POS_Y), tag.getDouble(TAG_POS_Z)),
                new Vec3(tag.getDouble(TAG_VEL_X), tag.getDouble(TAG_VEL_Y), tag.getDouble(TAG_VEL_Z)),
                tag.getFloat(TAG_GRAVITY));
    }

    @NeedHumanReview
    @PureAiGenerated
    public record Data(int revision, Vec3 position, Vec3 velocity, float gravity) {
    }
}
