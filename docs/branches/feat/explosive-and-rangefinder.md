# feature/explosive-and-rangefinder

- 范围：TODO「玩法系统」F13 爆炸弹药扩展、F14 测距仪与弹道计算机
- 基线：CGC `core1.20.1`（提交 `2271054`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`c6ef997 feat: implement F13 explosive ammo extensions`、`f90afe1 feat: implement F14 rangefinder and ballistic computer`
- 文档 / 测试 / Wiki：本分支后续 docs commit 更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md`、`docs/wiki/Client-tooltip-and-placeholders.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 提交 `7856f01 docs: document explosive ammo and rangefinder extensions`（`GunsmithLib-extension.md` wiki 版本 `.10` → `.11`，`Client-tooltip-and-placeholders.md` `.8` → `.9`；无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F13 / F14 小节
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/8（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F13 爆炸弹药扩展 | ✅ 已完成（细节见限制） | `c6ef997` | 解析枪械 `gun_explosive` 扩展；实现空爆挡位 / 随机误差、近炸引信、破片、安全距离、保护掉落物、空爆 HUD、Shift + 切换开火模式键切换挡位、弹道计算机装表接口；脚本属性修改仅留 `GunExplosiveProperties` 接口 |
| F14 测距仪与弹道计算机 | ✅ 已完成（细节见限制） | `f90afe1` | `Rangefinder.clip` / `RangefinderAPI` / `RangefinderSupport`、同步且可渲染的 `gunsmithlib:rangefinder_marker`、弹道计算机中键测距与反馈音效、F23 `rangefinder_result` / `airburst_distance` 贯通；无 TaCZ 火控 HUD，`MixinRangefinderManager` 以客户端轻量缓存替代，曳光起点修正依赖 F31 |

## 改动文件

### F13

- 新增（core API / 数据）：`core/api/extension/FragDistribution.java`、`GunExplosiveFragData.java`、`GunExplosiveData.java`、`SafetyDistanceFlag.java`、`core/api/entity/ExplosiveProjectileState.java`、`ExplosiveBulletData.java`
- 新增（core 逻辑）：`core/feature/explosive/GunExplosiveProperties.java`、`AirburstSystem.java`、`SafetyDistanceSystem.java`、`ExplosiveProjectileSystem.java`、`FragSystem.java`、`AirburstSelectSystem.java`
- 新增（core 混入）：`core/mixin/GunProjectileExplosiveMixin.java`、`ProjectilePhysicsManagerExplosiveMixin.java`、`TempExplodeSafetyMixin.java`、`TempExplodeFragMixin.java`、`TempExplodeMercyLootMixin.java`
- 新增（core 网络 / 客户端）：`core/network/message/C2SMessageSelectAirburst.java`；`client/feature/explosive/AirburstHudClient.java`、`AirburstSelectClientSystem.java`、`ExplosiveSoundClient.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`、`GunsmithLibExtensions.java`、`core/init/registry/ModSounds.java`、`core/mixin/TempExplodeMixin.java`、`client/feature/GunLibClientFeatures.java`、`client/feature/papi/ClientPlaceholders.java`、`core/src/main/resources/cgcmgunlib.mixins.json`、`assets/gunsmithlib/sounds.json`、`assets/gunsmithlib/lang/en_us.json`、`zh_cn.json`
- 新增 / 修改（forge-compat）：新增 `forge/ForgeExplosiveRegistration.java`；修改 `forge/CgcmGunLibForge.java`、`forge/ForgeNetworkRegistry.java`

### F14

- 新增（core API / 实体）：`core/api/util/Rangefinder.java`、`RangefinderSupport.java`、`core/api/common/RangefinderAPI.java`、`core/entity/RangefinderMarker.java`
- 新增（core 逻辑 / 网络 / 客户端）：`core/feature/rangefinder/BallisticComputerSystem.java`；`core/network/message/C2SMessageBallisticComputer.java`、`S2CMessageBallisticComputerFeedback.java`；`client/network/message/_S2CMessageBallisticComputerFeedback.java`；`client/input/BallisticComputerKey.java`、`GunLibInputKeys.java`；`client/feature/rangefinder/RangefinderClientState.java`；`client/renderer/entity/RangefinderMarkerRenderer.java`
- 修改（core）：`core/init/registry/ModEntities.java`、`client/feature/papi/ClientPlaceholders.java`
- 新增 / 修改（forge-compat）：新增 `forge/ForgeRangefinderRegistration.java`、`forgeclient/ForgeClientKeyRegistration.java`；修改 `forge/CgcmGunLibForge.java`、`forge/ForgeNetworkRegistry.java`、`forgeclient/CgcmGunLibForgeClient.java`

