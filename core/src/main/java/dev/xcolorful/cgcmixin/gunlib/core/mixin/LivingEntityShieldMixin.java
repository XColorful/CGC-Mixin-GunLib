package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.shield.ShieldBehavior;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让持有枪盾的玩家在 {@code isBlocking} / {@code isDamageSourceBlocked} 中等价于举盾
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinLivingEntity 的枪盾注入：isBlocking 用视线方向测试，isDamageSourceBlocked 按伤害来源方向重算；持枪且未触发枪盾时返回 false",
        "BYPASSES_SHIELD 伤害类型直接交回原版逻辑（原版返回 false）；与上游一致，穿透箭（pierce）在枪盾角度满足时仍可格挡"
})
@Mixin(LivingEntity.class)
public abstract class LivingEntityShieldMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "isDamageSourceBlocked", at = @At("HEAD"), cancellable = true)
    private void cgcm$gunShieldDamageSourceBlocked(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (source.is(DamageTypeTags.BYPASSES_SHIELD)) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        ItemStack weapon = self.getMainHandItem();
        Vec3 sourcePos = ShieldBehavior.getBetterSourcePosition(source);
        if (sourcePos != null && ShieldBehavior.canBlockVanillaDamage(self, sourcePos, weapon)) {
            cir.setReturnValue(true);
        } else if (IGunGetter.fromItemStack(weapon) != null) {
            cir.setReturnValue(false);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "isBlocking", at = @At("HEAD"), cancellable = true)
    private void cgcm$gunShieldBlocking(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        Vec3 testSourcePos = self.getEyePosition().add(self.getLookAngle());
        if (ShieldBehavior.canBlockVanillaDamage(self, testSourcePos, self.getMainHandItem())) {
            cir.setReturnValue(true);
        }
    }
}
