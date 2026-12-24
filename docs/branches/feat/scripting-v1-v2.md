# feature/scripting-v1-v2

- 范围：TODO「脚本系统」F24 逻辑脚本扩展 API（v1）、F25 脚本 API v2 与 gunsmithlib 标准库
- 基线：CGC `core1.20.1`（提交 `c4061ef`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`07a5d7e feat: implement F24 scripting v1 extension API`、`4ed263e feat: implement F25 scripting v2 API and gunsmithlib stdlib`
- 文档 / 测试 / Wiki：本分支后续 docs commit 更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 同步更新 `GunsmithLib-extension.md`（wiki 版本 `.16` → `.17`；无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F24 / F25 小节
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/14（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| 脚本沙箱常量与回调入口 | ✅ 已完成（未运行时验证） | `07a5d7e` | `ScriptManager#secureGlobals` RETURN 向非严格沙箱注入 `GUNSMITHLIB_INSTALLED` / 版本常量 / 客户端状态机输入常量，以及 `gunsmithlib_register_callback` / `gunsmithlib_unregister_callback` / `gunsmithlib_get_callback` |
| v1 双端共享扩展 API | ✅ 已完成（细节见限制） | `07a5d7e` | `gunsmith_getGunId` / `gunsmith_getCooldownPercent` / `gunsmith_getCooldownSeconds` / `gunsmith_getEstimatedRange` / `gunsmith_asyncRunDelayed` / `gunsmith_asyncRunCycled`；v2 名称 `get_gun_id` / `get_cooldown_percent` / `get_cooldown_seconds` / `get_estimated_range` / `async_run_delayed` / `async_run_cycled` |
| v1 逻辑机（服务端）扩展 API | ✅ 已完成（细节见限制） | `07a5d7e` | `gunsmith_playOverheatSound` / `gunsmith_triggerAnimationStateTransition` / `gunsmith_addEffect` / `gunsmith_addEffectTo` / `gunsmith_spawnParticle`；只读能量 API（`get_energy_stored` / 配置容量 / 输入 / 输出速度）；`gunsmithlib_on_draw` / `gunsmithlib_on_put_away` 脚本表钩子 |
| 脚本事件与 Java 事件 API | ✅ 已完成（细节见限制） | `07a5d7e` | 新增 `BulletCreateEvent`、`AmmoHitEntityEvent`、`AmmoHitAnythingEvent`（Pre / Post）、`AmmoSelfExplodeEvent`（Pre / Post）、`GunReloadFeedEvent`（Pre / Post）；`RicochetEvent` 未实现（见限制） |
| 异步调度 / 冷却 / 测距 API 接口 | ✅ 已完成（未运行时验证） | `07a5d7e` | `BetterAsyncAPI`、`VanillaCooldownAPI`、`RangefinderAPI` 及 `ScriptAsyncScheduler`（基于 CGC `SERVER_TICK_EVENT` / `CLIENT_TICK_EVENT`）；读取原版 `ItemCooldowns`；测距复用 F14 `RangefinderSupport` 与 F02 穿透属性 |
| 客户端动画上下文 v1 | ✅ 已完成（未运行时验证） | `07a5d7e` | `GunAnimStateContextScriptingMixin` 混入 `AbstractCommonScriptingExtension`，提供双端共享 v1 方法 |
| gunsmithlib 标准库 | ✅ 已完成（未运行时验证） | `4ed263e` | 全局表 `gunsmithlib`：`new_identifier` / `new_resource_location`、`new_color`、`int_color_from_rgb`、`uuid_from_string` / `uuid_to_string`、`new_vector3` / `new_vector3d`、`new_style_builder`；同步写入 `package.loaded.gunsmithlib` |
| v2 扩展对象与内容包装 | ✅ 已完成（细节见限制） | `4ed263e` | `gunsmithlib_extension()` 返回 `GunsmithLibLogicScriptExtension`（逻辑）/ `GunsmithLibAnimationScriptExtension`（动画）；`ShooterStates` / `EntityStates` / `ServerShootStates` / `ClientShootStates` / `TargetSearcherExtension` / `SyncedData` / `BulletEntityAPI`（`control_panel()`）/ `LightGetterExtension` / `BatteryExtension` / `ServerBatteryExtension` / `RangefinderExtension` / `VanillaCooldownExtension` / `BetterAsyncExtension` / `PotionEffectInstanceView` / `AmmoHitEntityEventLua` / `AABB` |
| v2 逻辑机扩展 | ✅ 已完成（细节见限制） | `4ed263e` | `unload_all_ammo`、`unload_all_attachments`、`discard_weapon`、`get_shooter_position` / `get_muzzle_position` / `get_front_vector`、`play_overheat_sound` / `trigger_animation_state_transition` / `add_potion_effect[_to]` / `spawn_particle`、能量读写与特权读写、`synced_data()`、`get_root_gun_id` / `get_root_gun_api`、`bullet_entity()` / `control_panel()` |
| 属性修改回调 | ✅ 已完成（未运行时验证） | `4ed263e` | `ScriptPropertyModification` 在 `FMLCommonSetupEvent` 注册到 `GunExplosiveProperties` 与 `GunEnergyProperties`；调用脚本 `update_modifier_cache`（回退 `modify_property`） |
| 事件写回与上下文 | ✅ 已完成（未运行时验证） | `4ed263e` | `AmmoHitEntityEvent` 新增可写 `baseDamage` / `headshotMultiplier` / `isHeadshot`，命中前事件写回 CGC `ProjectileHitEntityEvent.context`；`ScriptExecutionContext` 在 Lua 回调期间提供 `bullet_entity()` / `control_panel()` / `ammo_hit_entity_event()` 无参访问 |
| F26 容器占位 | ⚠️ 仅基础容器 | `4ed263e` | `AmmoScriptingAPI` / `AttachmentScriptingAPI` 提供 `gun()` / `script_params()` / `ammo_id()` / `ammo_index()` / `attachment_type()` / `attachment_stack()` / `attachment_item_interface()` / `attachment_id()` / `attachment_index()` / `shooter_states()` / `synced_data()`；CGC 当前无弹药 / 配件脚本参数与执行入口，留待 F26 |

