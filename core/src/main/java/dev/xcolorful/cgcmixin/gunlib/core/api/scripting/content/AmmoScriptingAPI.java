package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AmmoInfo;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import dev.xcolorful.customgun.core.resource.instance.data.AmmoIndexInstance;
import net.minecraft.resources.ResourceLocation;
import org.luaj.vm2.LuaTable;

/**
 * 弹药脚本 API（对应上游 {@code AmmoScriptingAPI}；F26 基础容器）
 * <p>
 * 提供枪械 API、弹药 ID / index、脚本参数与射手状态入口。
 * CGC 当前 AmmoIndexInstance 未公开脚本参数字段，{@code script_params} 由调用方传入（缺省为空表），
 * 完整弹药脚本字段解析留给 F26。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "F25 仅提供基础容器与别名，不实现对弹药 data 中 script/script_param 的解析",
        "AmmoIndexInstance 在 CGC 中无 getScriptParams，F26 补齐弹药脚本加载后由宿主传入"
})
@SuppressWarnings("unused")
public final class AmmoScriptingAPI {

    private final GunScriptApi gun;
    private final AmmoInfo ammoInfo;
    private final LuaTable scriptParams;

    public AmmoScriptingAPI(GunScriptApi gun, AmmoInfo ammoInfo, LuaTable scriptParams) {
        this.gun = gun;
        this.ammoInfo = ammoInfo;
        this.scriptParams = scriptParams != null ? scriptParams : new LuaTable();
    }

    @NeedHumanReview
    @PureAiGenerated
    public GunScriptApi gun() {
        return this.gun;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LuaTable script_params() {
        return this.scriptParams;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation ammo_id() {
        return this.ammoInfo.ammoId();
    }

    @NeedHumanReview
    @PureAiGenerated
    public AmmoIndexInstance ammo_index() {
        return this.ammoInfo.index();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ShooterStates shooter_states() {
        return ShooterStates.of(this.gun.getLivingShooter());
    }

    @NeedHumanReview
    @PureAiGenerated
    public GunScriptApi getGunApi() {
        return this.gun;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LuaTable getScriptParams() {
        return this.scriptParams;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getAmmoId() {
        return this.ammo_id();
    }

    @NeedHumanReview
    @PureAiGenerated
    public AmmoIndexInstance getAmmoIndex() {
        return this.ammo_index();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ShooterStates getShooterStates() {
        return this.shooter_states();
    }
}
