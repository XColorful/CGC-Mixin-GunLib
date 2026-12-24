package dev.xcolorful.cgcmixin.gunlib.client.feature.papi;

import dev.xcolorful.cgcmixin.gunlib.client.api.papi.Papi;
import dev.xcolorful.cgcmixin.gunlib.client.config.GunLibClientConfig;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.AirburstSystem;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.core.config.SyncConfig;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IBulletSpeedModifier;
import dev.xcolorful.customgun.core.api.text.placeholder.IPlaceholderManager;
import dev.xcolorful.customgun.core.api.text.placeholder.IPlaceholderParser;
import dev.xcolorful.customgun.core.resource.data.data.gun._ChargingData;
import dev.xcolorful.customgun.core.resource.data.data.gun._HeatData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.OptionalDouble;

/**
 * GunsmithLib 占位符在 CGC 占位符框架中的实现。
 * <p>
 * 同时注册上游命名空间键 {@code gunsmithlib:<name>} 与裸键 {@code <name>}，均可用作 CGC 文本中的 {@code %key%}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 没有 TaCZ 的 PapiManager，统一注册到 CGC PlaceholderManager（IPlaceholderParser）",
        "与上游差异：heat_percent / charge_progress 修复了上游漏乘 100 的问题；ammo_stock 改为客户端 tick 缓存",
        "airburst_distance 复用 F13 AirburstSystem#getSelectedDistance（含弹道计算机写入的自定义距离）"
})
public final class ClientPlaceholders {

    private static final String NAMESPACE = "gunsmithlib:";

    private static boolean registered;

    private static long rangefinderLastTick = -1L;
    private static float rangefinderLastPartialTick;
    private static String rangefinderLastResult = "0";

    private ClientPlaceholders() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        registerOne("rangefinder_result", ClientPlaceholders::rangefinderResult);
        registerOne("airburst_distance", ClientPlaceholders::airburstDistance);
        registerOne("ammo_stock", ClientPlaceholders::ammoStock);
        registerOne("player_pos", ClientPlaceholders::playerPos);
        registerOne("target_pos", ClientPlaceholders::targetPos);
        registerOne("heat_percent", ClientPlaceholders::heatPercent);
        registerOne("block_light", ClientPlaceholders::blockLight);
        registerOne("sky_light", ClientPlaceholders::skyLight);
        registerOne("realtime_light", ClientPlaceholders::realtimeLight);
        registerOne("theoretical_light", ClientPlaceholders::theoreticalLight);
        registerOne("realtime_sky_light", ClientPlaceholders::realtimeSkyLight);
        registerOne("target_name", ClientPlaceholders::targetName);
        registerOne("target_size", ClientPlaceholders::targetSize);
        registerOne("charge_progress", ClientPlaceholders::chargeProgress);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void registerOne(String name, Papi papi) {
        IPlaceholderManager manager = CustomGun.getPlaceholderManager();
        manager.register(new AliasParser(NAMESPACE + name, papi));
        manager.register(new AliasParser(name, papi));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String rangefinderResult(ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer shooter = minecraft.player;
        if (shooter == null) {
            return "0";
        }
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        if (gun == null) {
            return "0";
        }
        long now = shooter.level().getGameTime();
        float partial = minecraft.getFrameTime();
        if (rangefinderLastTick == now && rangefinderLastPartialTick == partial) {
            return rangefinderLastResult;
        }
        double maxRange = estimatedMaxRange(shooter, gun);
        TargetRaycast.Result result = TargetRaycast.clip(shooter,
                shooter.getEyePosition(), shooter.getLookAngle(), maxRange);
        rangefinderLastTick = now;
        rangefinderLastPartialTick = partial;
        rangefinderLastResult = String.format(Locale.ROOT, "%.2f", result.length());
        return rangefinderLastResult;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double estimatedMaxRange(LocalPlayer shooter, GunInfo gun) {
        ShooterGunModifierCache cache = ILivingShooterGetter.cgc$fromLivingEntity(shooter).cgc$getGunModifierCache();
        Float modifiedSpeed = cache != null
                ? IBulletSpeedModifier.getValue(cache, AttachmentModifierType.BULLET_SPEED)
                : null;
        float speed = modifiedSpeed != null
                ? modifiedSpeed
                : gun.index().getGunData().getBulletData().getBulletSpeed();
        double speedWithMultiplier = speed * SyncConfig.getProjectileSpeedMultiplier();
        return speedWithMultiplier * gun.index().getGunData().getBulletData().getLifetimeSeconds();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String airburstDistance(ItemStack stack) {
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        if (gun == null) {
            return "0.0";
        }
        OptionalDouble distance = AirburstSystem.getSelectedDistance(gun);        return distance.isPresent() ? String.format(Locale.ROOT, "%.1f", distance.getAsDouble()) : "0.0";
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String ammoStock(ItemStack stack) {
        return String.valueOf(PapiTargetCache.ammoStock());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String playerPos(ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? "-" : formatPosition(player.position());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String targetPos(ItemStack stack) {
        HitResult hit = PapiTargetCache.current().map(PapiTargetCache.Target::hit).orElse(null);
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            return "-";
        }
        return formatPosition(hit.getLocation());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String formatPosition(Vec3 position) {
        return String.format(Locale.ROOT, "%.1f, %.1f, %.1f", position.x, position.y, position.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String heatPercent(ItemStack stack) {
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        if (gun == null || !gun.gunItem().hasHeat(gun.gunStack())) {
            return "-";
        }
        _HeatData heatData = gun.index().getGunData().getHeatData();
        if (heatData == null) {
            return "-";
        }
        float max = heatData.getMaxHeat();
        if (!(max > 0.0F)) {
            return "-";
        }
        float current = gun.gunItem().getHeatCount(gun.gunStack());
        int percent = Mth.clamp((int) Math.floor(current / max * 100.0F + 1e-7F), 0, 100);
        return String.valueOf(percent);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String blockLight(ItemStack stack) {
        return LightSampler.format(Minecraft.getInstance().player, LightSampler.LightKind.BLOCK);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String skyLight(ItemStack stack) {
        return LightSampler.format(Minecraft.getInstance().player, LightSampler.LightKind.SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String realtimeLight(ItemStack stack) {
        return LightSampler.format(Minecraft.getInstance().player, LightSampler.LightKind.REALTIME);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String theoreticalLight(ItemStack stack) {
        return LightSampler.format(Minecraft.getInstance().player, LightSampler.LightKind.THEORETICAL);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String realtimeSkyLight(ItemStack stack) {
        return LightSampler.format(Minecraft.getInstance().player, LightSampler.LightKind.REALTIME_SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String targetName(ItemStack stack) {
        EntityHitResult hit = entityHit();
        if (hit == null) {
            return "-";
        }
        Entity entity = hit.getEntity();
        if (entity == null) {
            return "-";
        }
        return ChatFormatting.stripFormatting(entity.getDisplayName().getString());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String targetSize(ItemStack stack) {
        EntityHitResult hit = entityHit();
        if (hit == null || hit.getEntity() == null) {
            return "-";
        }
        return String.format(Locale.ROOT, "%.1f", hit.getEntity().getBoundingBox().getSize());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable EntityHitResult entityHit() {
        HitResult hit = PapiTargetCache.current().map(PapiTargetCache.Target::hit).orElse(null);
        return hit instanceof EntityHitResult entityHit ? entityHit : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String chargeProgress(ItemStack stack) {
        GunInfo gun = Gunsmith.getGunInfo(stack).orElse(null);
        if (gun == null) {
            return "-";
        }
        _ChargingData chargingData = gun.index().getGunData().getChargingData().get(gun.getFireMode());
        if (chargingData == null) {
            return "-";
        }
        float maxCharge = chargingData.getMaxCharge();
        if (maxCharge == 0.0F) {
            return "-";
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return "-";
        }
        float progress = ILocalShooterGetter.fromLocalPlayer(player).cgc$getChargeProgress();
        int percent = Mth.clamp(Math.round(Math.abs(progress / maxCharge) * 100.0F), 0, 100);
        return String.valueOf(percent);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class AliasParser implements IPlaceholderParser {

        private final String placeholderKey;
        private final Papi papi;

        private AliasParser(String placeholderKey, Papi papi) {
            this.placeholderKey = placeholderKey;
            this.papi = papi;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public String getPlaceholderKey() {
            return this.placeholderKey;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public @NotNull String parsePlaceholderKey(ItemStack itemStack) {
            return this.papi.apply(itemStack);
        }
    }
}
