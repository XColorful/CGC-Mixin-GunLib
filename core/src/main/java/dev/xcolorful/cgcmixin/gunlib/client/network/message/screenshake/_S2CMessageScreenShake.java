package dev.xcolorful.cgcmixin.gunlib.client.network.message.screenshake;

import dev.xcolorful.cgcmixin.gunlib.client.feature.screenshake.ScreenShakeSystemClient;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.screenshake.S2CMessageScreenShake;

/**
 * 客户端处理服务端下发的屏幕震动参数
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageScreenShake {

    private _S2CMessageScreenShake() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageScreenShake message) {
        ScreenShakeSystemClient.receiveShake(message);
    }
}
