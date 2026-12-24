package dev.xcolorful.cgcmixin.gunlib.core.network.message.firecontrol;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.firecontrol._S2CMessageSyncLockedTarget;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * F12 火控锁定目标同步包：把制导弹丸的锁定目标（及客户端本地预测所需扭矩参数）同步给附近玩家
 * <p>
 * 对应上游 GunsmithLib {@code S2CSyncLockedTarget}；额外携带 torque / torqueLerpRate，
 * 让 CGC 客户端在两次服务端位置修正之间本地执行相同的制导转向。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage / SendUtils 通道，网络 ID 1106（S2C）"})
public record S2CMessageSyncLockedTarget(
        int bulletId,
        int targetId,
        double torque,
        double torqueLerpRate
) implements IMessage<S2CMessageSyncLockedTarget> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.bulletId);
        buffer.writeVarInt(this.targetId);
        buffer.writeDouble(this.torque);
        buffer.writeDouble(this.torqueLerpRate);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageSyncLockedTarget decode(FriendlyByteBuf buffer) {
        int bulletId = buffer.readVarInt();
        int targetId = buffer.readVarInt();
        double torque = buffer.readDouble();
        double torqueLerpRate = buffer.readDouble();
        return new S2CMessageSyncLockedTarget(bulletId, targetId, torque, torqueLerpRate);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        S2CMessageSyncLockedTarget message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> _S2CMessageSyncLockedTarget.onReceive(message));
        }
    }
}
