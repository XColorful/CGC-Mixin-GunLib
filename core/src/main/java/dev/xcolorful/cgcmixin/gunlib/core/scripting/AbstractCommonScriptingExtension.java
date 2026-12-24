package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.CommonScriptingExtension;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IPierceCountModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;

import java.util.Optional;

/**
 * 脚本宿主扩展的内部实现骨架：抽象出双端宿主（逻辑 GunScriptApi / 动画 GunAnimStateContext）
 * 需要提供的数据，并实现 v1 共享 API 的默认逻辑。
 * <p>
 * 对应上游 {@code AbstractCommonScriptingExtension}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "CGC 适配版：以 boolean + 宿主方法替代 Forge LogicalSide，避免 core 引入平台类",
        "异步任务由 ScriptAsyncScheduler 基于 CGC SERVER_TICK_EVENT / CLIENT_TICK_EVENT 调度"
})
public interface AbstractCommonScriptingExtension extends CommonScriptingExtension {

    ItemStack gunsmithlib$getCurrentItem();

    IGun gunsmithlib$getGunItemInterface();

    Optional<LivingEntity> gunsmithlib$getShooter();

    boolean gunsmithlib$isClientSide();

    float gunsmithlib$getPartialTick();

    LuaTable gunsmithlib$getScriptParams();

    default String gunsmith_getGunIdHelper() {
        IGun gun = this.gunsmithlib$getGunItemInterface();
        ItemStack item = this.gunsmithlib$getCurrentItem();
        if (gun == null || item == null || item.isEmpty()) {
            return "";
        }
        return gun.getGunLocation(item).toString();
    }

    @Override
    default String gunsmith_getGunId() {
        return this.gunsmith_getGunIdHelper();
    }

    @Override
    default float gunsmith_getCooldownPercent() {
        ItemStack item = this.gunsmithlib$getCurrentItem();
        LivingEntity shooter = this.gunsmithlib$getShooter().orElse(null);
        if (item == null || item.isEmpty() || !(shooter instanceof Player player)) {
            return 0.0F;
        }
        return player.getCooldowns().getCooldownPercent(item.getItem(), this.gunsmithlib$getPartialTick());
    }

    @Override
    default float gunsmith_getCooldownSeconds() {
        ItemStack item = this.gunsmithlib$getCurrentItem();
        LivingEntity shooter = this.gunsmithlib$getShooter().orElse(null);
        if (item == null || item.isEmpty() || !(shooter instanceof Player player)) {
            return 0.0F;
        }
        ItemCooldowns cooldowns = player.getCooldowns();
        Item cooldownItem = item.getItem();
        return CooldownHelper.getCooldownSeconds(cooldowns, cooldownItem, this.gunsmithlib$getPartialTick());
    }

    @Override
    default double gunsmith_getEstimatedRange() {
        LivingEntity shooter = this.gunsmithlib$getShooter().orElse(null);
        int pierce = 0;
        if (shooter != null) {
            ShooterGunModifierCache cache = ILivingShooterGetter.cgc$fromLivingEntity(shooter).cgc$getGunModifierCache();
            if (cache != null) {
                Integer value = IPierceCountModifier.getValue(cache, AttachmentModifierType.PIERCE_COUNT);
                if (value != null) {
                    pierce = value;
                }
            }
        }
        return this.gunsmith_getEstimatedRange(pierce);
    }

    @Override
    default double gunsmith_getEstimatedRange(int pierce) {
        LivingEntity shooter = this.gunsmithlib$getShooter().orElse(null);
        ItemStack item = this.gunsmithlib$getCurrentItem();
        IGun gun = this.gunsmithlib$getGunItemInterface();
        if (shooter == null || item == null || item.isEmpty() || gun == null) {
            return 0.0D;
        }
        return dev.xcolorful.cgcmixin.gunlib.core.api.util.RangefinderSupport.getEstimatedRange(shooter, item, pierce);
    }

    @Override
    default void gunsmith_asyncRunDelayed(LuaValue callback, int delayTicks, Object... params) {
        String gunLocation = this.gunsmith_getGunId();
        ScriptAsyncScheduler.scheduleDelayed(this, gunLocation, callback, delayTicks, params);
    }

    @Override
    default void gunsmith_asyncRunCycled(LuaValue callback, int period, int count, Object... params) {
        String gunLocation = this.gunsmith_getGunId();
        ScriptAsyncScheduler.scheduleCycled(this, gunLocation, callback, period, count, params);
    }
}
