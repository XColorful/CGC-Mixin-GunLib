package dev.xcolorful.cgcmixin.gunlib.core.feature.behavior;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * 对应上游 GunsmithLib {@code SpecialHurtable}：为实体类型标签 {@code gunsmithlib:use_special_hurt}
 * 中的 {@code Mob} 提供绕过类自身重写方法的受伤入口。
 */
@dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
@dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated(comments = {
        "由 LivingEntitySpecialHurtMixin 与 MobSpecialHurtMixin 实现，EntityUtilsSpecialHurtMixin 在 CGC 命中 / 近战 / 爆炸伤害入口调用",
        "调用异常的类型会被加入 UNSUPPORTED_TYPES 并记录 warn 日志，后续回退普通受伤调用"
})
public interface SpecialHurtable {

    Set<EntityType<?>> UNSUPPORTED_TYPES = Collections.synchronizedSet(new LinkedHashSet<>());

    TagKey<EntityType<?>> USE_SPECIAL_HURT = TagKey.create(Registries.ENTITY_TYPE,
            Objects.requireNonNull(ResourceLocation.tryParse("gunsmithlib:use_special_hurt")));

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated(comments = {"异常时记录不支持的类型并输出 warn 日志，与上游一致"})
    default void cgcm$addUnsupportedTypeForSpecialHurt(EntityType<?> type, Throwable cause) {
        UNSUPPORTED_TYPES.add(type);
        CgcmGunLib.LOGGER.warn("Tag {} is unsupported on entity type {} because of {}",
                USE_SPECIAL_HURT.location(), BuiltInRegistries.ENTITY_TYPE.getKey(type),
                cause.getClass().getSimpleName(), cause);
    }

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    boolean cgcm$usingSpecialHurt();

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    void cgcm$beginSpecialHurt();

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    void cgcm$endSpecialHurt();

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    HurtFunction1 getSpecialHurtFunction1();

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    HurtFunction2 getSpecialHurtFunction2();

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    FloatConsumer getSpecialSetHealthFunction();

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    @FunctionalInterface
    interface HurtFunction1 {

        @NeedHumanReview
        @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
        boolean invoke(DamageSource source, float amount);
    }

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    @FunctionalInterface
    interface HurtFunction2 {

        @NeedHumanReview
        @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
        void invoke(DamageSource source, float amount);
    }

    @NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    @FunctionalInterface
    interface FloatConsumer {

        @NeedHumanReview
        @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
        void accept(float value);
    }
}
