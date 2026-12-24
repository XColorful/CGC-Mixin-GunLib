package dev.xcolorful.cgcmixin.gunlib.client.feature.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModItems;
import net.minecraft.world.item.ItemStack;

/**
 * CGC 枪械 / 配件 / 弹药物品粒子纹理回退
 * <p>
 * CGC 的枪械 / 配件 / 弹药物品使用 {@code builtin/entity} 模型，粒子图标（{@code getParticleIcon}）
 * 会回退到缺失贴图；这里将其替换为对应的纹理方块物品，供物品破坏粒子取用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应 GunsmithLib ContentItemParticleTextureFixSystem；CGC 枪械 / 弹药 / 配件物品同样使用 builtin/entity 模型导致粒子图标缺失"})
public final class ContentItemParticleTextureFixSystem {

    private ContentItemParticleTextureFixSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ItemStack getParticleStack(ItemStack itemStack) {
        if (Gunsmith.getGunInfo(itemStack).isPresent() || Gunsmith.getAttachmentInfo(itemStack).isPresent()) {
            return ModItems.GUN_STEEL_BLOCK.get().getDefaultInstance();
        } else if (Gunsmith.getAmmoInfo(itemStack).isPresent()) {
            return ModItems.GIGA_AMMO_BLOCK.get().getDefaultInstance();
        } else {
            return itemStack;
        }
    }
}
