# F24 逻辑脚本扩展 API（v1）

## 功能

- **双端共享常量**：`GUNSMITHLIB_INSTALLED`、`GUNSMITHLIB_MAJOR_VERSION`、`GUNSMITHLIB_MINOR_VERSION`、`GUNSMITHLIB_PATCH_VERSION`（另有游戏版本常量，内部使用），脚本可据此软依赖本模组。
- **双端共享扩展 API**：`gunsmith_getCooldownPercent()`、`gunsmith_getEstimatedRange([pierce])`（按穿透估算射程）、`gunsmith_getGunId()`；v2 名称对应 `get_cooldown_percent`、`get_estimated_range`、`get_gun_id`；异步 API `gunsmith_asyncRunDelayed(fn, ticks, ...)` / `gunsmith_asyncRunCycled(fn, ticks, count, ...)`；能量武器 v2 只读（`get_energy_stored`、配置的容量 / 输入 / 输出速度）；5 类光照 + 实时亮度查询（整数 / 浮点坐标）；7.1.0 新增 `context:translate` 客户端本地化 API。
- **逻辑机（服务端）扩展 API**：播放过热音效、触发客户端动画状态转移、给射手 / 目标添加药水效果、按数据表格式生成粒子；能量 v2 读写 / 特权读写；新增入口 `gunsmithlib_on_draw(api)`、`gunsmithlib_on_put_away(api)`（拔枪 / 收枪，6.1）。
- **事件 API**：`BulletCreateEvent`、`AmmoHitEntityEvent`、`AmmoHitAnythingEvent`（Pre / Post）、`AmmoSelfExplodeEvent`、`RicochetEvent`、`GunReloadFeedEvent`（Pre 可取消 / Post）以及 `BetterAsyncAPI`、`VanillaCooldownAPI`、`RangefinderAPI`。
- **客户端状态机新增输入 / 状态名**：`GUNSMITHLIB_INPUT_COOLDOWN_START`、`GUNSMITHLIB_INPUT_SHIELD_BLOCKS_DAMAGE`、`GUNSMITHLIB_INPUT_SHIELD_BLOCKS_BULLET`、`GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED`、`GUNSMITHLIB_INPUT_VARIANT_SWITCHED`、`GUNSMITHLIB_INPUT_BEGIN_CHARGING`。

## GunsmithLib 源码

- 入口接口：`src/main/java/mod/chloeprime/gunsmithlib/api/common/CommonScriptingExtension.java`、`GunScriptAPIExtension.java`、`api/common/GunsmithLibScriptingConstant.java`、`api/common/GunsmithLibGunProperties.java`。
- Mixin 与实现：`mixin/common/tacz/MixinModernKineticGunScriptAPI.java`、`MixinScriptManager.java`、`MixinLuaGunLogicConstant.java`、`mixin/client/tacz/MixinLuaAnimationConstant.java`、`common/AbstractCommonScriptingExtension.java`、`AbstractGunScriptAPIExtension.java`、`common/util/GsScriptingUtil.java`。
- 事件与 API：`api/common/BulletCreateEvent.java`、`AmmoHitEntityEvent.java`、`AmmoHitAnythingEvent.java`、`AmmoSelfExplodeEvent.java`、`RicochetEvent.java`、`GunReloadFeedEvent.java`、`BetterAsyncAPI.java`、`VanillaCooldownAPI.java`、`RangefinderAPI.java`。
- 脚本工具：`common/BulletCreateEventDistributor.java`、`common/internal/InternalEvent.java`、`common/util/LuaUtil.java`、`common/util/TableSchema.java`、`common/scripting/lang/ColorParser.java`。
- 文档：`src/main/resources/docs/scripting.md`。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ `ModernKineticGunScriptAPI` / `GunDrawEvent` / 事件类与 LuaJ，需配合 TaCZ 脚本生命周期。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办）。**

依据（实现方式：在 CGC Lua 环境注入扩展库与 API 方法，并用 CGC 事件重接各脚本回调）：

- CGC 的 LuaJ 脚本框架位于 `core/resource/data/ScriptManager.java`（加载 `data/<ns>/scripts/*.lua`，通过 `secureStandardGlobals(LIBRARIES)` 安装 `LuaLibrary`，当前 `LIBRARIES` 仅 `LuaGunLogicLib`）、`core/gun/script/GunScriptManager.java`（`evalByScript` / `ScriptMethodType`）、`core/api/script/context/GunScriptApi.java`（持有射手、枪械、物品栈、脚本表、`scriptParams`，提供 `getFunction` / `simpleCall` 等）与 `core/api/script/ScriptMethodType.java`（`SHOOTER_FIRE`、`GUN_FIRE`、`CAN_RELOAD`、`START_RELOAD`、`TICK_RELOAD`、`INTERRUPT_RELOAD`、`TICK_HEAT`、`CALCULATE_SPREAD`、`HANDLE_SHOOT_HEAT` 等）。可通过 Mixin `ScriptManager` / `ClientScriptManager` 向沙箱注入 `gunsmithlib` 扩展库和常量（也可在脚本加载后包装 script table），并通过 Mixin `GunScriptApi` / 扩展接口暴露 `gunsmith_*` 方法。
- 事件映射：`BulletCreateEvent` 可用 `GunProjectileEvent` 或 Mixin `GunProjectile` 构造；`AmmoHitEntityEvent` / `AmmoHitAnythingEvent` 对应 `ProjectileHitEntityEvent` / `ProjectileHitBlockEvent`（服务端）以及 `ProjectileHitEntityFinishEvent` / `ProjectileKillEntityEvent`；`AmmoSelfExplodeEvent` 需 Mixin `_TempExplode` 或爆炸前钩子；`GunReloadFeedEvent` 对应 `ShooterReloadFeedEvent`（以及可取消的 `ShooterReloadEvent`）；`gunsmithlib_on_draw` / `gunsmithlib_on_put_away` 对应 CGC `ShooterDrawEvent`（提供 previous / current 枪械）或 CGC 切枪 / 收枪流程。`RicochetEvent` 见 F15。
- 工具映射：异步可用 CGC `IServerTickEvent` / `IServerPlayerTickEvent` 实现 tick 调度器；冷却百分比读原版 `ItemCooldowns`；射程估算用 F14 `Rangefinder` + F02 有效射程 / 穿透；光照直接读 `Level` / `LevelRenderer`；药水效果、粒子、音效调用 CGC 对应 API；`translate` 需混入客户端 `I18n` 或 `Component` 翻译。
- 不确定项：CGC 脚本 API 的方法名与上下文对象与 TaCZ `ModernKineticGunScriptAPI` 不同，无法直接照搬脚本调用约定，必须提供适配层（旧 GunsmithLib 脚本若调用 `api:shootOnce` 等 TaCZ 方法，需确认 CGC `GunScriptApi` 已提供的兼容方法）；CGC `ScriptManager.secureGlobals` 沙箱是否允许 `CoerceJavaToLua` / Java 类访问需核对；客户端状态机常量需按 F27 的 CGC 动画状态机重做。
