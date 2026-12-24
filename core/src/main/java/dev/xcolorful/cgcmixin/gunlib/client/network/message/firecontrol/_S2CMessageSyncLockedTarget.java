package dev.xcolorful.cgcmixin.gunlib.client.network.message.firecontrol;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlBulletData;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlProjectileState;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.FireControlTargetSync;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.firecontrol.S2CMessageSyncLockedTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/**
 * 客户端处理锁定目标同步包：子弹已存在则直接写入状态，否则暂存待子弹实体生成后消费
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应上游 ClientNetworkHandler.handleSyncLockedTarget；未做运行时验证，包到达时序待实测"})
public final class _S2CMessageSyncLockedTarget {

    private _S2CMessageSyncLockedTarget() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageSyncLockedTarget message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Entity bullet = minecraft.level.getEntity(message.bulletId());
        if (bullet instanceof FireControlProjectileState holder) {
            FireControlBulletData data = holder.cgcm$getFireControlData();
            data.fireControlActive = true;
            data.homing = true;
            data.torque = message.torque();
            data.torqueLerpRate = message.torqueLerpRate();
            data.targetEntityId = message.targetId();
        } else if (bullet == null) {
            FireControlTargetSync.putPending(message.bulletId(),
                    new FireControlTargetSync.PendingTarget(message.targetId(), message.torque(), message.torqueLerpRate()));
        }
    }
}
