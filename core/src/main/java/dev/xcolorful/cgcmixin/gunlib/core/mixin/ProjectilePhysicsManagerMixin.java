package dev.xcolorful.cgcmixin.gunlib.core.mixin;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.feature.raytrace.RaytraceControlSystem;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.projectile.physics.ProjectilePhysicsManager;
import dev.xcolorful.customgun.core.util.RayTraceUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.BiFunction;
import java.util.function.Predicate;

/**
 * 在 CGC 弹丸方块射线检测处按当前枪射物扩展数据生成方块过滤谓词
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ProjectilePhysicsManager.class, remap = false)
public abstract class ProjectilePhysicsManagerMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "physicTick",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/util/RayTraceUtils$BlockTrace;rayTraceBlocksWithFilter(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Ljava/util/function/BiFunction;Ljava/util/function/BiFunction;Ljava/util/function/Predicate;)Lnet/minecraft/world/phys/BlockHitResult;"
            )
    )
    private static BlockHitResult cgcm$rayTraceBlocksWithFilter(
            BlockGetter level,
            Vec3 from,
            Vec3 to,
            BiFunction<BlockState, BlockPos, VoxelShape> blockShapeFactory,
            BiFunction<FluidState, BlockPos, VoxelShape> fluidShapeFactory,
            Predicate<BlockState> ignorePredicate,
            IProjectileProcessRuntime.TickContext tickContext,
            IGunProjectile iGunProjectile,
            Entity gunProjectile
    ) {
        Predicate<BlockState> merged = RaytraceControlSystem.makePredicate(iGunProjectile, gunProjectile, ignorePredicate);
        return RayTraceUtils.BlockTrace.rayTraceBlocksWithFilter(level, from, to, blockShapeFactory, fluidShapeFactory, merged);
    }
}
