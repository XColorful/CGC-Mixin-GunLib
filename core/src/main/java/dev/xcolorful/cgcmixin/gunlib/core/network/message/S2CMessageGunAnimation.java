package dev.xcolorful.cgcmixin.gunlib.core.network.message;

import dev.xcolorful.cgcmixin.gunlib.client.network.message._S2CMessageGunAnimation;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端下发的枪械动画状态机输入（枪盾格挡动画）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage / SendUtils 通道，仅发送给触发格挡的玩家客户端"})
public record S2CMessageGunAnimation(String animation) implements IMessage<S2CMessageGunAnimation> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.animation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageGunAnimation decode(FriendlyByteBuf buffer) {
        return new S2CMessageGunAnimation(buffer.readUtf());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        S2CMessageGunAnimation message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> _S2CMessageGunAnimation.onReceive(message));
        }
    }
}
