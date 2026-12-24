package dev.xcolorful.cgcmixin.gunlib.forge.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.block.CustomInstrumentBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/**
 * 让支持 {@link CustomInstrumentBlock} 的方块在音符盒发声时使用自定义乐器声音
 * <p>
 * Forge 1.20.1 的音符盒只从 {@code NoteBlockInstrument} 取声音，无法按方块覆盖；
 * 平台侧在此重定向 {@code Level.playSeededSound}，按原版上方 / 下方乐器选择逻辑找到自定义乐器方块并替换声音。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"上游使用 kuroutils CustomInstrumentBlock；本仓库不引入额外编译依赖，改为平台层 Mixin 适配"})
@Mixin(NoteBlock.class)
public abstract class NoteBlockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "triggerEvent",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V"
            )
    )
    private static void cgcm$playCustomInstrumentSound(
            Level level, @Nullable Player player, double x, double y, double z,
            Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed) {
        Holder<SoundEvent> resolved = cgcm$resolveCustomSound(level, BlockPos.containing(x, y, z), sound);
        level.playSeededSound(player, x, y, z, resolved, source, volume, pitch, seed);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Holder<SoundEvent> cgcm$resolveCustomSound(Level level, BlockPos noteBlockPos, Holder<SoundEvent> fallback) {
        BlockState above = level.getBlockState(noteBlockPos.above());
        BlockState candidate = null;
        if (above.instrument().worksAboveNoteBlock()) {
            candidate = above;
        } else {
            BlockState below = level.getBlockState(noteBlockPos.below());
            if (!below.instrument().worksAboveNoteBlock()) {
                candidate = below;
            }
        }
        if (candidate != null && candidate.getBlock() instanceof CustomInstrumentBlock customInstrument) {
            Optional<Holder<SoundEvent>> customSound =
                    customInstrument.getNoteBlockSound(level, noteBlockPos, level.getBlockState(noteBlockPos));
            if (customSound.isPresent()) {
                return customSound.get();
            }
        }
        return fallback;
    }
}
