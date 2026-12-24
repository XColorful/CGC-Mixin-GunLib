package dev.xcolorful.cgcmixin.gunlib.client.feature.screenshake;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

import java.util.Arrays;
import java.util.List;

/**
 * 最多 32 个并行的屏幕震动处理器，按轮转方式复用
 */
@NeedHumanReview
@PureAiGenerated
public final class ScreenShakeHandlers {

    public static final int MAX_PARALLELISM = 32;

    private static final ScreenShakeHandler[] INSTANCES = new ScreenShakeHandler[MAX_PARALLELISM];
    private static int next;

    static {
        for (int i = 0; i < INSTANCES.length; i++) {
            INSTANCES[i] = new ScreenShakeHandler();
        }
    }

    private ScreenShakeHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ScreenShakeHandler next() {
        ScreenShakeHandler handler = INSTANCES[next];
        handler.clear();
        next = (next + 1) % MAX_PARALLELISM;
        return handler;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ScreenShakeHandler> all() {
        return Arrays.asList(INSTANCES);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void tickAll() {
        for (ScreenShakeHandler handler : INSTANCES) {
            handler.tick();
        }
    }
}
