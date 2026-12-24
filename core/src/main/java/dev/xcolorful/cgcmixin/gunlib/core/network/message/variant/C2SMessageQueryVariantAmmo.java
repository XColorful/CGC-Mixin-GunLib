package dev.xcolorful.cgcmixin.gunlib.core.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.variant.AmmoVariantSystem;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * F08 客户端轮盘请求查询某个变体枪械匹配的背包弹药数量
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage / SendUtils 通道；网络 ID 1110（C2S）"})
public record C2SMessageQueryVariantAmmo(ResourceLocation gunLocation, int slot)
        implements IMessage<C2SMessageQueryVariantAmmo> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        NetworkUtils.writeResourceLocation(buffer, this.gunLocation);
        buffer.writeVarInt(this.slot);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageQueryVariantAmmo decode(FriendlyByteBuf buffer) {
        return new C2SMessageQueryVariantAmmo(NetworkUtils.readResourceLocation(buffer), buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        C2SMessageQueryVariantAmmo message = this;
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    AmmoVariantSystem.handleAmmoQuery(player, message.gunLocation(), message.slot());
                }
            });
        }
    }
}
