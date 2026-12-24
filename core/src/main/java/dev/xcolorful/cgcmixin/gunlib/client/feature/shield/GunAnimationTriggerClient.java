package dev.xcolorful.cgcmixin.gunlib.client.feature.shield;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 客户端触发主手枪械动画状态机输入（对应上游 GunsmithLibClient#triggerAnimation）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 GunsmithLibClient#triggerAnimation：取本地玩家主手枪械显示实例的状态机并 trigger 动画名",
        "状态机未初始化时 AnimStateMachine#trigger 自动忽略，不会抛异常"
})
public final class GunAnimationTriggerClient {

    private GunAnimationTriggerClient() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void trigger(String animation) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack gun = player.getMainHandItem();
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(gun);
        if (display == null) {
            return;
        }
        LuaAnimStateMachine<GunAnimStateContext> stateMachine = display.getAnimStateMachine();
        if (stateMachine != null) {
            stateMachine.trigger(animation);
        }
    }
}
