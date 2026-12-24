package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.content.BulletEntityImpl;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3d;
import org.luaj.vm2.LuaTable;

/**
 * 子弹实体 API（对应上游 {@code BulletEntityAPI}）
 * <p>
 * 在实体状态基础上提供上下文位置与控制面板（生成破片、原地爆炸、销毁）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "explode 不会销毁子弹，复用 _TempExplode#createExplosion 私有方法（Invoker 访问器）",
        "create_fragments 复用 F13 FragSystem 的破片分布逻辑并支持脚本直接传入破片配置表"
})
@SuppressWarnings("unused")
public interface BulletEntityAPI extends EntityStates {

    @NeedHumanReview
    @PureAiGenerated
    static BulletEntityAPI of(Entity bullet) {
        return new BulletEntityImpl(bullet);
    }

    @NeedHumanReview
    @PureAiGenerated
    ControlPanel control_panel();

    @NeedHumanReview
    @PureAiGenerated
    Vector3d get_context_position();

    /**
     * 子弹控制面板（对应上游 {@code BulletEntityAPI.ControlPanel}）
     */
    @NeedHumanReview
    @PureAiGenerated
    interface ControlPanel {

        @NeedHumanReview
        @PureAiGenerated
        void create_fragments();

        @NeedHumanReview
        @PureAiGenerated
        void create_fragments(Vector3d pos);

        @NeedHumanReview
        @PureAiGenerated
        void create_fragments(Vector3d pos, LuaTable config, boolean triggers_script_modification);

        @NeedHumanReview
        @PureAiGenerated
        void explode();

        @NeedHumanReview
        @PureAiGenerated
        void explode(Vector3d pos);

        @NeedHumanReview
        @PureAiGenerated
        void explode(Vector3d pos, LuaTable config, boolean triggers_script_modification);

        @NeedHumanReview
        @PureAiGenerated
        void discard();
    }
}
