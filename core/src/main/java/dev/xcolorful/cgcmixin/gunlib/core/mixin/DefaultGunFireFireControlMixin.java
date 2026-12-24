package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.firecontrol.FireControlBehavior;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.gun.attack.IGunAttackRuntime;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.gun.attack._DefaultGunFire;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Supplier;

/**
 * F12 火控弹丸创建钩子：在 CGC 完成 {@code doBulletSpread} 之后、加入世界之前执行目标搜索与制导初始化
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "重定向 _DefaultGunFire#doGunFire 内唯一一次 level.addFreshEntity 调用（对应上游 InternalBulletCreateEvent）",
        "仅在服务端执行；使用 doGunFire 的参数直接拿到射手与 GunData，不依赖主手物品查询",
        "未做运行时验证：重定向参数顺序与 CGC 内部实现耦合，升级 CGC 版本时需核对 _DefaultGunFire 字节码"
})
@Mixin(value = _DefaultGunFire.class, remap = false)
public abstract class DefaultGunFireFireControlMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "doGunFire",
            at = @At(
                    value = "INVOKE",
                    remap = true,
                    target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private static boolean cgcm$onGunProjectileCreated(Level level,
                                                       Entity entity,
                                                       IGunAttackRuntime.GunFirePropertyCache propertyCache,
                                                       IGun iGun,
                                                       ItemStack gunItem,
                                                       ILivingShooter iLivingShooter,
                                                       LivingEntity livingShooter,
                                                       Supplier<Float> pitchSupplier,
                                                       Supplier<Float> yawSupplier,
                                                       GunData gunData) {
        if (entity instanceof GunProjectile projectile && !level.isClientSide && livingShooter != null) {
            FireControlBehavior.onBulletCreate(livingShooter, gunData, projectile);
        }
        return level.addFreshEntity(entity);
    }
}
