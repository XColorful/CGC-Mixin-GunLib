package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 暴露 {@code _TempExplode#createExplosion} 私有静态方法给子弹控制面板
 * <p>
 * 该入口只执行爆炸效果，不调用 {@code discard()}，因此 {@code control_panel().explode()} 不会销毁子弹。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"Mixin 静态 Invoker：接口静态方法带抛错体，由 Mixin 在目标类生成转发"})
@Mixin(value = _TempExplode.class, remap = false)
public interface TempExplodeCreateExplosionInvoker {

    @NeedHumanReview
    @PureAiGenerated
    @Invoker(value = "createExplosion", remap = false)
    static boolean cgcm$invokeCreateExplosion(Entity gunProjectile, Vec3 hitPos, _ExplosionData explosionData) {
        throw new AssertionError();
    }
}
