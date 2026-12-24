package dev.xcolorful.cgcmixin.gunlib.client.feature.display;

import dev.xcolorful.cgcmixin.gunlib.client.api.display.EnhancedGunDisplayInstance;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.resource.instance.data.ClientGunIndexInstance;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.index.GunIndex;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * F20 显示 redirection（变体家族共用模型 / 动画状态机）数据与刷新
 * <p>
 * 对应上游 {@code GunsmithLibClient.applyDisplayRedirectionData}；CGC 在资源重载时由
 * {@code _AssetsInstanceManager#reload} 调用 {@link #applyCurrent()} 重新挂载覆盖关系。
 * 变体系统（F08）通过 {@link #setRedirectionData(Map)} 提交「主枪械 ID → 变体枪械 ID 列表」。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLibClient.applyDisplayRedirectionData / applyDisplayRedirection",
        "CGC 无 ClientIndexManager 索引刷新钩子：改在 _AssetsInstanceManager#reload RETURN 触发 applyCurrent",
        "未做运行时验证：redirection 覆盖模型 / 状态机后的实际渲染与变体切换待游戏内测试"
})
public final class GunDisplayRedirection {

    private static Map<ResourceLocation, List<ResourceLocation>> redirections = new HashMap<>();

    private GunDisplayRedirection() {
    }

    /**
     * 更新 redirection 数据并立即重新应用到当前客户端枪械显示实例
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setRedirectionData(@Nullable Map<ResourceLocation, List<ResourceLocation>> data) {
        Map<ResourceLocation, List<ResourceLocation>> copy = new HashMap<>();
        if (data != null) {
            for (Map.Entry<ResourceLocation, List<ResourceLocation>> entry : data.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    continue;
                }
                copy.put(entry.getKey(), List.copyOf(entry.getValue()));
            }
        }
        redirections = copy;
        applyCurrent();
    }

    /**
     * 清空已有覆盖并按当前 redirection 数据重新挂载（客户端资源重载后调用）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void applyCurrent() {
        for (Map.Entry<ResourceLocation, GunDisplayInstance> entry : ClientResourceApi.getAllGunDisplayInstance()) {
            if ((Object) entry.getValue() instanceof EnhancedGunDisplayInstance enhanced) {
                enhanced.cgcm$acceptOverride(null);
            }
        }
        for (Map.Entry<ResourceLocation, List<ResourceLocation>> entry : redirections.entrySet()) {
            applyOne(entry.getKey(), entry.getValue());
        }
    }

    private static void applyOne(ResourceLocation masterGunLocation, List<ResourceLocation> variantGunLocations) {
        GunDisplayInstance master = resolveDisplay(masterGunLocation);
        if (master == null) {
            return;
        }
        for (var variantLocation : variantGunLocations) {
            if (variantLocation == null) {
                continue;
            }
            GunDisplayInstance variant = resolveDisplay(variantLocation);
            if (variant == null || variant == master) {
                continue;
            }
            if ((Object) variant instanceof EnhancedGunDisplayInstance enhanced) {
                enhanced.cgcm$acceptOverride(master);
            }
        }
    }

    private static @Nullable GunDisplayInstance resolveDisplay(ResourceLocation gunLocation) {
        ClientGunIndexInstance clientIndex = ClientResourceApi.getClientGunIndexInstance(gunLocation);
        if (clientIndex != null) {
            GunDisplayInstance display = clientIndex.getGunDisplayInstance();
            if (display != null) {
                return display;
            }
        }
        GunIndex index = ResourceApi.getGunIndex(gunLocation);
        if (index == null) {
            return null;
        }
        var displayLocation = index.getDisplayIndexLocation();
        return displayLocation != null ? ClientResourceApi.getGunDisplayInstance(displayLocation) : null;
    }
}
