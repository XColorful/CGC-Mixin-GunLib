package dev.xcolorful.cgcmixin.gunlib.core.entity;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.LaserInstance;
import dev.xcolorful.cgcmixin.gunlib.core.init.registry.ModEntities;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F10 客户端激光渲染载体实体（对应上游 GunsmithLib {@code MagicLaser}）
 * <p>
 * 由客户端 {@code MagicLaserUtils} 创建于本地世界中、不随服务端同步；渲染期间挂在
 * {@link LaserInstance} 上提供起点 / 终点 / 随机滚转与寿命，服务端 tick 会自我移除。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "沿用上游设计：客户端本地临时实体，不写入存档（noSave），不参与服务端逻辑",
        "未做运行时验证：实体渲染与客户端本地创建的交互行为待游戏内测试"
})
public class MagicLaser extends Projectile {

    private @Nullable LaserInstance instance;

    public MagicLaser(Level level) {
        this(ModEntities.MAGIC_LASER.get(), level);
    }

    public MagicLaser(EntityType<? extends MagicLaser> entityType, Level level) {
        super(entityType, level);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void beginRendering(LaserInstance instance) {
        this.instance = instance;
        this.setPos(instance.startPos.x, instance.startPos.y, instance.startPos.z);
        this.lookAt(Anchor.FEET, this.getHitLocation());
    }

    @NeedHumanReview
    @PureAiGenerated
    public void endRendering() {
        this.instance = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vec3 getHitLocation() {
        return this.instance == null ? Vec3.ZERO : this.instance.hitLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getRoll() {
        return this.instance == null ? 0.0F : this.instance.roll;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getLength() {
        return this.instance == null ? 0.0F : this.instance.length;
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getLocalSpawnTime() {
        return this.instance == null ? 0L : this.instance.localSpawnTime;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected void defineSynchedData() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable LivingEntity getShooter() {
        if (this.instance == null) {
            return null;
        }
        return this.instance.getShooter()
                .map(entity -> entity instanceof LivingEntity living ? living : null)
                .orElse(null);
    }
}
