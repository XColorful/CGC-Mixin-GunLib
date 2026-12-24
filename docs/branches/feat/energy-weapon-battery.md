# feature/energy-weapon-battery

- 范围：TODO「玩法系统」F09 能量武器 V1（旧版 battery）、F10 能量武器 V2（battery_v2）
- 基线：CGC `core1.20.1`（提交 `9ee90ee`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`041a648 feat: implement F09 legacy battery energy weapon`、`93bda2f feat: implement F10 battery_v2 energy weapon`、`2ac81b0 fix: hold F09 overheat lock until reload`
- 文档 / 测试 / Wiki：本分支后续 docs commit 更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 同步更新 `GunsmithLib-extension.md`（wiki 版本 `.11` → `.12`；无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F09 / F10 小节
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/9（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F09 能量武器 V1（旧版 battery） | ✅ 已完成（细节见限制） | `041a648`、`2ac81b0` | 解析枪械 `gunsmithlib_extension.battery`；枪械 NBT `gunsmithlib:energy_stored` 与弹药数换算储存 FE；forge-compat 挂接 Forge Energy `IEnergyStorage` 能力；换弹取消 / 过热锁保持与换弹解除、过热转移备弹与备弹回填弹匣；保留已废弃充能触发的 NBT 状态兼容 |
| F10 能量武器 V2（battery_v2） | ✅ 已完成（细节见限制） | `93bda2f` | 解析 `gunsmithlib_extension.battery_v2`；long 能量存于 NBT `gunsmithlib:energy_v2_stored`；`LongEnergyStorage` / `MutableLongEnergyStorage` / `GunEnergyStorage` 与 Forge Energy 能力包装（int 饱和转换）；动态容量 / 速率属性回调钩子；`gunsmithlib:magic_laser` 实体与客户端 `LaserManager` / `MagicLaserRenderer` / `EnergyWeaponVisuals` 接口；存在 V2 时禁用旧版 battery 行为 |

## 改动文件

### F09（`041a648`、`2ac81b0`）

