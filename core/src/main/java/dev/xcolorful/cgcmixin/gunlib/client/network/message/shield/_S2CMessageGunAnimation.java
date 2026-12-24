package dev.xcolorful.cgcmixin.gunlib.client.network.message.shield;

import dev.xcolorful.cgcmixin.gunlib.client.feature.shield.GunAnimationTriggerClient;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.shield.S2CMessageGunAnimation;

/**
 * 客户端处理服务端下发的枪械动画状态机输入
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageGunAnimation {

    private _S2CMessageGunAnimation() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageGunAnimation message) {
        GunAnimationTriggerClient.trigger(message.animation());
    }
}
