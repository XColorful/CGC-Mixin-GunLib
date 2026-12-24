package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.DurabilityData;
import dev.xcolorful.cgcmixin.gunlib.core.feature.durability.DurabilitySystem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 耐久耗尽时按 {@code durability} 配置阻止物品销毁或变换为另一 CGC 内容物品
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "变换目标走 CGC IGun#setGunLocation / IAttachment#setAttachmentLocation 与 GunContentType#initDefaultFireMode，不直接改 NBT",
        "与上游一致：breaks_on_durability_exhausted=false 时把 damage 夹到上限并保留物品；transform 优先于 breaks"
})
@Mixin(ItemStack.class)
public abstract class ItemStackDurabilityMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "hurt", at = @At("RETURN"), cancellable = true)
    private void cgcm$handleDurabilityExhausted(int amount, RandomSource random, @Nullable ServerPlayer player,
                                                CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) {
            return;
        }
        ItemStack self = (ItemStack) (Object) this;
        if (!DurabilitySystem.hasDurabilityCapability(self)) {
            return;
        }
        DurabilityData data = DurabilitySystem.of(self);
        if (data == null) {
            return;
        }
        var transformToLocation = data.getTransformToOnDurabilityExhausted();
        if (transformToLocation != null) {
            boolean transformed = DurabilitySystem.transformOnExhausted(self, transformToLocation);
            if (transformed) {
                cir.setReturnValue(false);
                return;
            }
        }
        if (!data.breaksOnDurabilityExhausted()) {
            int maxDamage = self.getMaxDamage();
            if (self.getDamageValue() > maxDamage) {
                self.setDamageValue(maxDamage);
            }
            cir.setReturnValue(false);
        }
    }
}
