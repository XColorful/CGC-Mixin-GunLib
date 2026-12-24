package dev.xcolorful.cgcmixin.gunlib.client.network.message.rangefinder;

import dev.xcolorful.cgcmixin.gunlib.client.feature.explosive.ExplosiveSoundClient;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.rangefinder.S2CMessageBallisticComputerFeedback;

/**
 * 客户端处理服务端弹道计算机反馈音效
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageBallisticComputerFeedback {

    private _S2CMessageBallisticComputerFeedback() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageBallisticComputerFeedback message) {
        ExplosiveSoundClient.playComputerButtonSound();
    }
}
