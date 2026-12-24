package dev.xcolorful.cgcmixin.gunlib.core.network.message.screenshake;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.screenshake._S2CMessageScreenShake;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.ScreenShakeType;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端下发的屏幕震动参数；每个接收玩家单独计算 {@code power} 后发送
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage / SendUtils 通道；不在本模组内新建 SimpleChannel"})
public record S2CMessageScreenShake(
        double x, double y, double z,
        float power,
        float yawMagnitude, float pitchMagnitude, float rollMagnitude,
        float intensity, float restitution, float drag,
        float translationX, float translationY, float translationZ,
        ScreenShakeType trigger
) implements IMessage<S2CMessageScreenShake> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.power);
        buffer.writeFloat(this.yawMagnitude);
        buffer.writeFloat(this.pitchMagnitude);
        buffer.writeFloat(this.rollMagnitude);
        buffer.writeFloat(this.intensity);
        buffer.writeFloat(this.restitution);
        buffer.writeFloat(this.drag);
        buffer.writeFloat(this.translationX);
        buffer.writeFloat(this.translationY);
        buffer.writeFloat(this.translationZ);
        buffer.writeByte(this.trigger.ordinal());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageScreenShake decode(FriendlyByteBuf buffer) {
        return new S2CMessageScreenShake(
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                ScreenShakeType.fromNetworkId(buffer.readUnsignedByte()));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        S2CMessageScreenShake message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> _S2CMessageScreenShake.onReceive(message));
        }
    }
}
