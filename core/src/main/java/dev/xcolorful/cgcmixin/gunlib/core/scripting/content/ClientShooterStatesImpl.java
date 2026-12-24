package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ClientShootStates;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ShooterStates;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * 客户端射手状态实现（对应上游 {@code ClientShooterStatesImpl}）
 * <p>
 * 通过 CGC 瞄具配件的 {@code _ScopeData}（enableSight / enableScope / scopeZoomScale）与当前倍率档位
 * 推导 IRON_ZOOM / SIGHT / SCOPE。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 无 ClientAttachmentIndex#isSight/isScope，改用 AttachmentData#getScopeData 的 enableSight/enableScope",
        "混合瞄具比较当前 zoom 与 scopeZoomScale 最小值判断是否处于 SIGHT 档"
})
public class ClientShooterStatesImpl extends BaseShooterStatesImpl implements ClientShootStates {

    private final ItemStack gunStack;

    public ClientShooterStatesImpl(LivingEntity shooter, ItemStack gunStack) {
        super(shooter);
        this.gunStack = gunStack;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String get_scope_type() {
        if (this.gunStack == null || this.gunStack.isEmpty()) {
            return SCOPE_TYPE_IRON_ZOOM;
        }
        ItemStack scope = ItemStack.EMPTY;
        if (this.gunStack.getItem() instanceof IGun gunItem) {
            scope = gunItem.getAttachment(this.gunStack, AttachmentCategory.SCOPE);
            if (scope.isEmpty()) {
                scope = gunItem.getBuiltinAttachment(this.gunStack, AttachmentCategory.SCOPE);
            }
        }
        if (scope.isEmpty()) {
            return SCOPE_TYPE_IRON_ZOOM;
        }
        AttachmentInfo info = AttachmentInfo.of(scope).orElse(null);
        if (info == null) {
            return SCOPE_TYPE_IRON_ZOOM;
        }
        var scopeData = info.index().getAttachmentData().getScopeData();
        if (scopeData == null) {
            return SCOPE_TYPE_IRON_ZOOM;
        }
        boolean sight = scopeData.getEnableSight();
        boolean realScope = scopeData.getEnableScope();
        if (sight && realScope) {
            float[] zooms = scopeData.getScopeZoomScale();
            if (zooms == null || zooms.length == 0) {
                return SCOPE_TYPE_IRON_ZOOM;
            }
            int zoomIndex = 0;
            IAttachment attachment = info.attachmentItem();
            if (attachment != null) {
                zoomIndex = Math.floorMod(attachment.getZoomNumber(info.attachmentStack()), zooms.length);
            }
            float minZoom = Float.MAX_VALUE;
            for (float zoom : zooms) {
                minZoom = Math.min(minZoom, zoom);
            }
            return zooms[zoomIndex] == minZoom ? SCOPE_TYPE_SIGHT : SCOPE_TYPE_SCOPE;
        }
        if (sight) {
            return SCOPE_TYPE_SIGHT;
        }
        if (realScope) {
            return SCOPE_TYPE_SCOPE;
        }
        return SCOPE_TYPE_IRON_ZOOM;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ShooterStates of(LivingEntity shooter, ItemStack gunStack) {
        return new ClientShooterStatesImpl(shooter, gunStack);
    }
}
