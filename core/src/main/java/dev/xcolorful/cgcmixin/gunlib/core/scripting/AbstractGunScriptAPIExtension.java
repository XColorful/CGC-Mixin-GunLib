package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.CgcmGunLib;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.HitParticleData;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.PotionEffectData;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.GunScriptAPIExtension;
import dev.xcolorful.cgcmixin.gunlib.core.feature.overheat.OverheatFeedbackSystem;
import dev.xcolorful.cgcmixin.gunlib.core.feature.particle.HitParticleSystem;
import dev.xcolorful.cgcmixin.gunlib.core.network.message.shield.S2CMessageGunAnimation;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Vector3d;
import org.luaj.vm2.LuaValue;

import java.util.List;

/**
 * 逻辑机电脚本扩展的内部实现骨架：在 {@link AbstractCommonScriptingExtension} 之上实现服务端 v1 API。
 * <p>
 * 对应上游 {@code AbstractGunScriptAPIExtension}。
 */
@NeedHumanReview
@PureAiGenerated
public interface AbstractGunScriptAPIExtension extends AbstractCommonScriptingExtension, GunScriptAPIExtension {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default void gunsmith_playOverheatSound() {
        LivingEntity shooter = this.gunsmithlib$getShooter().orElse(null);
        if (shooter != null) {
            OverheatFeedbackSystem.playCooldownSound(shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default void gunsmith_triggerAnimationStateTransition(String input) {
        LivingEntity shooter = this.gunsmithlib$getShooter().orElse(null);
        if (shooter instanceof ServerPlayer serverPlayer) {
            SendUtils.sendMessageToPlayer(serverPlayer, new S2CMessageGunAnimation(input));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default void gunsmith_addEffect(LuaValue effect) {
        LivingEntity shooter = this.gunsmithlib$getShooter().orElse(null);
        if (shooter != null) {
            this.gunsmith_addEffectTo(shooter, effect);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default void gunsmith_addEffectTo(LivingEntity target, LuaValue effect) {
        if (target == null || effect == null || effect.isnil()) {
            return;
        }
        try {
            List<PotionEffectData> parsed = PotionEffectData.fromJsonArray(ScriptLuaUtil.luaToJsonArray(effect));
            if (parsed.isEmpty()) {
                return;
            }
            LivingEntity shooter = this.gunsmithlib$getShooter().orElse(null);
            parsed.get(0).applyTo(target, shooter);
        } catch (Exception exception) {
            CgcmGunLib.LOGGER.warn("Script add_potion_effect failed to parse effect table", exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default void gunsmith_spawnParticle(Vector3d position, LuaValue[] effect) {
        if (position == null || effect == null || effect.length == 0) {
            return;
        }
        Level level = this.gunsmithlib$getShooter().map(LivingEntity::level).orElse(null);
        if (level == null || level.isClientSide()) {
            return;
        }
        for (LuaValue entry : effect) {
            if (entry == null || entry.isnil()) {
                continue;
            }
            try {
                HitParticleData[] parsed = HitParticleData.fromJsonArray(
                        ScriptLuaUtil.luaToJsonArray(entry), "script.spawn_particle");
                if (parsed != null && parsed.length > 0 && parsed[0] != null) {
                    HitParticleSystem.spawnAt(level, position, parsed[0]);
                }
            } catch (Exception exception) {
                CgcmGunLib.LOGGER.warn("Script spawn_particle failed to parse particle table", exception);
            }
        }
    }
}
