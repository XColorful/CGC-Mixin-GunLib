package dev.xcolorful.cgcmixin.gunlib.core.network.message.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.AirburstSelectSystem;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端请求将主手枪械的空爆挡位切换到指定索引（F13）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage 通道；消息 ID 1102（1100 / 1101 已被震屏 / 枪械动画占用）"})
public record C2SMessageSelectAirburst(int index) implements IMessage<C2SMessageSelectAirburst> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.index);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageSelectAirburst decode(FriendlyByteBuf buffer) {
        return new C2SMessageSelectAirburst(buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        C2SMessageSelectAirburst message = this;
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    AirburstSelectSystem.onSelectRequest(player, message.index());
                }
            });
        }
    }
}
