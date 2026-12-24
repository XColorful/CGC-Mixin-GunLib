# F25 脚本 API v2 与 gunsmithlib 标准库

## 功能

- v2 把扩展 API 收入独立对象：`api:gunsmithlib_extension()`（逻辑脚本 `GunsmithLibLogicScriptExtension`，公共 `GunsmithLibCommonScriptExtension`），缩短脚本调用链。
- 公共 / 状态扩展：`ternary_op`、`shooter_states()`、`entity_states()`、`server_shoot_states()`、`client_shoot_states()`（客户端）、`target_searcher()`（配合 `TargetSearcher` 搜索目标）、`synced_data()`（脚本级同步数据，实体 / 物品 NBT，服务端可写、客户端只读）、`bullet_entity()`（子弹实体 API）、`light_getter()`、`potion_effect_instance`、`battery()` / 服务端电池读写、`rangefinder()`、`vanilla_cooldown()`、`better_async()`、`ammo_hit_entity_event`、弹药 / 配件脚本 API（见 F26）。
- 逻辑机扩展：`set_energy_stored`、`extract_energy` / `receive_energy`（含 `privileged_` 无视速率版本与模拟参数）、`add_potion_effect` / `add_potion_effect_to`、`spawn_particle`、`play_overheat_sound`、`trigger_animation_state_transition`、`gunsmithlib_on_draw` / `gunsmithlib_on_put_away`；`control_panel()`（WIP：在任意位置 `create_fragments`、`explode`、`discard`，以及 `get_context_position()`）。
- 标准库 `gunsmithlib` 全局对象（6.2 起，7.0 扩充）：`new_identifier` / `new_resource_location`、`new_color`、`int_color_from_rgb`、`uuid_from_string` / `uuid_to_string`、`new_vector3` / `new_vector3d`、`new_style_builder`；`ColorParser` 等脚本工具。

## GunsmithLib 源码

- 入口：`src/main/java/mod/chloeprime/gunsmithlib/api/common/scripting_v2/GunsmithLibCommonScriptExtension.java`、`GunsmithLibLogicScriptExtension.java`。
- 内容扩展类：`api/common/scripting_v2/content/` 下 `ShooterStates.java`、`ServerShootStates.java`、`EntityStates.java`、`TargetSearcherExtension.java`、`SyncedData.java`、`SyncedDataView.java`、`BulletEntityAPI.java`、`LightGetterExtension.java`、`BatteryExtension.java`、`ServerBatteryExtension.java`、`RangefinderExtension.java`、`VanillaCooldownExtension.java`、`BetterAsyncExtension.java`、`PotionEffectInstanceView.java`、`AmmoHitEntityEventLua.java`。
- 实现：`common/impl/scripting_v2/content/`、`client/impl/scripting_v2/content/`、`client/impl/scripting_v2/ClientGunScripting.java`、`client/impl/scripting_v2/hooks/AnimScriptReady.java`。
- 标准库：`common/scripting/lang/GunsmithLuaLib.java`、`ColorParser.java`、`api/util/TargetSearcher.java`、`common/util/LightHelper.java` / `LightType.java`。
- 文档：`src/main/resources/docs/scripting_v2.md`、`stdlib_extension.md`、`api_classes/shooter_states.md`、`synced_data.md`、`target_search_results.md`。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ 脚本 API / 事件 / 状态，以及 Mixin `MixinScriptManager` 注入 `gunsmithlib` 全局库、`MixinModernKineticGunScriptAPI` 提供扩展入口。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办；前置 F24 脚本适配层，能量 / 目标搜索等依赖 F10 / F12 / F14 / F02）。**

依据（实现方式：在 CGC Lua 沙箱注入 `gunsmithlib` 库与扩展对象，按 CGC API 重写各内容包装）：

- CGC 的 `ScriptManager` / `ClientScriptManager` 使用统一 `LuaLibrary` 安装机制（`secureStandardGlobals(LIBRARIES)`），可为 `gunsmithlib` 标准库实现一个新的 `LuaLibrary` 并在 Mixin / 访问器中加入沙箱 `GLOBALS`；LuaJ 的 `CoerceJavaToLua` / `LuaTable` 可用于构造对象（需核对 CGC 打包的 LuaJ 版本与 Java 沙箱限制）。`GunScriptApi` 与 `client/api/script/context/IClientGunScriptApi.java` 可作为 `gunsmithlib_extension()` 的宿主。
- `shooter_states` / `entity_states` / `server_shoot_states` / `client_shoot_states` 可从 CGC `ShooterProperty`、`IGunStateAccess`、`ILivingShooter`、`GunIndexInstance`、客户端 `GunAnimStateContext` 映射；`potion_effect_instance` 对应 `MobEffectInstance` 包装。
- `target_searcher` 可基于 CGC `RayTraceUtils` / `BlockRayTrace` 与实体射线实现，并与 F12 火控共用 `TargetSearcher` 逻辑；`rangefinder` 用 F14；`light_getter` 可移植上游 `LightHelper` / `LightType`（基于 `Level` 光照方法）；`battery` 对应 F10 能量存储；`vanilla_cooldown` 直接封装 `ItemCooldowns`；`better_async` 用 CGC 服务端 tick 事件调度；`bullet_entity` / `control_panel` 需 Mixin / 扩展 CGC `GunProjectile`（爆炸、破片、失效）并同步客户端。
- `synced_data`：CGC 有 `core/entity/sync/SyncedEntityData.java`、`SyncDataHolder`、`SyncedDataKey`、`ISyncDataCapabilityProvider` 与 `S2CMessageUpdateEntityData` 等实体同步数据机制，但上游 `ItemSyncedDataImpl` 还支持枪械 / 配件物品 NBT 同步与脚本可写视图；可在 CGC 自定义 NBT + `INetworkAdapter` 上实现类似接口（注意 `ItemSyncedDataImpl` 的写入需回写物品并触发客户端更新），或先实现只读 / 服务端侧能力。`maybe_inanimatable` 等客户端状态机内容见 F27。
- 不确定项：上游 v2 API 文档类较多（`api_classes/` 中的 `shooter_states`、`synced_data`、`target_search_results` 等），完整字段与语义需逐类对照 CGC `ShooterProperty` / `IGunStateAccess` 等映射，不能仅按名称对应；CGC 沙箱是否允许 `java.awt.Color` / `org.joml` 等类型（上游 `new_color` 返回 `java.awt.Color`）需确认，否则标准库需换用 CGC 颜色类型；CGC 脚本加载是否支持 `script_param` 表注入需在 F01 / F26 中补齐。
