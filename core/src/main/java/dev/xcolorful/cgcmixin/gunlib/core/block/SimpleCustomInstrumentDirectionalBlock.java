package dev.xcolorful.cgcmixin.gunlib.core.block;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.block.CustomInstrumentBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * 可朝向且带自定义乐器声音的方块，默认朝上
 */
@NeedHumanReview
@PureAiGenerated
public class SimpleCustomInstrumentDirectionalBlock extends DirectionalBlock implements CustomInstrumentBlock {
    private final Supplier<Holder<SoundEvent>> instrument;

    @SuppressWarnings("deprecation")
    public SimpleCustomInstrumentDirectionalBlock(Supplier<SoundEvent> instrument, Properties properties) {
        super(properties);
        this.instrument = () -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(instrument.get());
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.UP));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Optional<Holder<SoundEvent>> getNoteBlockSound(Level level, BlockPos noteBlockPos, BlockState noteBlock) {
        return Optional.ofNullable(this.instrument.get());
    }
}
