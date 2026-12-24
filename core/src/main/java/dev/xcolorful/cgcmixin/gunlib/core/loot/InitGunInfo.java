package dev.xcolorful.cgcmixin.gunlib.core.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunContentType;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.loot.GunLootFunctions;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

/**
 * 设置枪械 id 并初始化枪械 NBT（开火模式、弹药量、热量）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"对应 GunsmithLib InitGunInfo；弹药总量复用 GunInfo.setTotalAmmo，热量重置读取 GunData.getHeatData"})
public class InitGunInfo extends LootItemConditionalFunction {
    private final ResourceLocation gunLocation;
    private final NumberProvider ammo;

    public InitGunInfo(LootItemCondition[] conditions, ResourceLocation gunLocation, NumberProvider ammoCount) {
        super(conditions);
        this.gunLocation = gunLocation;
        this.ammo = ammoCount;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initGunInfo(ResourceLocation gunLocation) {
        return initGunInfo(gunLocation, ConstantValue.exactly(0));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initGunInfo(ResourceLocation gunLocation, NumberProvider ammo) {
        return simpleBuilder(conditions -> new InitGunInfo(conditions, gunLocation, ammo));
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getGunLocation() {
        return this.gunLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public NumberProvider getInitialAmmoCount() {
        return this.ammo;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (IGunGetter.fromItemStack(stack) != null) {
            GunContentType.GUN.setId(stack, this.gunLocation);
        }
        Gunsmith.getGunInfo(stack).ifPresent(gun -> {
            // 初始化开火模式
            gun.setFireMode(gun.index().getGunData().getFireModeTypes()
                    .stream()
                    .findFirst()
                    .orElse(FireModeType.DEFAULT));
            // 填充弹药
            gun.setTotalAmmo(this.ammo.getInt(context));
            // 初始化热量
            if (gun.index().getGunData().getHeatData() != null) {
                gun.iGun().setHeatCount(gun.gunItem(), 0.0F);
            }
        });
        return stack;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public LootItemFunctionType getType() {
        return GunLootFunctions.INIT_GUN_INFO.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static class Serializer extends LootItemConditionalFunction.Serializer<InitGunInfo> {
        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void serialize(JsonObject json, InitGunInfo instance, JsonSerializationContext serializationContext) {
            super.serialize(json, instance, serializationContext);
            json.addProperty("gun_id", instance.gunLocation.toString());
            json.add("ammo", serializationContext.serialize(instance.ammo));
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public InitGunInfo deserialize(JsonObject json, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            String gunLocationStr = GsonHelper.getAsString(json, "gun_id");
            var gunLocation = ResourceLocation.tryParse(gunLocationStr);
            if (gunLocation == null) {
                throw new JsonParseException("Invalid resource location: " + gunLocationStr);
            }
            NumberProvider ammoCount = GsonHelper.getAsObject(
                    json, "ammo", ConstantValue.exactly(0), deserializationContext, NumberProvider.class);
            return new InitGunInfo(conditions, gunLocation, ammoCount);
        }
    }
}