## 改动文件

### F24（`07a5d7e`）

- 新增（core API）：`core/api/scripting/GunsmithLibScriptingConstants.java`、`CommonScriptingExtension.java`、`GunScriptAPIExtension.java`、`BetterAsyncAPI.java`、`VanillaCooldownAPI.java`、`RangefinderAPI.java`；`core/api/event/scripting/BulletCreateEvent.java`、`AmmoHitEntityEvent.java`、`AmmoHitAnythingEvent.java`、`AmmoSelfExplodeEvent.java`、`GunReloadFeedEvent.java`
- 新增（core 逻辑 / 实现）：`core/scripting/GunsmithLibLuaLibrary.java`、`ScriptCallbackRegistry.java`、`ScriptLuaUtil.java`、`CooldownHelper.java`、`AbstractCommonScriptingExtension.java`、`AbstractGunScriptAPIExtension.java`、`ScriptAsyncScheduler.java`、`ScriptBulletContext.java`、`ScriptEventBridge.java`
- 新增（core Mixin）：`core/mixin/ScriptManagerScriptingMixin.java`、`GunScriptApiScriptingMixin.java`、`ReloadFeedScriptingMixin.java`、`TempExplodeScriptingMixin.java`、`ItemCooldownsAccessor.java`、`CooldownInstanceAccessor.java`
- 新增（client）：`client/mixin/GunAnimStateContextScriptingMixin.java`
- 新增（forge-compat）：`forge/ForgeScriptRegistration.java`
- 修改：`core/feature/particle/HitParticleSystem.java`（公开 `spawnAt`）、`client/feature/GunLibClientFeatures.java`（注册客户端 tick 调度）、`core/src/main/resources/cgcmgunlib.mixins.json`、`cgcmgunlibclient.mixins.json`、`forge/CgcmGunLibForge.java`、`build.gradle` / `core/build.gradle` / `forge-compat/build.gradle` / `gradle.properties`（LuaJ `compileOnly` 与 JitPack 仓库，不打包运行时依赖）

