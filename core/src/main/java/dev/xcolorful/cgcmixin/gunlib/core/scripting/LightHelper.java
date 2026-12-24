package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

import java.util.OptionalInt;

/**
 * 光照查询辅助（对应上游 {@code LightHelper} / {@code LightType}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "1.20.1 光照方法：getRawBrightness(pos, 0) / getBrightness(BLOCK|SKY, pos) / getMaxLocalRawBrightness(pos) / getSkyDarken()",
        "未加载区块返回 OptionalInt.empty()，由调用方决定 -1 或 0 回退值"
})
public final class LightHelper {

    public enum LightType {
        THEORETICAL,
        BLOCK,
        SKY,
        REALTIME,
        REALTIME_SKY
    }

    private LightHelper() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static OptionalInt getLightAt(Level level, BlockPos pos, LightType type) {
        if (level == null || pos == null || type == null || !level.isLoaded(pos)) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(dispatch(level, pos, type));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int dispatch(Level level, BlockPos pos, LightType type) {
        return switch (type) {
            case THEORETICAL -> level.getRawBrightness(pos, 0);
            case BLOCK -> level.getBrightness(LightLayer.BLOCK, pos);
            case SKY -> level.getBrightness(LightLayer.SKY, pos);
            case REALTIME -> level.getMaxLocalRawBrightness(pos);
            case REALTIME_SKY -> Math.max(0, level.getBrightness(LightLayer.SKY, pos) - level.getSkyDarken());
        };
    }
}
