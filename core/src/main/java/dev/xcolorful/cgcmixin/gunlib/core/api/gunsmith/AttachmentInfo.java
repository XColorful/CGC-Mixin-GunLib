package dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * 配件物品查询结果
 *
 * @see Gunsmith#getAttachmentInfo(ItemStack)
 */
@NeedHumanReview
@PureAiGenerated
public record AttachmentInfo(
        ItemStack attachmentItem,
        IAttachment iAttachment,
        ResourceLocation attachmentLocation,
        AttachmentIndexInstance index
) {

    @NeedHumanReview
    @PureAiGenerated
    public static Optional<AttachmentInfo> of(ItemStack attachment) {
        return Gunsmith.getAttachmentInfo(attachment);
    }
}