### F25（`4ed263e`）

- 新增（core API v2 接口）：`core/api/scripting/TextStyleBuilder.java`；`core/api/scripting/content/` 下 `AABB.java`、`EntityStates.java`、`ShooterStates.java`、`ServerShootStates.java`、`ClientShootStates.java`、`PotionEffectInstanceView.java`、`SyncedData.java`、`SyncedDataView.java`、`TargetSearcherExtension.java`、`LightGetterExtension.java`、`BatteryExtension.java`、`ServerBatteryExtension.java`、`BetterAsyncExtension.java`、`VanillaCooldownExtension.java`、`RangefinderExtension.java`、`BulletEntityAPI.java`、`AmmoHitEntityEventLua.java`、`AmmoScriptingAPI.java`、`AttachmentScriptingAPI.java`
- 新增（core 实现 / 扩展对象）：`core/scripting/GunsmithLibCommonScriptExtension.java`、`GunsmithLibLogicScriptExtension.java`、`GunsmithLibStdlib.java`、`ColorParser.java`、`EntityLookup.java`、`ScriptExecutionContext.java`、`ScriptPropertyModification.java`、`LightHelper.java`；`core/scripting/content/` 下 `EntityStatesImpl.java`、`BaseShooterStatesImpl.java`、`ServerShooterStatesImpl.java`、`ClientShooterStatesImpl.java`、`MobEffectInstanceWrapper.java`、`ItemSyncedDataImpl.java`、`TargetSearcherExtensionResultImpl.java`、`BaseLightGetterExtensionImpl.java`、`BulletEntityImpl.java`
- 新增（client）：`client/scripting/GunsmithLibAnimationScriptExtension.java`、`client/scripting/ClientEntityLookup.java`
- 新增（core Mixin / 访问器）：`core/mixin/EntityAccessor.java`、`TempExplodeCreateExplosionInvoker.java`
- 修改：`core/scripting/GunsmithLibLuaLibrary.java`（安装标准库）、`ScriptEventBridge.java`（事件值写回、取消、上下文与回调参数）、`core/api/event/scripting/AmmoHitEntityEvent.java`（可写字段）、`CommonScriptingExtension.java` / `GunScriptAPIExtension.java`（`gunsmithlib_extension()`）、`GunScriptApiScriptingMixin.java`、`GunAnimStateContextScriptingMixin.java`（v2 扩展、`translate`、`logic_script_params`）、`core/feature/explosive/FragSystem.java`（`createFragile` 公共入口）、`core/src/main/resources/cgcmgunlib.mixins.json`、`forge/ForgeScriptRegistration.java`（注册属性修改回调）

## 实现方式

