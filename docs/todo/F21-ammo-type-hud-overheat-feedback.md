# F21 弹药类型 HUD 与过热视听反馈

## 功能

- **弹药类型 HUD**：在枪械 HUD 中显示当前弹药类型名称与图标；客户端配置 `hud_ammo_type_name_option` 与 `hud_ammo_type_icon_option`，各支持 `DISABLE`、`ENABLE`、`STYLED`（默认 `STYLED`）。
  - 名称：`DISABLE` 保持 TaCZ 原样；`ENABLE` 使用弹药类型原本颜色；`STYLED` 使用统一 HUD 颜色。
  - 图标：`DISABLE` 不显示；`ENABLE` 显示弹药类型槽位贴图；`STYLED` 用 `gunsmithlib:ammo_type` 着色器渲染以适配枪械 HUD（与 TaCZ Presence 不兼容）。
- **过热视听反馈**：枪械 data `gunsmithlib_extension.enable_overheat_feedback`（默认 false，对所有可过热武器生效，不限于充电武器）。开启后武器过热锁定时，客户端每 2 tick 在近似枪口位置生成 `ParticleTypes.POOF` 烟雾；服务端在冷却时播放 `SoundEvents.FIRE_EXTINGUISH` 音效（音量 1、音调 0.8）。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/client/gui/AmmoTypeHud.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/client/GunsmithClientConfig.java`：`HUD_AMMO_TYPE_NAME_OPTION`、`HUD_AMMO_TYPE_ICON_OPTION`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/GunsmithLibGunDataExtension.java`：`enable_overheat_feedback`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/OverheatFeedback.java`。
- 着色器：`src/main/resources/assets/gunsmithlib/shaders/...`（`ammo_type`）。
- 文档：`src/main/resources/docs/changelogs/7.0.0.md` 与配置注释。

## 当前状态

- GunsmithLib 7.3.0 已实现；弹药类型 HUD 与 TaCZ 枪械 HUD / 弹药类型显示及着色器绑定；过热反馈依赖 TaCZ `IGun` 过热锁与枪口近似位置。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办）。**

依据（实现方式：自定义 HUD overlay + 读取 CGC 弹药 / 热量状态，反馈逻辑挂 CGC 客户端 tick 与事件）：

- 弹药类型 HUD：CGC 有 `DefaultGunHud`（`client/gui/overlay/gunhud/DefaultGunHud.java`）与 overlay 框架 `IOverlayManager` / `IOverlaySubManager`、`IRenderGuiEvent` / `IRenderOverlayEvent`；可从 `GunData.ammoLocation` + `ResourceApi` 获取当前弹药类型索引与显示信息（弹药 index / display 中槽位贴图等），以自定义 overlay 或 Mixin `DefaultGunHud` 绘制名称与图标。`STYLED` 模式着色器 / 颜色需要按 CGC 渲染管线重画（CGC 跨版本 GUI 渲染与颜色处理不同，不能直接套 TaCZ 的 `ShaderInstance` 实现，可能需要自定义 `RenderType` / shader，或降级为颜色统一）。
- 配置：可用 CGC `IModConfigSpecBuilder`（`core/api/config/IModConfigSpecBuilder.java`）在客户端配置中新增枚举项（参考 `SyncConfig` / 客户端配置文件写法），避免 Forge 枚举回写循环（已有已知问题，跨版本用 builder 的枚举支持需确认）。
- 过热反馈：CGC 已有 `IGunStateAccess.hasOverheatLock()`、`LivingShooterHeat`、`_HeatData` / `GunData` 热量数据；客户端每 2 tick 在持枪者主手武器过热锁定时生成烟雾，可用 `IClientPlayerTickEvent` / `IClientTickEvent` + `GunProjectileRenderer` / `GunItemRenderer.State.muzzleRenderOffset` 或近似枪口位置（CGC `Gunsmith.getProximityMuzzlePos` 等价逻辑需在 CGC 中实现，因为 CGC 没有 `IGunOperator`）；音效可在 CGC `_DefaultGunAttack` / `LivingShooterHeat` 过热锁定时机或客户端播放（需确认 CGC 的过热锁定服务端触发点）。
- 不确定项：CGC 当前弹药 HUD 的显示结构（是否已有弹药类型名称）需确认，可能已部分内置；`AmmoDisplay` 槽位贴图 / 名称字段是否可直接用需核对；`OverheatFeedback.tryPlayCooldownSound` 的上游调用点需在 CGC 对应位置重接。