- 新增（core API / 数据）：`core/api/extension/EnergyWeaponData.java`
- 新增（core 逻辑）：`core/feature/energy/EnergyWeaponSystem.java`、`ChargeableTriggerSystem.java`
- 新增（core Mixin）：`core/mixin/DefaultGunStateMixin.java`（`2ac81b0`）
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`（`battery` 字段与 getter、`hasBatteryV2` 预判）、`GunsmithLibExtensions.java`（`getBattery`）、`core/src/main/resources/cgcmgunlib.mixins.json`（`2ac81b0`）
- 新增（forge-compat）：`forge/ForgeEnergyRegistration.java`、`forge/ForgeEnergyEvents.java`
- 修改（forge-compat）：`forge/CgcmGunLibForge.java`（注册 `ForgeEnergyRegistration`）

### F10（`93bda2f`）

- 新增（core API / 数据）：`core/api/extension/EnergyWeaponV2Data.java`、`core/api/energy/LongEnergyStorage.java`、`MutableLongEnergyStorage.java`、`GunEnergyStorage.java`、`GunBattery.java`、`LaserType.java`、`LaserInstance.java`
- 新增（core 逻辑 / 实体）：`core/feature/energy/EnergyWeaponV2System.java`、`EnergyWeaponV2Storage.java`、`GunEnergyProperties.java`、`core/entity/MagicLaser.java`
- 新增（core 客户端）：`client/feature/energy/EnergyWeaponVisuals.java`、`client/feature/energy/laser/LaserManager.java`、`MagicLaserRenderer.java`、`MagicLaserUtils.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`（`battery_v2` 字段与 getter）、`GunsmithLibExtensions.java`（`getBatteryV2`）、`ExtensionJson.java`（`getLong`）、`core/init/registry/ModEntities.java`（`gunsmithlib:magic_laser`）、`client/feature/GunLibClientFeatures.java`（注册 `LaserManager`）
- 修改（forge-compat）：`forge/ForgeEnergyEvents.java`（V2 能力挂接与 `EnergyWeaponV2CapabilityProvider`）、`forge/ForgeEnergyRegistration.java`（客户端注册 `MagicLaserRenderer`）

## 实现方式

### F09 旧版 battery

- 数据解析：`GunsmithLibSharedDataExtension` 解析 `battery` 为 `EnergyWeaponData`；仅枪械 data 通过 `GunsmithLibExtensions.getBattery` 暴露。`energy_per_shot` 必须为 ≥ 1 的整数（缺省按 0 会除零，加载阶段报错），`charge_power` 必须为 ≥ 0 的整数，`needs_reload_on_full_heat` 默认 `false`。存在 `battery_v2` 时 `EnergyWeaponSystem.dataOf` 返回 `null`，旧版行为与能力均不生效。
- 能量与弹药换算：沿用上游模型，能量 = `energy_per_shot × (弹匣 + 枪管 + 虚拟备弹) + NBT 余数`，上限 = `energy_per_shot × 总弹容量`。NBT 余数键 `gunsmithlib:energy_stored`（int）。`setEnergyStored` 将能量换算为枪管 / 弹匣 / `dummy_ammo` 备弹：需要换弹且处于过热锁时全部放入备弹；否则按闭膛 / 开膛分配枪管与弹匣，超出弹匣部分放备弹。CGC 以 `dummy_ammo` 键是否存在判定 `useDummyAmmo`，本实现在备弹归零时移除该键，避免背包供弹枪械被误判为虚拟备弹模式。
- Forge Energy 能力：`ForgeEnergyEvents` 监听 `AttachCapabilitiesEvent<ItemStack>`，为旧版电池枪械挂接 `EnergyWeaponCapabilityProvider`（键 `gunsmithlib:energy_weapon_cap`），实现 `IEnergyStorage`：`canReceive = true`、`canExtract = false`、每次接收上限为 `charge_power`，充放电换算委托 core 的 `EnergyWeaponSystem`。能力在堆栈首次查询能力时懒初始化，与 CGC 自身能力设施互不干扰；V2 枪械优先挂接 V2 能力。
- 换弹与过热：
  - 注册 `ShooterReloadEvent`：仅服务端处理；无限供弹 / 创造（`ILivingShooter#cgc$hasInfiniteAmmoFeed`）放行；其余枪械仅在 `needs_reload_on_full_heat && hasOverheatLock` 时允许换弹，否则 `setCanceled(true)` 禁止换弹（与上游 `EnergyWeaponBehavior` 一致）。
  - 注册 `ShooterReloadFeedEvent` 与 `ShooterReloadFinishEvent`：仅服务端处理；`needs_reload_on_full_heat` 枪械清除过热锁并重置热量为 0；无限供弹时清空备弹防止创造溢出；同步 `ServerPlayer` 物品栏。CGC 当前仅在换弹上弹阶段发布 `ShooterReloadFeedEvent`，`ShooterReloadFinishEvent` 也一并注册以兼容后续版本。
  - `DefaultGunStateMixin` 在 CGC `_DefaultGunState#tickHeatCooldown` HEAD 注入：带 `battery` 且 `needs_reload_on_full_heat=true` 且处于过热锁时取消本次降温，阻止 CGC 自动降温解除过热锁，确保需要换弹解除。
  - 服务端玩家 tick（CGC `SERVER_PLAYER_TICK_EVENT`）：过热锁且需要换弹时把弹匣 / 枪管弹药转入 `dummy_ammo` 备弹；未锁定时若总弹药超过当前弹容量则钳制到上限并清空备弹，否则通过 `Gunsmith.magicReload` 把虚拟备弹回填弹匣并同步物品栏。