- 沙箱注入：`ScriptManagerScriptingMixin` 在 `ScriptManager#secureGlobals` RETURN 且 `strict == false` 时调用 `GunsmithLibLuaLibrary.install(globals)`，安装常量、回调注册函数与 `GunsmithLibStdlib` 全局表；CGC `ClientScriptManager` 委托同一方法，因此双端都获得扩展。严格表达式沙箱不注入。
- 宿主混入：`GunScriptApiScriptingMixin`（逻辑）与 `GunAnimStateContextScriptingMixin`（客户端动画）实现 `AbstractCommonScriptingExtension` / `AbstractGunScriptAPIExtension`，通过 LuaJ 的 Java 方法反射暴露 public 方法；v2 扩展对象作为 `@Unique` 字段缓存在宿主中，由 `gunsmithlib_extension()` 返回。
- 事件桥接：`ScriptEventBridge` 注册 CGC `ProjectileHitEntityEvent`（HIGHEST）、`ProjectileHitEntityFinishEvent`（LOWEST）、`ProjectileHitBlockEvent`（HIGHEST）、`ShooterDrawEvent` 与 `ENTITY_JOIN_LEVEL_EVENT`。命中前事件先发布 Java `AmmoHitAnythingEvent.Pre` + `AmmoHitEntityEvent`，再调用 `ScriptCallbackRegistry` 中同名 Lua 回调（`gunsmithlib_on_*`），把 `baseDamage` / `headshotMultiplier` / `isHeadshot` 写回 `ProjectileHitEntityEvent.context`，任一取消则取消 CGC 事件；命中完成与命中方块发布对应 Post 事件。`_TempExplode#explode` 通过 `TempExplodeScriptingMixin` 发布自爆事件。当前子弹 / 命中事件上下文由 `ScriptExecutionContext` 线程局部保存，供扩展对象无参访问。
- 脚本属性修改：`ScriptPropertyModification.register` 在 `FMLCommonSetupEvent` 的 `enqueueWork` 中注册 `GunExplosiveProperties` 与 `GunEnergyProperties` 回调；解析射手 / 主手枪械或子弹所属枪械的 `GunScriptApi`，以 `ThreadLocal` 防重入调用 `update_modifier_cache(api, property, value)`（回退 `modify_property`），异常或返回 `nil` 时回退原值；爆炸属性 id 带 `gunsmithlib_` 前缀。
- 异步调度：`ScriptAsyncScheduler` 监听服务端 / 客户端 tick 事件，按枪械持有者存活状态执行延迟与周期 Lua 回调（`delayTicks`、`period`、`count`，参数经 `CoerceJavaToLua` 传递）。
- 标准库：`ColorParser.newColor` 支持分通道与十进制 / 十六进制字符串；`new_resource_location` 支持 1 参数 `ResourceLocation.tryParse` 与 2 参数 namespace + path；`new_vector3` / `new_vector3d` 返回 JOML `Vector3d`；`TextStyleBuilder` 封装 1.20.1 `Style#withFont(ResourceLocation)` 等。
- v2 状态包装：`ShooterStates.of(LivingEntity)` 客户端返回 `BaseShooterStatesImpl`，服务端返回 `ServerShooterStatesImpl`；`EntityStates.of` 对 LivingEntity / `IGunProjectile` / 普通实体分派；`ClientShooterStatesImpl` 从瞄具配件 `_ScopeData` 与 `getZoomNumber` 推导 `SCOPE_TYPE_IRON_ZOOM` / `SIGHT` / `SCOPE`。属性与药水效果经 1.20.1 `BuiltInRegistries.ATTRIBUTE` / `MOB_EFFECT` 查询。
- 同步数据：`ItemSyncedDataImpl` 将整型 / 数值 / 字符串写入 NBT `gunsmithlib:synced_ints` / `synced_doubles` / `synced_strings`，只读视图调用 setter 抛 `UnsupportedOperationException`；服务端写回后经 `ServerPlayer.inventoryMenu` / `containerMenu` 刷新；配件视图写回 `IGun#setAttachmentCustomDataTag`。
- 子弹控制面板：`BulletEntityImpl#control_panel` 支持 `create_fragments`（Lua 表转 JSON → `GunExplosiveFragData.fromJson` → `FragSystem.createFragile`）、`explode`（复制 / 解析 `_ExplosionData`，`triggers_script_modification=true` 时经 `ScriptPropertyModification.modifyGunDouble` 修改 `explosion_damage` / `explosion_radius` / `explosion_knockback` / `explosion_destroys_block`，再调用 `TempExplodeCreateExplosionInvoker` 的 `createExplosion`，不 `discard`）、`discard`（`bullet.discard()`）；客户端调用抛 `UnsupportedOperationException`。
- 客户端翻译：`GunAnimStateContextScriptingMixin#translate(String, Object...)` 直接使用 `I18n.get`；客户端扩展同时提供 `logic_script_params()`、`shooter_states()` / `client_shoot_states()`。
- 平台接线：core 未 import `net.minecraftforge.*` / `net.neoforged.*` / Bukkit；平台代码仅 `forge/ForgeScriptRegistration` 在 `FMLCommonSetupEvent` 注册事件桥接、tick 调度与属性修改回调；客户端查询器 `ClientEntityLookup` 仅列入 `cgcmgunlibclient.mixins.json` / 客户端类路径。

