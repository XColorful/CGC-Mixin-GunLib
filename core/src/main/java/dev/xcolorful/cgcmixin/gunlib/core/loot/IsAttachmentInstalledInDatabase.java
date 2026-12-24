package dev.xcolorful.cgcmixin.gunlib.core.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.loot.GunLootFunctions;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.Objects;

/**
 * 检测某个配件 id 是否存在（是否有对应的 index）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"使用 CGC ResourceApi.getAttachmentIndexInstance 判断配件是否在数据库中"})
public class IsAttachmentInstalledInDatabase implements LootItemCondition {
    private final ResourceLocation attachmentId;

    public IsAttachmentInstalledInDatabase(ResourceLocation attachmentId) {
        this.attachmentId = attachmentId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Builder isAttachmentInstalledInDatabase(ResourceLocation attachmentId) {
        return new Builder().attachmentId(attachmentId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAttachmentId() {
        return this.attachmentId;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean test(LootContext context) {
        return ResourceApi.getAttachmentIndexInstance(this.attachmentId) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public LootItemConditionType getType() {
        return Objects.requireNonNull(GunLootFunctions.IS_ATTACHMENT_INSTALLED_IN_DATABASE.get());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Builder implements LootItemCondition.Builder {
        private ResourceLocation attachmentId;

        @NeedHumanReview
        @PureAiGenerated
        public Builder attachmentId(ResourceLocation attachmentId) {
            this.attachmentId = attachmentId;
            return this;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsAttachmentInstalledInDatabase build() {
            return new IsAttachmentInstalledInDatabase(this.attachmentId);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<IsAttachmentInstalledInDatabase> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, IsAttachmentInstalledInDatabase instance, JsonSerializationContext serializationContext) {
            json.addProperty("attachment_id", instance.attachmentId.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsAttachmentInstalledInDatabase deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            String attachmentIdStr = GsonHelper.getAsString(json, "attachment_id");
            ResourceLocation attachmentId = ResourceLocation.tryParse(attachmentIdStr);
            if (attachmentId == null) {
                throw new JsonParseException("Invalid resource location: " + attachmentIdStr);
            }
            return new IsAttachmentInstalledInDatabase(attachmentId);
        }
    }
}