- 已废弃充能触发：`ChargeableTriggerSystem` 仅保留上游 NBT 状态键 `gunsmithlib:charging` / `gunsmithlib:charge_begin_time`、查询 / 设置方法、开火（`GunFireEvent`）结束充能与服务端玩家 tick 清理；不调用 `gunsmithlib_begin_charging` 脚本（脚本系统 F24/F25 未实现），并保留上游弃用提示常量。
- 客户端：`EnergyWeaponVisuals.HUD` 提供电池百分比 / 备弹显示换算 / 过热判定查询接口；电池 HUD 绘制由 F20 接入，过热视听反馈（`enable_overheat_feedback`）由 F21 接入。

### F10 新版 battery_v2

- 数据解析：`GunsmithLibSharedDataExtension` 解析 `battery_v2` 为 `EnergyWeaponV2Data`（仅枪械 data 通过 `GunsmithLibExtensions.getBatteryV2` 暴露）。`capacity` / `max_input_speed` / `max_output_speed` 缺省 0、必须 ≥ 0；`dynamic_capacity` / `dynamic_max_input_speed` / `dynamic_max_output_speed` 默认 `false`。类型错误 / 负数在资源加载阶段抛出并定位字段。
- 能量存储：NBT 键 `gunsmithlib:energy_v2_stored`（long，读取夹取 ≥ 0，写入夹取 ≥ 0）。`EnergyWeaponV2Storage` 实现 `GunEnergyStorage`：`getMaxEnergyStoredL` / `getMaxReceive` / `getMaxExtract` 每次按 `EnergyWeaponV2Data`（含动态回调）计算；`receiveEnergyL` 限制容量与输入速度，`extractEnergyL` 限制存储量与输出速度；`privilegedReceiveEnergyL` / `privilegedExtractEnergyL` 忽略速率上限（容量仍生效），对应上游脚本开火特权抽取。
- 动态属性钩子：`GunEnergyProperties` 保存上游属性名 `gunsmithlib_energy_capacity`、`gunsmithlib_max_energy_input_speed`、`gunsmithlib_max_energy_output_speed` 与默认恒等 `Modifier`，提供 `setModifier` 供 F25 脚本接入；`EnergyWeaponV2Data#getCapacity / getMaxInputSpeed / getMaxOutputSpeed` 在 dynamic 为 true 时调用该回调，shooter 传 `null`（与上游能力路径一致）。
- Forge Energy 能力：`ForgeEnergyEvents` 为带 `battery_v2` 的枪械优先挂接 `EnergyWeaponV2CapabilityProvider`（键 `gunsmithlib:energy_weapon_v2_cap`），同时实现 core `GunEnergyStorage` 与 Forge `IEnergyStorage`，脚本 / 扩展可通过 `cap instanceof GunEnergyStorage` 读取 long 精度。Forge int 接口的 `getEnergyStored` / `getMaxEnergyStored` 在超过 `Integer.MAX_VALUE` 时饱和截断，`receiveEnergy` / `extractEnergy` 的 int 入参天然不超过 int 上限并截断返回值；需要完整 long 精度时调用 `*L` 方法或 `GunBattery`。
- 公共 API：`GunBattery` 提供 `getStorage`、`getEnergyStored` / `setEnergyStored`、普通 / 特权 `extractEnergy` / `receiveEnergy`（支持 simulate）及静态配置查询，供 F25 脚本 API 绑定。
- 与 CGC 热量 / 充能协调：V2 不在开火事件中扣能量（具体用途由脚本控制），也不参与 V1 的换弹取消与弹药换算；存在 `battery_v2` 时 V1 的 `dataOf` 返回 `null`，避免重复扣能量或状态冲突。
- 激光实体与客户端渲染：
  - `gunsmithlib:magic_laser` 注册于 `ModEntities`（`MobCategory.MISC`、`noSummon`、`noSave`、`clientTrackingRange(0)`、`updateInterval(20)`），forge-compat 在 `FMLClientSetupEvent` 注册 `MagicLaserRenderer`。
  - `MagicLaser` 继承 `Projectile`，行为沿用上游：客户端本地临时渲染载体，持有 `LaserInstance`（起点 / 命中点 / 长度 / 滚转 / 生成时间 / 射手弱引用），服务端 tick 自我移除，不保存存档。
  - `MagicLaserUtils` 复用 F14 `Rangefinder.clip` 进行射线裁剪与端点计算，枪口附着使用 CGC `Gunsmith.getProximityMuzzlePos`；`LaserManager` 监听 CGC `EventType.RENDER_LEVEL_STAGE_EVENT`（`AFTER_ENTITIES`），按上游寿命曲线（0.9s 延迟 + 4 的负指数淡出，约 1.4s 移除）渲染实例，并提供公开 `spawnPulse(shooter, startPos, direction, range)`。
  - `MagicLaserRenderer` 不引入上游 `magic_laser.png` 贴图，改用无贴图 `RenderType.lines()` 绘制四条平行线段模拟激光束，并复刻上游 yaw / pitch 旋转与淡出 alpha。
  - `EnergyWeaponVisuals` 提供客户端 HUD 数据接口（是否电池模式、电池百分比、旧版备弹换算、过热状态、当前 / 最大能量）；实际 HUD 绘制由 F20 接入。

