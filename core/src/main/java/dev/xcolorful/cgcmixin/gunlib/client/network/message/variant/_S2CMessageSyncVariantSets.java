package dev.xcolorful.cgcmixin.gunlib.client.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.feature.variant.GunVariantClientSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageSyncVariantSets;

/**
 * 客户端处理武器变体集合同步：重建注册表并刷新 F20 显示 redirection
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageSyncVariantSets {

    private _S2CMessageSyncVariantSets() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageSyncVariantSets message) {
        GunVariantClientSystem.onVariantSetsSync(message.rawSets(), message.redirections());
    }
}
