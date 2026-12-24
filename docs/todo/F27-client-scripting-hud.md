# F27 客户端动画脚本与 HUD 绘制 API

## 功能

- **动画状态机脚本扩展（`GunsmithLibAnimationStateMachineScriptExtension`）**：提供上一把枪 ID / 弹药数量 / 膛内弹等变体切换信息（`get_previous_gun_id`、`get_previous_ammo_amount`、`get_previous_has_bullet_in_barrel`、`get_previous_total_ammo_amount`）、脚本参数、`maybe_inanimatable` 等；7.0 新增 `gui_graphics()`、`gui_graphics_in_world(world_pos[, scale[, distance_scaled]])`、`world_pos_to_screen_pos(world_pos)`；7.3 新增 FOV 查询 `get_camera_fov()` / `get_camera_v_fov()` / `get_camera_h_fov()`；7.1 新增 `context:translate(langKey, ...)` 本地化翻译。
- **HUD 绘制钩子**：动画状态机脚本实现 `gunsmithlib_render_hud(context, gui)`（原版 HUD 渲染完成后）与 `gunsmithlib_render_hud_before_hand(context, gui)`（世界渲染结束、手部渲染前，渲染期间关闭深度测试并在结束后恢复）；两者只在主手持有带脚本的枪械时触发，`gui` 为 `GuiGraphicsAPI` 或 `InWorldGuiGraphics`。
- **GUI API**：`GuiGraphicsAPI` 支持 pose / style 栈、变换、裁剪（scissor）、形状、渐变、线条、文本（`Style` / `ChatFormatting`）、物品渲染、纹理 blit / 九宫格 / 平铺；`InWorldGuiGraphics` 把 HUD 锚定世界坐标（可选按距离 / FOV 缩放，`visible()` 判断是否在屏内）；`TextStyleBuilder` 构造 `Style`；`MaybeInanimatable` / `InanimatableContext` / `EnhancedLuaStateMachine` 适配无可动画模型枪械与 TaCZ 状态机。
- **显示属性脚本修改**：`GunDisplayProperties` 允许动画脚本覆写 `gunsmithlib_displayed_ammo_amount`（HUD / Tooltip 显示弹药量）、`gunsmithlib_durability_bar_length`（0–1）与 `gunsmithlib_durability_bar_color`（`java.awt.Color`），由 `ModifyDisplayPropertyHook` 接入 `MixinItem`、`MixinClientGunTooltip` 等。
- 客户端状态机输入常量包含 F24 列出的 `GUNSMITHLIB_INPUT_*`（破盾开始 / 格挡、切部位、切变体、开始充能等）。

## GunsmithLib 源码

- 扩展接口：`src/main/java/mod/chloeprime/gunsmithlib/api/client/scripting_v2/GunsmithLibAnimationStateMachineScriptExtension.java`、`api/client/GunsmithLibAnimationConstant.java`、`api/client/GunAnimationStateContextExtension.java`、`api/client/scripting_v2/GunDisplayProperties.java`、`MaybeInanimatable.java`。
- GUI 内容：`api/client/scripting_v2/content/GuiGraphicsAPI.java`、`InWorldGuiGraphics.java`、`TextStyleBuilder.java`、`ClientShootStates.java`。
- 实现与钩子：`client/impl/scripting_v2/ClientGunScripting.java`、`ClientGunScriptingAPI.java`、`client/impl/scripting_v2/content/AbstractGuiGraphicsAPIImpl.java`、`GuiGraphicsAPIImpl.java`、`InWorldGuiGraphicsImpl.java`、`client/impl/scripting_v2/hooks/ModifyDisplayPropertyHook.java`、`RenderHudHook.java`、`AnimScriptReady.java`、`GunBarCache.java`；`client/internal/InanimatableContext.java`、`EnhancedLuaStateMachine.java`、`client/util/WorldToScreenProjection.java`、`client/animation/AnimationSpeedScaler.java`。
- Mixin：`mixin/client/tacz/MixinGunAnimationStateContext.java`、`MixinAnimationStateContext.java`、`MixinLuaAnimationStateMachine.java`、`MixinLuaStateMachineFactory.java`、`MixinLuaAnimationConstant.java`、`MixinObjectAnimationRunner.java`、`MixinGunHudOverlay.java`、`MixinHeatBarOverlay.java`、`mixin/client/minecraft/GuiGraphicsAccessor.java`、`I18nAccessor.java`、`CameraAccessor.java`、`MixinGameRendererHighPriority.java`。
- 文档：`src/main/resources/docs/scripting_v2.md`、`stdlib_extension.md`、`api_classes/gui_graphics.md`、`in_world_gui_graphics.md`、`modifiable_display_properties.md`、`changelogs/7.0.0.md`、`7.3.0.md`。

