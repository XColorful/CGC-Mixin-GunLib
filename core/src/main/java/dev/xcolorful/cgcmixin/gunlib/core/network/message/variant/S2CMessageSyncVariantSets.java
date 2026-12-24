package dev.xcolorful.cgcmixin.gunlib.core.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.variant._S2CMessageSyncVariantSets;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * F08 服务端下发武器变体集合原始 JSON 与显示 redirection 数据
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "复用 CGC IMessage / SendUtils 通道；网络 ID 1107（S2C）",
        "rawSets 为「集合文件 ID -> 原始 JSON 字符串」，客户端重新解析并合并注册表；redirections 为「主枪械 ID -> 全部变体枪械 ID」"
})
public record S2CMessageSyncVariantSets(
        Map<ResourceLocation, String> rawSets,
        Map<ResourceLocation, List<ResourceLocation>> redirections
) implements IMessage<S2CMessageSyncVariantSets> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.rawSets.size());
        for (Map.Entry<ResourceLocation, String> entry : this.rawSets.entrySet()) {
            NetworkUtils.writeResourceLocation(buffer, entry.getKey());
            NetworkUtils.writeUtf(buffer, entry.getValue());
        }
        buffer.writeVarInt(this.redirections.size());
        for (Map.Entry<ResourceLocation, List<ResourceLocation>> entry : this.redirections.entrySet()) {
            NetworkUtils.writeResourceLocation(buffer, entry.getKey());
            List<ResourceLocation> ids = entry.getValue();
            buffer.writeVarInt(ids.size());
            for (var gunLocation : ids) {
                NetworkUtils.writeResourceLocation(buffer, gunLocation);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageSyncVariantSets decode(FriendlyByteBuf buffer) {
        int rawSize = buffer.readVarInt();
        Map<ResourceLocation, String> rawSets = new LinkedHashMap<>();
        for (int i = 0; i < rawSize; i++) {
            var location = NetworkUtils.readResourceLocation(buffer);
            String json = NetworkUtils.readUtf(buffer);
            rawSets.put(location, json);
        }
        int redirectSize = buffer.readVarInt();
        Map<ResourceLocation, List<ResourceLocation>> redirections = new LinkedHashMap<>();
        for (int i = 0; i < redirectSize; i++) {
            var masterLocation = NetworkUtils.readResourceLocation(buffer);
            int count = buffer.readVarInt();
            List<ResourceLocation> ids = new ArrayList<>(count);
            for (int j = 0; j < count; j++) {
                ids.add(NetworkUtils.readResourceLocation(buffer));
            }
            redirections.put(masterLocation, ids);
        }
        return new S2CMessageSyncVariantSets(rawSets, redirections);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        S2CMessageSyncVariantSets message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> _S2CMessageSyncVariantSets.onReceive(message));
        }
    }
}
