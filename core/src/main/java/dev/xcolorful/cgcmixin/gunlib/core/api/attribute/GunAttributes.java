package dev.xcolorful.cgcmixin.gunlib.core.api.attribute;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModSounds;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

import java.util.List;

/**
 * GunsmithLib 枪械属性注册（沿用 {@code gunsmithlib} 命名空间以兼容上游数据包）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "通过 CGC IRegistrarFactory.create 注册到原版属性注册表，平台侧传入 mod event bus",
        "同步标记与数值范围沿用 GunsmithLib 7.3.0；ammo_capacity 仅在物品上生效"
})
public final class GunAttributes {

    public static final IRegistrar<Attribute> ATTRIBUTES = CustomGun.getRegistrarFactory()
            .create(ModSounds.LEGACY_NAMESPACE, BuiltInRegistries.ATTRIBUTE);

    public static final IRegistryObject<Attribute> BULLET_DAMAGE = ATTRIBUTES.register("bullet_damage",
            () -> create("bullet_damage", 0.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, false, false));
    public static final IRegistryObject<Attribute> ARMOR_PIERCING_RATIO = ATTRIBUTES.register("armor_piercing_ratio",
            () -> create("armor_piercing_ratio", 0.0D, 0.0D, 1.0D, true, false));
    public static final IRegistryObject<Attribute> HEADSHOT_MULTIPLIER = ATTRIBUTES.register("headshot_multiplier",
            () -> create("headshot_multiplier", 1.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, true, false));
    public static final IRegistryObject<Attribute> BULLET_SPEED = ATTRIBUTES.register("bullet_speed",
            () -> create("bullet_speed", 0.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, false, true));
    public static final IRegistryObject<Attribute> HORZ_RECOIL = ATTRIBUTES.register("horz_recoil",
            () -> create("horz_recoil", 1.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, true, true));
    public static final IRegistryObject<Attribute> VERT_RECOIL = ATTRIBUTES.register("vert_recoil",
            () -> create("vert_recoil", 1.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, true, true));
    public static final IRegistryObject<Attribute> RPM = ATTRIBUTES.register("rpm",
            () -> create("rpm", 300.0D, 1.0D, 1200.0D, false, true));
    public static final IRegistryObject<Attribute> AMMO_CAPACITY = ATTRIBUTES.register("ammo_capacity",
            () -> create("ammo_capacity", 30.0D, 0.0D, Integer.MAX_VALUE, false, false));
    public static final IRegistryObject<Attribute> RELOAD_SPEED = ATTRIBUTES.register("reload_speed",
            () -> create("reload_speed", 1.0D, 0.0D, Double.POSITIVE_INFINITY, true, true));
    public static final IRegistryObject<Attribute> AIM_LOCK_RANGE = ATTRIBUTES.register("aim_lock_range",
            () -> create("aim_lock_range", 0.0D, 0.0D, 1024.0D, false, true));
    public static final IRegistryObject<Attribute> AIM_LOCK_ANGLE = ATTRIBUTES.register("aim_lock_angle",
            () -> create("aim_lock_angle", 0.0D, 0.0D, 360.0D, false, true));

    /**
     * 需要挂接到所有生物实体上的属性（{@code ammo_capacity} 只在物品上生效，不挂接）
     */
    public static final List<IRegistryObject<Attribute>> ENTITY_ATTRIBUTES = List.of(
            BULLET_DAMAGE,
            ARMOR_PIERCING_RATIO,
            HEADSHOT_MULTIPLIER,
            BULLET_SPEED,
            HORZ_RECOIL,
            VERT_RECOIL,
            RPM,
            RELOAD_SPEED,
            AIM_LOCK_RANGE,
            AIM_LOCK_ANGLE
    );

    private GunAttributes() {
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Attribute create(String name, double defaultValue, double min, double max,
                                    boolean percentBased, boolean syncable) {
        String descriptionId = "attribute.name." + ModSounds.LEGACY_NAMESPACE + "." + name;
        RangedAttribute attribute = percentBased
                ? new PercentBasedAttribute(descriptionId, defaultValue, min, max)
                : new RangedAttribute(descriptionId, defaultValue, min, max);
        // [1.20.1, 1.21.1) Attribute#setSyncable 仍在属性实例上；高版本改为注册时配置
        if (syncable) {
            attribute.setSyncable(true);
        }
        return attribute;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        ATTRIBUTES.registerAll(registrarHook);
    }
}
