package dev.xcolorful.cgcmixin.gunlib.client.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.feature.variant.GunVariantClientSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * 客户端处理服务端取消换弹通知
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageCancelReload {

    private _S2CMessageCancelReload() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            GunVariantClientSystem.cancelLocalReload(player);
        }
    }
}
