package dev.xcolorful.cgcmixin.gunlib.client.scripting.hooks;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.client.api.scripting.GunDisplayProperties;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.AnimScriptReady;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.CoerceLuaToJava;

import java.awt.Color;
import java.util.Optional;

/**
 * 动画脚本显示属性修改钩子
 * <p>
 * 对应上游 GunsmithLib {@code ModifyDisplayPropertyHook}，接入 CGC HUD（{@code _GunHudBuilder}）、
 * 工具提示（{@code GunStateInfoPart}）与 F04 耐久条（{@code ItemStack} 客户端 Mixin）。
 * 本类只被客户端 Mixin 调用，服务端不会加载这些 Mixin，因此不会在服务端执行脚本。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游通过 Forge EffectiveSide 跳过服务端；这里由客户端 Mixin 配置本身保证服务端不执行，core 不引入 Forge 平台类",
        "耐久条长度按上游语义：返回值 <= 0 视为不显示/不修改，正值 clamp 到 0..1 后按 *13 四舍五入换算原版 barWidth",
        "未做运行时验证：HUD / Tooltip 弹药量覆写与脚本耐久条显示待游戏内测试"
})
public final class ModifyDisplayPropertyHook {

    private static final String MARKER_NAME = "GunsmithLib Client Gun Scripting";
    private static final String DEFAULT_HOOK = "gunsmithlib_modify_display_property";

    private ModifyDisplayPropertyHook() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> T modifyProperty(ItemStack gunItem, String id, Class<T> type, T original) {
        return modifyProperty(gunItem, DEFAULT_HOOK, id, type, original);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> T modifyProperty(ItemStack gunItem, String luaMethodName, String id, Class<T> type, T original) {
        if (gunItem == null || gunItem.isEmpty()) {
            return original;
        }
        var asr = AnimScriptReady.of(gunItem).orElse(null);
        if (asr == null) {
            return original;
        }
        try {
            return asr.supplyWithContext(() -> {
                LuaFunction func = checkFunction(asr.script().get(luaMethodName));
                if (func == null) {
                    return original;
                }
                LuaValue result = func.call(
                        CoerceJavaToLua.coerce(asr.context()),
                        LuaValue.valueOf(id),
                        CoerceJavaToLua.coerce(original));
                if (result.isnil()) {
                    return original;
                }
                Object coerced = CoerceLuaToJava.coerce(result, type);
                return coerced != null ? type.cast(coerced) : original;
            });
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("[{}] Failed to modify gun display property {}", MARKER_NAME, id, exception);
            return original;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean modifyIsBarVisible(boolean original, ItemStack stack) {
        if (original) {
            return true;
        }
        return computeDurabilityBarCached(stack)
                .filter(cache -> cache.getBarWidth() != null)
                .isPresent();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int modifyBarWidth(int original, ItemStack stack) {
        return computeDurabilityBarCached(stack)
                .map(cache -> {
                    Double width = cache.getBarWidth();
                    return width != null ? width : Double.NaN;
                })
                .filter(Double::isFinite)
                .map(width -> (int) Math.round(width * 13))
                .orElse(original);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int modifyBarColor(int original, ItemStack stack) {
        return computeDurabilityBarCached(stack)
                .flatMap(GunBarCache::getBarColor)
                .map(Color::getRGB)
                .orElse(original);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Optional<GunBarCache> computeDurabilityBarCached(ItemStack stack) {
        int recursiveDepth = GunBarCache.CALL_STACK.get();
        if (recursiveDepth > 0) {
            return Optional.empty();
        }
        if (stack == null || stack.isEmpty() || Gunsmith.getGunInfo(stack).isEmpty()) {
            return Optional.empty();
        }
        var cache = GunBarCache.CACHE.computeIfAbsent(stack, s -> new GunBarCache());
        var now = GunBarCache.Frame.current();

        if (cache.timestamp.equals(now)) {
            return Optional.of(cache).filter(c -> c.barWidth > -1e-8);
        }
        cache.timestamp = now;

        try {
            GunBarCache.CALL_STACK.set(recursiveDepth + 1);
            float newWidth = modifyProperty(stack, GunDisplayProperties.DUR_BAR_LENGTH, Float.class, -1.0f);
            if (newWidth > -1e-8) {
                Color oldColor = new Color(stack.getBarColor());
                cache.barWidth = Mth.clamp(newWidth, 0, 1);
                cache.barColor = modifyProperty(stack, GunDisplayProperties.DUR_BAR_COLOR, Color.class, oldColor);
                return Optional.of(cache);
            } else {
                cache.barWidth = Float.NaN;
                cache.barColor = null;
                return Optional.empty();
            }
        } finally {
            GunBarCache.CALL_STACK.set(recursiveDepth);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable LuaFunction checkFunction(LuaValue luaValue) {
        if (luaValue == null || luaValue.isnil()) {
            return null;
        }
        if (luaValue.isfunction()) {
            return (LuaFunction) luaValue;
        }
        throw new LuaError("bad argument: function or nil expected, got " + luaValue.typename());
    }
}
