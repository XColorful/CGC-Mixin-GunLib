package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Consumer;

/**
 * F31 {@code improve_tracer_rotation_stability}：丢弃非 trackDelta 枪射物的传送 / 移动同步包。
 * <p>
 * CGC 枪射物客户端按初始状态本地模拟（{@code setShouldReceiveVelocityUpdates(false)}），
 * 服务端 {@code ServerEntity} 的位置修正包会导致曳光弹朝向跳动与榴弹粒子轨迹偏移。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 TracerStartPosFixDisableBulletTrackingMixin：重定向 ServerEntity#sendChanges 中 packet1 的广播（Consumer.accept ordinal = 3）",
        "对 IGunProjectile 且 trackDelta=false 丢弃 ClientboundTeleportEntityPacket（修复曳光倾斜），未安装 taczexpands 时同时丢弃 ClientboundMoveEntityPacket（修复榴弹粒子轨迹）",
        "限制：若其他模组仅在服务端修改枪射物位置 / 速度，客户端不会收到位置修正；与上游一致依赖客户端本地模拟"
})
@Mixin(ServerEntity.class)
public abstract class ServerEntityTracerTrackingMixin {

    @Shadow
    @Final
    private Entity entity;

    @Shadow
    @Final
    private boolean trackDelta;

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "sendChanges",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V",
                    ordinal = 3
            )
    )
    private void cgcm$filterProjectileTrackingPacket(Consumer<Packet<?>> broadcast, Object packet) {
        if (GunLibConfig.isImproveTracerRotationStabilityEnabled()
                && this.entity instanceof IGunProjectile
                && !this.trackDelta) {
            if (packet instanceof ClientboundTeleportEntityPacket) {
                return;
            }
            if (packet instanceof ClientboundMoveEntityPacket
                    && !CustomGun.getMcRegistry().isModLoaded("taczexpands")) {
                return;
            }
        }
        broadcast.accept((Packet<?>) packet);
    }
}