## 已知限制 / 待审查点

- **未做运行时验证**：全部代码仅通过编译 / 重混淆构建验证，未启动游戏 / 服务端；Forge 能力挂接与充放电、Mixin 注入、换弹事件取消与过热锁保持、实体注册与线段渲染均需按 TESTING.md 实测。
- **F09 能量换算与 CGC 弹药语义**：沿用上游「能量 = 弹药数 × energy_per_shot + 余数」模型，能量与弹匣 / 虚拟备弹强绑定；CGC 以 `dummy_ammo` NBT 键是否存在判定 `useDummyAmmo`（TaCZ 以枪械配置判定），本实现备弹归零时移除该键以降低对背包供弹枪械的影响，但与真实上游细节可能有差异。
- **F09 充放电限制**：`charge_power` 仅限制单次 `receiveEnergy` 调用接收量，没有额外的每 tick 自动充电逻辑（上游同样由外部 FE 设备按能力接口充放电）；`canExtract = false`，不能向外部放电；`energy_stored` 余数键即使为 0 也会写入。
- **F09 换弹与备弹回填**：备弹回填依赖 `Gunsmith.magicReload`，仅对 `AmmoFeedType.MAGAZINE` 生效；其它供弹类型（INVENTORY / MANUAL / FUEL）可能无法把备弹转回弹匣。过热锁保持 Mixin 会冻结 `needs_reload_on_full_heat` 枪械的 CGC 自动降温，直到换弹完成；若枪械没有热量数据则 CGC 不会设置过热锁，`needs_reload_on_full_heat` 不产生效果。`ShooterReloadFinishEvent` 在当前 CGC 中未被发布，实际依赖 `ShooterReloadFeedEvent`。
- **F09 客户端显示与反馈**：电池 HUD（上游需 `battery_hud_back/front` 贴图，属 CC-BY-NC-ND 资产，未引入）由 F20 接入；`enable_overheat_feedback` 过热烟雾与音效由 F21 接入；`ChargeableTriggerSystem` 不调用脚本回调。
- **F10 脚本与动态属性**：能量消耗完全留给脚本（F25），当前没有任何开火扣能量逻辑；`GunEnergyProperties` 默认恒等，脚本无法修改容量 / 速率；`GunBattery` 为 F25 预留的 Java API。
- **F10 Forge int 接口截断**：Forge `IEnergyStorage` 的 int 接口无法表示超过 `Integer.MAX_VALUE` 的能量，本实现在 `getEnergyStored` / `getMaxEnergyStored` 处饱和截断；接收 / 抽取 int 入参不可能超过上限，因此未做分块多次调用；需要超过 int 范围时使用 `GunEnergyStorage#*L` 或 `GunBattery`。
- **F10 激光渲染**：`MagicLaserRenderer` 使用无贴图线段渲染而非上游 `MagicLaserModel` + 发光贴图盒体（避免引入原美术资产），外观与上游不同；`MagicLaser` 为客户端本地实体，不参与服务端同步；`LaserManager` 与上游 `ENABLED = false` 一致不自动接入开火事件，需外部调用 `spawnPulse` 才能触发；`MagicLaserUtils` 未实现上游精确枪口偏移（依赖 TaCZ `GunDisplayInstance` 枪模路径），第一人称激光起点为 CGC 近似枪口位置；CGC `IRenderLevelStageEvent` 仅提供模型视图矩阵与相机坐标，需自建 `PoseStack` 交给实体渲染调度器，矩阵 / 队列刷新与 Iris 光影兼容性未验证。
- **F10 客户端 HUD / 充电进度 / 过热反馈**：`EnergyWeaponVisuals` 仅提供数值查询接口，不绘制电池 HUD、充电进度或过热反馈（分别由 F20 / F21 接入；上游贴图资产未引入）。
- **Mixin 与网络**：新增 `DefaultGunStateMixin`（目标 CGC 内部 `_DefaultGunState#tickHeatCooldown`），未修改既有 Mixin 目标；未新增网络消息 ID（既有 1100–1104 不变）。
- **平台 API 新增报告**（供跨版本评估）：Forge 侧新增 `AttachCapabilitiesEvent<ItemStack>`、`ForgeCapabilities.ENERGY`、`IEnergyStorage`、`ICapabilityProvider`、`Capability<T>` / `Direction` / `LazyOptional`、`MinecraftForge.EVENT_BUS.register`、`EntityRenderers.register`、`FMLClientSetupEvent`、`FMLCommonSetupEvent`；core 未引入 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import。CGC API 使用 `ICustomEventHandler` / `IEventHandler` / `ICustomEventRegister` / 自定义与内置事件类型、`IGun` / `GunInfo` / `Gunsmith`、`ILivingShooter`、`NBTUtils`、`GunProperty`、`IRenderLevelStageEvent` / `RenderLevelStage`、`Rangefinder`、`ModEntities` 注册设施；未新增第三方依赖、未新增美术 / 音频二进制资产、未新增音效。
- **源数据兼容**：`battery` / `battery_v2` 仅解析枪械 data；`battery.energy_per_shot` 缺省或 < 1、字段类型错误、`battery_v2` 负数 / 类型错误均在资源加载阶段报错；未知多余字段忽略。

