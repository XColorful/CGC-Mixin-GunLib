# feature/fire-control-homing

- 范围：TODO「玩法系统」F12 火控与制导
- 基线：CGC `core1.20.1`（提交 `8719ecd`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`dd7bac3 feat: implement F12 fire control and homing`
- 文档 / 测试 / Wiki：本分支后续 docs commit 更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md`、`docs/wiki/Client-tooltip-and-placeholders.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 提交 `3949c09 docs: document fire control and homing extensions`（`GunsmithLib-extension.md` 版本 `.15` → `.16`，`Client-tooltip-and-placeholders.md` 版本 `.11` → `.12`；无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F12 小节
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/13（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| 火控数据解析 | ✅ 已完成（细节见限制） | `dd7bac3` | 解析枪械 `gunsmithlib_extension.fire_control` 的 `angular_range` / `range_override` / `torque` / `torque_lerp_rate`；兼容旧 TaCZ `tacz_fire_control_extension:fire_control_system.aim_cone_angle`；修复 CGC `GunData` / `GunDisplay` 扩展解析接收者缺陷 |
| 目标搜索 API | ✅ 已完成 | `dd7bac3` | 提供公共 `TargetSearcher`（`search` / `getEstimatedHitPos` / `realtimeHitPosition` / `SearchResult`）与 `TargetSearcherCache`；结合 CGC 有效射程与 F02 属性 `aim_lock_range` / `aim_lock_angle` |
| 弹丸制导 | ✅ 已完成（未运行时验证） | `dd7bac3` | 无 `torque` 高速动能弹发射时直接指向目标并飞行中持续修正；有 `torque` 低速弹交 `HomingProjectileBehavior` 每 tick 限制转向角；`ModEntities.GUN_PROJECTILE` 更新间隔缩短为 `min(原值, 2)` |
| 网络同步 | ✅ 已完成（未运行时验证） | `dd7bac3` | 新增 S2C 锁定目标包 ID `1106`（附 `torque` / `torqueLerpRate`）；客户端待处理缓存 + 本地预测；火控弹丸 `ChunkMap` `trackDeltas` 放行以兼容 F31 曳光稳定 |
| 客户端 HUD 与视觉 | ✅ 已完成（细节见限制） | `dd7bac3` | `FireControlVisuals` 实现 HUD v1 `[+]` / v2 敌我着色程序化准星与外环、16 格外目标名；读取 `fire_control_hud_version` |
| 方块目标落点预测 | ✅ 已完成（未运行时验证） | `dd7bac3` | 新增客户端配置 `official_fire_control_on_blocks`（默认 `true`）与 `official_fire_control_on_block_calibration_passes`（默认 `4`）；`FireControlBlockPrediction` 模拟下坠并迭代校准，橙色标记绘制 |
| 脚本目标搜索 API | ⏸ 留给 F25 | — | 仅提供公共 `TargetSearcher`，脚本绑定随 F25 接入 |

## 改动文件

- 新增（core API / 数据）：`core/api/extension/FireControlData.java`、`OldFireControlData.java`、`OldFireControlHolder.java`、`core/api/entity/FireControlBulletData.java`、`FireControlProjectileState.java`、`core/api/util/TargetSearcher.java`
- 新增（core 逻辑 / 网络）：`core/feature/firecontrol/FireControlBehavior.java`、`HomingProjectileBehavior.java`、`TargetSearcherCache.java`、`FireControlTargetSync.java`；`core/network/message/S2CMessageSyncLockedTarget.java`
- 新增（core 混入）：`core/mixin/GunDataParsingMixin.java`、`GunDataReadCustomKeyInvoker.java`、`DefaultGunFireFireControlMixin.java`、`GunProjectileFireControlMixin.java`、`ModEntitiesUpdateIntervalMixin.java`、`ChunkMapHomingTrackDeltaMixin.java`
- 新增（客户端）：`client/feature/firecontrol/FireControlVisuals.java`、`FireControlBlockPrediction.java`；`client/mixin/GunDisplayParsingMixin.java`、`GunDisplayReadCustomKeyInvoker.java`；`client/network/message/_S2CMessageSyncLockedTarget.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`、`GunsmithLibExtensions.java`、`client/config/GunLibClientConfig.java`、`client/feature/GunLibClientFeatures.java`、`core/src/main/resources/cgcmgunlib.mixins.json`、`core/src/main/resources/cgcmgunlibclient.mixins.json`
- 新增 / 修改（forge-compat）：新增 `forge/ForgeFireControlRegistration.java`；修改 `forge/CgcmGunLibForge.java`、`forge/ForgeNetworkRegistry.java`
- 文档 / 测试：`docs/branches/feat/fire-control-homing.md`、`TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md`、`docs/wiki/Client-tooltip-and-placeholders.md`

