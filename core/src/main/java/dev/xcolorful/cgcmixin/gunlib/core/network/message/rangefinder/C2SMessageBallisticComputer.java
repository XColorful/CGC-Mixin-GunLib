package dev.xcolorful.cgcmixin.gunlib.core.network.message.rangefinder;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.rangefinder.BallisticComputerSystem;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端弹道计算机按键请求（F14）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"复用 CGC IMessage 通道；消息 ID 1103（1102 已被 F13 空爆挡位选择占用）"})
public record C2SMessageBallisticComputer() implements IMessage<C2SMessageBallisticComputer> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageBallisticComputer decode(FriendlyByteBuf buffer) {
        return new C2SMessageBallisticComputer();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    BallisticComputerSystem.onPressed(player);
                }
            });
        }
    }
}
