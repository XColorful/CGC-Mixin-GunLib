package dev.xcolorful.cgcmixin.gunlib.core.network.message.explosive;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.explosive._S2CMessageNoParticleExplosion;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * F17 隐藏原版爆炸粒子时替代 {@code ClientboundExplodePacket} 下发的爆炸包：
 * 客户端仍执行无粒子爆炸结算（音效、击退、方块变更），但不生成原版爆炸粒子。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinExplodeUtil + ClientProxy.receiveNoParticleExplodePacket",
        "复用 CGC IMessage / SendUtils 通道，网络 ID 1105"
})
public record S2CMessageNoParticleExplosion(
        double x,
        double y,
        double z,
        float power,
        List<BlockPos> toBlow,
        float knockbackX,
        float knockbackY,
        float knockbackZ
) implements IMessage<S2CMessageNoParticleExplosion> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.power);
        buffer.writeVarInt(this.toBlow.size());
        for (BlockPos pos : this.toBlow) {
            buffer.writeBlockPos(pos);
        }
        buffer.writeFloat(this.knockbackX);
        buffer.writeFloat(this.knockbackY);
        buffer.writeFloat(this.knockbackZ);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageNoParticleExplosion decode(FriendlyByteBuf buffer) {
        double x = buffer.readDouble();
        double y = buffer.readDouble();
        double z = buffer.readDouble();
        float power = buffer.readFloat();
        int count = buffer.readVarInt();
        List<BlockPos> toBlow = new ArrayList<>(Math.min(count, 4096));
        for (int i = 0; i < count; i++) {
            toBlow.add(buffer.readBlockPos());
        }
        float knockbackX = buffer.readFloat();
        float knockbackY = buffer.readFloat();
        float knockbackZ = buffer.readFloat();
        return new S2CMessageNoParticleExplosion(x, y, z, power, List.copyOf(toBlow),
                knockbackX, knockbackY, knockbackZ);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        S2CMessageNoParticleExplosion message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> _S2CMessageNoParticleExplosion.onReceive(message));
        }
    }
}
