package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.GunReloadFeedEvent;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptEventBridge;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.AmmoFeedType;
import dev.xcolorful.customgun.core.gun.action._DefaultGunAction;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 装弹供弹入口发布可取消的 {@link GunReloadFeedEvent.Pre} 与 {@link GunReloadFeedEvent.Post}
 * <p>
 * 对应上游 {@code ReloadProcedureMixin} / {@code GsHooks#onReloadFeed}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC ShooterReloadFeedEvent 在供弹完成后触发且不可取消，因此改为注入 _defaultReloadFeed HEAD",
        "取消 Pre 会取消整个 _defaultReloadFeed（包含上膛、CGC 原 ShooterReloadFeedEvent 与客户端同步包），属于与上游返回 0 的近似语义",
        "INVENTORY 背包直读供弹与上游一致不发布事件"
})
@Mixin(value = _DefaultGunAction.class, remap = false)
public abstract class ReloadFeedScriptingMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_defaultReloadFeed", at = @At("HEAD"), cancellable = true)
    private static void cgcm$postGunReloadFeedEvent(GunData gunData, IGun iGun, ItemStack gunItem,
                                                    ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                    boolean isTactical, CallbackInfo ci) {
        if (livingShooter == null || livingShooter.level().isClientSide()) {
            return;
        }
        if (gunData == null || gunData.getReloadData() == null) {
            return;
        }
        AmmoFeedType feedType = gunData.getReloadData().getAmmoFeedType();
        if (feedType == AmmoFeedType.INVENTORY) {
            return;
        }
        GunInfo gunInfo = Gunsmith.getGunInfo(gunItem).orElse(null);
        if (gunInfo == null) {
            return;
        }
        Level level = livingShooter.level();
        boolean willLoadBarrel = !isTactical;
        GunReloadFeedEvent.Pre pre = new GunReloadFeedEvent.Pre(livingShooter, gunInfo, willLoadBarrel);
        boolean canceled = ScriptEventBridge.postGunReloadFeedPre(pre, level);
        if (canceled) {
            ci.cancel();
            return;
        }
        ScriptEventBridge.postGunReloadFeedPost(new GunReloadFeedEvent.Post(livingShooter, gunInfo, willLoadBarrel), level);
    }
}
