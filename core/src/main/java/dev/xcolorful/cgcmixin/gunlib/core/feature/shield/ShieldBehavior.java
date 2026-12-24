package dev.xcolorful.cgcmixin.gunlib.core.feature.shield;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.ShieldData;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModSounds;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.S2CMessageGunAnimation;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * F11 枪盾行为：按视角与伤害来源夹角判定格挡，枪械与已安装配件取最大角度
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "角度与条件判定对齐上游 ShieldBehavior：枪械与已安装配件各自判断 condition / disable_shield_when_reloading 后取最大角度",
        "状态判断改用 CGC ShooterProperty#isAiming 与 ReloadState.StateType#isReloading，不再读取 TaCZ IGunOperator",
        "格挡成功播放 gunsmithlib:shield_blocks_bullet 音效并通过 S2C 消息触发客户端枪械动画状态机"
})
public final class ShieldBehavior {

    public static final String ANIMATION_SHIELD_BLOCKS_BULLET = "gunsmithlib:shield_blocks_bullet";
    public static final String ANIMATION_SHIELD_BLOCKS_DAMAGE = "gunsmithlib:shield_blocks_damage";

    private ShieldBehavior() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean canBlockVanillaDamage(LivingEntity user, Vec3 sourcePos, ItemStack weapon) {
        return canBlockDamage(user, sourcePos, weapon, ShieldData::blockVanillaDamageAngle);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean canBlockBulletDamage(LivingEntity user, Vec3 sourcePos, ItemStack weapon) {
        return canBlockDamage(user, sourcePos, weapon, ShieldData::blockBulletDamageAngle);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ShieldData getUsedShieldForBlockingVanillaDamage(LivingEntity user, ItemStack weapon) {
        return getUsedShield(user, weapon, ShieldData::blockVanillaDamageAngle);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ShieldData getUsedShieldForBlockingBulletDamage(LivingEntity user, ItemStack weapon) {
        return getUsedShield(user, weapon, ShieldData::blockBulletDamageAngle);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean canBlockDamage(LivingEntity user, Vec3 sourcePos, ItemStack weapon,
                                          Function<ShieldData, Double> angleField) {
        // 物品冷却时完全不能格挡（与上游一致）
        if (user instanceof Player player && player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())) {
            return false;
        }
        @Nullable ShieldData used = getUsedShield(user, weapon, angleField);
        if (used == null) {
            return false;
        }
        double angle = angleField.apply(used);
        if (angle <= 1.0E-4D) {
            return false;
        }
        return checkAngle(sourcePos.subtract(user.getEyePosition()), user.getLookAngle(), angle);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean checkAngle(Vec3 offset, Vec3 look, double angle) {
        double distance = offset.length();
        if (distance <= 1.0E-3D) {
            return false;
        }
        double cos = offset.dot(look) / distance;
        return cos >= Math.cos(angle);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean testCondition(LivingEntity user, ShieldData data) {
        ShooterProperty property = ILivingShooterGetter.cgc$fromLivingEntity(user).cgc$getShooterProperty();
        boolean isReloading = property.reloadStateType.isReloading();
        boolean isAiming = property.isAiming;
        if (isReloading && data.disableShieldWhenReloading()) {
            return false;
        }
        ShieldData.Condition condition = data.getCondition();
        return condition == ShieldData.Condition.ALWAYS
                || (condition == ShieldData.Condition.WHEN_AIMING) == isAiming;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ShieldData getUsedShield(LivingEntity user, ItemStack weapon,
                                                      Function<ShieldData, Double> angleField) {
        @Nullable GunInfo gun = Gunsmith.getGunInfo(weapon).orElse(null);
        if (gun == null) {
            return null;
        }
        @Nullable ShieldData best = considerShield(user, ShieldData.fromGun(gun), angleField, null);
        for (AttachmentCategory category : AttachmentCategory.values()) {
            if (category == AttachmentCategory.NONE) {
                continue;
            }
            ItemStack attachmentStack = gun.gunItem().getAttachment(gun.gunStack(), category);
            if (attachmentStack.isEmpty()) {
                continue;
            }
            @Nullable AttachmentInfo attachment = Gunsmith.getAttachmentInfo(attachmentStack).orElse(null);
            if (attachment == null) {
                continue;
            }
            best = considerShield(user, ShieldData.fromAttachment(attachment), angleField, best);
        }
        return best;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ShieldData considerShield(LivingEntity user, @Nullable ShieldData candidate,
                                                       Function<ShieldData, Double> angleField,
                                                       @Nullable ShieldData currentBest) {
        if (candidate == null || !testCondition(user, candidate)) {
            return currentBest;
        }
        if (currentBest == null || angleField.apply(candidate) > angleField.apply(currentBest)) {
            return candidate;
        }
        return currentBest;
    }

    /**
     * 与上游一致：优先使用伤害源显式位置，否则取直接实体位置（生物取 75% 身高处）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Vec3 getBetterSourcePosition(DamageSource source) {
        Vec3 override = source.sourcePositionRaw();
        if (override != null) {
            return override;
        }
        Entity direct = source.getDirectEntity();
        if (direct == null) {
            return null;
        }
        if (direct instanceof LivingEntity living) {
            return direct.position().add(0.0D, direct.getBbHeight() * 0.75D, 0.0D);
        }
        return direct.position();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void playBlockSound(LivingEntity victim) {
        victim.level().playSound(null, victim, ModSounds.SHIELD_BLOCKS_BULLET.get(), victim.getSoundSource(),
                1.0F, 1.0F);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void sendBlockAnimation(LivingEntity victim, String animationKey) {
        if (victim instanceof ServerPlayer serverPlayer) {
            SendUtils.sendMessageToPlayer(serverPlayer, new S2CMessageGunAnimation(animationKey));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void debugLog(String kind, LivingEntity victim) {
        CgcmGunLib.LOGGER.debug("[cgcmgunlib-debug] gun shield blocked kind={} entity={}",
                kind, victim.getName().getString());
    }
}
