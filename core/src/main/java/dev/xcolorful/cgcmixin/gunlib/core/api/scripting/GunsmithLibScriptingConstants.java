package dev.xcolorful.cgcmixin.gunlib.core.api.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;

/**
 * GunsmithLib 脚本常量（双端数据逻辑脚本与客户端动画脚本共享）
 * <p>
 * 对应上游 {@code GunsmithLibScriptingConstant} 与 {@code GunsmithLibAnimationConstant}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "版本号对应本模组已实现的上游 GunsmithLib API 表面（7.3.0），并非 CGC Mixin GunLib 自身版本",
        "游戏版本常量固定为当前分支 Minecraft 1.20.1"
})
public final class GunsmithLibScriptingConstants {

    public static final boolean GUNSMITHLIB_INSTALLED = true;

    public static final int GUNSMITHLIB_MAJOR_VERSION = 7;
    public static final int GUNSMITHLIB_MINOR_VERSION = 3;
    public static final int GUNSMITHLIB_PATCH_VERSION = 0;

    public static final int GUNSMITHLIB_GAME_MAJOR_VERSION = 1;
    public static final int GUNSMITHLIB_GAME_MINOR_VERSION = 20;
    public static final int GUNSMITHLIB_GAME_PATCH_VERSION = 1;

    public static final String GUNSMITHLIB_INPUT_COOLDOWN_START = "gunsmithlib:cooldown_start";
    public static final String GUNSMITHLIB_INPUT_SHIELD_BLOCKS_DAMAGE = "gunsmithlib:shield_blocks_damage";
    public static final String GUNSMITHLIB_INPUT_SHIELD_BLOCKS_BULLET = "gunsmithlib:shield_blocks_bullet";
    public static final String GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED = "gunsmithlib:current_part_switched";
    public static final String GUNSMITHLIB_INPUT_VARIANT_SWITCHED = "gunsmithlib:variant_switched";
    public static final String GUNSMITHLIB_INPUT_BEGIN_CHARGING = "gunsmithlib:begin_charging";

    private GunsmithLibScriptingConstants() {
    }
}
