package dev.xcolorful.cgcmixin.gunlib.core.block;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.block.CustomInstrumentBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * 固定自定义乐器声音的普通方块
 */
@NeedHumanReview
@PureAiGenerated
public class SimpleCustomInstrumentBlock extends Block implements CustomInstrumentBlock {
    private final Supplier<Holder<SoundEvent>> instrument;

    @SuppressWarnings("deprecation")
    public SimpleCustomInstrumentBlock(Supplier<SoundEvent> instrument, Properties properties) {
        super(properties);
        this.instrument = () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(instrument.get());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Optional<Holder<SoundEvent>> getNoteBlockSound(Level level, BlockPos noteBlockPos, BlockState noteBlock) {
        return Optional.ofNullable(this.instrument.get());
    }
}
