package dev.xcolorful.cgcmixin.gunlib.core.init.registry;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.block.SimpleCustomInstrumentBlock;
import dev.xcolorful.cgcmixin.gunlib.core.block.SimpleCustomInstrumentDirectionalBlock;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * 内容方块注册（沿用 {@code gunsmithlib} 命名空间以兼容上游资源 / 数据包）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"使用 CGC IRegistrarFactory 注册；平台侧通过 registerAll 传入 mod event bus"})
public final class ModBlocks {

    public static final IRegistrar<Block> BLOCKS =
            CustomGun.getRegistrarFactory().createBlocks(ModSounds.LEGACY_NAMESPACE);

    public static final IRegistryObject<Block> GUN_STEEL_BLOCK = BLOCKS.register("gun_steel_block",
            () -> new SimpleCustomInstrumentBlock(ModSounds.GUN_STEEL_BLOCK_INSTRUMENT,
                    BlockBehaviour.Properties.of()
                            .strength(5.0F, 6.0F)
                            .requiresCorrectToolForDrops()
                            .mapColor(MapColor.METAL)
                            .sound(SoundType.NETHERITE_BLOCK)
                            .instrument(NoteBlockInstrument.IRON_XYLOPHONE)));

    public static final IRegistryObject<Block> GIGA_AMMO_BLOCK = BLOCKS.register("giga_ammo_block",
            () -> new SimpleCustomInstrumentDirectionalBlock(ModSounds.GIGA_AMMO_BLOCK_INSTRUMENT,
                    BlockBehaviour.Properties.of()
                            .strength(3.0F, 6.0F)
                            .requiresCorrectToolForDrops()
                            .mapColor(MapColor.COLOR_ORANGE)
                            .sound(SoundType.COPPER)));

    private ModBlocks() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        BLOCKS.registerAll(registrarHook);
    }
}
