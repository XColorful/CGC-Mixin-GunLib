package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * 跨端按 UUID 查找实体（对应上游 {@code ClientProxy.getEntityByUuid}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"服务端走 ServerLevel#getEntity；客户端先查玩家，再由客户端专用辅助类遍历 entitiesForRendering"})
public final class EntityLookup {

    private EntityLookup() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity find(Level level, UUID uuid) {
        if (level == null || uuid == null) {
            return null;
        }
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getEntity(uuid);
        }
        Player player = level.getPlayerByUUID(uuid);
        if (player != null) {
            return player;
        }
        if (level.isClientSide) {
            return dev.xcolorful.cgcmixin.gunlib.client.scripting.ClientEntityLookup.find(level, uuid);
        }
        return null;
    }
}
