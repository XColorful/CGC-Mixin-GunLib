package dev.xcolorful.cgcmixin.gunlib.core.feature.ricochet;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.RicochetData;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 内置方块材质弹性表
 */
@NeedHumanReview
@PureAiGenerated
public final class BuiltinMaterialBounciness {

    private static final TagKey<Block> GOLD_STORAGE_BLOCKS = TagKey.create(
            Registries.BLOCK, Objects.requireNonNull(ResourceLocation.tryParse("forge:storage_blocks/gold")));
    private static final Map<SoundType, Float> SOUND_TYPE_BOUNCINESS = new HashMap<>();

    static {
        SOUND_TYPE_BOUNCINESS.put(SoundType.POWDER_SNOW, 0.0F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.SLIME_BLOCK, 0.0F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.HONEY_BLOCK, 0.0F);

        SOUND_TYPE_BOUNCINESS.put(SoundType.SAND, 0.05F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.SOUL_SAND, 0.05F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.SOUL_SOIL, 0.05F);

        SOUND_TYPE_BOUNCINESS.put(SoundType.WOOL, 0.1F);

        SOUND_TYPE_BOUNCINESS.put(SoundType.GRASS, 0.125F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.GRAVEL, 0.125F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.WET_GRASS, 0.125F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.ROOTED_DIRT, 0.125F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.WART_BLOCK, 0.125F);

        SOUND_TYPE_BOUNCINESS.put(SoundType.WOOD, 0.25F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.BAMBOO_WOOD, 0.25F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.CHERRY_WOOD, 0.25F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.NETHER_WOOD, 0.25F);

        SOUND_TYPE_BOUNCINESS.put(SoundType.COPPER, 0.75F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.METAL, 0.8F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.ANVIL, 0.8F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.ANCIENT_DEBRIS, 0.9F);
        SOUND_TYPE_BOUNCINESS.put(SoundType.NETHERITE_BLOCK, 0.95F);
    }

    private BuiltinMaterialBounciness() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getMaterialBounciness(Level level, BlockHitResult hitResult) {
        BlockState state = level.getBlockState(hitResult.getBlockPos());
        if (state.is(GOLD_STORAGE_BLOCKS)) {
            return 0.6F;
        }
        Float bySound = SOUND_TYPE_BOUNCINESS.get(state.getSoundType());
        return bySound != null ? bySound : RicochetData.DEFAULT_MATERIAL_BOUNCINESS;
    }
}
