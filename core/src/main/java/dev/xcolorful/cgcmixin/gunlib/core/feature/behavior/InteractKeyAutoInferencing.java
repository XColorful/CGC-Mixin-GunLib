package dev.xcolorful.cgcmixin.gunlib.core.feature.behavior;

import dev.xcolorful.cgcmixin.gunlib.core.config.GunLibConfig;
import dev.xcolorful.cgcmixin.gunlib.core.mixin.StairBlockAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.lang.reflect.Modifier;

/**
 * 对应上游 GunsmithLib {@code InteractKeyAutoInferencing}：按方块 {@code use}、实体 {@code interact}、
 * {@code Mob.mobInteract} 是否被重写推断交互键可交互范围。
 */
@dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
@dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated(comments = {
        "楼梯方块委托其模型方块类判断，与上游 StairBlockAccessor 行为一致",
        "方法名在运行时通过基类签名解析，不硬编码 SRG / Mojang 方法名"
})
public final class InteractKeyAutoInferencing {

    private static final InheritanceChecker<Block> BLOCK_INHERITANCE_CHECKER = InheritanceChecker.create(
            Block.class,
            InteractionResult.class,
            Modifier::isPublic,
            BlockState.class, Level.class, BlockPos.class, Player.class, InteractionHand.class, BlockHitResult.class);

    private static final InheritanceChecker<Entity> ENTITY_INHERITANCE_CHECKER = InheritanceChecker.create(
            Entity.class,
            InteractionResult.class,
            Modifier::isPublic,
            Player.class, InteractionHand.class);

    private static final InheritanceChecker<Mob> MOB_INHERITANCE_CHECKER = InheritanceChecker.create(
            Mob.class,
            InteractionResult.class,
            Modifier::isProtected,
            Player.class, InteractionHand.class);

    private InteractKeyAutoInferencing() {
    }

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    public static boolean inferenceCanInteractBlock(BlockState state) {
        if (!GunLibConfig.isInteractKeyInferencingEnabled()) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof StairBlock && block instanceof StairBlockAccessor stair) {
            Block modelBlock = stair.cgcm$getModelBlock();
            return modelBlock != null && BLOCK_INHERITANCE_CHECKER.isInherited(modelBlock.getClass());
        }
        return BLOCK_INHERITANCE_CHECKER.isInherited(block.getClass());
    }

    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview
    @dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated
    public static boolean inferenceCanInteractEntity(Entity entity) {
        if (!GunLibConfig.isInteractKeyInferencingEnabled()) {
            return false;
        }
        if (entity instanceof Mob mob) {
            return MOB_INHERITANCE_CHECKER.isInherited(mob.getClass());
        }
        return ENTITY_INHERITANCE_CHECKER.isInherited(entity.getClass());
    }
}
