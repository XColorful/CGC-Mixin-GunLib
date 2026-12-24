package dev.xcolorful.cgcmixin.gunlib.core.init.registry;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.item.ParticleTextureBlockItem;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/**
 * 内容物品注册（沿用 {@code gunsmithlib} 命名空间以兼容上游资源 / 数据包）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"使用 CGC IRegistrarFactory 注册；平台侧通过 registerAll 传入 mod event bus"})
public final class ModItems {

    public static final IRegistrar<Item> ITEMS =
            CustomGun.getRegistrarFactory().createItems(ModSounds.LEGACY_NAMESPACE);

    public static final IRegistryObject<BlockItem> GUN_STEEL_BLOCK = ITEMS.register("gun_steel_block",
            () -> new ParticleTextureBlockItem(ModBlocks.GUN_STEEL_BLOCK, new Item.Properties()));
    public static final IRegistryObject<BlockItem> GIGA_AMMO_BLOCK = ITEMS.register("giga_ammo_block",
            () -> new ParticleTextureBlockItem(ModBlocks.GIGA_AMMO_BLOCK, new Item.Properties()));

    private ModItems() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        ITEMS.registerAll(registrarHook);
    }
}
