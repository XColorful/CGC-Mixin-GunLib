package dev.xcolorful.cgcmixin.gunlib.forge;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.C2SMessageBallisticComputer;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.C2SMessageSelectAirburst;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageBallisticComputerFeedback;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageGunAnimation;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageNoParticleExplosion;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageScreenShake;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageSyncLockedTarget;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.forge.CustomGunForge;

/**
 * 复用 CGC 的 {@link INetworkAdapter} 与既有通道注册本模组的 S2C / C2S 消息
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 暂未公开扩展模组消息注册入口，沿用 CGC-Mixin-Overrider 的做法使用 CustomGunForge.networkAdapter",
        "消息 ID 从 1100 顺延（1100 震屏 S2C、1101 枪械动画 S2C、1102 选择空爆挡位 C2S、1103 弹道计算机按键 C2S、1104 弹道计算机反馈 S2C、1105 无粒子爆炸 S2C、1106 火控锁定目标同步 S2C），避开 CGC 内部从 0 递增的 ID 与 Overrider 的 1000/1001；待 CGC 提供公开注册 API 后应改走官方入口"
})
public final class ForgeNetworkRegistry {

    private static final int S2C_SCREEN_SHAKE_MESSAGE_ID = 1100;
    private static final int S2C_GUN_ANIMATION_MESSAGE_ID = 1101;
    private static final int C2S_SELECT_AIRBURST_MESSAGE_ID = 1102;
    private static final int C2S_BALLISTIC_COMPUTER_MESSAGE_ID = 1103;
    private static final int S2C_BALLISTIC_COMPUTER_FEEDBACK_MESSAGE_ID = 1104;
    private static final int S2C_NO_PARTICLE_EXPLOSION_MESSAGE_ID = 1105;
    private static final int S2C_SYNC_LOCKED_TARGET_MESSAGE_ID = 1106;

    private static boolean registered;

    private ForgeNetworkRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        INetworkAdapter adapter = CustomGunForge.networkAdapter;
        if (adapter == null) {
            throw new IllegalStateException("CGC network adapter is not initialized");
        }
        adapter.registerMessage(S2C_SCREEN_SHAKE_MESSAGE_ID,
                S2CMessageScreenShake.class, S2CMessageScreenShake::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_GUN_ANIMATION_MESSAGE_ID,
                S2CMessageGunAnimation.class, S2CMessageGunAnimation::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_SELECT_AIRBURST_MESSAGE_ID,
                C2SMessageSelectAirburst.class, C2SMessageSelectAirburst::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(C2S_BALLISTIC_COMPUTER_MESSAGE_ID,
                C2SMessageBallisticComputer.class, C2SMessageBallisticComputer::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_BALLISTIC_COMPUTER_FEEDBACK_MESSAGE_ID,
                S2CMessageBallisticComputerFeedback.class, S2CMessageBallisticComputerFeedback::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_NO_PARTICLE_EXPLOSION_MESSAGE_ID,
                S2CMessageNoParticleExplosion.class, S2CMessageNoParticleExplosion::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_SYNC_LOCKED_TARGET_MESSAGE_ID,
                S2CMessageSyncLockedTarget.class, S2CMessageSyncLockedTarget::decode, MessageDirection.SERVER_TO_CLIENT);
        registered = true;
    }
}