## 实现方式

- 数据解析：`GunsmithLibSharedDataExtension` 在原有 `gunsmithlib_extension` 原始 JSON 上调用 `FireControlData.fromJson(rawJson.get("fire_control"))`；`angular_range` 默认 `0`、`range_override` 默认 `-1`、`torque` 通过 `ExtensionJson.hasValue` 区分留空与 `0`、`torque_lerp_rate` 默认 `0`，类型错误抛 `IllegalArgumentException` 并由资源加载定位。`GunsmithLibExtensions.getFireControl(GunData)` 仅枪械 data，不回退弹药；`getOldFireControl` 读取 `OldFireControlHolder` 混入字段。
- CGC 扩展解析修复：核对 CGC `GunData#fromJsonReader` / `GunDisplay#fromJsonReader` 字节码发现默认键分支的 `readCustomKey` 调用落在 `this`（静态 `PARSER` 单例）而不是新建 pojo，导致 `gunsmithlib_extension` 未落到实际对象。新增 `GunDataParsingMixin` / `GunDisplayParsingMixin`：构造器 TAIL 通过 `ThreadLocal` 记录新建实例，`@Redirect` 将 `readCustomKey` 转发到 `GunDataReadCustomKeyInvoker` / `GunDisplayReadCustomKeyInvoker` 调用当前实例，`fromJsonReader` RETURN 清理 `ThreadLocal`；`@Inject` / `@Redirect` 使用完整方法描述符避免桥方法歧义。旧 TaCZ 键在 `GunData` 的 `readCustomKey` HEAD 解析并取消原调用，异常转为 `IOException` 定位。
- 目标搜索：`TargetSearcher.search(LivingEntity, GunData, float)` 从 `ShooterGunModifierCache` 取有效射程（或 `range_override >= 0` 覆盖），再以该值为 base 用 `GunAttributeMath.evaluateWithBase` 求 `AIM_LOCK_RANGE` / `AIM_LOCK_ANGLE`；范围上限 `1024`，角度阈值 `< 0.5` 度返回空。候选为 `level.getEntities(EntityTypeTest.forClass(LivingEntity.class), bb.inflate(range + 2), c != shooter && shooter.canAttack(c))`；人形站立目标按 eye → eye/foot 中点 → foot 取首个 LOS 命中点，非人形取 eye；LOS 为原版 `clip(COLLIDER, NONE, null)`；按 `c² - a²` 选最小优先级。`SearchResult` 以实体 body yaw（`LivingEntity.yBodyRot`，其他 `getYRot()`）把命中点相对身体基点转为局部偏移；`realtimeHitPosition` 用 CGC `EntityUtils.Hitbox.getTracedHitbox` 延迟补偿碰撞箱还原实时中心。缓存 `TargetSearcherCache` 按 `(shooter, range, maxAngle, partialTicks)` 分线程存储，服务端 / 客户端 tick 事件清空；客户端线程识别由 `FireControlVisuals.register` 注入 Minecraft 线程判定，core 不引用客户端类。
- 发射挂钩：`DefaultGunFireFireControlMixin` 在 `_DefaultGunFire#doGunFire` 重定向 `Level.addFreshEntity`（`remap = true` 生成 `m_7967_` refmap 映射），在 `doBulletSpread` 之后、实体加入世界之前调用 `FireControlBehavior.onBulletCreate`；仅服务端且有 `livingShooter` 时执行。高速无 `torque` 路径在服务端把速度矢量归一化到原速度并写回 `yRot` / `xRot`，`GunProjectileFireControlMixin` tick HEAD 每 tick 朝目标实时命中点持续修正（对应上游 `beforeTrace`）；有 `torque` 路径交给 `HomingProjectileBehavior`，tick TAIL 用 Rodrigues 旋转实现 `slerp`，最大转角 `radians(torque) + angle × torque_lerp_rate`。
- 弹丸状态与 NBT：`GunProjectileFireControlMixin` mixin `GunProjectile` 实现 `FireControlProjectileState`，持有 `FireControlBulletData`（激活 / 制导 / 扭矩 / 目标 UUID 与实体 ID / 相对位置），以 `cgcmgunlib_fire_control_*` 独立 NBT 键在 `addAdditionalSaveData` / `readAdditionalSaveData` TAIL 读写，不修改 CGC 既有 NBT。
- 同步与防漂移：制导弹丸创建时 `HomingProjectileBehavior` 用 `SendUtils.sendMessageToNearbyPlayers(shooter, S2CMessageSyncLockedTarget)` 发送子弹 ID、目标实体 ID、`torque`、`torqueLerpRate`（ID `1106`，`ForgeNetworkRegistry` 注册）；客户端 `_S2CMessageSyncLockedTarget` 若子弹已存在则直接写入状态，否则由 `FireControlTargetSync` 暂存，首 tick HEAD 消费。`ModEntitiesUpdateIntervalMixin` 重定向 `ModEntities.lambda$static$0` 的 `EntityType.Builder.updateInterval`（`remap = true` 生成 `m_20717_` 映射）为 `min(原值, 2)`；`ChunkMapHomingTrackDeltaMixin` 在 `ChunkMap#addEntity` 重定向 `EntityType.trackDeltas()`，火控激活弹丸返回 `true`，使 `ServerEntity` 发送速度包并避免 F31 `ServerEntityTracerTrackingMixin` 因 `trackDelta=false` 丢弃移动 / 传送包；未激活弹丸保持原行为。
- HUD 与视觉：`FireControlVisuals` 实现 `IEventHandler`，在 `EventType.RENDER_LEVEL_STAGE_EVENT` 的 `AFTER_ENTITIES` 阶段缓存 `RenderSystem.getProjectionMatrix() * event.getModelViewMatrix()` 与相机位置；在 `RENDER_GUI_EVENT` 用视图投影矩阵把世界点投影为屏幕坐标。`fire_control_hud_version` 取自 `GunDisplayExtensionApi.getFireControlHudVersion`：`0` 不绘制，`1` 绘制红色 `[+]`，`2` 以 `GuiGraphics.fill` 程序化绘制准星与外环（选中 10 tick 内 `sqrt(sin(alpha × π / 2))` 从 `3×` 渐变到 `1×`，外环旋转），敌我判定递归追踪 `TraceableEntity` / `OwnableEntity` owner 后按 `isAlliedTo` / `Enemy` / `NeutralMob` 着色，距离 `> 16` 格时绘制目标名。未使用上游 PNG 贴图资产，也未实现 Forge `RenderLivingEvent` 世界空间文字。
- 方块落点预测：`FireControlBlockPrediction.predict` 需客户端配置开启、主手有新版或旧版火控数据、`ILocalShooterGetter#cgc$getRenderAimingProgress >= 0.9`、`_BulletData` 存在且 `Rangefinder.clip` 首次命中 `BlockResult`；最大距离取 `min(RangefinderSupport.getEstimatedMaxRange, 1024)`；每 tick 子速度公式为附件 `BULLET_SPEED`（或基础 `bulletSpeed`）× `SyncConfig.getProjectileSpeedMultiplier()` / 20；`calculateDrop` 最多 600 tick 模拟 `vertical += verticalVelocity × ratio`、`speed *= 1 - friction`、`verticalVelocity = verticalVelocity × (1 - friction) - gravity`；按配置次数旋转方向重测 block ray 更新落点；橙色十字标记由 `FireControlVisuals` 投影绘制。仅展示预测标记，不改动 CGC 瞄具归零 / 视角 / 开火模式。
- 配置：`GunLibClientConfig` 以 CGC `IModConfigSpecBuilder` 新增 `official_fire_control_on_blocks`（`boolean`，默认 `true`）与 `official_fire_control_on_block_calibration_passes`（`int`，默认 `4`，范围 `0`–`Integer.MAX_VALUE`），沿用 `ForgeClientConfigRegistration` 注册到 `config/cgcmgunlib-client.toml`；提供 getter 并在未初始化时返回默认值。
- 调试日志：服务端开火锁定输出 `[cgcmgunlib-debug] fire control high-speed lock ...` / `fire control homing bullet created ...`；客户端选中 / 丢失目标输出 `fire control hud locked / lost ...`；方块落点预测约每 10 tick 输出 `fire control block prediction ...`（`gun` / `distance` / `drop` / `pos`）。
- 平台接线：`ForgeFireControlRegistration` 在 `FMLCommonSetupEvent` 的 `enqueueWork` 中调用 `TargetSearcherCache::registerServer`；`CgcmGunLibForge` 构造期注册该监听器；客户端缓存清理与线程供应由 `GunLibClientFeatures.init` → `FireControlVisuals.register` 完成。

