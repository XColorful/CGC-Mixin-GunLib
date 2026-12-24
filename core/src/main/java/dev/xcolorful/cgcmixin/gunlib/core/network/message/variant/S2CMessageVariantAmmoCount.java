package dev.xcolorful.cgcmixin.gunlib.core.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.variant._S2CMessageVariantAmmoCount;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * F08 服务端回复轮盘条目的背包可用弹药数量（{@link Integer#MAX_VALUE} 表示无限 / 达到显示上限）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage / SendUtils 通道；网络 ID 1111（S2C）"})
public record S2CMessageVariantAmmoCount(int slot, int count) implements IMessage<S2CMessageVariantAmmoCount> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.slot);
        buffer.writeInt(this.count);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageVariantAmmoCount decode(FriendlyByteBuf buffer) {
        return new S2CMessageVariantAmmoCount(buffer.readVarInt(), buffer.readInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        S2CMessageVariantAmmoCount message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> _S2CMessageVariantAmmoCount.onReceive(message));
        }
    }
}
