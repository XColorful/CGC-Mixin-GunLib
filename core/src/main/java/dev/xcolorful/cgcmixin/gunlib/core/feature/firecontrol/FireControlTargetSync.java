package dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * F12 客户端待处理锁定目标缓存
 * <p>
 * 服务端在子弹实际加入世界前就发出锁定目标同步包，客户端可能先收到包再生成子弹实体，
 * 因此按子弹实体网络 ID 暂存，待客户端 GunProjectile tick 时消费。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 ClientNetworkHandler.BULLET_TARGET_ID_MAP；额外保存扭矩与强扭矩比例，用于 CGC 客户端本地制导预测",
        "缓存仅在客户端使用；未命中子弹的条目随客户端退出/切换世界自然丢弃，极少数遗留条目占用可忽略"
})
public final class FireControlTargetSync {

    public record PendingTarget(int targetId, double torque, double torqueLerpRate) {
    }

    private static final Map<Integer, PendingTarget> PENDING = new HashMap<>();

    private FireControlTargetSync() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void putPending(int bulletId, PendingTarget target) {
        PENDING.put(bulletId, target);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable PendingTarget consumePending(int bulletId) {
        return PENDING.remove(bulletId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        PENDING.clear();
    }
}