## 实现方式

### F13 爆炸弹药扩展

- 数据解析：`GunsmithLibSharedDataExtension` 解析 `gun_explosive`，由 `GunExplosiveData` / `GunExplosiveFragData` / `FragDistribution` / `SafetyDistanceFlag` 建模；仅枪械 data 暴露 `GunsmithLibExtensions.getGunExplosive`，不回退弹药 / 配件；字段类型错误抛 `IllegalArgumentException` 并在资源加载阶段定位到字段。
- 运行时状态：`GunProjectileExplosiveMixin` 实现 `ExplosiveProjectileState`，在 `GunProjectile` 构造 TAIL 缓存 `ExplosiveBulletData`（枪械扩展、空爆剩余距离 / 激活标记、近炸距离 / 是否受安全距离影响、安全距离 / 是否阻止爆炸、累计飞行距离、上次位置），并写入独立 NBT 键 `cgcmgunlib_explosive_*`（不修改 CGC `extraDataTag` / `extraStateTag`）。
- 空爆：开火时按射手主 / 副手匹配 `gunLocation` 的枪械读取 `AirburstSystem.getSelectedDistance`（弹道计算机存入距离 > 0 优先，否则按 NBT `gunsmithlib:airburst_index` 取预设挡位并夹取），乘以 `airburst_distances_distribution` 高斯映射系数（`lerp(atan(g)/π + 0.5, 1 - d, 1 + d)`）；`ProjectilePhysicsManagerExplosiveMixin` 在 `physicTick` HEAD 先累加飞行距离，再按本 tick 位移插值到剩余距离归零位置（`start.lerp(end, 1 + remaining / delta)`）调用 `_TempExplode.explode`；触发爆炸后 `ci.cancel()` 跳过物理 tick，CGC 后续 `impactTick` 因命中列表为空且 `isRemoved` 检查直接返回。若 `prevents_explosion` 判定爆炸仍在安全距离内，保留激活状态并把剩余距离置 0，飞出安全距离后在后续 tick 触发。
- 近炸引信：每 tick 对本 tick 位移切片（步长 `min(0.25, max(scanRange / 2, 0.05))`，最多 512 片），一次宽 AABB 取 `LivingEntity` 候选，按「射手 `canAttack(TargetingConditions.forCombat())` 或 `Enemy`」过滤，排除 owner / 自身载具 / 同载具乘客 / 非存活 / 不可拾取 / 旁观者；逐切片比较候选包围盒与切片中心距离 `<= scanRange²`，受 `prevents_proximity_fuse` 影响时跳过安全距离预算内切片，并检查切片点与前端探测点区块已加载（与上游一致）；命中时在切片位置调用 `_TempExplode.explode`。安全距离同时阻止爆炸时由 `SafetyDistanceSystem.isExplosionBlockedBySafety` 拦截。
- 安全距离：`SafetyDistanceSystem` 提供 `isOutSafeDistance` / `isInSafeDistance` / `checkSafetyDistance` / `getSafetyDistance` 与枪射物预算判断（`safetyBudget = safetyDistance - movedDistance`，`bullet.position().distanceToSqr(hitPos) < copySign(budget², budget)`）；`TempExplodeSafetyMixin` 在 `_TempExplode.explode` HEAD 对仍处安全距离且 `prevents_explosion` 开启的枪射物返回 `false`；`TempExplodeMixin` 入口同样跳过被安全距离阻止的屏幕震动；空爆测距装表由 `BallisticComputerSystem` 调用 `checkSafetyDistance(..., PREVENTS_AIRBURST_RANGEFINDING, ...)` 并显示 `too_close` 提示；默认 `safety_distance_flags` 为 `prevents_proximity_fuse`，上游拼写 `prevents_airburst_rangefindinng` 原样保留。
- 破片：`TempExplodeFragMixin` 在 `_TempExplode.explode` 返回 `true` 时调用 `FragSystem.onExplosion`；按 `fragments.config_id` 解析 `ResourceApi.getGunIndex` / `getGunIndexInstance`，以 `GunProjectile.create(ModEntities.GUN_PROJECTILE.get(), level, hitPos, null, launcherId, displayLocation, ammoLocation)` 创建破片，`setOwner(shooter)`、`shoot(direction, velocity, 0)` 后 `addFreshEntity`；`random` 用高斯归一化随机方向，`uniform` 使用上游 `computeUniformModeCount` 与 `rot2fwd` 球面网格（`countPitch = round(sqrt(count / 2))`，`countYaw = countPitch * 2`）；速度 `Mth.lerp(rng.nextDouble(), min, max)`；`GunExplosiveProperties.resolve(..., FRAG_COUNT, ...)` 提供脚本数量修改接线点。
- 保护掉落物：`TempExplodeMercyLootMixin` 在 `_TempExplode$ProjectileExplosion` 构造 TAIL 读取枪射物枪械扩展 `prevent_destroying_loot_items`，并 `@Redirect` `explode()` 内的 `EntityUtils.hurt(Entity, DamageSource, float)` 跳过 `ItemEntity`。
- 客户端：`AirburstHudClient` 监听 CGC `EventType.RENDER_GUI_EVENT`，主手枪械有选中距离时在 `width - 78 - font.width(text)`、`height - 30` 绘制 `💥<距离>m`（颜色 `0xffaaaaaa`）；`AirburstSelectClientSystem` 监听 `ShooterSwitchFireModeEvent`（客户端逻辑侧），潜行且预设数 ≥ 2 时取消事件，本地写 NBT 下一挡位、按是否支持弹道计算机选择播放 `ballistic_computer` 或枪械显示 `SWITCH_FIRE_MODE` 音效，并发送 `C2SMessageSelectAirburst`；`AirburstSelectSystem` 服务端监听服务端逻辑侧事件（潜行时循环挡位）并处理 C2S 请求校验后写入 NBT + `inventoryMenu.broadcastChanges()`。
- 网络：`C2SMessageSelectAirburst` 注册 ID `1102`（`CLIENT_TO_SERVER`）。
- F23 贯通：`ClientPlaceholders.airburstDistance` 改用 `AirburstSystem.getSelectedDistance(gun)`，删除原只读 JSON 解析与重复 NBT 常量。
- 脚本属性修改接线：`GunExplosiveProperties` 保存 `gunsmithlib_measured_airburst_distance`、`programmed_airburst_distance`、`proximity_fuse_distance`、`frag_count`、`safety_distance` 常量与默认恒等 `Modifier`，`setModifier` 供 F25 接入。

