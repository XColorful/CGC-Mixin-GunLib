package dev.xcolorful.cgcmixin.gunlib.core.api.recipe;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModSounds;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 配方序列化器注册
 */
@NeedHumanReview
@PureAiGenerated(comments = {"使用 CGC IRegistrarFactory 注册；平台侧通过 registerAll 传入 mod event bus"})
public final class GunRecipeSerializers {

    private static final IRegistrar<RecipeSerializer<?>> SERIALIZERS =
            CustomGun.getRegistrarFactory().createRecipeSerializers(ModSounds.LEGACY_NAMESPACE);

    /**
     * 锻造台改变内容 id 的配方
     */
    public static final IRegistryObject<RecipeSerializer<SmithTableTransformTaCZContentIdRecipe>> SMITHING_TRANSFORM_TACZ_CONTENT_ID =
            SERIALIZERS.register("smithing_transform_tacz_content_id", SmithTableTransformTaCZContentIdRecipe.Serializer::new);

    private GunRecipeSerializers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        SERIALIZERS.registerAll(registrarHook);
    }
}
