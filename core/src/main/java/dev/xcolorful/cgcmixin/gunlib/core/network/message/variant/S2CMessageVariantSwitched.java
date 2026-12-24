package dev.xcolorful.cgcmixin.gunlib.core.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.network.message.variant._S2CMessageVariantSwitched;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

/**
 * F08 服务端通知玩家变体 / 部位切换完成
 *
 * @param isVariant      true 为弹种 / 开火模式变体切换，false 为部位切换
 * @param reloadInstead  不同弹药类型时为 true：客户端应用新枪械 ID 后清零弹药并触发普通换弹，而非切换动画
 * @param newGunLocation       切换后的枪械 ID
 * @param prevGunLocation      切换前的枪械 ID（脚本 get_previous_gun_id）
 * @param prevAmmo       切换前弹匣内弹药数（脚本 get_previous_ammo_amount）
 * @param prevBarrel     切换前枪膛是否有弹（脚本 get_previous_has_bullet_in_barrel）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "复用 CGC IMessage / SendUtils 通道；网络 ID 1112（S2C）",
        "对应上游 AmmoVariantSystem triggerAnimation / triggerClientReload 两个 RPC"
})
public record S2CMessageVariantSwitched(
        boolean isVariant,
        boolean reloadInstead,
        ResourceLocation newGunLocation,
        ResourceLocation prevGunLocation,
        int prevAmmo,
        boolean prevBarrel
) implements IMessage<S2CMessageVariantSwitched> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.isVariant);
        buffer.writeBoolean(this.reloadInstead);
        NetworkUtils.writeResourceLocation(buffer, this.newGunLocation);
        NetworkUtils.writeResourceLocation(buffer, this.prevGunLocation);
        buffer.writeInt(this.prevAmmo);
        buffer.writeBoolean(this.prevBarrel);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageVariantSwitched decode(FriendlyByteBuf buffer) {
        return new S2CMessageVariantSwitched(
                buffer.readBoolean(),
                buffer.readBoolean(),
                NetworkUtils.readResourceLocation(buffer),
                NetworkUtils.readResourceLocation(buffer),
                buffer.readInt(),
                buffer.readBoolean());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        S2CMessageVariantSwitched message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> _S2CMessageVariantSwitched.onReceive(message));
        }
    }
}
