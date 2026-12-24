package dev.xcolorful.cgcmixin.gunlib.core.feature.durability;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.DurabilityData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibExtensions;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunsmithLibSharedDataExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AttachmentInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunContentType;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.gun.GunFireEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterFireEvent;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.resource.data.data.AttachmentData;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * F04 耐久度系统：解析 {@code durability} 扩展并在射击 / 开火时扣减枪械与已安装配件耐久
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "监听 CGC ShooterFireEvent（gunsmithlib:shoot）与 GunFireEvent（gunsmithlib:fire），仅服务端结算",
        "配件耐久保存在枪械 NBT 内的配件标签中，扣减后写回；损坏时调用 IGunAttachmentDataAccess#removeAttachment 移除",
        "未做运行时验证：事件触发时机、耐久条同步与配件写回逻辑待实物测试"
})
public final class DurabilitySystem implements ICustomEventHandler {

    private static final DurabilitySystem INSTANCE = new DurabilitySystem();

    private DurabilitySystem() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, ShooterFireEvent.class);
        register.register(INSTANCE, GunFireEvent.class);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":durability";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (event instanceof ShooterFireEvent shootEvent) {
            if (shootEvent.getLogicalSide().isServer()) {
                builtinDamageGunOrAttachment(shootEvent.getGunItem(), DurabilityData.CASE_SHOOT,
                        shootEvent.getLivingShooter());
            }
        } else if (event instanceof GunFireEvent fireEvent) {
            if (fireEvent.getLogicalSide().isServer()) {
                builtinDamageGunOrAttachment(fireEvent.getGunItem(), DurabilityData.CASE_FIRE,
                        fireEvent.getLivingShooter());
            }
        }
    }

    /**
     * 判断一种物品是否属于可承载耐久度系统的 CGC 内容物品
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasDurabilityCapability(Item item) {
        return item instanceof IGun || item instanceof IAttachment;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasDurabilityCapability(ItemStack stack) {
        return !stack.isEmpty() && hasDurabilityCapability(stack.getItem());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DurabilityData of(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        @Nullable GunInfo gunInfo = Gunsmith.getGunInfo(stack).orElse(null);
        if (gunInfo != null) {
            return of(gunInfo);
        }
        @Nullable AttachmentInfo attachmentInfo = Gunsmith.getAttachmentInfo(stack).orElse(null);
        return attachmentInfo != null ? of(attachmentInfo) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DurabilityData of(GunInfo gun) {
        return of(gun.index().getGunData());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DurabilityData of(AttachmentInfo attachment) {
        return of(attachment.index().getAttachmentData());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DurabilityData of(@Nullable GunData gunData) {
        GunsmithLibSharedDataExtension extension = GunsmithLibExtensions.get(gunData);
        return extension != null ? extension.getDurabilityData() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DurabilityData of(@Nullable AttachmentData attachmentData) {
        GunsmithLibSharedDataExtension extension = GunsmithLibExtensions.get(attachmentData);
        return extension != null ? extension.getDurabilityData() : null;
    }

    /**
     * 耐久耗尽时把 CGC 枪械 / 配件物品变换为另一内容 ID（枪只能变换为枪，配件只能变换为配件）
     *
     * @return 是否执行了变换
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean transformOnExhausted(ItemStack stack, ResourceLocation targetId) {
        if (IGunGetter.fromItemStack(stack) != null) {
            GunContentType.GUN.setId(stack, targetId);
            GunContentType.GUN.initDefaultFireMode(stack, targetId);
            return true;
        }
        if (IAttachmentGetter.fromItemStack(stack) != null) {
            GunContentType.ATTACHMENT.setId(stack, targetId);
            return true;
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int damageGun(ItemStack gunStack, int amount, LivingEntity owner) {        if (amount <= 0 || DurabilitySystem.of(gunStack) == null) {
            return 0;
        }
        int damageBefore = gunStack.getDamageValue();
        gunStack.hurtAndBreak(amount, owner, broken ->
                broken.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        syncInventory(owner);
        return gunStack.isEmpty() ? Math.max(0, amount) : gunStack.getDamageValue() - damageBefore;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int damageAttachment(GunInfo gun, AttachmentCategory slot, int amount, LivingEntity owner) {
        if (amount <= 0) {
            return 0;
        }
        ItemStack attachment = gun.gunItem().getAttachment(gun.gunStack(), slot);
        @Nullable AttachmentInfo attachmentInfo = Gunsmith.getAttachmentInfo(attachment).orElse(null);
        if (attachmentInfo == null || DurabilitySystem.of(attachmentInfo) == null) {
            return 0;
        }
        ResourceLocation locationBefore = attachmentInfo.attachmentId();
        int damageBefore = attachment.getDamageValue();
        int maxDamage = attachment.getMaxDamage();
        attachment.hurtAndBreak(amount, owner, broken ->
                broken.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        boolean broken = attachment.isEmpty();
        int damageAfter = broken ? maxDamage : attachment.getDamageValue();
        int consumed = Math.max(0, damageAfter - damageBefore);

        if (broken) {
            gun.gunItem().removeAttachment(gun.gunStack(), slot);
            ShooterGunModifierManager.postChangeEvent(owner, gun.gunStack());
        } else {
            persistAttachment(gun, slot, attachment);
            @Nullable AttachmentInfo afterInfo = Gunsmith.getAttachmentInfo(attachment).orElse(null);
            ResourceLocation locationAfter = afterInfo != null ? afterInfo.attachmentId() : locationBefore;
            if (!Objects.equals(locationBefore, locationAfter)) {
                ShooterGunModifierManager.postChangeEvent(owner, gun.gunStack());
            }
        }
        syncInventory(owner);
        return consumed;
    }

    /**
     * 将发生变化的配件物品栈写回枪械 NBT；优先走 CGC 安装 API，校验不通过（例如变换后的配件）时直接写入配件数据标签
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void persistAttachment(GunInfo gun, AttachmentCategory slot, ItemStack attachment) {
        if (gun.gunItem().installAttachment(gun.gunStack(), attachment)) {
            return;
        }
        @Nullable CompoundTag customData = attachment.getTag();
        if (customData != null) {
            gun.gunItem().setAttachmentCustomDataTag(gun.gunStack(), slot, customData);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void syncInventory(LivingEntity owner) {
        if (owner instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void builtinDamageGunOrAttachment(ItemStack gunStack, String damageCase,
                                                     @Nullable LivingEntity shooter) {
        if (shooter == null) {
            return;
        }
        @Nullable GunInfo gun = Gunsmith.getGunInfo(gunStack).orElse(null);
        if (gun == null) {
            return;
        }
        builtinDamageGun(gun, damageCase, shooter);
        for (AttachmentCategory slot : AttachmentCategory.values()) {
            if (slot == AttachmentCategory.NONE) {
                continue;
            }
            builtinDamageAttachment(gun, slot, damageCase, shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void builtinDamageGun(GunInfo gun, String damageCase, LivingEntity shooter) {
        @Nullable DurabilityData data = DurabilitySystem.of(gun);
        if (data == null) {
            return;
        }
        int cost = data.getDamageCases().getOrDefault(damageCase, 0);
        if (cost <= 0) {
            return;
        }
        damageGun(gun.gunStack(), cost, shooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void builtinDamageAttachment(GunInfo gun, AttachmentCategory slot, String damageCase,
                                                LivingEntity shooter) {
        ItemStack attachment = gun.gunItem().getAttachment(gun.gunStack(), slot);
        @Nullable AttachmentInfo attachmentInfo = Gunsmith.getAttachmentInfo(attachment).orElse(null);
        if (attachmentInfo == null) {
            return;
        }
        @Nullable DurabilityData data = DurabilitySystem.of(attachmentInfo);
        if (data == null) {
            return;
        }
        int cost = data.getDamageCases().getOrDefault(damageCase, 0);
        if (cost <= 0) {
            return;
        }
        damageAttachment(gun, slot, cost, shooter);
    }
}
