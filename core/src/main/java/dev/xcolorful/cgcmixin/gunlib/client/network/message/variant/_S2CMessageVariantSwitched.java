package dev.xcolorful.cgcmixin.gunlib.client.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.feature.variant.GunVariantClientSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageVariantSwitched;

/**
 * 客户端处理变体 / 部位切换完成通知
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageVariantSwitched {

    private _S2CMessageVariantSwitched() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageVariantSwitched message) {
        GunVariantClientSystem.onVariantSwitched(message);
    }
}
