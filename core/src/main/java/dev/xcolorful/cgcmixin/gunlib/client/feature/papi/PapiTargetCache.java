package dev.xcolorful.cgcmixin.gunlib.client.feature.papi;

import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 客户端每 tick 缓存当前瞄准目标与备弹数量，并刷新客户端天空亮度
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "挂接 CGC PREPARE_CLIENT_TICK_EVENT（等价于上游 ClientTickEvent START 阶段）",
        "目标射线使用 TargetRaycast；最大距离读取 papi_rangefinding_distance 配置"
})
public final class PapiTargetCache implements IEventHandler {

    private static final PapiTargetCache INSTANCE = new PapiTargetCache();

    private static volatile @Nullable Target currentTarget;
    private static volatile int ammoStock;

    private PapiTargetCache() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record Target(HitResult hit, double length) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.PREPARE_CLIENT_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return "cgcmgunlib:papi_target_cache";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.PREPARE_CLIENT_TICK_EVENT) {
            onPrepareClientTick();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onPrepareClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level != null) {
            level.updateSkyBrightness();
        }
        LocalPlayer player = minecraft.player;
        if (player == null) {
            currentTarget = null;
            ammoStock = 0;
            return;
        }
        ItemStack gunItem = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            currentTarget = null;
            ammoStock = 0;
            return;
        }
        ammoStock = computeAmmoStock(player, iGun, gunItem);
        double maxDistance = GunLibClientConfig.getPapiRangefindingDistance();
        if (!(maxDistance > 0.0D)) {
            currentTarget = null;
            return;
        }
        float partialTick = minecraft.getFrameTime();
        Vec3 start = player.getEyePosition(partialTick);
        Vec3 direction = player.getViewVector(partialTick);
        TargetRaycast.Result result = TargetRaycast.clip(player, start, direction, maxDistance);
        currentTarget = result.hit().getType() == HitResult.Type.MISS
                ? null
                : new Target(result.hit(), result.length());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int computeAmmoStock(LocalPlayer player, IGun iGun, ItemStack gunItem) {
        if (iGun.useDummyAmmo(gunItem)) {
            return iGun.getDummyAmmoCount(gunItem);
        }
        return iGun.getInventoryAmmoCount(player, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<Target> current() {
        return Optional.ofNullable(currentTarget);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int ammoStock() {
        return ammoStock;
    }
}
