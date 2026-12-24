package dev.xcolorful.cgcmixin.gunlib.core.api.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunContentType;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * 锻造台改变内容 ID 的配方（对应 GunsmithLib {@code smithing_transform_tacz_content_id}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"配方 JSON 字段：template / base / addition / tacz_content_type / result_id；序列化器 ID 保留上游名"})
public class SmithTableTransformTaCZContentIdRecipe extends SmithingTransformRecipe {
    private final Ingredient templateIngredient;
    private final Ingredient baseIngredient;
    private final Ingredient additionIngredient;
    private final GunContentType contentIdType;
    private final ResourceLocation resultLocation;

    public SmithTableTransformTaCZContentIdRecipe(
            ResourceLocation location,
            Ingredient template,
            Ingredient base,
            Ingredient addition,
            GunContentType contentIdType,
            ResourceLocation resultLocation
    ) {
        super(location, template, base, addition, contentIdType.createWithId(resultLocation));
        this.templateIngredient = template;
        this.baseIngredient = base;
        this.additionIngredient = addition;
        this.contentIdType = contentIdType;
        this.resultLocation = resultLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public RecipeSerializer<?> getSerializer() {
        return GunRecipeSerializers.SMITHING_TRANSFORM_TACZ_CONTENT_ID.get();
    }

    /**
     * 对于转换枪械的配方来说，必须把子弹卸干净才能锻造，或转换前后弹药种类一致且不超过目标枪械总容量
     */
    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean matches(Container container, Level level) {
        if (!super.matches(container, level)) {
            return false;
        }
        GunInfo base = Gunsmith.getGunInfo(container.getItem(1)).orElse(null);
        return base == null || isAmmoFitForTransform(base, level.registryAccess());
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean isAmmoFitForTransform(GunInfo src, RegistryAccess registryAccess) {
        // 待转换武器内没有子弹时，永远可以转换
        if (src.getTotalAmmo() == 0) {
            return true;
        }
        GunInfo dst = Gunsmith.getGunInfo(getResultItem(registryAccess)).orElse(null);
        if (dst == null) {
            return false;
        }
        var srcAmmoLocation = src.index().getGunData().getAmmoLocation();
        var dstAmmoLocation = dst.index().getGunData().getAmmoLocation();
        // 转换前后武器的子弹种类一致，
        // 且待转换武器内的子弹数量小于等于转换后的武器的总弹容量时，才可以转换
        return Objects.equals(srcAmmoLocation, dstAmmoLocation) && src.getTotalAmmo() <= dst.getTotalMagazineSize();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack src = container.getItem(1);
        GunContentType type = GunContentType.of(src).filter(this.contentIdType::equals).orElse(null);
        if (type == null) {
            return src.copy();
        }
        ItemStack dst = src.copy();
        type.setId(dst, this.resultLocation);
        type.initDefaultFireMode(dst, this.resultLocation);
        return dst;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer implements RecipeSerializer<SmithTableTransformTaCZContentIdRecipe> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public SmithTableTransformTaCZContentIdRecipe fromJson(ResourceLocation location, JsonObject data) {
            Ingredient template = Ingredient.fromJson(GsonHelper.getNonNull(data, "template"));
            Ingredient base = Ingredient.fromJson(GsonHelper.getNonNull(data, "base"));
            Ingredient addition = Ingredient.fromJson(GsonHelper.getNonNull(data, "addition"));
            String typeName = GsonHelper.getAsString(data, "tacz_content_type").toUpperCase(Locale.ROOT);
            GunContentType type;
            try {
                type = GunContentType.valueOf(typeName);
            } catch (IllegalArgumentException e) {
                throw new JsonParseException("Invalid tacz_content_type: " + typeName, e);
            }
            String resultIdStr = GsonHelper.getAsString(data, "result_id");
            var resultLocation = Optional
                    .ofNullable(ResourceLocation.tryParse(resultIdStr))
                    .orElseThrow(() -> new JsonParseException("Invalid resource location: " + resultIdStr));
            return new SmithTableTransformTaCZContentIdRecipe(location, template, base, addition, type, resultLocation);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public SmithTableTransformTaCZContentIdRecipe fromNetwork(ResourceLocation location, FriendlyByteBuf buf) {
            Ingredient template = Ingredient.fromNetwork(buf);
            Ingredient base = Ingredient.fromNetwork(buf);
            Ingredient addition = Ingredient.fromNetwork(buf);
            GunContentType type;
            try {
                type = GunContentType.valueOf(buf.readUtf());
            } catch (IllegalArgumentException e) {
                throw new JsonParseException("Invalid tacz_content_type in network recipe: " + location, e);
            }
            var resultLocation = buf.readResourceLocation();
            return new SmithTableTransformTaCZContentIdRecipe(location, template, base, addition, type, resultLocation);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void toNetwork(FriendlyByteBuf buf, SmithTableTransformTaCZContentIdRecipe instance) {
            instance.templateIngredient.toNetwork(buf);
            instance.baseIngredient.toNetwork(buf);
            instance.additionIngredient.toNetwork(buf);
            buf.writeUtf(instance.contentIdType.name());
            buf.writeResourceLocation(instance.resultLocation);
        }
    }
}