### F14 测距仪与弹道计算机

- `Rangefinder.clip(shooter, start, direction, pierce, maxRange)`：方块使用 `ClipContext(COLLIDER, NONE)` + `RayTraceUtils.BlockTrace.rayTraceBlocksWithFilter`，默认过滤复用 `ProjectilePhysicsManager.PROJECTILE_TARGET_BLOCK_FILTER`，当射手主手枪械有 F16 `raytrace_control` 时用 `RaytraceControlData.shouldIgnore` 包装（不写死全局静态过滤）；实体使用 `RayTraceUtils.EntityTrace.rayTraceEntities`，过滤射手 / 坐骑 / 同车乘客 / 非存活 / 不可拾取 / 旁观者 / `RaytraceType.ENTITY.getProjectilePassthrough()` 标签实体，按距离排序取最近 `pierce + 1` 个；命中实体数小于 `pierce + 1` 且方块命中时返回 `BlockResult`，否则返回最远（且不穿墙）`EntityResult`，无结果返回 `MissResult`；`MissResult.getLengthOrDefault(0)` 返回 fallback，`length <= 1e-4` 归零行为与上游一致。
- `RangefinderSupport`：按客户端 / 服务端 `WeakHashMap<Level, WeakReference<Projectile>>` 缓存不加入世界的 `RangefinderMarker` 作为实体射线检测载体（每次设置 owner 与位置为射手眼位）；`getEstimatedMaxRange` 复用 F23 公式（射手修饰缓存子弹速度或枪械基础子弹速度 × `SyncConfig.getProjectileSpeedMultiplier()` × `lifetimeSeconds`），`getEstimatedRange` 结合 `clip` 返回长度；`RangefinderAPI` 接口保留上游 `gunsmith_getEstimatedRange()` / `gunsmith_getEstimatedRange(int pierce)` 形状供 F24 / F25 绑定。
- 标记实体：`ModEntities.RANGEFINDER_MARKER` 注册 `gunsmithlib:rangefinder_marker`（`MobCategory.MISC`，`0.0625 × 0.0625`，`noSummon` / `noSave` / `fireImmune`，`clientTrackingRange(32)`、`updateInterval(20)`）；`RangefinderMarker` 继承 `Projectile`，空 `defineSynchedData`，服务端 `tickCount >= 100` 自动 discard；`RangefinderMarkerRenderer` 用 `RenderType.lines()` 绘制无贴图红色（`255, 64, 64`）三轴准星，覆写 `shouldRender` 跳过按极小碰撞箱计算的渲染距离裁剪，`getTextureLocation` 返回方块图集占位（线段渲染不采样贴图）；`ForgeRangefinderRegistration` 在 `FMLClientSetupEvent` 注册 `EntityRenderers`（实体类型随 F06 `ForgePotionRegistration` 的 `ModEntities.registerAll` 注册）。
- 弹道计算机：`BallisticComputerKey` 实现 CGC `IInputKeySubManager`，构造时用 `CustomGunClient.getKeyMappingCreator().create("key.gunsmithlib.ballistic_computer", IN_GAME, NONE, mouse, _MOUSE_BUTTON_MIDDLE(), ClientInputCategory.SHOOTER)` 创建键位并注册到 `CustomGunClient.getInputKeyManager()`；输入 `PRESS` 且游戏聚焦、非旁观、主手枪械 `AirburstSystem.isAirburstRangefinderSupported` 时发送 `C2SMessageBallisticComputer`（ID `1103`）。`ForgeClientKeyRegistration` 监听 Forge `RegisterKeyMappingsEvent` 并注册该 `KeyMapping`（在 `CgcmGunLibForgeClient.init` 中注册监听器）。
- 服务端 `BallisticComputerSystem.onPressed`：检查存活 / 手持枪械 `airburst_rangefinder_max_distance > 0`；读取服务端 `ShooterProperty.isAiming`；瞄准时 `Rangefinder.clip(user, eyePos, lookAngle, 0, maxDistance)`，命中（非 MISS）则用 `GunExplosiveProperties.MEASURED_AIRBURST_DISTANCE` 修改并做 `SafetyDistanceSystem.checkSafetyDistance(..., PREVENTS_AIRBURST_RANGEFINDING, user)` 检查，通过则写 NBT `gunsmithlib:airburst_rangefinder_stored_distance`、`inventoryMenu.broadcastChanges()`、命中点生成 `RangefinderMarker`、发送 `S2CMessageBallisticComputerFeedback`（ID `1104`）并输出 `[cgcmgunlib-debug] ballistic computer measured ...` 日志；过近显示 `too_close`，MISS 显示 `too_far`；未瞄准时清除已存距离并在确实清除时同步物品栏与播放反馈音效。
- 客户端反馈：`_S2CMessageBallisticComputerFeedback.onReceive` 调用 `ExplosiveSoundClient.playComputerButtonSound()`（`SimpleSoundInstance.forUI(ModSounds.BALLISTIC_COMPUTER.get(), 1.0F, 1.0F)`；音效在 `sounds.json` 用原版 `block.note_block.bit` event 别名，无新增音频文件）。
- F23 贯通：`ClientPlaceholders.rangefinderResult` 改用 `RangefinderClientState.getResultString`（内部 `RangefinderSupport.getEstimatedMaxRange` + `Rangefinder.clip`，按 `gameTime + partialTick` 缓存，`%.2f`，无玩家 / 非枪械返回 `0`）；`RangefinderClientState` 作为 CGC 无 TaCZ `RangefinderManager` 时 `MixinRangefinderManager` 客户端状态的轻量替代；`TargetRaycast` 保留供 `PapiTargetCache` 使用。
- 网络注册：`ForgeNetworkRegistry` 追加 `1103`（C2S 弹道计算机）、`1104`（S2C 弹道计算机反馈）。
- 本地化：`en_us.json` / `zh_cn.json` 新增 `key.gunsmithlib.ballistic_computer`、`subtitle.gunsmithlib.ballistic_computer`、`gunsmithlib.message.airburst_rangefinder.too_close` / `too_far`。

