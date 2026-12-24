package dev.xcolorful.cgcmixin.gunlib.core.api.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3d;
import org.luaj.vm2.LuaValue;

/**
 * 逻辑机（服务端）脚本扩展 API（v1）
 * <p>
 * 对应上游 {@code GunScriptAPIExtension}。
 */
@NeedHumanReview
@PureAiGenerated
public interface GunScriptAPIExtension extends CommonScriptingExtension {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    dev.xcolorful.cgcmixin.gunlib.core.scripting.GunsmithLibLogicScriptExtension gunsmithlib_extension();

    @NeedHumanReview
    @PureAiGenerated
    void gunsmith_playOverheatSound();

    @NeedHumanReview
    @PureAiGenerated
    void gunsmith_triggerAnimationStateTransition(String input);

    @NeedHumanReview
    @PureAiGenerated
    void gunsmith_addEffect(LuaValue effect);

    @NeedHumanReview
    @PureAiGenerated
    void gunsmith_addEffectTo(LivingEntity target, LuaValue effect);

    @NeedHumanReview
    @PureAiGenerated
    void gunsmith_spawnParticle(Vector3d position, LuaValue[] effect);
}
