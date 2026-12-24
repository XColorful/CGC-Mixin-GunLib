package dev.xcolorful.cgcmixin.gunlib.client.network.message.explosive;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.explosive.S2CMessageNoParticleExplosion;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Explosion;

/**
 * 客户端处理无粒子爆炸包：复刻原版 {@code ClientPacketListener#handleExplosion}，但跳过爆炸粒子
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 ClientProxyImpl#receiveNoParticleExplodePacket；finalizeExplosion(false) 仅保留爆炸音效与方块结算"})
public final class _S2CMessageNoParticleExplosion {

    private _S2CMessageNoParticleExplosion() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageNoParticleExplosion message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        Explosion explosion = new Explosion(minecraft.level, null,
                message.x(), message.y(), message.z(), message.power(), message.toBlow());
        explosion.finalizeExplosion(false);
        minecraft.player.setDeltaMovement(minecraft.player.getDeltaMovement().add(
                message.knockbackX(), message.knockbackY(), message.knockbackZ()));
    }
}
