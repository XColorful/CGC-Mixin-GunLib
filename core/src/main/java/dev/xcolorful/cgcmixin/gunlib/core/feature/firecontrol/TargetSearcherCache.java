package dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.TargetSearcher;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * F12 目标搜索缓存：
 * 对应上游 GunsmithLib {@code TargetSearcherCache}；按 {@code gameTime + partialTick} 外的调用线程缓存搜索参数组合，
 * 并在 CGC 客户端 / 服务端 tick 事件中清空当前线程缓存。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "上游依赖 Forge TickEvent；CGC 对应 EventType.CLIENT_TICK_EVENT / SERVER_TICK_EVENT，客户端线程通过客户端初始化时安装的 Supplier 判定",
        "仅客户端主线程和服务端主线程启用缓存，其他线程（如异步模组线程）直接跳过缓存避免 Entity 泄漏",
        "未做运行时验证：tick 事件清理时机与跨线程判定待实测"
})
public final class TargetSearcherCache implements IEventHandler {

    public record CacheKey(LivingEntity shooter, double range, double maxAngle, float partialTicks) {
    }

    public static final ThreadLocal<Map<CacheKey, TargetSearcher.SearchResult>> CACHE_MAP =
            ThreadLocal.withInitial(HashMap::new);

    private static final TargetSearcherCache SERVER_HANDLER = new TargetSearcherCache("target_searcher_cache");
    private static final TargetSearcherCache CLIENT_HANDLER = new TargetSearcherCache("target_searcher_cache_client");

    private static volatile Supplier<@Nullable Thread> clientThreadSupplier = () -> null;
    private static boolean serverRegistered;
    private static boolean clientRegistered;

    private final String handlerName;

    private TargetSearcherCache(String handlerName) {
        this.handlerName = handlerName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void installClientThreadSupplier(Supplier<@Nullable Thread> supplier) {
        clientThreadSupplier = supplier != null ? supplier : () -> null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isThreadSupported(@Nullable Thread thread) {
        if (thread == null) {
            return false;
        }
        Supplier<@Nullable Thread> supplier = clientThreadSupplier;
        if (supplier != null && supplier.get() == thread) {
            return true;
        }
        MinecraftServer server = CustomGun.getMinecraftServer();
        return server != null && server.getRunningThread() == thread;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearCurrentThreadCache() {
        CACHE_MAP.get().clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerServer() {
        if (serverRegistered) {
            return;
        }
        serverRegistered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(SERVER_HANDLER, EventType.SERVER_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerClient() {
        if (clientRegistered) {
            return;
        }
        clientRegistered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(CLIENT_HANDLER, EventType.CLIENT_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":" + this.handlerName;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.SERVER_TICK_EVENT || eventType == EventType.CLIENT_TICK_EVENT) {
            clearCurrentThreadCache();
        } else {
            this.onReceiveWrongEvent(eventType);
        }
    }
}
