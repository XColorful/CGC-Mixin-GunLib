package dev.xcolorful.cgcmixin.gunlib.core.feature.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunExplosiveData;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * F13 空爆装表与挡位查询（对应上游 AirburstSystem 的枪械物品与 NBT 部分）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "NBT 键沿用 F23 占位符与上游约定：gunsmithlib:airburst_index / gunsmithlib:airburst_rangefinder_stored_distance",
        "挡位切换与弹道计算机的客户端 / 服务端流程分别见 AirburstSelectSystem 与 F14 BallisticComputerSystem"
})
public final class AirburstSystem {

    public static final String NBT_AIRBURST_INDEX = "gunsmithlib:airburst_index";
    public static final String NBT_STORED_DISTANCE = "gunsmithlib:airburst_rangefinder_stored_distance";

    private static final String MSG_TOO_FAR_KEY = "gunsmithlib.message.airburst_rangefinder.too_far";
    private static final String MSG_TOO_CLOSE_KEY = "gunsmithlib.message.airburst_rangefinder.too_close";

    public static final Component MSG_TOO_FAR = Component
            .translatable(MSG_TOO_FAR_KEY)
            .withStyle(ChatFormatting.RED);

    private AirburstSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Component msgTooClose(double distance) {
        return Component
                .translatable(MSG_TOO_CLOSE_KEY, String.format(Locale.ROOT, "%.1f", distance))
                .withStyle(ChatFormatting.RED);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getSelectedDistanceIndex(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getInt(NBT_AIRBURST_INDEX) : 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setSelectedDistanceIndex(ItemStack stack, int value) {
        stack.getOrCreateTag().putInt(NBT_AIRBURST_INDEX, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Double getSelectedDistance(GunInfo gun) {
        GunExplosiveData data = GunExplosiveData.fromGun(gun).orElse(null);
        return getSelectedDistance(data, gun.gunItem());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Double getSelectedDistance(@Nullable GunExplosiveData data, @Nullable ItemStack stack) {
        if (data == null || stack == null) {
            return null;
        }
        double stored = getAirburstRangefinderStoredDistance(data, stack);
        if (stored > 0.0D) {
            return stored;
        }
        double[] distances = data.getAirburstDistances();
        if (distances.length == 0) {
            return null;
        }
        int index = Mth.clamp(getSelectedDistanceIndex(stack), 0, distances.length - 1);
        return distances[index];
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double[] getAirburstDistances(GunInfo gun) {
        GunExplosiveData data = GunExplosiveData.fromGun(gun).orElse(null);
        return data != null ? data.getAirburstDistances() : new double[0];
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getAirburstDistanceCount(GunInfo gun) {
        GunExplosiveData data = GunExplosiveData.fromGun(gun).orElse(null);
        return data != null ? data.getAirburstDistanceCount() : 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Double getAirburstRangefinderMaxDistance(GunInfo gun) {
        GunExplosiveData data = GunExplosiveData.fromGun(gun).orElse(null);
        return data != null ? data.getAirburstRangefinderMaxDistance() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isAirburstRangefinderSupported(GunInfo gun) {
        Double maxDistance = getAirburstRangefinderMaxDistance(gun);
        return maxDistance != null && maxDistance > 0.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getAirburstRangefinderStoredDistance(ItemStack stack) {
        GunExplosiveData data = GunExplosiveData.fromGun(stack).orElse(null);
        return getAirburstRangefinderStoredDistance(data, stack);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double getAirburstRangefinderStoredDistance(@Nullable GunExplosiveData data, ItemStack stack) {
        if (data == null) {
            return 0.0D;
        }
        Double maxDistance = data.getAirburstRangefinderMaxDistance();
        if (maxDistance == null || maxDistance <= 0.0D) {
            return 0.0D;
        }
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getDouble(NBT_STORED_DISTANCE) : 0.0D;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setAirburstRangefinderStoredDistance(ItemStack stack, double value) {
        stack.getOrCreateTag().putDouble(NBT_STORED_DISTANCE, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean clearAirburstRangefinderStoredDistance(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(NBT_STORED_DISTANCE)) {
            return false;
        }
        tag.remove(NBT_STORED_DISTANCE);
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getAirburstDistanceDistribution(GunInfo gun) {
        return GunExplosiveData.fromGun(gun)
                .map(GunExplosiveData::getAirburstDistancesDistribution)
                .orElse(0.0D);
    }

    /**
     * 服务端选中挡位自增并回绕（对应上游 onSelectAirburstIndex）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void cycleSelectedDistanceIndex(ServerPlayer player) {
        ItemStack gunItem = player.getMainHandItem();
        GunInfo gun = Gunsmith.getGunInfo(gunItem).orElse(null);
        if (gun == null) {
            return;
        }
        int count = getAirburstDistanceCount(gun);
        if (count < 2) {
            return;
        }
        int next = (getSelectedDistanceIndex(gunItem) + 1) % count;
        setSelectedDistanceIndex(gunItem, next);
        player.inventoryMenu.broadcastChanges();
    }
}
