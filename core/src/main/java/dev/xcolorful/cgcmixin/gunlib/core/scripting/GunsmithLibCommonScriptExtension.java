package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.AmmoHitEntityEventLua;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.BatteryExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.BetterAsyncExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.BulletEntityAPI;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.EntityStates;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.LightGetterExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.PotionEffectInstanceView;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.RangefinderExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ServerShootStates;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ShooterStates;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.SyncedDataView;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.TargetSearcherExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.VanillaCooldownExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ClientShootStates;
import dev.xcolorful.cgcmixin.gunlib.core.api.util.TargetSearcher;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.BaseLightGetterExtensionImpl;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.BaseShooterStatesImpl;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.EntityStatesImpl;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.ItemSyncedDataImpl;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.MobEffectInstanceWrapper;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.ServerShooterStatesImpl;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.TargetSearcherExtensionResultImpl;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.GunBattery;
import dev.xcolorful.cgcmixin.gunlib.core.api.event.scripting.AmmoHitEntityEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.luaj.vm2.LuaValue;

import java.util.UUID;

/**
 * v2 公共脚本扩展对象（对应上游 {@code GunsmithLibCommonScriptExtension}）
 * <p>
 * 通过 {@code api:gunsmithlib_extension()} 获取；汇总状态、同步数据、目标搜索、光照、电池、
 * 测距、冷却、异步与子弹实体等 API，并提供 {@code ternary_op} 等工具方法。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "与上游一致把 v1 扩展接口能力包装成短名方法；另提供 TODO 要求的 shooter_states()/entity_states()/light_getter() 等便捷访问器",
        "synced_data 写入后通过 ServerPlayer.inventoryMenu/containerMenu#broadcastChanges 触发客户端刷新，待运行时验证",
        "target_searcher 复用 F12 TargetSearcher；light_getter 移植上游 LightHelper；battery 复用 F10 GunBattery"
})
@SuppressWarnings("unused")
public class GunsmithLibCommonScriptExtension implements
        VanillaCooldownExtension,
        RangefinderExtension,
        TargetSearcherExtension,
        BetterAsyncExtension,
        BatteryExtension,
        BaseLightGetterExtensionImpl {

    protected final AbstractCommonScriptingExtension v1;

    public GunsmithLibCommonScriptExtension(AbstractCommonScriptingExtension v1) {
        this.v1 = v1;
    }

    // -------- 基础 --------

    @NeedHumanReview
    @PureAiGenerated
    public LuaValue ternary_op(boolean condition, LuaValue whenTrue, LuaValue whenFalse) {
        return condition ? whenTrue : whenFalse;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String get_gun_id() {
        return this.v1.gunsmith_getGunId();
    }

    // -------- 状态访问器 --------

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ShooterStates shooter_states() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        return shooter != null ? new BaseShooterStatesImpl(shooter) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable EntityStates entity_states() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        return shooter != null ? EntityStates.of(shooter) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable EntityStates entity_states(Entity entity) {
        return entity != null ? EntityStates.of(entity) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ServerShootStates server_shoot_states() {
        if (this.v1.gunsmithlib$isClientSide()) {
            return null;
        }
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        return shooter != null ? new ServerShooterStatesImpl(shooter) : null;
    }

    /**
     * 客户端由 {@code GunsmithLibAnimationScriptExtension} 覆盖返回客户端射手状态；逻辑脚本恒为 null
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ClientShootStates client_shoot_states() {
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity get_entity_by_uid(String uid) {
        if (uid == null) {
            return null;
        }
        return this.get_entity_by_uuid(UUID.fromString(uid));
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity get_entity_by_uuid(UUID uuid) {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null) {
            return null;
        }
        return EntityLookup.find(shooter.level(), uuid);
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable EntityStates get_entity_state_by_uid(String uid) {
        if (uid == null) {
            return null;
        }
        return this.get_entity_state_by_uuid(UUID.fromString(uid));
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable EntityStates get_entity_state_by_uuid(UUID uuid) {
        Entity entity = this.get_entity_by_uuid(uuid);
        return entity != null ? EntityStates.of(entity) : null;
    }

    // -------- 同步数据 --------

    @NeedHumanReview
    @PureAiGenerated
    public SyncedDataView synced_data() {
        return this.createSyncedData(this.v1.gunsmithlib$isClientSide());
    }

    @NeedHumanReview
    @PureAiGenerated
    protected ItemSyncedDataImpl createSyncedData(boolean readonly) {
        return new ItemSyncedDataImpl(this.v1.gunsmithlib$getCurrentItem(), readonly, stack -> this.notifyItemUpdate());
    }

    @NeedHumanReview
    @PureAiGenerated
    protected void notifyItemUpdate() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
            if (serverPlayer.containerMenu != null && serverPlayer.containerMenu != serverPlayer.inventoryMenu) {
                serverPlayer.containerMenu.broadcastChanges();
            }
        }
    }

    // -------- 子弹 / 控制面板 --------

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable BulletEntityAPI bullet_entity() {
        return this.bullet_entity(ScriptExecutionContext.getBullet());
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable BulletEntityAPI bullet_entity(Entity bullet) {
        return bullet != null ? BulletEntityAPI.of(bullet) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable BulletEntityAPI.ControlPanel control_panel() {
        Entity bullet = ScriptExecutionContext.getBullet();
        if (bullet == null) {
            return null;
        }
        return BulletEntityAPI.of(bullet).control_panel();
    }

    // -------- 药水效果 --------

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable PotionEffectInstanceView potion_effect_instance(MobEffectInstance instance) {
        return instance != null ? new MobEffectInstanceWrapper(instance) : null;
    }

    // -------- 目标搜索 --------

    @NeedHumanReview
    @PureAiGenerated
    public TargetSearcherExtension target_searcher() {
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @Nullable Result search() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        GunInfo gun = this.gunInfo().orElse(null);
        if (shooter == null || gun == null) {
            return null;
        }
        return TargetSearcher.search(shooter, gun, this.v1.gunsmithlib$getPartialTick())
                .map(TargetSearcherExtensionResultImpl::new)
                .orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @Nullable Result search(double range, double angularRadius) {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null) {
            return null;
        }
        return TargetSearcher.search(shooter, range, angularRadius, this.v1.gunsmithlib$getPartialTick())
                .map(TargetSearcherExtensionResultImpl::new)
                .orElse(null);
    }

    // -------- 光照 --------

    @NeedHumanReview
    @PureAiGenerated
    public LightGetterExtension light_getter() {
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public int gunsmithlib$internal$uniGetLight(BlockPos pos, LightHelper.LightType type) {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null) {
            return -1;
        }
        return LightHelper.getLightAt(shooter.level(), pos, type).orElse(-1);
    }

    // -------- 电池 --------

    @NeedHumanReview
    @PureAiGenerated
    public BatteryExtension battery() {
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long get_energy_stored() {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return item != null && !item.isEmpty() ? GunBattery.getEnergyStored(item) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long get_configured_battery_capacity() {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return item != null && !item.isEmpty() ? GunBattery.getConfiguredCapacity(item) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long get_configured_max_energy_input_speed() {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return item != null && !item.isEmpty() ? GunBattery.getConfiguredMaxInputSpeed(item) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long get_configured_max_energy_output_speed() {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return item != null && !item.isEmpty() ? GunBattery.getConfiguredMaxOutputSpeed(item) : 0L;
    }

    // -------- 测距 / 冷却 / 异步 --------

    @NeedHumanReview
    @PureAiGenerated
    public RangefinderExtension rangefinder() {
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public double get_estimated_range() {
        return this.v1.gunsmith_getEstimatedRange();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public double get_estimated_range(int pierce) {
        return this.v1.gunsmith_getEstimatedRange(pierce);
    }

    @NeedHumanReview
    @PureAiGenerated
    public VanillaCooldownExtension vanilla_cooldown() {
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float get_cooldown_seconds() {
        return this.v1.gunsmith_getCooldownSeconds();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public float get_cooldown_percent() {
        return this.v1.gunsmith_getCooldownPercent();
    }

    @NeedHumanReview
    @PureAiGenerated
    public BetterAsyncExtension better_async() {
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void async_run_delayed(LuaValue callback, int delayTicks, Object... params) {
        this.v1.gunsmith_asyncRunDelayed(callback, delayTicks, params);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void async_run_cycled(LuaValue callback, int period, int count, Object... params) {
        this.v1.gunsmith_asyncRunCycled(callback, period, count, params);
    }

    // -------- 命中事件 --------

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable AmmoHitEntityEventLua ammo_hit_entity_event() {
        AmmoHitEntityEvent event = ScriptExecutionContext.getHitEvent();
        return event != null ? new AmmoHitEntityEventLua(event, true) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable AmmoHitEntityEventLua ammo_hit_entity_event(AmmoHitEntityEvent event) {
        return event != null ? new AmmoHitEntityEventLua(event, true) : null;
    }

    // -------- 内部 --------

    @NeedHumanReview
    @PureAiGenerated
    protected java.util.Optional<GunInfo> gunInfo() {
        return Gunsmith.getGunInfo(this.v1.gunsmithlib$getCurrentItem());
    }
}
