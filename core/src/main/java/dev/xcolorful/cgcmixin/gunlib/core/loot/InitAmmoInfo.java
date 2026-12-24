package dev.xcolorful.cgcmixin.gunlib.core.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunContentType;
import dev.xcolorful.cgcmixin.gunlib.core.api.loot.GunLootFunctions;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * 设置弹药 id
 */
@NeedHumanReview
@PureAiGenerated
public class InitAmmoInfo extends LootItemConditionalFunction {
    private final ResourceLocation ammoLocation;

    public InitAmmoInfo(LootItemCondition[] conditions, ResourceLocation ammoLocation) {
        super(conditions);
        this.ammoLocation = ammoLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initAmmoInfo(ResourceLocation ammoLocation) {
        return simpleBuilder(conditions -> new InitAmmoInfo(conditions, ammoLocation));
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAmmoId() {
        return this.ammoLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (IAmmoGetter.fromItemStack(stack) != null) {
            GunContentType.AMMO.setId(stack, this.ammoLocation);
        }
        return stack;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public LootItemFunctionType getType() {
        return GunLootFunctions.INIT_AMMO_INFO.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer extends LootItemConditionalFunction.Serializer<InitAmmoInfo> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, InitAmmoInfo instance, JsonSerializationContext serializationContext) {
            super.serialize(json, instance, serializationContext);
            json.addProperty("ammo_id", instance.ammoLocation.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public InitAmmoInfo deserialize(JsonObject json, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            String ammoLocationStr = GsonHelper.getAsString(json, "ammo_id");
            var ammoLocation = ResourceLocation.tryParse(ammoLocationStr);
            if (ammoLocation == null) {
                throw new JsonParseException("Invalid resource location: " + ammoLocationStr);
            }
            return new InitAmmoInfo(conditions, ammoLocation);
        }
    }
}
