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
 * 检测某个子弹 id 是否存在（是否有对应的 index）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"使用 CGC ResourceApi.getAmmoIndexInstance 判断弹药是否已安装"})
public class IsAmmoInstalled implements LootItemCondition {
    private final ResourceLocation ammoId;

    public IsAmmoInstalled(ResourceLocation ammoId) {
        this.ammoId = ammoId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Builder isAmmoInstalled(ResourceLocation ammoId) {
        return new Builder().ammoId(ammoId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAmmoId() {
        return this.ammoId;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean test(LootContext context) {
        return ResourceApi.getAmmoIndexInstance(this.ammoId) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public LootItemConditionType getType() {
        return Objects.requireNonNull(GunLootFunctions.IS_AMMO_INSTALLED.get());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Builder implements LootItemCondition.Builder {
        private ResourceLocation ammoId;

        @NeedHumanReview
        @PureAiGenerated
        public Builder ammoId(ResourceLocation ammoId) {
            this.ammoId = ammoId;
            return this;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsAmmoInstalled build() {
            return new IsAmmoInstalled(this.ammoId);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<IsAmmoInstalled> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, IsAmmoInstalled instance, JsonSerializationContext serializationContext) {
            json.addProperty("ammo_id", instance.ammoId.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsAmmoInstalled deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            String ammoIdStr = GsonHelper.getAsString(json, "ammo_id");
            ResourceLocation ammoId = ResourceLocation.tryParse(ammoIdStr);
            if (ammoId == null) {
                throw new JsonParseException("Invalid resource location: " + ammoIdStr);
            }
            return new IsAmmoInstalled(ammoId);
        }
    }
}
