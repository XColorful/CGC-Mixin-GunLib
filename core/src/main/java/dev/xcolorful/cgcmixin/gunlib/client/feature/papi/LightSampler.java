package dev.xcolorful.cgcmixin.gunlib.client.feature.papi;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 玩家位置光照等级采样（复刻上游 LightHelper 语义）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"取身体与头部探测位置两者光照的较大值，未加载区块按 0 处理"})
public final class LightSampler {

    private LightSampler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public enum LightKind {
        THEORETICAL,
        BLOCK,
        SKY,
        REALTIME,
        REALTIME_SKY
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Integer sample(LocalPlayer player, LightKind kind) {
        Level level = player.level();
        if (level == null) {
            return null;
        }
        float partialTick = Minecraft.getInstance().getFrameTime();
        int body = lightAt(level, BlockPos.containing(player.getPosition(partialTick)), kind);
        int head = lightAt(level, BlockPos.containing(player.getLightProbePosition(partialTick)), kind);
        return Math.max(body, head);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String format(@Nullable LocalPlayer player, LightKind kind) {
        if (player == null) {
            return "-";
        }
        Integer value = sample(player, kind);
        return value == null ? "-" : String.valueOf(value);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int lightAt(Level level, BlockPos pos, LightKind kind) {
        if (!level.isLoaded(pos)) {
            return 0;
        }
        return switch (kind) {
            case THEORETICAL -> level.getRawBrightness(pos, 0);
            case BLOCK -> level.getBrightness(LightLayer.BLOCK, pos);
            case SKY -> level.getBrightness(LightLayer.SKY, pos);
            case REALTIME -> level.getMaxLocalRawBrightness(pos);
            case REALTIME_SKY -> Math.max(0, level.getBrightness(LightLayer.SKY, pos) - level.getSkyDarken());
        };
    }
}
