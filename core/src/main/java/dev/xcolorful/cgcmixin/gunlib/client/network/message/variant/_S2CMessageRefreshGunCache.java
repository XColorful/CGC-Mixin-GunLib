package dev.xcolorful.cgcmixin.gunlib.client.network.message.variant;

import dev.xcolorful.cgcmixin.gunlib.client.feature.variant.GunVariantClientSystem;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.variant.S2CMessageRefreshGunCache;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端处理附近实体枪械 ID / 修饰器缓存刷新
 */
@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageRefreshGunCache {

    private _S2CMessageRefreshGunCache() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReceive(S2CMessageRefreshGunCache message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Entity entity = minecraft.level.getEntity(message.entityId());
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        ItemStack stack = living.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
        if (iGun == null) {
            return;
        }
        iGun.setGunLocation(stack, message.gunLocation());
        ShooterGunModifierManager.postChangeEvent(living, stack);
    }
}
