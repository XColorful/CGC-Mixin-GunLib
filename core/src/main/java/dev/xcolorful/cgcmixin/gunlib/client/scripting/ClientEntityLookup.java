package dev.xcolorful.cgcmixin.gunlib.client.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * 客户端按 UUID 查找已渲染实体（仅在客户端运行时加载）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"仅由 EntityLookup 在 level.isClientSide 分支调用；专用服务端不会加载本类"})
public final class ClientEntityLookup {

    private ClientEntityLookup() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity find(Level level, UUID uuid) {
        if (!(level instanceof ClientLevel clientLevel)) {
            return null;
        }
        for (Entity entity : clientLevel.entitiesForRendering()) {
            if (entity != null && uuid.equals(entity.getUUID())) {
                return entity;
            }
        }
        return null;
    }
}
