package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.gunsmith.AmmoInfo;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import dev.xcolorful.customgun.core.resource.instance.data.AmmoIndexInstance;
import net.minecraft.resources.ResourceLocation;
import org.luaj.vm2.LuaTable;

/**
 * 弹药脚本 API（对应上游 {@code AmmoScriptingAPI}）
 * <p>
 * 提供枪械 API、弹药 ID / index、脚本参数与射手状态入口。
 * 弹药 {@code script} / {@code script_param} 由 F26 {@code GunsmithLibSharedDataExtension} 解析，
 * 宿主通过 {@code script_params} 传入烘焙后的参数表。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "F25 提供基础容器，F26 接入扩展解析后的脚本参数与脚本调用",
        "shooter_states 在无射手上下文（如无主实体）时返回 null"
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
        return this.ammoInfo.ammoLocation();
    }

    @NeedHumanReview
    @PureAiGenerated
    public AmmoIndexInstance ammo_index() {
        return this.ammoInfo.index();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ShooterStates shooter_states() {
        var shooter = this.gun.getLivingShooter();
        return shooter != null ? ShooterStates.of(shooter) : null;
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

    @NeedHumanReview
    @PureAiGenerated
    public AmmoInfo getAmmoInfo() {
        return this.ammoInfo;
    }
}
