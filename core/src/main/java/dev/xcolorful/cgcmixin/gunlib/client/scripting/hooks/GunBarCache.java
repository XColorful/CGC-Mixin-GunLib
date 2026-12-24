package dev.xcolorful.cgcmixin.gunlib.client.scripting.hooks;

import com.google.common.collect.MapMaker;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * 每帧缓存由动画脚本计算出的耐久条长度与颜色
 * <p>
 * 对应上游 GunsmithLib {@code GunBarCache}，避免同一帧内多次调用
 * {@code ItemStack#isBarVisible / getBarWidth / getBarColor} 时重复执行 Lua 脚本。
 */
@NeedHumanReview
@PureAiGenerated
public class GunBarCache {

    /**
     * 一帧的时间戳：游戏时间（tick）加渲染 partial tick
     */
    @NeedHumanReview
    @PureAiGenerated
    public record Frame(long ticks, float partialTicks) {
        public static final Frame ZERO = new Frame(0, 0);

        @NeedHumanReview
        @PureAiGenerated
        public static Frame current() {
            Minecraft minecraft = Minecraft.getInstance();
            long ticks = minecraft.level != null ? minecraft.level.getGameTime() : 0L;
            return new Frame(ticks, minecraft.getFrameTime());
        }
    }

    static final Map<ItemStack, GunBarCache> CACHE = new MapMaker().weakKeys().makeMap();
    static final ThreadLocal<Integer> CALL_STACK = ThreadLocal.withInitial(() -> 0);

    /**
     * 上一次计算耐久条的时间
     */
    Frame timestamp = Frame.ZERO;

    /**
     * 为 NaN 时代表不显示耐久条。
     */
    float barWidth = Float.NaN;

    /**
     * 为 null 时代表使用默认颜色。
     */
    @Nullable
    Color barColor = null;

    @NeedHumanReview
    @PureAiGenerated
    public OptionalDouble getBarWidth() {
        float width = barWidth;
        return Float.isFinite(width) ? OptionalDouble.of(width) : OptionalDouble.empty();
    }

    @NeedHumanReview
    @PureAiGenerated
    public Optional<Color> getBarColor() {
        return Optional.ofNullable(barColor);
    }
}
