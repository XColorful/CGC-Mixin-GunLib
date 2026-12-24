package dev.xcolorful.cgcmixin.gunlib.core.api.entity;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

import java.util.Objects;

@NeedHumanReview
@PureAiGenerated
public final class SpecialHurtTag {

    public static final TagKey<EntityType<?>> USE_SPECIAL_HURT = TagKey.create(Registries.ENTITY_TYPE,
            Objects.requireNonNull(ResourceLocation.tryParse(CgcmGunLib.MOD_ID_OLD1 + ":use_special_hurt")));

    private SpecialHurtTag() {
    }
}