## 当前状态

- GunsmithLib 7.3.0 已实现；与 TaCZ 动画状态机、`GuiGraphics`、HUD 渲染顺序高度耦合，并通过 Mixin 捕获当前帧 FOV 与 `GuiGraphics` 内部字段。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办；依赖 F24/F25 脚本适配层与 F20 显示 / 工具提示 hook）。**

依据（实现方式：扩展 CGC 动画状态机脚本上下文，利用 CGC 客户端渲染事件挂接 HUD 绘制与显示属性）：

- CGC 已有 LuaJ 动画状态机与脚本上下文：`client/animation/statemachine/LuaAnimStateMachine.java`、`LuaAnimStateContext` / `GunAnimStateContext`、`client/api/script/context/IClientGunScriptApi.java`、`client/api/script/LuaGunAnimationLib.java`、`client/resource/assets/ClientScriptManager.java`。可通过 Mixin 给 CGC 客户端状态机上下文加扩展方法与 `gunsmithlib_render_hud` / `gunsmithlib_render_hud_before_hand` 回调调用点（在对应函数存在时），并把扩展对象暴露为 `gunsmithlib_extension()`（F25）。
- HUD 渲染事件：CGC 有 `IRenderGuiEvent`（GuiGraphics、partialTick）、`IPrepareRenderGuiEvent`、`IRenderOverlayEvent`、`BeforeRenderHandEvent`、`IPrepareRenderFrameEvent`、`IRenderFrameEvent`、`IRenderLevelStageEvent`、`ISubmitCustomGeometryEvent`。`gunsmithlib_render_hud` 可挂 `IRenderGuiEvent` 末尾；`gunsmithlib_render_hud_before_hand` 需要“世界渲染结束、手部之前且关闭深度测试”的时机，可挂 `BeforeRenderHandEvent` / `IRenderFrameEvent` 并处理深度测试状态（CGC 跨版本渲染管线不同：26.2+ / 渲染架构变更下深度与 mask 表现需按分支验证）。
- GUI API：`GuiGraphicsAPI` 可基于 CGC `GuiGraphics`（跨版本兼容层封装）实现同类绘制方法；CGC `client/api/gui` 已有 GUI 辅助，可优先复用；`InWorldGuiGraphics` 需要世界坐标到屏幕投影（可移植 `WorldToScreenProjection` / `Camera` / 投影矩阵，或复用 F12/F14 客户端投影工具）；样式与文本绘制需处理 CGC 各版本 `Font` / `Style` API 差异。
- FOV 查询可在 CGC `IComputeFovModifierEvent` / `IComputeFovEvent` 或 Mixin `GameRenderer.getFov` 捕获（上游 7.3.0 用高优先级 Mixin 捕获 `renderLevel` 中的 `getFov`）；本地化 `translate` 读取客户端语言映射（`I18n` 兼容层）。
- 显示属性修改 hook：`gunsmithlib_displayed_ammo_amount` 需挂 CGC HUD / `ClientGunTooltip` 的弹药量显示处（F20/F22），`gunsmithlib_durability_bar_length/color` 需挂 F04 的耐久条方法（`Item.isBarVisible/getBarWidth/getBarColor` Mixin），在服务端跳过脚本调用。
- 不确定项：CGC 动画状态机 context 的 API 与 TaCZ `GunAnimationStateContext` 不同，`MaybeInanimatable`、动画速度缩放、对象动画 runner 等包装需逐个确认；CGC 各版本 `GuiGraphics` 绘制方法和渲染阶段时序不同，尤其延迟渲染 / 模板后端分支需实测；世界锚定 HUD 的屏幕坐标投影与 CGC 摄像机 / 瞄准镜 FOV 缩放兼容需要验证。
