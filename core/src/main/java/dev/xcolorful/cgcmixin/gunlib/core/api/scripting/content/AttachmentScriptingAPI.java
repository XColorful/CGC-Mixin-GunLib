package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.ItemSyncedDataImpl;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.luaj.vm2.LuaTable;

/**
 * 配件脚本 API（对应上游 {@code AttachmentScriptingAPI}；F26 基础容器）
 * <p>
 * 提供配件 ID / 类型 / index / 物品栈、同步数据与射手状态入口。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 使用 AttachmentCategory 而 TaCZ 使用 AttachmentType，attachment_type() 返回 categoryName",
        "附件 script_params 在 CGC AttachmentIndexInstance 中尚未解析，缺省为空表（F26）",
        "synced_data 写回通过 IGun#setAttachmentCustomDataTag 保存到枪械 NBT"
})
@SuppressWarnings("unused")
public final class AttachmentScriptingAPI {

    private final GunScriptApi gun;
    private final AttachmentCategory category;
    private final AttachmentInfo attachmentInfo;
    private final LuaTable scriptParams;

    public AttachmentScriptingAPI(GunScriptApi gun, AttachmentCategory category,
                                  AttachmentInfo attachmentInfo, LuaTable scriptParams) {
        this.gun = gun;
        this.category = category;
        this.attachmentInfo = attachmentInfo;
        this.scriptParams = scriptParams != null ? scriptParams : new LuaTable();
    }

    @NeedHumanReview
    @PureAiGenerated
    public GunScriptApi gun() {
        return this.gun;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String attachment_type() {
        return this.category != null ? this.category.name() : AttachmentCategory.NONE.name();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ItemStack attachment_stack() {
        return this.attachmentInfo.attachmentStack();
    }

    @NeedHumanReview
    @PureAiGenerated
    public IAttachment attachment_item_interface() {
        return this.attachmentInfo.attachmentItem();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation attachment_id() {
        return this.attachmentInfo.attachmentId();
    }

    @NeedHumanReview
    @PureAiGenerated
    public AttachmentIndexInstance attachment_index() {
        return this.attachmentInfo.index();
    }

    @NeedHumanReview
    @PureAiGenerated
    public LuaTable script_params() {
        return this.scriptParams;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ShooterStates shooter_states() {
        return ShooterStates.of(this.gun.getLivingShooter());
    }

    @NeedHumanReview
    @PureAiGenerated
    public SyncedData synced_data() {
        return new ItemSyncedDataImpl(this.attachmentInfo.attachmentStack(), false, this::updateAttachment);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int damage_attachment(int amount) {
        return 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public GunScriptApi getGunApi() {
        return this.gun;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LuaTable getScriptParams() {
        return this.scriptParams;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getAttachmentType() {
        return this.attachment_type();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ItemStack getAttachmentItemStack() {
        return this.attachment_stack();
    }

    @NeedHumanReview
    @PureAiGenerated
    public IAttachment getIAttachment() {
        return this.attachment_item_interface();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAttachmentId() {
        return this.attachment_id();
    }

    @NeedHumanReview
    @PureAiGenerated
    public AttachmentIndexInstance getAttachmentIndex() {
        return this.attachment_index();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ShooterStates getShooterStates() {
        return this.shooter_states();
    }

    @NeedHumanReview
    @PureAiGenerated
    public SyncedData getSyncedData() {
        return this.synced_data();
    }

    @NeedHumanReview
    @PureAiGenerated
    public int damageAttachment(int amount) {
        return this.damage_attachment(amount);
    }

    @NeedHumanReview
    @PureAiGenerated
    private void updateAttachment(ItemStack attachment) {
        IGun gunItem = this.gun.getIGun();
        ItemStack gunStack = this.gun.getGunItem();
        if (gunItem == null || gunStack == null || gunStack.isEmpty() || this.category == null) {
            return;
        }
        gunItem.setAttachmentCustomDataTag(gunStack, this.category,
                attachment != null && !attachment.isEmpty() ? attachment.getTag() : null);
    }
}
