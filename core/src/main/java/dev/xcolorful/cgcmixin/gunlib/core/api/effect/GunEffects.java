package dev.xcolorful.cgcmixin.gunlib.core.api.effect;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.attribute.GunAttributes;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModSounds;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * GunsmithLib 状态效果注册（沿用 {@code gunsmithlib} 命名空间）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "通过 CGC IRegistrarFactory.create 注册到原版状态效果注册表，平台侧传入 mod event bus",
        "crossfire：BENEFICIAL / LIGHT_GRAY，使用与上游相同的 UUID 与 MULTIPLY_TOTAL bullet_damage 修饰器"
})
public final class GunEffects {

    public static final IRegistrar<MobEffect> EFFECTS = CustomGun.getRegistrarFactory()
            .create(ModSounds.LEGACY_NAMESPACE, BuiltInRegistries.MOB_EFFECT);

    /**
     * 交叉火力（射击伤害提升），注册名 {@code gunsmithlib:crossfire}
     */
    public static final IRegistryObject<MobEffect> GUN_DAMAGE = EFFECTS.register("crossfire",
            () -> new AttackDamageMobEffect(MobEffectCategory.BENEFICIAL, 0xFFC0C0C0,
                    GunLibConfig::getCrossfireBuffPower)
                    .addAttributeModifier(GunAttributes.BULLET_DAMAGE.get(),
                            "57de873d-44fe-4d65-b1e7-371143916e9e",
                            0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL));

    private GunEffects() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        EFFECTS.registerAll(registrarHook);
    }
}
