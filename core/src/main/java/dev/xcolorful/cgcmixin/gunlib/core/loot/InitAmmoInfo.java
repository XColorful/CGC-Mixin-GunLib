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
    private final ResourceLocation ammoId;

    public InitAmmoInfo(LootItemCondition[] conditions, ResourceLocation ammoId) {
        super(conditions);
        this.ammoId = ammoId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initAmmoInfo(ResourceLocation ammoId) {
        return simpleBuilder(conditions -> new InitAmmoInfo(conditions, ammoId));
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAmmoId() {
        return this.ammoId;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (IAmmoGetter.fromItemStack(stack) != null) {
            GunContentType.AMMO.setId(stack, this.ammoId);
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
            json.addProperty("ammo_id", instance.ammoId.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public InitAmmoInfo deserialize(JsonObject json, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            String ammoIdStr = GsonHelper.getAsString(json, "ammo_id");
            ResourceLocation ammoId = ResourceLocation.tryParse(ammoIdStr);
            if (ammoId == null) {
                throw new JsonParseException("Invalid resource location: " + ammoIdStr);
            }
            return new InitAmmoInfo(conditions, ammoId);
        }
    }
}
