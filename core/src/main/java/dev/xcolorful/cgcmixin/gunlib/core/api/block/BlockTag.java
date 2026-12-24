package dev.xcolorful.cgcmixin.gunlib.core.api.block;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.Objects;

@NeedHumanReview
@PureAiGenerated
public final class BlockTag {

    public static final TagKey<Block> GOLD_STORAGE_BLOCKS = TagKey.create(Registries.BLOCK,
            Objects.requireNonNull(ResourceLocation.tryParse("forge:storage_blocks/gold")));
    public static final ResourceLocation TACZ_BULLET_IGNORE =
            Objects.requireNonNull(ResourceLocation.tryParse("tacz:bullet_ignore"));

    private BlockTag() {
    }
}
