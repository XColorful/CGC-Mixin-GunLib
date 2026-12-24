package dev.xcolorful.cgcmixin.gunlib.core.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.variant._S2CMessageCancelReload;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * F08 切换枪械 ID 时要求客户端打断换弹表现（对应上游 rpcCancelReload）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage / SendUtils 通道；网络 ID 1113（S2C）"})
public record S2CMessageCancelReload() implements IMessage<S2CMessageCancelReload> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageCancelReload decode(FriendlyByteBuf buffer) {
        return new S2CMessageCancelReload();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(_S2CMessageCancelReload::onReceive);
        }
    }
}
