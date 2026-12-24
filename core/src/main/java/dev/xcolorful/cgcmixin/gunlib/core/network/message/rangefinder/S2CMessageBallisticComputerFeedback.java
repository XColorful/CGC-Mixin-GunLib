package dev.xcolorful.cgcmixin.gunlib.core.network.message.rangefinder;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.rangefinder._S2CMessageBallisticComputerFeedback;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端弹道计算机测距成功 / 清除成功反馈，客户端播放 {@code gunsmithlib:ballistic_computer} 音效（F14）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage 通道；消息 ID 1104；对应上游 AirburstSystem#rangefinderFeedback 的 S2C RPC"})
public record S2CMessageBallisticComputerFeedback() implements IMessage<S2CMessageBallisticComputerFeedback> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageBallisticComputerFeedback decode(FriendlyByteBuf buffer) {
        return new S2CMessageBallisticComputerFeedback();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageBallisticComputerFeedback message = this;
            handler.accept(() -> _S2CMessageBallisticComputerFeedback.onReceive(message));
        }
    }
}