## 已知限制 / 待审查点

- **未做运行时验证**：全部代码仅通过编译 / 重混淆构建验证，未启动客户端 / 服务端；所有 Mixin 注入点、refmap 映射（`Level#addFreshEntity → m_7967_`、`EntityType$Builder#updateInterval → m_20717_`、`ChunkMap#addEntity` / `EntityType#trackDeltas`、`GunProjectile` tick / NBT）、`ModEntities.lambda$static$0` 方法名、协议包时序、HUD 投影与方块预测均待游戏内实测。
- **CGC 其他 pojo 解析缺陷未广泛修复**：仅用 Mixin 修正 `GunData` 与 `GunDisplay` 的 `fromJsonReader` 接收者缺陷；`GunIndex` / `AmmoIndex` / `AttachmentData` 等若存在同类 `PARSER` 调用问题未在本分支处理，后续需要时按同模式逐个修正。
- **CGC 无 TaCZ `RangefinderManager` / `FireControlManager`**：客户端 HUD 与方块落点预测改为 CGC `IRenderLevelStageEvent` + `IRenderGuiEvent` 实现；上游 `MixinLivingEntityFireSelect` / `MixinFireSelectKey` 相关火控按键行为 CGC 没有对应 TaCZ 对象，本分支未添加开火模式切换专用 Mixin，沿用 CGC 现有开火模式 / 瞄具逻辑。
- **视觉资产降级**：v2 准星 / 外环以 `GuiGraphics.fill` 程序化绘制（无 `v2_crosshair_*.png`），v1 由世界空间 `SEE_THROUGH` 文字改为屏幕投影 `[+]`；未复刻上游文字缩放 / 描边细节；投影矩阵在光影 / 开镜 / 高 GUI 缩放下的对齐待实测。
- **网络包扩展**：`S2CMessageSyncLockedTarget` 相比上游额外携带 `torque` 与 `torqueLerpRate`（`double`），以便客户端在两次服务端修正之间本地执行相同制导预测；服务端在实体创建前发送锁定包，依赖客户端 `FireControlTargetSync` 待处理缓存按实体 ID 消费，若包丢失或实体 ID 复用时机异常可能导致客户端不预测（服务端仍会以位置 / 速度包修正）；未处理重载世界时的待处理缓存清理。
- **目标搜索细节**：`TargetSearcher` 的 LOS 沿用上游原版 `clip(COLLIDER, NONE, null)`，不走 F16 `raytrace_control` 方块过滤；人形判定按 `Pose.STANDING` 且高度大于宽 / 深；候选过滤只使用 `shooter.canAttack`，未额外排除旁观者 / 创造玩家（与上游一致）；`aim_lock_range` / `aim_lock_angle` 属性以枪械配置值为 base 求值，不直接读取属性默认值；F25 脚本目标搜索绑定留给后续。
- **发射挂钩耦合 CGC 字节码**：`DefaultGunFireFireControlMixin` 依赖 `_DefaultGunFire#doGunFire` 内唯一一次 `Level.addFreshEntity` 调用及方法参数列表；`ModEntitiesUpdateIntervalMixin` 依赖 `ModEntities.lambda$static$0` 方法名与 `updateInterval(4)` 调用，升级 CGC 版本后需重新核对字节码与 refmap。`ChunkMapHomingTrackDeltaMixin` 与 F31 `ServerEntityTracerTrackingMixin` 的交互按字节码推断，需实测确认制导弹丸移动 / 速度包不被丢弃且普通弹丸仍按 F31 过滤。
- **高速弹客户端表现**：无 `torque` 高弹速路径不在客户端重放目标修正，完全依赖 `trackDeltas=true` 的服务端位置 / 速度修正；高速弹在两次同步间的客户端预测与命中点可能短暂偏差，待实测。客户端 `HomingProjectileBehavior.findTarget` 依赖服务端同步的目标实体 ID，跨维度 / 未加载区块目标无修正。
- **方块落地校准**：`calculateDrop` 按上游公式 600 tick 上限与 `look.y` 作为初始垂直分量；开镜瞄准进度使用 `cgc$getRenderAimingProgress` 阈值 `0.9`，与 CGC 不同瞄具的进度曲线兼容性待验证；预测仅绘制标记，不修改弹丸初速或命中判定。
- **配置与平台 API**：`GunLibClientConfig` 新增两个 `IModConfigSpec` 配置项沿用 `forge-compat` 既有 `ForgeClientConfigRegistration`；`ForgeFireControlRegistration` 使用 Forge `FMLCommonSetupEvent` 与 `IEventBus`，core 未引入 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import；新增平台 API 仅 Forge 侧事件总线接线，无新增第三方依赖、无新增美术 / 音频二进制资产。
- **网络 ID**：沿用 `1106`（S2C 锁定目标同步），与既有 `1100`–`1105` 不冲突；`ForgeNetworkRegistry` 仍通过 `CustomGunForge.networkAdapter` 注册，待 CGC 提供公开扩展消息 API 后迁移。

