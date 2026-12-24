package dev.xcolorful.cgcmixin.gunlib.core.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunContentType;
import dev.xcolorful.cgcmixin.gunlib.core.api.loot.GunLootFunctions;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * 设置配件 id
 */
@NeedHumanReview
@PureAiGenerated
public class InitAttachmentInfo extends LootItemConditionalFunction {
    private final ResourceLocation attachmentLocation;

    public InitAttachmentInfo(LootItemCondition[] conditions, ResourceLocation attachmentLocation) {
        super(conditions);
        this.attachmentLocation = attachmentLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initAttachmentInfo(ResourceLocation attachmentLocation) {
        return simpleBuilder(conditions -> new InitAttachmentInfo(conditions, attachmentLocation));
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAttachmentLocation() {
        return this.attachmentLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (IAttachmentGetter.fromItemStack(stack) != null) {
            GunContentType.ATTACHMENT.setId(stack, this.attachmentLocation);
        }
        return stack;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public LootItemFunctionType getType() {
        return GunLootFunctions.INIT_ATTACHMENT_INFO.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer extends LootItemConditionalFunction.Serializer<InitAttachmentInfo> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, InitAttachmentInfo instance, JsonSerializationContext serializationContext) {
            super.serialize(json, instance, serializationContext);
            json.addProperty("attachment_id", instance.attachmentLocation.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public InitAttachmentInfo deserialize(JsonObject json, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            String attachmentLocationStr = GsonHelper.getAsString(json, "attachment_id");
            var attachmentLocation = ResourceLocation.tryParse(attachmentLocationStr);
            if (attachmentLocation == null) {
                throw new JsonParseException("Invalid resource location: " + attachmentLocationStr);
            }
            return new InitAttachmentInfo(conditions, attachmentLocation);
        }
    }
}