## 已知限制 / 待审查点

- **未做运行时验证**：全部代码仅通过与编译 / 重混淆构建验证，未启动游戏 / 服务端；Mixin 目标签名、实体同步渲染、按键注册与 UI 表现均待游戏内实测。
- **F13 脚本属性修改仅留接口**：`GunExplosiveProperties` 默认恒等；F25 脚本系统未实现，脚本无法实际修改空爆 / 近炸 / 安全距离 / 破片数量。
- **破片限制**：破片 `GunProjectile` 以射手为 owner、构造时 `livingShooter` 传 `null`，不使用原射手枪械修饰缓存，不触发 CGC 开火事件 / Lua 脚本 / 动画；CGC `_TempExplode` 不提供 `HitResult` 与方块面法线，破片总按完整球形分布生成（未复刻上游命中方块时数量减半并镜像入射面的优化，也未实现上游客户端曳光弹起点修正椅子实体；后者与 F31 相关）。
- **近炸性能与精度**：采用「一次宽 AABB 取候选 + 切片包围盒距离」替代上游圆环射线检测，切片上限 512、步长下限 0.05 格；极端高速子弹可能丢失尾部切片，切片步长与上限为性能保护，未做运行时性能验证。
- **空爆细节**：空爆 / 近炸直接调用 `_TempExplode.explode`，不发布上游 `AmmoHitBlockEvent` 等价命中粒子事件（F17 未实现）；空爆不额外同步爆炸点到客户端（依赖 CGC 爆炸包）；预设 / 自定义距离通过射手主 / 副手匹配 `gunLocation` 的枪械读取，非弩箭 / 无射手子弹不读 NBT；子弹自带 `maxDelaySeconds` 延迟引信与空爆 / 近炸并存时先到者触发，`_TempExplode.explode` discard 弹丸后不重复爆炸。
- **安全距离细节**：直接命中实体 / 方块时若被 `prevents_explosion` 阻止，CGC 命中流程仍会消耗穿深 / 销毁弹丸 / 留弹孔，只是不爆炸、不生成破片、不震屏；延迟引信（`preExplode` 返回后被忽略）与空爆在安全距离内会继续飞行重试；未知安全距离标记保留但不匹配任何功能；`AirburstSelectSystem` 服务端侧监听 `isShiftKeyDown` 作为兼容路径，客户端取消流程为主，服务端潜行状态识别待实测。
- **空爆 HUD**：使用原版字体绘制 emoji `💥` 并按金色 + 灰色样式，未像上游那样检测 ModernUI 决定颜色；无字体回退时显示效果取决于客户端资源 / 字体模组。
- **F14 测距细节**：`Rangefinder.clip` 不触发方块受害回调（仅视觉 / 碰撞射线），实体延迟补偿由 `EntityTrace` 通过 owner 处理；`ProjectilePhysicsManager.PROJECTILE_TARGET_BLOCK_FILTER` 是 CGC 可变全局字段，如 CGC 后续替换语义需同步检查。
- **F14 `MixinRangefinderManager` 未移植**：上游 Mixin 依赖 TaCZ 客户端火控 `RangefinderManager`（方块命中显示、弹速属性覆盖、方块命中落点修正），CGC 没有对应火控 HUD / 管理器，本实现仅以 `RangefinderClientState` 维护占位符测距缓存，不提供火控 HUD 方块命中落点预测。
- **测距标记实体**：`gunsmithlib:rangefinder_marker` 既作为不加入世界的射线检测载体，也作为弹道计算机命中点同步标记显示（上游仅用于前者且 `shouldRender` 在生产环境为 false）；本实现新增世界标记渲染，约 100 刻消失、`noSave`，`clientTrackingRange(32)` 影响远处玩家可见性；渲染使用 `RenderType.lines()`，Iris / 光影下表现未验证。
- **源码兼容 / API**：`RangefinderAPI` 仅为接口形状，脚本绑定待 F24 / F25；`ClientPlaceholders` 的 `rangefinder_result` 仍按 `pierce = 0` 调用 `Rangefinder.clip`（与上游 PAPI 一致）；曳光起点修正（`TracerStartPosFixStatics`）依赖 F31，不在本分支展开。
- **网络 ID**：新增 `1102`（C2S 选择空爆挡位）、`1103`（C2S 弹道计算机）、`1104`（S2C 弹道计算机反馈），与既有 `1100` / `1101` 不冲突；`ForgeNetworkRegistry` 仍通过 `CustomGunForge.networkAdapter` 私有桥接注册，待 CGC 提供公开扩展消息 API 后迁移。
- **平台 API 新增报告**（供跨版本评估）：Forge 侧新增 `RegisterKeyMappingsEvent`、`FMLJavaModLoadingContext.get().getModEventBus()`（与既有入口同警告）、`EntityRenderers.register`（沿用 F06 模式）、`FMLClientSetupEvent` / `FMLCommonSetupEvent`；core 未引入 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import；CGC API 使用 `IMessage` / `INetworkAdapter` / `SendUtils`、`ICustomEventHandler` / `CustomEvent`、`IInputKeySubManager` / `IKeyMapping.Creator` / `IInputKeyManager`、`IRenderGuiEvent` / `EventType.RENDER_GUI_EVENT`、`RayTraceUtils.BlockTrace` / `EntityTrace`、`ProjectilePhysicsManager` 过滤器、`_TempExplode`、`GunProjectile`、`ResourceApi`、`ShooterProperty`、`Gunsmith.getGunInfo`、`GunProjectile` 构造与 NBT 注入点；未新增第三方依赖、未新增美术 / 音频二进制资产。
- **源数据兼容**：`gun_explosive` 仅解析枪械 data；`fragments.config_id` 缺省 / 空串时忽略；`config_id` 非法资源位置抛错（比上游静默空物品更严格，待审查是否需要放宽）；`safety_distance_flags` 缺省默认 `prevents_proximity_fuse`，显式空数组不启用任何安全距离效果。

