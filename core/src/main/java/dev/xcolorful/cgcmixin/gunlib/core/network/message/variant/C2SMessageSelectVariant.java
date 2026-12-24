package dev.xcolorful.cgcmixin.gunlib.core.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.AmmoVariantSystem;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * F08 客户端轮盘请求切换到当前部位的指定变体索引
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage / SendUtils 通道；网络 ID 1109（C2S）"})
public record C2SMessageSelectVariant(int index) implements IMessage<C2SMessageSelectVariant> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.index);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageSelectVariant decode(FriendlyByteBuf buffer) {
        return new C2SMessageSelectVariant(buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        C2SMessageSelectVariant message = this;
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    AmmoVariantSystem.handleSelectVariant(player, message.index());
                }
            });
        }
    }
}
