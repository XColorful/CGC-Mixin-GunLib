package dev.xcolorful.cgcmixin.gunlib.core.api.block;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * 可作为音符盒自定义乐器的方块
 * <p>
 * 跨平台接口：平台侧（如 Forge 的 NoteBlock 回调适配）在音符盒发声时查询该接口，
 * 返回自定义声音覆盖默认乐器声音。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"供平台层音符盒发声逻辑调用的跨平台乐器声音接口"})
public interface CustomInstrumentBlock {

    @NeedHumanReview
    @PureAiGenerated
    Optional<Holder<SoundEvent>> getNoteBlockSound(Level level, BlockPos noteBlockPos, BlockState noteBlock);
}
