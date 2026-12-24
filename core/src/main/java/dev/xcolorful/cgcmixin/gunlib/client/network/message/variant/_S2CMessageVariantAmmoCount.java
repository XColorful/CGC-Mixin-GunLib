package dev.xcolorful.cgcmixin.gunlib.client.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.feature.variant.GunVariantClientSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageVariantAmmoCount;

/**
 * 客户端处理轮盘背包弹药数量回复
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageVariantAmmoCount {

    private _S2CMessageVariantAmmoCount() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageVariantAmmoCount message) {
        GunVariantClientSystem.receiveBackpackAmmoCount(message.slot(), message.count());
    }
}