## 测试方式与验证状态

- 构建验证（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  结果：`BUILD SUCCESSFUL`；仅既有 `CgcmGunLibForge` / `ForgeClientKeyRegistration` 的 `FMLJavaModLoadingContext.get()` deprecation warning 与既有源码 deprecation 提示。
- 运行时验证：**未执行**；未启动客户端 / 服务端、未准备带 `battery` / `battery_v2` 的测试枪包。需按 [TESTING.md](../../TESTING.md)「当前测试」F09 / F10 小节使用 `forge-compat/build/libs/*.jar`（`reobfJar` 产物）实测；F09 / F10 均依赖具体枪包数据与 CGC 热量 / 弹药配置，建议先构造最小测试枪包再执行。
- 游戏内测试要点：见 `TESTING.md` F09 / F10 小节（已区分「当前可测」与「需要测试枪包数据」）。

## AI 标记统计

- F09 提交 `041a648`：新增 `@PureAiGenerated` 63 个、`@NeedHumanReview` 63 个。
- F10 提交 `93bda2f`：新增 `@PureAiGenerated` 121 个、`@NeedHumanReview` 121 个。
- F09 修复提交 `2ac81b0`：新增 `@PureAiGenerated` 3 个、`@NeedHumanReview` 3 个。
- 合计：新增 `@PureAiGenerated` 187 个、`@NeedHumanReview` 187 个（均成对、`NeedHumanReview` 紧邻 `PureAiGenerated` 上方；构造器按注解 `@Target` 规则不标注；修改既有方法 / 字段按规范不新增标记）。
