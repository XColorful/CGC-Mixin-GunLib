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
 * 检测某个枪械 id 是否存在（是否有对应的 index）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"使用 CGC ResourceApi.getGunIndexInstance 判断枪械是否已安装"})
public class IsGunInstalled implements LootItemCondition {
    private final ResourceLocation gunId;

    public IsGunInstalled(ResourceLocation gunId) {
        this.gunId = gunId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Builder isGunInstalled(ResourceLocation gunId) {
        return new Builder().gunId(gunId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getGunId() {
        return this.gunId;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean test(LootContext context) {
        return ResourceApi.getGunIndexInstance(this.gunId) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public LootItemConditionType getType() {
        return Objects.requireNonNull(GunLootFunctions.IS_GUN_INSTALLED.get());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Builder implements LootItemCondition.Builder {
        private ResourceLocation gunId;

        @NeedHumanReview
        @PureAiGenerated
        public Builder gunId(ResourceLocation gunId) {
            this.gunId = gunId;
            return this;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsGunInstalled build() {
            return new IsGunInstalled(this.gunId);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<IsGunInstalled> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, IsGunInstalled instance, JsonSerializationContext serializationContext) {
            json.addProperty("gun_id", instance.gunId.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsGunInstalled deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            String gunIdStr = GsonHelper.getAsString(json, "gun_id");
            ResourceLocation gunId = ResourceLocation.tryParse(gunIdStr);
            if (gunId == null) {
                throw new JsonParseException("Invalid resource location: " + gunIdStr);
            }
            return new IsGunInstalled(gunId);
        }
    }
}
