package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.particle.HitParticleSystem;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.explosive.S2CMessageNoParticleExplosion;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * F17 配置了爆炸替换粒子（{@code explosive_particle_alternate}）时替换 CGC 原版爆炸包，
 * 客户端跳过原版爆炸粒子但仍执行音效、击退与方块结算。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 MixinExplodeUtil#hideParticleWhenConfiguredHitParticle；CGC 爆炸包在 _TempExplode#createExplosion 中直接发送",
        "在 createExplosion HEAD 计算结果并存入 ThreadLocal，@Redirect 拦截 ServerGamePacketListenerImpl#send 替换 ClientboundExplodePacket 为 S2CMessageNoParticleExplosion；RETURN 清除",
        "未做运行时验证：需确认 createExplosion 中 send 调用点唯一且返回前总会清除 ThreadLocal"
})
@Mixin(value = _TempExplode.class, remap = false)
public abstract class TempExplodeExplosionParticleMixin {

    @Unique
    private static final ThreadLocal<Boolean> cgcm$hidingExplosionParticles = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "createExplosion", at = @At("HEAD"))
    private static void cgcm$detectHideExplosionParticle(Entity gunProjectile, Vec3 hitPos, _ExplosionData explosionData,
                                                         CallbackInfoReturnable<Boolean> cir) {
        cgcm$hidingExplosionParticles.set(HitParticleSystem.isHidingExplodeParticle(gunProjectile));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "createExplosion", at = @At("RETURN"))
    private static void cgcm$clearHideExplosionParticle(Entity gunProjectile, Vec3 hitPos, _ExplosionData explosionData,
                                                        CallbackInfoReturnable<Boolean> cir) {
        cgcm$hidingExplosionParticles.set(Boolean.FALSE);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "createExplosion",
            at = @At(
                    value = "INVOKE",
                    remap = true,
                    target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"
            )
    )
    private static void cgcm$replaceExplosionPacket(ServerGamePacketListenerImpl connection, Packet<?> packet) {
        if (Boolean.TRUE.equals(cgcm$hidingExplosionParticles.get())
                && packet instanceof ClientboundExplodePacket explode) {
            List<BlockPos> toBlow = List.copyOf(explode.getToBlow());
            SendUtils.sendMessageToPlayer(connection.player, new S2CMessageNoParticleExplosion(
                    explode.getX(), explode.getY(), explode.getZ(), explode.getPower(), toBlow,
                    explode.getKnockbackX(), explode.getKnockbackY(), explode.getKnockbackZ()));
        } else {
            connection.send(packet);
        }
    }
}
