package dev.xcolorful.cgcmixin.gunlib.client.feature.rangefinder;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.Rangefinder;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.RangefinderSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.Locale;

/**
 * F14 客户端测距状态缓存（CGC 没有 TaCZ {@code RangefinderManager}，以轻量占位符缓存替代上游 MixinRangefinderManager 的状态维护）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "缓存键为 gameTime + partialTick，与 F23 原 ClientPlaceholders 缓存一致",
        "上游 MixinRangefinderManager 的方块命中显示 / 弹速属性修正依赖 TaCZ 火控 HUD，CGC 无对应渲染器，因此本类仅维护测距结果缓存"
})
public final class RangefinderClientState {

    private static long lastTick = -1L;
    private static float lastPartialTick;
    private static String lastResult = "0";

    private RangefinderClientState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getResultString(LocalPlayer shooter, GunInfo gun) {
        Minecraft minecraft = Minecraft.getInstance();
        long now = shooter.level().getGameTime();
        float partial = minecraft.getFrameTime();
        if (lastTick == now && lastPartialTick == partial) {
            return lastResult;
        }
        double maxRange = RangefinderSupport.getEstimatedMaxRange(shooter, gun);
        Rangefinder.Result result = Rangefinder.clip(shooter, shooter.getEyePosition(), shooter.getLookAngle(), 0, maxRange);
        lastTick = now;
        lastPartialTick = partial;
        lastResult = String.format(Locale.ROOT, "%.2f", result.getLength());
        return lastResult;
    }
}
