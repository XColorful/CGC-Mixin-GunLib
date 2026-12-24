package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ServerShootStates;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ShooterStates;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 服务端射手状态实现（对应上游 {@code ServerShooterStatesImpl}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "shoot_needs_ammo 对应 TaCZ needCheckAmmo：创造模式玩家不检查弹药",
        "shoot_consumes_ammo 使用 CGC 的 bypassGunFireConsumption 语义：返回 false 表示开火不消耗弹药"
})
public class ServerShooterStatesImpl extends BaseShooterStatesImpl implements ServerShootStates {

    public ServerShooterStatesImpl(LivingEntity shooter) {
        super(shooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean shoot_needs_ammo() {
        return !(this.shooter instanceof Player player && player.isCreative());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean shoot_consumes_ammo() {
        return !this.livingShooter.cgc$bypassGunFireConsumption();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ShooterStates of(LivingEntity shooter) {
        return new ServerShooterStatesImpl(shooter);
    }
}
