# F20 客户端显示扩展

## 功能

- 在 gun display JSON 的 `gunsmithlib_extension` 中支持：
  - `hide_heat_bar_overlay`：隐藏热量条 HUD。
  - `current_ammo_display_type`：`default`（充电武器显示电池，否则计数器）、`battery`（强制电池）、`counter`（强制计数器）。
  - `variant_name` / `variant_icon`：变体轮盘 / 变体列表显示名称（支持本地化键）与图标路径（含 `textures/` 与 `.png`）。
  - `unlock_transparency`：第一人称模型解锁半透明渲染（仅第一人称，不支持 LOD 模型，性能开销大）。
  - `descriptional_affixes`：描述性词缀数据（Tooltip 渲染见 F22）。
  - `fire_control_hud_version`：火控 HUD 版本，`0` 关闭、`1` 旧版 `[+]`、`2` 新版（默认 2，按敌我变色准星 / 外环 / 目标名）。
- 通过 `EnhancedGunDisplay` / `EnhancedGunDisplayInstance` Mixin 把上述字段挂到 TaCZ 显示实例；客户端在枪械索引刷新时更新 display redirection 数据，供变体系统复用模型 / 动画。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/client/gunpack_extension/GunsmithLibGunDisplayExtension.java`、`EnhancedGunDisplay.java`、`EnhancedGunDisplayInstance.java`、`CurrentAmmoDisplayType.java`、`descriptial_affix/DescriptionalAffixData.java`。
- 客户端 Mixin：`mixin/client/tacz/MixinGunDisplay.java`、`MixinGunDisplayInstance.java`、`MixinHeatBarOverlay.java`、`MixinGunHudOverlay.java`、`MixinGunItemRendererWrapper.java`（半透明渲染类型）、`MixinClientIndexManager.java`。
- 显示 redirection 刷新：`client/GunsmithLibClient.java`（`applyDisplayRedirectionData`）。
- 文档：`src/main/resources/docs/gunpack_display_extensions.md`、`modifiable_display_properties.md`。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 Mixin TaCZ `GunDisplay` / `GunDisplayInstance`、`HeatBarOverlay`、`GunHudOverlay`、`GunItemRendererWrapper` 与 `ClientIndexManager`。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办）。**

依据（实现方式：GunDisplay POJO 扩展字段 + CGC 渲染 / HUD 接线，半透明优先复用 CGC 现有配置）：

- CGC 客户端显示数据 `client/resource/assets/display/GunDisplay.java` 继承 `ResourcePojo`，同样有 `readCustomKey` / `writeCustomValue` 钩子，可 Mixin 解析 `gunsmithlib_extension`；显示实例 `GunDisplayInstance`（`core/resource/instance/...` 与 `client/resource/instance/assets/GunDisplayInstance.java`）可缓存扩展字段。`variant_name` / `variant_icon` 可供 F08 轮盘与 JEI 使用；`descriptional_affixes` 供 F22。
- 半透明：CGC `GunDisplay` 已存在 `enable_transparency` 字段（还有模型类型 / LOD / 渲染配置），可能已覆盖 `unlock_transparency` 的等价能力；迁移前需核对它是否只影响第一人称、是否对模型使用半透明渲染类型，以及性能策略。若现有字段不够，需 Mixin CGC `GunItemRenderer` 的渲染类型选择（跨版本渲染管线差异大，1.21.11+ / 延迟渲染分支需单独处理）。
- HUD：CGC 有 `client/gui/overlay/gunhud/DefaultGunHud.java`、`client/api/gui/overlay/IOverlayManager.java` / `IOverlaySubManager.java`、`IRenderGuiEvent` / `IRenderOverlayEvent`、`GunHudOverlay` / `GunHeatOverlay`；`hide_heat_bar_overlay` 与 `current_ammo_display_type` 可通过 Mixin `DefaultGunHud` / 对应 overlay 或注册自定义 overlay submanager 实现。`fire_control_hud_version` 由 F12 火控 HUD 读取。
- 不确定项：CGC 的 HUD 渲染采用事件 / overlay manager，和 TaCZ 的 `GunHudOverlay` / `HeatBarOverlay` 类结构不同，无法直接照搬 Mixin；显示 redirection 在 CGC 的对应机制（变体切换保持模型）需确认；半透明渲染在各 MC 版本 RenderType / 新渲染架构下的接入点需逐个分支核对。