## 测试方式与验证状态

- 构建验证（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  结果：`BUILD SUCCESSFUL`；仅 `CgcmGunLibForge` / `ForgeClientKeyRegistration` 的 `FMLJavaModLoadingContext.get()` deprecation warning（既有入口同款）。
- 运行时验证：**未执行**；未启动客户端 / 服务端、未准备带 `gun_explosive` 的测试枪包。需按 [TESTING.md](../../TESTING.md)「当前测试」F13 / F14 小节使用 `forge-compat/build/libs/*.jar`（`reobfJar` 产物）实测；F13 / F14 均依赖具体枪包数据，建议先构造最小测试枪包（空爆预设、近炸、破片 `config_id`、安全距离四标记组合、测距上限枪）再执行。
- 游戏内测试要点：见 `TESTING.md` F13 / F14 小节（已区分「当前可测」与「需要测试枪包数据」）；其中弹道计算机测距日志含 `[cgcmgunlib-debug] ballistic computer measured distance=...` 便于从 `debug.log` 核对。

## AI 标记统计

- F13 提交：新增 `@PureAiGenerated` 120 个、`@NeedHumanReview` 120 个。
- F14 提交：新增 `@PureAiGenerated` 67 个、`@NeedHumanReview` 67 个。
- 合计：新增 `@PureAiGenerated` 187 个、`@NeedHumanReview` 187 个（均成对、`NeedHumanReview` 紧邻 `PureAiGenerated` 上方；构造器按注解 `@Target` 规则不标注；修改既有方法 / 字段按规范不新增标记）。
