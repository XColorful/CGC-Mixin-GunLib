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
    private final ResourceLocation attachmentId;

    public InitAttachmentInfo(LootItemCondition[] conditions, ResourceLocation attachmentId) {
        super(conditions);
        this.attachmentId = attachmentId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initAttachmentInfo(ResourceLocation attachmentId) {
        return simpleBuilder(conditions -> new InitAttachmentInfo(conditions, attachmentId));
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAttachmentId() {
        return this.attachmentId;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (IAttachmentGetter.fromItemStack(stack) != null) {
            GunContentType.ATTACHMENT.setId(stack, this.attachmentId);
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
            json.addProperty("attachment_id", instance.attachmentId.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public InitAttachmentInfo deserialize(JsonObject json, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            String attachmentIdStr = GsonHelper.getAsString(json, "attachment_id");
            ResourceLocation attachmentId = ResourceLocation.tryParse(attachmentIdStr);
            if (attachmentId == null) {
                throw new JsonParseException("Invalid resource location: " + attachmentIdStr);
            }
            return new InitAttachmentInfo(conditions, attachmentId);
        }
    }
}
