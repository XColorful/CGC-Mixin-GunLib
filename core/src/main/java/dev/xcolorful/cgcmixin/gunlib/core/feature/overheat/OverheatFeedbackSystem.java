package dev.xcolorful.cgcmixin.gunlib.core.feature.overheat;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F21 过热视听反馈的通用逻辑：{@code enable_overheat_feedback} 判定与服务端冷却音效
 * <p>
 * 对应上游 GunsmithLib {@code OverheatFeedback} 的服务端部分；客户端烟雾见
 * {@code client.feature.overheat.OverheatFeedbackClient}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 OverheatFeedback.tryPlayCooldownSound / playCooldownSound",
        "仅枪械 data 的 gunsmithlib_extension.enable_overheat_feedback 生效，不回退弹药扩展",
        "未做运行时验证：过热锁定瞬间的音效触发与音量/音调待游戏内测试"
})
public final class OverheatFeedbackSystem {

    public static final float SOUND_VOLUME = 1.0F;
    public static final float SOUND_PITCH = 0.8F;

    private OverheatFeedbackSystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnabled(GunInfo gunInfo) {
        return gunInfo != null && GunsmithLibExtensions.enableOverheatFeedback(gunInfo.index().getGunData());
    }

    /**
     * 若该枪械开启过热视听反馈且当前在服务端，则播放冷却音效
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void tryPlayCooldownSound(@Nullable LivingEntity shooter, ItemStack gun) {
        if (shooter == null || shooter.level().isClientSide()) {
            return;
        }
        GunInfo gunInfo = Gunsmith.getGunInfo(gun).orElse(null);
        if (!isEnabled(gunInfo)) {
            return;
        }
        playCooldownSound(shooter);
    }

    /**
     * 在服务端为指定实体播放 {@code SoundEvents.FIRE_EXTINGUISH}（音量 1、音调 0.8）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void playCooldownSound(LivingEntity shooter) {
        if (shooter.level().isClientSide()) {
            return;
        }
        shooter.level().playSound(null,
                shooter.getX(), shooter.getEyeY(), shooter.getZ(),
                SoundEvents.FIRE_EXTINGUISH, shooter.getSoundSource(), SOUND_VOLUME, SOUND_PITCH);
    }
}
