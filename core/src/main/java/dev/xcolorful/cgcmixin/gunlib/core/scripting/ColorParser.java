package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.luaj.vm2.Varargs;

import java.awt.Color;

/**
 * Lua 颜色解析辅助（对应上游 GunsmithLib {@code ColorParser}）
 * <p>
 * 支持分通道 {@code (r, g, b[, a])} 与 {@code Color.decode} 字符串两种输入。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "移植上游 ColorParser；java.awt.Color 位于 java.desktop，无头服务端同样可用但需运行时确认",
        "整数通道判断使用 (x - round(x)) <= 1e-8 兼容 Lua 浮点数值"
})
public final class ColorParser {

    private static final ThreadLocal<float[]> COLOR_BUFFER = ThreadLocal.withInitial(() -> new float[3]);

    private ColorParser() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Color newColor(Varargs args) {
        boolean sepChannel = args.narg() >= 3;
        if (sepChannel) {
            double r = args.todouble(1);
            double g = args.todouble(2);
            double b = args.todouble(3);
            double rawA = args.optdouble(4, Double.NaN);
            boolean isIntColor = isInt(r) && isInt(g) && isInt(b)
                    && (Double.isNaN(rawA) || isInt(rawA));
            double a = Double.isNaN(rawA) ? (isIntColor ? 255 : 1) : rawA;
            return isIntColor
                    ? new Color(roundColor(r), roundColor(g), roundColor(b), roundColor(a))
                    : new Color((float) r, (float) g, (float) b, (float) a);
        }
        double alpha;
        if (args.isnumber(2)) {
            double arg2 = args.checkdouble(2);
            alpha = isInt(arg2) ? arg2 / 255.0 : arg2;
        } else {
            alpha = 1;
        }
        float[] rgb = Color.decode(args.checkjstring(1)).getRGBColorComponents(COLOR_BUFFER.get());
        return new Color(rgb[0], rgb[1], rgb[2], (float) alpha);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isInt(double number) {
        if (!Double.isFinite(number)) {
            return false;
        }
        return (number - Math.round(number)) <= 1e-8;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int roundColor(double color) {
        return (int) Math.round(color);
    }
}
