package dev.xcolorful.cgcmixin.gunlib.core.entity;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

/**
 * 测距标记实体（F14）。
 * <p>
 * 同时承担两种用途：
 * <ul>
 *     <li>服务端 {@code Rangefinder#clip} 的临时实体射线检测载体（不加入世界，见 {@code RangefinderSupport}）</li>
 *     <li>弹道计算机测距成功后在世界命中点生成的同步标记，客户端由 {@code RangefinderMarkerRenderer} 绘制准星，约 5 秒后消失</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 RangefinderMarker，但上游仅用于射线检测且不加入世界；本实现额外支持加入世界同步显示测距结果",
        "LIFETIME_TICKS 到期后仅在服务端 discard，客户端由实体移除包清理；不保存到存档（noSave）"
})
public class RangefinderMarker extends Projectile {

    public static final int LIFETIME_TICKS = 100;

    public RangefinderMarker(EntityType<? extends RangefinderMarker> entityType, Level level) {
        super(entityType, level);
    }

    public RangefinderMarker(Level level) {
        this(ModEntities.RANGEFINDER_MARKER.get(), level);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected void defineSynchedData() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount >= LIFETIME_TICKS) {
            this.discard();
        }
    }
}
