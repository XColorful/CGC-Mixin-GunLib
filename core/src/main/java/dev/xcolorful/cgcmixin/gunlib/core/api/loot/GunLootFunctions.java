package dev.xcolorful.cgcmixin.gunlib.core.api.loot;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModSounds;
import dev.xcolorful.cgcmixin.gunlib.core.loot.InitAmmoInfo;
import dev.xcolorful.cgcmixin.gunlib.core.loot.InitAttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.loot.InitGunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.loot.IsAmmoInstalled;
import dev.xcolorful.cgcmixin.gunlib.core.loot.IsAttachmentInstalledInDatabase;
import dev.xcolorful.cgcmixin.gunlib.core.loot.IsGunInstalled;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

/**
 * 枪械内容战利品函数与条件注册（对应 GunsmithLib {@code GunLootFunctions}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "使用 CGC IRegistrarFactory 注册到 BuiltInRegistries 的战利品函数 / 条件注册表；",
        "上游注册的配件条件 ID 实际为 gunsmithlib:is_gun_installed_in_database，此处按上游实际 ID 保留"
})
public final class GunLootFunctions {

    private static final IRegistrar<LootItemFunctionType> FUNCTIONS =
            CustomGun.getRegistrarFactory().create(ModSounds.LEGACY_NAMESPACE, BuiltInRegistries.LOOT_FUNCTION_TYPE);
    private static final IRegistrar<LootItemConditionType> CONDITIONS =
            CustomGun.getRegistrarFactory().create(ModSounds.LEGACY_NAMESPACE, BuiltInRegistries.LOOT_CONDITION_TYPE);

    /**
     * 设置枪械 id 并初始化枪械 NBT（内部弹药量，开火模式，热量等）
     */
    public static final IRegistryObject<LootItemFunctionType> INIT_GUN_INFO =
            FUNCTIONS.register("init_gun_info", () -> new LootItemFunctionType(new InitGunInfo.Serializer()));

    /**
     * 设置子弹 id
     */
    public static final IRegistryObject<LootItemFunctionType> INIT_AMMO_INFO =
            FUNCTIONS.register("init_ammo_info", () -> new LootItemFunctionType(new InitAmmoInfo.Serializer()));

    /**
     * 设置配件 id
     */
    public static final IRegistryObject<LootItemFunctionType> INIT_ATTACHMENT_INFO =
            FUNCTIONS.register("init_attachment_info", () -> new LootItemFunctionType(new InitAttachmentInfo.Serializer()));

    /**
     * 检测某个枪械 id 是否存在（是否有对应的 index）
     */
    public static final IRegistryObject<LootItemConditionType> IS_GUN_INSTALLED =
            CONDITIONS.register("is_gun_installed", () -> new LootItemConditionType(new IsGunInstalled.Serializer()));

    /**
     * 检测某个子弹 id 是否存在（是否有对应的 index）
     */
    public static final IRegistryObject<LootItemConditionType> IS_AMMO_INSTALLED =
            CONDITIONS.register("is_ammo_installed", () -> new LootItemConditionType(new IsAmmoInstalled.Serializer()));

    /**
     * 检测某个配件 id 是否存在（是否有对应的 index）
     */
    public static final IRegistryObject<LootItemConditionType> IS_ATTACHMENT_INSTALLED_IN_DATABASE =
            CONDITIONS.register("is_gun_installed_in_database", () -> new LootItemConditionType(new IsAttachmentInstalledInDatabase.Serializer()));

    private GunLootFunctions() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initGunInfo(ResourceLocation gunLocation) {
        return InitGunInfo.initGunInfo(gunLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initGunInfo(ResourceLocation gunLocation, NumberProvider ammo) {
        return InitGunInfo.initGunInfo(gunLocation, ammo);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initAmmoInfo(ResourceLocation ammoLocation) {
        return InitAmmoInfo.initAmmoInfo(ammoLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemConditionalFunction.Builder<?> initAttachmentInfo(ResourceLocation attachmentLocation) {
        return InitAttachmentInfo.initAttachmentInfo(attachmentLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemCondition.Builder isGunInstalled(ResourceLocation gunLocation) {
        return IsGunInstalled.isGunInstalled(gunLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemCondition.Builder isAmmoInstalled(ResourceLocation ammoLocation) {
        return IsAmmoInstalled.isAmmoInstalled(ammoLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LootItemCondition.Builder isAttachmentInstalledInDatabase(ResourceLocation attachmentLocation) {
        return IsAttachmentInstalledInDatabase.isAttachmentInstalledInDatabase(attachmentLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        FUNCTIONS.registerAll(registrarHook);
        CONDITIONS.registerAll(registrarHook);
    }
}
