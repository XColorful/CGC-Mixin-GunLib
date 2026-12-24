package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.ShieldData;
import dev.xcolorful.cgcmixin.gunlib.core.feature.shield.ShieldBehavior;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 斧头破盾时把冷却加到主手枪盾而非空的 useItem 上（无法被斧头破盾的枪盾保持原版 useItem）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinPlayer#disableShield：修改 Player#disableShield 读取的 getUseItem() 返回值",
        "未做运行时验证：@Redirect 注入点与重映射后的调用点需实测"
})
@Mixin(Player.class)
public abstract class PlayerShieldMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "disableShield",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getUseItem()Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private static ItemStack cgcm$gunShieldDisableCooldownTarget(Player self) {
        ItemStack weapon = self.getMainHandItem();
        ShieldData used = ShieldBehavior.getUsedShieldForBlockingVanillaDamage(self, weapon);
        if (used != null && used.canBeDisabledByAxes()) {
            return weapon;
        }
        return self.getUseItem();
    }
}
