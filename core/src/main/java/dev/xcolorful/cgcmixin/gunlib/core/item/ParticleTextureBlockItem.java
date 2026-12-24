package dev.xcolorful.cgcmixin.gunlib.core.item;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * 可作为物品粒子纹理回退来源的方块物品
 */
@NeedHumanReview
@PureAiGenerated
public class ParticleTextureBlockItem extends BlockItem {
    public static final Component USAGE_HINT = Component
            .translatable("gunsmithlib.message.particle_block_hint")
            .withStyle(ChatFormatting.DARK_GRAY);

    public ParticleTextureBlockItem(Supplier<? extends Block> block, Properties properties) {
        super(block.get(), properties);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        if (flag.isAdvanced() && !hasLore(stack)) {
            lines.add(USAGE_HINT);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasLore(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(ItemStack.TAG_DISPLAY, Tag.TAG_COMPOUND)) {
            return false;
        }
        return tag.getCompound(ItemStack.TAG_DISPLAY).contains(ItemStack.TAG_LORE, Tag.TAG_LIST);
    }
}
