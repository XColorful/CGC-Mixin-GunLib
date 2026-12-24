# F19 屏幕震动

## 功能

- 枪械 data 的 `gunsmithlib_extension.screen_shake` 配置四种触发时机的震动条目：`on_shoot`（开火时对周边实体含射手）、`on_hit`（命中时对命中目标）、`on_impact`（命中时对周围实体）、`on_explosion`（爆炸时对周围实体，为空则回退 `on_impact`）。
- 每条参数：`base_power`（默认 20）、`range`（默认 32）、`magnitude_yaw` / `magnitude_pitch` / `magnitude_roll`（默认 0.5 / 1 / 0.5）、`intensity`（默认 1.3，影响振幅上限）、`restitution`（默认 0.08，影响震动频率）、`drag`（默认 0.3）、`translation_magnitude_x/y/z`（默认 0，相机位移震动）。
- 震动强度按目标到震源距离平方衰减并受 `range` 截断（最大 45 度）；服务端在开火 / 命中 / 爆炸事件后向附近玩家或命中目标发送 RPC，客户端用 Ritchie's Projectile Library 的 `ModScreenShakeHandler` / `ScreenShakeEffect` 模拟弹簧阻尼（最多 32 个并行处理器），相机旋转由 RPL 处理，平移分量通过 `ViewportEvent.ComputeCameraAngles` 调用 `Camera.move`。

## GunsmithLib 源码

- 数据：`src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/screen_shake/ScreenShakeData.java`、`ScreenShakeEntryData.java`、`ScreenShakeType.java`。
- 服务端触发：`src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/screen_shake/ScreenShakeSystemCommon.java`（`GunFireEvent`、`AmmoHitAnything.Post`、`EntityHurtByGunEvent.Post`；RPC `near` / `to`）。
- 客户端：`client/gunpack_extension/screen_shake/ScreenShakeSystemClient.java`、`ScreenShakeHandler.java`、`ScreenShakeHandlers.java`、`mixin/client/minecraft/CameraAccessor.java`。
- 构建依赖：`build.gradle` 中 Ritchie's Projectile Library `compileOnly` + `runtimeOnly jarJar` 打包（见 `changelogs/7.0.0.md`）。

## 当前状态

- GunsmithLib 7.0.0 新增、7.3.0 保持；震动模拟直接依赖 Ritchie's Projectile Library（通过 JarJar 内置运行）。
- ✅ 已在本仓库实现（2026-12-24，分支 `feature/screen-shake`，提交 `ed5c179`）：
  - `ScreenShakeData` / `ScreenShakeEntryData` / `ScreenShakeType` 解析 `gunsmithlib_extension.screen_shake` 的 `on_shoot`、`on_hit`、`on_impact`、`on_explosion`（为空回退 `on_impact`），默认值沿用上游；通过现有 F01 `GunsmithLibSharedDataExtension` 挂载，非法类型在加载阶段报错。
  - 服务端 `ScreenShakeSystem` 监听 CGC `GunFireEvent`、`ProjectileHitBlockEvent`、`ProjectileHitEntityFinishEvent`，爆炸通过 `TempExplodeMixin` 注入 `_TempExplode#explode` 入口触发；按目标到震源距离平方衰减、`range` 截断、单次上限 45，并为每个接收玩家单独计算后经 CGC `SendUtils.sendMessageToPlayer` 下发 `S2CMessageScreenShake`（复用 `IMessage` 与 CGC 通道；`ForgeNetworkRegistry` 使用 `CustomGunForge.networkAdapter` 以 ID 1100 注册，未另建 `SimpleChannel`）。`on_hit` 仅对玩家目标触发，位置按上游逻辑沿目标视线偏移 `range / 100`；`on_impact` 对范围附近玩家触发；爆炸弹丸不再重复触发 `on_impact`。
  - 客户端 `ScreenShakeSystemClient` 通过 CGC `IComputeCameraAnglesEvent` 叠加 yaw / pitch / roll 震动，并通过 `CameraAccessor` 调用原版 `Camera#move(z, y, x)` 应用平移震动；`ScreenShakeHandler` 自实现弹簧-阻尼积分（每 tick 10 次迭代，`restitution` / `drag`，渲染时按 partialTick 插值，`intensity` 缩放振幅与 `45 × intensity` 旋转 / `1.8 × intensity` 平移上限），`ScreenShakeHandlers` 轮转维护最多 32 个并行处理器。
  - 不依赖 Ritchie's Projectile Library：未引入其编译期依赖，自实现弹簧阻尼即可满足相同数据与模拟语义，因此跳过可选 RPL 兼容（如后续需要 RPL 共存再评估）。
  - 已知限制：未进行运行时 / 游戏内验证；相机位移通过原版 `Camera#move` 在 CGC 相机角度事件中修改位置（与上游思路一致），若其他模组在同一事件后重置相机位置可能被覆盖；爆炸事件由 CGC 内部 `_TempExplode` Mixin 触发（CGC 暂无爆炸事件 API），对 CGC 内部签名变化敏感；`on_hit` 与距离判定以服务端实体眼位近似相机位置，可能与客户端实际相机位置存在小幅差值；未实现 RPL 兼容。
  - 调试：服务端触发与客户端接收均输出 `[cgcmgunlib-debug] screen shake ...` 日志（`debug.log` 可见）。

## 能否接到 CGC

**结论：可接入 CGC（待办，需替代或可选兼容 Ritchie's Projectile Library）。**

依据（实现方式：用 CGC 相机事件 + 自实现弹簧震动模拟，事件触发并网络广播）：

- CGC 已有客户端相机事件 `client/api/event/IComputeCameraAnglesEvent.java`（可读写 yaw / pitch / roll，用于旋转震动），平移震动可在 `IComputeCameraAnglesEvent` / `IClientTickEvent` 配合 Mixin 原版 `Camera#move` 或 CGC 相机兼容层实现；相机位移 / 旋转每帧可读取 `Minecraft.getInstance().getPartialTick()`。
- 触发点可用 CGC `ShooterFireEvent` / `GunFireEvent`（开火）、`ProjectileHitEntityEvent` / `ProjectileHitBlockEvent`（命中 / 命中环境）、`_TempExplode` 或 `ProjectileKillEntityEvent`（爆炸），并配合 CGC 网络框架 `INetworkAdapter` / `SendUtils.sendMessageToAllPlayersNearby`（或 `sendMessageToPlayer` 对单一目标）下发震动参数；服务端需按距离平方计算 `power` 与 `range`，客户端每帧应用。
- 依赖处理：项目兼容政策不允许引入不满足跨版本条件的第三方硬依赖；建议在 CGC 侧按上游 `ScreenShakeHandler` 的弹簧阻尼数学（`restitution` / `drag` / `intensity` 上限、平移积分）自实现轻量模拟，不依赖 RPL；若希望保留 RPL 行为，可在本仓库 compat 模块中仅对已安装 RPL 的环境走可选兼容（检测 modid，非硬依赖）。需注意上游 `ScreenShakeHandler` 中旋转位移模拟由 RPL 的实现与 mixin 负责，若自实现需同时补齐旋转弹簧模拟。
- 不确定项：CGC 各 MC 版本相机坐标轴 / `Camera#move` 名称与参数顺序（上游 `camera.invokeMove(z, y, x)`）需核对；CGC 是否有现成屏幕震动 / 相机位移兼容钩子需确认；`on_hit` 的目标定位逻辑（瞄准点 / 子弹位置）需适配 CGC 命中事件提供的实体与位置信息。
