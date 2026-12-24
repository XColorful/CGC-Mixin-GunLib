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
    private final ResourceLocation ammoLocation;

    public IsAmmoInstalled(ResourceLocation ammoLocation) {
        this.ammoLocation = ammoLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Builder isAmmoInstalled(ResourceLocation ammoLocation) {
        return new Builder().ammoLocation(ammoLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAmmoId() {
        return this.ammoLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean test(LootContext context) {
        return ResourceApi.getAmmoIndexInstance(this.ammoLocation) != null;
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
        private ResourceLocation ammoLocation;

        @NeedHumanReview
        @PureAiGenerated
        public Builder ammoLocation(ResourceLocation ammoLocation) {
            this.ammoLocation = ammoLocation;
            return this;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsAmmoInstalled build() {
            return new IsAmmoInstalled(this.ammoLocation);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<IsAmmoInstalled> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, IsAmmoInstalled instance, JsonSerializationContext serializationContext) {
            json.addProperty("ammo_id", instance.ammoLocation.toString());
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public IsAmmoInstalled deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            String ammoLocationStr = GsonHelper.getAsString(json, "ammo_id");
            var ammoLocation = ResourceLocation.tryParse(ammoLocationStr);
            if (ammoLocation == null) {
                throw new JsonParseException("Invalid resource location: " + ammoLocationStr);
            }
            return new IsAmmoInstalled(ammoLocation);
        }
    }
}
