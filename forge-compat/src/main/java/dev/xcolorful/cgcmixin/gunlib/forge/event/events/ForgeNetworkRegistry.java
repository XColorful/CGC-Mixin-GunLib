package dev.xcolorful.cgcmixin.gunlib.forge.event.events;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.rangefinder.C2SMessageBallisticComputer;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.C2SMessageQueryVariantAmmo;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.explosive.C2SMessageSelectAirburst;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.C2SMessageSelectVariant;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.C2SMessageSwitchNextPart;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.rangefinder.S2CMessageBallisticComputerFeedback;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageCancelReload;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.shield.S2CMessageGunAnimation;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.explosive.S2CMessageNoParticleExplosion;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageRefreshGunCache;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.screenshake.S2CMessageScreenShake;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.firecontrol.S2CMessageSyncLockedTarget;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageSyncVariantSets;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageVariantAmmoCount;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageVariantSwitched;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.forge.CustomGunForge;

/**
 * 复用 CGC 的 {@link INetworkAdapter} 与既有通道注册本模组的 S2C / C2S 消息
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 暂未公开扩展模组消息注册入口，沿用 CGC-Mixin-Overrider 的做法使用 CustomGunForge.networkAdapter",
        "消息 ID 从 1100 顺延（1100 震屏 S2C、1101 枪械动画 S2C、1102 选择空爆挡位 C2S、1103 弹道计算机按键 C2S、1104 弹道计算机反馈 S2C、1105 无粒子爆炸 S2C、1106 火控锁定目标同步 S2C、1107-1114 F08 变体系统），避开 CGC 内部从 0 递增的 ID 与 Overrider 的 1000/1001；待 CGC 提供公开注册 API 后应改走官方入口"
})
public final class ForgeNetworkRegistry {

    private static final int S2C_SCREEN_SHAKE_MESSAGE_ID = 1100;
    private static final int S2C_GUN_ANIMATION_MESSAGE_ID = 1101;
    private static final int C2S_SELECT_AIRBURST_MESSAGE_ID = 1102;
    private static final int C2S_BALLISTIC_COMPUTER_MESSAGE_ID = 1103;
    private static final int S2C_BALLISTIC_COMPUTER_FEEDBACK_MESSAGE_ID = 1104;
    private static final int S2C_NO_PARTICLE_EXPLOSION_MESSAGE_ID = 1105;
    private static final int S2C_SYNC_LOCKED_TARGET_MESSAGE_ID = 1106;
    private static final int S2C_SYNC_VARIANT_SETS_MESSAGE_ID = 1107;
    private static final int C2S_SWITCH_NEXT_PART_MESSAGE_ID = 1108;
    private static final int C2S_SELECT_VARIANT_MESSAGE_ID = 1109;
    private static final int C2S_QUERY_VARIANT_AMMO_MESSAGE_ID = 1110;
    private static final int S2C_VARIANT_AMMO_COUNT_MESSAGE_ID = 1111;
    private static final int S2C_VARIANT_SWITCHED_MESSAGE_ID = 1112;
    private static final int S2C_CANCEL_RELOAD_MESSAGE_ID = 1113;
    private static final int S2C_REFRESH_GUN_CACHE_MESSAGE_ID = 1114;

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
        adapter.registerMessage(S2C_SYNC_VARIANT_SETS_MESSAGE_ID,
                S2CMessageSyncVariantSets.class, S2CMessageSyncVariantSets::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_SWITCH_NEXT_PART_MESSAGE_ID,
                C2SMessageSwitchNextPart.class, C2SMessageSwitchNextPart::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(C2S_SELECT_VARIANT_MESSAGE_ID,
                C2SMessageSelectVariant.class, C2SMessageSelectVariant::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(C2S_QUERY_VARIANT_AMMO_MESSAGE_ID,
                C2SMessageQueryVariantAmmo.class, C2SMessageQueryVariantAmmo::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_VARIANT_AMMO_COUNT_MESSAGE_ID,
                S2CMessageVariantAmmoCount.class, S2CMessageVariantAmmoCount::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_VARIANT_SWITCHED_MESSAGE_ID,
                S2CMessageVariantSwitched.class, S2CMessageVariantSwitched::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_CANCEL_RELOAD_MESSAGE_ID,
                S2CMessageCancelReload.class, S2CMessageCancelReload::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_REFRESH_GUN_CACHE_MESSAGE_ID,
                S2CMessageRefreshGunCache.class, S2CMessageRefreshGunCache::decode, MessageDirection.SERVER_TO_CLIENT);
        registered = true;
    }
}