## 已知限制 / 待审查点

- **未做运行时验证**：全部代码仅通过编译 / 重混淆构建验证。需游戏内实测：LuaJ 对 Mixin 接口默认方法与 `@Unique` 字段的反射调用、`GunsmithLibLuaLibrary` 在双端脚本加载时是否可见、`ScriptManager#secureGlobals` 注入时机、事件取消与伤害 / 爆头写回是否被 CGC 伤害结算读取、`ScriptPropertyModification` 是否触发扩展脚本、`TempExplodeCreateExplosionInvoker` 静态 `@Invoker` 是否正常生成、`synced_data` 物品同步、客户端 `translate` / `logic_script_params`。
- **未实现的 F24 子项**：
  - `RicochetEvent` 未实现，依赖 F15 跳弹系统（当前 F15 仍在堆积测试 / 未接入 CGC 跳弹流程）。
  - `GUNSMITHLIB_INPUT_*` 常量已导出，但 CGC 动画状态机尚未接入 F27 的状态机输入名映射，脚本使用这些输入名不会触发客户端状态转移。
  - `gunsmithlib_on_draw` / `gunsmithlib_on_put_away` 仅在 `ShooterDrawEvent` 中调用枪械脚本表同名函数，不是独立的脚本注册 API；`GunsmithDrawEvent` 未提供。
  - 自爆事件范围比上游宽：`_TempExplode#explode` 是 CGC 所有爆炸入口共享路径，因此直接命中爆炸、空爆、近炸与延迟引信都会触发 `AmmoSelfExplodeEvent` / `AmmoHitAnythingEvent`；`GunReloadFeedEvent.Pre` 取消会取消整个 `_defaultReloadFeed`，`willLoadBarrel` 以 `!isTactical` 近似；`INVENTORY` 供弹不发布事件（与上游一致）。
  - 脚本 `addEffect` / `spawnParticle` 解析异常仅告警日志，不抛回 Lua。
- **未实现的 F25 子项 / 降级**：
  - `get_root_gun_id` / `get_root_gun_api` 在 CGC 无子母弹 `LauncherContext`，回退当前枪械 / 宿主 API。
  - `damage_weapon` / `damage_attachment` 因 CGC 无耐久系统，记录告警并返回 `0`。
  - 客户端动画扩展 `has_previous_gun_id` 恒 `false`、`get_previous_gun_id` 抛 `IllegalStateException`、`get_previous_ammo_amount` / `get_previous_total_ammo_amount` 为 `-1`、`get_previous_has_bullet_in_barrel` 为 `false`（CGC 客户端动画上下文未暴露变体 / 枪械切换前信息，留给 F27）；`gui_graphics` 等 HUD 绘制 API 属 F27 未实现。
  - Ammo / Attachment 脚本 API 仅基础容器：CGC `AmmoIndexInstance` / `AttachmentIndexInstance` 无脚本参数字段，`script_params()` 暂返回空表；F26 补齐解析与执行入口。
  - `ClientShooterStatesImpl` 的 scope 类型以 CGC `_ScopeData`（`enableSight` / `enableScope` / `scopeZoomScale`）与 `getZoomNumber` 近似 TaCZ `ClientAttachmentIndex#isSight/isScope`，组合瞄具边界情况未实测。
  - `EntityStatesImpl` 使用固定 `partialTicks = 1.0`；`is_moving` 以 `walkDist` 变化判定，不区分玩家 / 普通实体；`EntityAccessor` 访问 `random` / `isInRain` / `isInBubbleColumn` 依赖 1.20.1 字段名；光照按 1.20.1 `Level` / `LevelReader` API 读取，未加载区块返回 `0`。
  - `ShooterStates` 的同步冷却 / 拉栓 / 换弹 / 瞄准字段映射 CGC `ILivingShooter#cgc$getSyn*`，客户端与服务端取值时序可能不同；`movement_input` 直接读 `xxa` / `yya` / `zza`。
  - `synced_data` 服务端写回后调用 `inventoryMenu` / `containerMenu.broadcastChanges()` 是否能让客户端手持物品立即同步未验证；若客户端未及时读到，F26 / 后续需改用 CGC 物品同步。
  - `AmmoHitEntityEventLua#set_is_headshot` 接收 `boolean` 并调用 `AmmoHitEntityEvent#setHeadshot(boolean)`（上游原实现参数 / 写回行为存在缺陷）；是否与旧脚本兼容需实测。
  - `AmmoHitEntityEvent` 写入 CGC `ProjectileHitEntityEvent.context` 的伤害 / 爆头修改能否被 CGC 伤害结算采纳未验证（已调用 context setter）。
  - `ScriptPropertyModification` 期望枪械脚本定义 `update_modifier_cache(api, property, value)`（回退 `modify_property`），爆炸扩展属性 id 带 `gunsmithlib_` 前缀；属性类型只按 `Double` 解析，真实枪包是否按此约定处理待实测。
  - `TempExplodeCreateExplosionInvoker` 为 Mixin 接口静态 `@Invoker`（`@Mixin(remap=false)`），编译通过但运行时是否生成可调用实现待验证。
