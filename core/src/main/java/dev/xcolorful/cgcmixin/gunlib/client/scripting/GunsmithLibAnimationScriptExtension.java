package dev.xcolorful.cgcmixin.gunlib.client.scripting;

import dev.xcolorful.cgcmixin.gunlib.client.api.scripting.content.GuiGraphicsAPI;
import dev.xcolorful.cgcmixin.gunlib.client.api.scripting.content.InWorldGuiGraphics;
import dev.xcolorful.cgcmixin.gunlib.client.internal.ClientGunScriptingState;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.content.GuiGraphicsAPIImpl;
import dev.xcolorful.cgcmixin.gunlib.client.scripting.content.InWorldGuiGraphicsImpl;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.ClientShootStates;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.AbstractCommonScriptingExtension;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.GunsmithLibCommonScriptExtension;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.ClientShooterStatesImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;
import org.joml.Vector3d;
import org.luaj.vm2.LuaTable;

/**
 * v2 客户端动画状态机脚本扩展对象（对应上游 {@code GunsmithLibAnimationStateMachineScriptExtension}）
 * <p>
 * 提供本地化、逻辑脚本参数、客户端射手状态、变体切换前枪械信息、FOV 查询、
 * GUI 绘制 API 与世界坐标投影入口。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "客户端专属：依赖 net.minecraft.client.*；仅由客户端 mixin 加载",
        "previous_* 读取 ClientGunScriptingState；F08 变体系统接入前由客户端 tick 的枪械 ID 变化兜底记录",
        "gui_graphics / gui_graphics_in_world / world_pos_to_screen_pos 对应上游 7.0.0，FOV 查询对应 7.3.0",
        "未做运行时验证：GUI 绘制、世界投影、FOV 捕获与 previous_* 实际脚本调用时序待游戏内测试"
})
@SuppressWarnings("unused")
public class GunsmithLibAnimationScriptExtension extends GunsmithLibCommonScriptExtension {

    public GunsmithLibAnimationScriptExtension(AbstractCommonScriptingExtension host) {
        super(host);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean has_previous_gun_id() {
        return ClientGunScriptingState.getPreviousGunId().isPresent();
    }

    @NeedHumanReview
    @PureAiGenerated
    public String get_previous_gun_id() {
        String ret = ClientGunScriptingState.getPreviousGunId().orElse(null);
        if (ret == null) {
            throw new IllegalStateException("get_previous_gun_id can only be called during gun variant switching.");
        }
        return ret;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int get_previous_ammo_amount() {
        return ClientGunScriptingState.getPreviousAmmoAmount();
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean get_previous_has_bullet_in_barrel() {
        return ClientGunScriptingState.previousHasAmmoInBarrel();
    }

    @NeedHumanReview
    @PureAiGenerated
    public int get_previous_total_ammo_amount() {
        return get_previous_ammo_amount() + (get_previous_has_bullet_in_barrel() ? 1 : 0);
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
    public GuiGraphicsAPI gui_graphics() {
        Minecraft minecraft = Minecraft.getInstance();
        GuiGraphics graphics = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
        return new GuiGraphicsAPIImpl(graphics);
    }

    @NeedHumanReview
    @PureAiGenerated
    public InWorldGuiGraphics gui_graphics_in_world(Vector3d worldPos) {
        return gui_graphics_in_world(worldPos, 1.0F);
    }

    @NeedHumanReview
    @PureAiGenerated
    public InWorldGuiGraphics gui_graphics_in_world(Vector3d worldPos, float scale) {
        return gui_graphics_in_world(worldPos, scale, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public InWorldGuiGraphics gui_graphics_in_world(Vector3d worldPos, float scale, boolean distanceScaled) {
        Minecraft minecraft = Minecraft.getInstance();
        GuiGraphics graphics = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
        return InWorldGuiGraphicsImpl.at(graphics, new Vec3(worldPos.x, worldPos.y, worldPos.z), scale, distanceScaled);
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Vector2f world_pos_to_screen_pos(Vector3d worldPos) {
        return WorldToScreenProjection.worldToScreen(new Vec3(worldPos.x, worldPos.y, worldPos.z));
    }

    @NeedHumanReview
    @PureAiGenerated
    public String translate(String langKey, Object... args) {
        if (langKey == null) {
            return "";
        }
        if (args == null || args.length == 0) {
            return Language.getInstance().getOrDefault(langKey);
        }
        return I18n.get(langKey, args);
    }

    @NeedHumanReview
    @PureAiGenerated
    public final double get_camera_fov() {
        return get_camera_v_fov();
    }

    @NeedHumanReview
    @PureAiGenerated
    public final double get_camera_h_fov() {
        var window = Minecraft.getInstance().getWindow();
        int w = window.getWidth();
        int h = window.getHeight();
        if (w <= 0 || h <= 0) {
            return get_camera_v_fov();
        }
        return Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(get_camera_v_fov()) / 2) * w / h));
    }

    @NeedHumanReview
    @PureAiGenerated
    public final double get_camera_v_fov() {
        return ClientGunScriptingState.getCapturedFov();
    }
}
