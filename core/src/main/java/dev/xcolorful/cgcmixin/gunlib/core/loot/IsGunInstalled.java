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
    private final ResourceLocation gunLocation;

    public IsGunInstalled(ResourceLocation gunLocation) {
        this.gunLocation = gunLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Builder isGunInstalled(ResourceLocation gunLocation) {
        return new Builder().gunLocation(gunLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getGunLocation() {
        return this.gunLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean test(LootContext context) {
        return ResourceApi.getGunIndexInstance(this.gunLocation) != null;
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
        private ResourceLocation gunLocation;

        @NeedHumanReview
        @PureAiGenerated
        public Builder gunLocation(ResourceLocation gunLocation) {
            this.gunLocation = gunLocation;
            return this;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsGunInstalled build() {
            return new IsGunInstalled(this.gunLocation);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<IsGunInstalled> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, IsGunInstalled instance, JsonSerializationContext serializationContext) {
            json.addProperty("gun_id", instance.gunLocation.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsGunInstalled deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            String gunLocationStr = GsonHelper.getAsString(json, "gun_id");
            var gunLocation = ResourceLocation.tryParse(gunLocationStr);
            if (gunLocation == null) {
                throw new JsonParseException("Invalid resource location: " + gunLocationStr);
            }
            return new IsGunInstalled(gunLocation);
        }
    }
}