- **平台 / 依赖 API**：新增 LuaJ `com.github.FiguraMC.luaj:luaj-core/jse:3.0.8-figura` 仅 `compileOnly`（构建脚本新增 JitPack 仓库，运行时依赖 CGC jarJar 自带 LuaJ，不增加第三方运行时依赖）；标准库使用 `java.awt.Color`（服务端无头环境下可用性待验证）；`ClientEntityLookup` 使用客户端 `ClientLevel#entitiesForRendering()`；`GunsmithLibLogicScriptExtension#synced_data` 使用 `ServerPlayer.inventoryMenu` / `containerMenu.broadcastChanges`（Forge 1.20.1 原版 API）；`EntityLookup` 使用 `Level#getPlayerByUUID` 与 `ServerLevel#getEntity(UUID)`；`I18n.get` 仅客户端 mixin / 客户端扩展使用。未新增网络消息 ID、未新增美术 / 音频二进制资产。
- **依赖前置**：F25 目标搜索复用 F12 `TargetSearcher` / `Rangefinder`，能量 API 复用 F10 `GunBattery`、`EnergyWeaponV2Data` 与 `GunEnergyProperties`，爆炸修改复用 F13 属性回调；相关前置功能本身亦未进行运行时验证。

## 测试方式与验证状态

- 构建验证（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  结果：`BUILD SUCCESSFUL`（F24 与 F25 提交前均执行成功；仅既有 `FMLJavaModLoadingContext.get()` 等 deprecation warning 与 “Some input files use or override a deprecated API”）；产物 `forge-compat/build/libs/cgcmgunlib-0.0.0-forge-1.20.1.jar`。
- 运行时验证：**未执行**；未启动客户端 / 服务端、未准备带脚本的测试枪包。需按 [TESTING.md](../../TESTING.md)「当前测试」F24 / F25 小节使用 `:forge-compat:reobfJar` 产物实测。
- 游戏内测试要点：常量与标准库可在任意带脚本的枪械逻辑 / 客户端动画脚本中读取；事件与 v1 API 需向 `data/<ns>/scripts/*.lua` 及枪械 `script` 表添加最小测试函数；v2 状态 / 同步数据 / 目标搜索 / 电池 / 子弹控制面板需要测试枪包与脚本配合；属性修改需要枪械脚本提供 `update_modifier_cache`。

## AI 标记统计

- F24 提交（`07a5d7e`）：新增 `@PureAiGenerated` 209 个、`@NeedHumanReview` 209 个（均成对、`NeedHumanReview` 紧邻 `PureAiGenerated` 上方；构造器按 `@Target` 规则不标注；修改既有方法 / 字段不新增标记）。
- F25 提交（`4ed263e`）：新增 `@PureAiGenerated` 594 个、`@NeedHumanReview` 594 个。
- 本分支合计（`c4061ef..4ed263e`）：新增 `@PureAiGenerated` 735 个、`@NeedHumanReview` 735 个。
