package dev.xcolorful.cgcmixin.gunlib.client.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ClientShootStates;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.AbstractCommonScriptingExtension;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.GunsmithLibCommonScriptExtension;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.ClientShooterStatesImpl;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.luaj.vm2.LuaTable;

/**
 * v2 客户端动画状态机脚本扩展对象（对应上游 {@code GunsmithLibAnimationStateMachineScriptExtension}）
 * <p>
 * 追加本地化、逻辑脚本参数、客户端射手状态与变体切换前枪械信息查询入口。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "客户端专属：依赖 net.minecraft.client.resources.language.I18n；仅由客户端 mixin 加载",
        "CGC 客户端动画上下文未暴露变体切换前枪械信息，previous_* 方法暂以 has=false / -1 / 抛错表示不可用（待 F27 状态机接入）",
        "HUD 绘制 / 世界投影（gui_graphics / gui_graphics_in_world / world_pos_to_screen_pos）不在 F25 范围，留给 F27"
})
@SuppressWarnings("unused")
public class GunsmithLibAnimationScriptExtension extends GunsmithLibCommonScriptExtension {

    public GunsmithLibAnimationScriptExtension(AbstractCommonScriptingExtension host) {
        super(host);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean has_previous_gun_id() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String get_previous_gun_id() {
        throw new IllegalStateException("get_previous_gun_id is unavailable: CGC client animation context does not expose previous gun info");
    }

    @NeedHumanReview
    @PureAiGenerated
    public int get_previous_ammo_amount() {
        return -1;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean get_previous_has_bullet_in_barrel() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int get_previous_total_ammo_amount() {
        return -1;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LuaTable logic_script_params() {
        return this.v1.gunsmithlib$getScriptParams();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ClientShootStates shooter_states() {
        LivingEntity shooter = this.v1.gunsmithlib$getShooter().orElse(null);
        if (shooter == null) {
            return null;
        }
        ItemStack item = this.v1.gunsmithlib$getCurrentItem();
        return new ClientShooterStatesImpl(shooter, item);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ClientShootStates client_shoot_states() {
        return this.shooter_states();
    }

    @NeedHumanReview
    @PureAiGenerated
    public String translate(String langKey, Object... args) {
        if (langKey == null) {
            return "";
        }
        if (args == null || args.length == 0) {
            return I18n.get(langKey);
        }
        return I18n.get(langKey, args);
    }
}
