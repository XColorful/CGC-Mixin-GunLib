package dev.xcolorful.cgcmixin.gunlib.client.feature.overheat;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.feature.overheat.OverheatFeedbackSystem;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * F21 过热视听反馈客户端部分：开启了 {@code enable_overheat_feedback} 的枪械在过热锁定期间，
 * 每 2 tick 在近似枪口位置生成 {@code ParticleTypes.POOF} 烟雾
 * <p>
 * 对应上游 GunsmithLib {@code OverheatFeedback#onLivingTick}；CGC 侧以客户端 tick 遍历
 * 当前客户端世界可见实体，复现每个持枪实体的独立 tick 判定。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "对应上游 OverheatFeedback#onLivingTick：仅在客户端计算，(gameTime + entity.hashCode()) % 2 == 0 时生成烟雾",
        "烟雾位置复用 Gunsmith.getProximityMuzzlePos(shooter)（与上游等价，不含客户端 bob 补偿）",
        "CGC 没有 Forge LivingTickEvent 的逐实体客户端钩子，改用 PREPARE_CLIENT_TICK_EVENT 遍历 entitiesForRendering",
        "未做运行时验证：烟雾生成频率、位置与多人同步表现待游戏内测试"
})
public final class OverheatFeedbackClient implements IEventHandler {

    private static final int UPDATE_INTERVAL = 2;
    private static final OverheatFeedbackClient INSTANCE = new OverheatFeedbackClient();
    private static boolean registered;

    private OverheatFeedbackClient() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ICustomEventRegister register = CustomGun.getEventRegister();
        register.register(INSTANCE, EventType.PREPARE_CLIENT_TICK_EVENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return CgcmGunLib.MOD_ID + ":overheat_feedback_client";
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.PREPARE_CLIENT_TICK_EVENT) {
            onClientTick();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        long gameTime = level.getGameTime();
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            ItemStack gunItem = living.getMainHandItem();
            if (gunItem.isEmpty()) {
                continue;
            }
            GunInfo gunInfo = Gunsmith.getGunInfo(gunItem).orElse(null);
            if (!OverheatFeedbackSystem.isEnabled(gunInfo)) {
                continue;
            }
            if (!gunInfo.gunItem().hasOverheatLock(gunItem)) {
                continue;
            }
            if ((gameTime + living.hashCode()) % UPDATE_INTERVAL != 0) {
                continue;
            }
            spawnCooldownSmoke(level, living);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void spawnCooldownSmoke(ClientLevel level, LivingEntity shooter) {
        Vec3 muzzle = Gunsmith.getProximityMuzzlePos(shooter);
        level.addParticle(ParticleTypes.POOF,
                muzzle.x(), muzzle.y(), muzzle.z(),
                0.0D, 0.25D, 0.0D);
    }
}