## 测试方式与验证状态

- 构建验证（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  结果：`BUILD SUCCESSFUL`；仅既有 `CgcmGunLibForge` 等 `FMLJavaModLoadingContext.get()` deprecation warning；产物 `forge-compat/build/libs/cgcmgunlib-0.0.0-forge-1.20.1.jar`。已检查 refmap 包含 `DefaultGunFireFireControlMixin`（`Level#addFreshEntity → m_7967_`）、`ModEntitiesUpdateIntervalMixin`（`EntityType$Builder#updateInterval → m_20717_`）、`ChunkMapHomingTrackDeltaMixin` 与 `GunProjectileFireControlMixin` 映射。
- 运行时验证：**未执行**；未启动客户端 / 服务端、未准备带 `fire_control` 的测试枪包。需按 [TESTING.md](../../TESTING.md)「当前测试」F12 小节使用 `:forge-compat:reobfJar` 产物实测；高速 / 低速制导、HUD、方块落点预测均依赖具体枪包数据，建议构造最小测试枪（高低速各一把，分别含 / 不含 `torque`，并带旧 TaCZ 键）再执行。
- 游戏内测试要点：见 `TESTING.md` F12 小节（已区分「当前可测」与「需要测试枪包数据 / 专用服务端」）；调试日志关键字 `[cgcmgunlib-debug] fire control ...`。

## AI 标记统计

- F12 提交：新增 `@PureAiGenerated` 119 个、`@NeedHumanReview` 119 个（23 个新增文件 + 6 个既有文件新增 getter / 方法；均成对、`NeedHumanReview` 紧邻 `PureAiGenerated` 上方；构造器按 `@Target` 规则不标注；修改既有方法 / 字段按规范不新增标记）。
