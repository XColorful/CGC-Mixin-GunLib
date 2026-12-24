package dev.xcolorful.cgcmixin.gunlib.core.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.variant._S2CMessageRefreshGunCache;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

/**
 * F08 刷新附近玩家客户端上的枪械 ID 与修饰器缓存（对应上游 refreshCachedProperty RPC）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage / SendUtils 通道；网络 ID 1114（S2C）"})
public record S2CMessageRefreshGunCache(int entityId, ResourceLocation gunLocation)
        implements IMessage<S2CMessageRefreshGunCache> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        NetworkUtils.writeResourceLocation(buffer, this.gunLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageRefreshGunCache decode(FriendlyByteBuf buffer) {
        return new S2CMessageRefreshGunCache(buffer.readVarInt(), NetworkUtils.readResourceLocation(buffer));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        S2CMessageRefreshGunCache message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> _S2CMessageRefreshGunCache.onReceive(message));
        }
    }
}
