package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.entity.FireControlProjectileState;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * F12 火控弹丸位置 / 速度同步：对已激活火控 / 制导状态的枪射物把 {@code trackDeltas} 视为 true
 * <p>
 * 对应上游 GunsmithLib {@code MixinChunkMap}。同时避免 F31 {@code ServerEntityTracerTrackingMixin}
 * 因 {@code trackDelta=false} 丢弃这些弹丸的移动 / 传送包，使服务端制导修正能同步到客户端。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "在 ChunkMap#addEntity 重定向 EntityType.trackDeltas()；需保证火控状态在实体加入世界前已由 FireControlBehavior 写入（doGunFire 的 addFreshEntity 重定向先于本调用执行）",
        "对未激活火控的普通弹丸保持 CGC 原有 trackDeltas=false，不改变 F31 曳光稳定行为",
        "未做运行时验证：trackDeltas=true 对枪射物速度包 / 位置包的影响与 F31 交互待实测"
})
@Mixin(ChunkMap.class)
public abstract class ChunkMapHomingTrackDeltaMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "addEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/EntityType;trackDeltas()Z"
            )
    )
    private static boolean cgcm$trackFireControlProjectileDelta(EntityType<?> type, Entity entity) {
        boolean original = type.trackDeltas();
        if (original) {
            return true;
        }
        if (entity instanceof FireControlProjectileState holder) {
            return holder.cgcm$getFireControlData().fireControlActive;
        }
        return false;
    }
}
