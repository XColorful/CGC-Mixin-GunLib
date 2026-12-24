package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.GunInfo;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.Gunsmith;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ServerBatteryExtension;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ServerShootStates;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.SyncedData;
import dev.xcolorful.cgcmixin.gunlib.core.api.energy.GunBattery;
import dev.xcolorful.cgcmixin.gunlib.core.feature.durability.DurabilitySystem;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.ServerShooterStatesImpl;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.luaj.vm2.LuaValue;

/**
 * v2 逻辑脚本扩展对象（对应上游 {@code GunsmithLibLogicScriptExtension}）
 * <p>
 * 在公共扩展基础上提供服务端能力：能量读写、效果与粒子、过热音效、动画状态转移、
 * 武器 / 配件卸载抛弃与耐久消耗入口（F26 接入 F04 DurabilitySystem）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "get_root_gun_id / get_root_gun_api 在 CGC 尚无子母弹发射上下文（LauncherContext）时回退当前枪械",
        "unload_all_ammo 复用 IGun#unloadAmmo；unload_all_attachments 遍历 AttachmentCategory 并通过 removeAttachment 卸载",
        "damage_weapon / damage_attachment 接入 F04 DurabilitySystem；无射手 / 非服务端 / 非法槽位返回 0"
})
@SuppressWarnings("unused")
public class GunsmithLibLogicScriptExtension extends GunsmithLibCommonScriptExtension implements ServerBatteryExtension {

    private final AbstractGunScriptAPIExtension api;

    public GunsmithLibLogicScriptExtension(AbstractGunScriptAPIExtension api) {
        super(api);
        this.api = api;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String get_root_gun_id() {
        return this.get_gun_id();
    }

    @NeedHumanReview
    @PureAiGenerated
    public Object get_root_gun_api() {
        return this.api;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public @Nullable ServerShootStates shooter_states() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        return shooter != null ? new ServerShooterStatesImpl(shooter) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public SyncedData synced_data() {
        return this.createSyncedData(false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void unload_all_ammo() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        ItemStack stack = this.v1.gunsmithlib$getCurrentItem();
        IGun gun = this.v1.gunsmithlib$getGunItemInterface();
        if (shooter == null || stack == null || stack.isEmpty() || gun == null || shooter.level().isClientSide) {
            return;
        }
        gun.unloadAmmo(shooter, stack);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void unload_all_attachments() {
        LivingEntity living = this.v1.gunsmithlib$getShooter().orElse(null);
        ItemStack stack = this.v1.gunsmithlib$getCurrentItem();
        IGun gun = this.v1.gunsmithlib$getGunItemInterface();
        if (stack == null || stack.isEmpty() || gun == null || (living != null && living.level().isClientSide)) {
            return;
        }
        Player player = living instanceof Player p ? p : null;
        for (AttachmentCategory category : AttachmentCategory.values()) {
            if (category == AttachmentCategory.NONE) {
                continue;
            }
            ItemStack attachment = gun.getAttachment(stack, category);
            if (attachment.isEmpty()) {
                continue;
            }
            gun.removeAttachment(stack, category);
            if (player != null) {
                if (!player.getInventory().add(attachment)) {
                    player.drop(attachment, true);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void discard_weapon() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter instanceof Player player && player.isCreative()) {
            return;
        }
        ItemStack stack = this.v1.gunsmithlib$getCurrentItem();
        if (stack != null && stack.getCount() > 0) {
            stack.shrink(1);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vector3d get_shooter_position() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null) {
            return new Vector3d();
        }
        return toJoml(shooter.position());
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vector3d get_muzzle_position() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null) {
            return new Vector3d();
        }
        return toJoml(Gunsmith.getProximityMuzzlePos(shooter));
    }

    @NeedHumanReview
    @PureAiGenerated
    public Vector3d get_front_vector() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null) {
            return new Vector3d();
        }
        return toJoml(shooter.getLookAngle());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vector3d toJoml(Vec3 vec) {
        return new Vector3d(vec.x, vec.y, vec.z);
    }

    // -------- 复用 v1 逻辑 --------

    @NeedHumanReview
    @PureAiGenerated
    public void play_overheat_sound() {
        this.api.gunsmith_playOverheatSound();
    }

    @NeedHumanReview
    @PureAiGenerated
    public void trigger_animation_state_transition(String input) {
        this.api.gunsmith_triggerAnimationStateTransition(input);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void add_potion_effect(LuaValue effect) {
        this.api.gunsmith_addEffect(effect);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void add_potion_effect_to(LivingEntity target, LuaValue effect) {
        this.api.gunsmith_addEffectTo(target, effect);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void spawn_particle(Vector3d position, LuaValue[] effect) {
        this.api.gunsmith_spawnParticle(position, effect);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int damage_weapon(int amount) {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null || shooter.level().isClientSide) {
            return 0;
        }
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        if (item == null || item.isEmpty()) {
            return 0;
        }
        return DurabilitySystem.damageGun(item, amount, shooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int damage_attachment(String slot, int amount) {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null || shooter.level().isClientSide || amount <= 0) {
            return 0;
        }
        GunInfo gun = this.gunInfo().orElse(null);
        if (gun == null) {
            return 0;
        }
        AttachmentCategory category = AttachmentCategory.fromString(slot);
        if (category == null || category == AttachmentCategory.NONE) {
            CgcmGunLib.LOGGER.warn("damage_attachment failed: unknown attachment slot {}", slot);
            return 0;
        }
        return DurabilitySystem.damageAttachment(gun, category, amount, shooter);
    }

    // -------- 服务端电池 --------

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void set_energy_stored(long value) {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        if (item != null && !item.isEmpty()) {
            GunBattery.setEnergyStored(item, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long extract_energy(long wantedAmount, boolean simulate) {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return item != null && !item.isEmpty() ? GunBattery.extractEnergy(item, wantedAmount, simulate) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long receive_energy(long givenAmount, boolean simulate) {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return item != null && !item.isEmpty() ? GunBattery.receiveEnergy(item, givenAmount, simulate) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long privileged_extract_energy(long wantedAmount, boolean simulate) {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return item != null && !item.isEmpty()
                ? GunBattery.privilegedExtractEnergy(item, wantedAmount, simulate) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public long privileged_receive_energy(long givenAmount, boolean simulate) {
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return item != null && !item.isEmpty()
                ? GunBattery.privilegedReceiveEnergy(item, givenAmount, simulate) : 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected java.util.Optional<GunInfo> gunInfo() {
        return super.gunInfo();
    }
}
