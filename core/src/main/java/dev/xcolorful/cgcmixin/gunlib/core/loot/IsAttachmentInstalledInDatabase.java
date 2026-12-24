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
    private final ResourceLocation attachmentLocation;

    public IsAttachmentInstalledInDatabase(ResourceLocation attachmentLocation) {
        this.attachmentLocation = attachmentLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Builder isAttachmentInstalledInDatabase(ResourceLocation attachmentLocation) {
        return new Builder().attachmentLocation(attachmentLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAttachmentLocation() {
        return this.attachmentLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean test(LootContext context) {
        return ResourceApi.getAttachmentIndexInstance(this.attachmentLocation) != null;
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
        private ResourceLocation attachmentLocation;

        @NeedHumanReview
        @PureAiGenerated
        public Builder attachmentLocation(ResourceLocation attachmentLocation) {
            this.attachmentLocation = attachmentLocation;
            return this;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsAttachmentInstalledInDatabase build() {
            return new IsAttachmentInstalledInDatabase(this.attachmentLocation);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<IsAttachmentInstalledInDatabase> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, IsAttachmentInstalledInDatabase instance, JsonSerializationContext serializationContext) {
            json.addProperty("attachment_id", instance.attachmentLocation.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsAttachmentInstalledInDatabase deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            String attachmentLocationStr = GsonHelper.getAsString(json, "attachment_id");
            var attachmentLocation = ResourceLocation.tryParse(attachmentLocationStr);
            if (attachmentLocation == null) {
                throw new JsonParseException("Invalid resource location: " + attachmentLocationStr);
            }
            return new IsAttachmentInstalledInDatabase(attachmentLocation);
        }
    }
}
