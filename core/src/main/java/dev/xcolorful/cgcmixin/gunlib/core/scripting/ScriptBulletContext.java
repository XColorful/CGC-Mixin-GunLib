package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 记录子弹最近一次命中的上下文位置，供脚本 {@code bullet_entity().get_context_position()}
 * 与 {@code control_panel()} 使用（对应上游 {@code MixinBullet#gunsmithlib$hitPos}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"WeakHashMap 按实体弱引用保存，避免子弹实体泄漏；位置在命中事件与爆炸入口更新"})
public final class ScriptBulletContext {

    private static final Map<Entity, Vec3> HIT_POS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private ScriptBulletContext() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setHitPos(Entity bullet, @Nullable Vec3 pos) {
        if (bullet == null || pos == null) {
            return;
        }
        HIT_POS.put(bullet, pos);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Vec3 getHitPos(Entity bullet) {
        if (bullet == null) {
            return null;
        }
        return HIT_POS.get(bullet);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Vec3 getHitPosOrDefault(Entity bullet) {
        Vec3 pos = getHitPos(bullet);
        return pos != null ? pos : bullet.position();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear(Entity bullet) {
        if (bullet != null) {
            HIT_POS.remove(bullet);
        }
    }
}
