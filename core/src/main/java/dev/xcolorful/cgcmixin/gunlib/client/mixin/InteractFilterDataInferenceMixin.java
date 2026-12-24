package dev.xcolorful.cgcmixin.gunlib.client.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.cgcmixin.gunlib.core.feature.behavior.InteractKeyAutoInferencing;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.config.sync.InteractFilterData;
import dev.xcolorful.customgun.core.api.resource.data.tag.InteractKeyType;
import dev.xcolorful.customgun.core.util.EntityUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * F31 {@code interact_key_inferencing}：为 CGC 交互键过滤器在默认结果之后追加方法重写推断回退。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 TacInteractKeyAutoInferenceMixin（TaCZ InteractKeyConfigRead#canInteractBlock/Entity）",
        "仅在未命中显式名单过滤、黑名单标签、白名单标签且落到 DEFAULT_RESULT=false 时使用推断结果，避免覆盖用户的显式黑名单"
})
@Mixin(value = InteractFilterData.class, remap = false)
public abstract class InteractFilterDataInferenceMixin {

    @Shadow
    private static volatile Map<ResourceLocation, Boolean> BLOCK_FILTER;

    @Shadow
    private static volatile Map<ResourceLocation, Boolean> ENTITY_FILTER;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "canInteract(Lnet/minecraft/world/level/block/state/BlockState;)Z", at = @At("RETURN"), cancellable = true)
    private static void cgcm$inferBlockInteractable(BlockState blockState, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !GunLibConfig.isInteractKeyInferencingEnabled()) {
            return;
        }
        var blockLocation = CustomGun.getMcRegistry().getBlockRl(blockState.getBlock());
        if (blockLocation != null && BLOCK_FILTER.get(blockLocation) != null) {
            return;
        }
        if (blockState.is(InteractKeyType.BLOCK.getBlacklist())) {
            return;
        }
        if (InteractKeyAutoInferencing.inferenceCanInteractBlock(blockState)) {
            cir.setReturnValue(true);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "canInteract(Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"), cancellable = true)
    private static void cgcm$inferEntityInteractable(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !GunLibConfig.isInteractKeyInferencingEnabled()) {
            return;
        }
        var entityLocation = CustomGun.getMcRegistry().getEntityTypeRl(entity.getType());
        if (entityLocation != null && ENTITY_FILTER.get(entityLocation) != null) {
            return;
        }
        if (EntityUtils.is(entity, InteractKeyType.ENTITY.getBlacklist())) {
            return;
        }
        if (InteractKeyAutoInferencing.inferenceCanInteractEntity(entity)) {
            cir.setReturnValue(true);
        }
    }
}
