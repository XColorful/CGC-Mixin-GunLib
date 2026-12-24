# feature/screen-shake

- 范围：TODO「玩法系统」F19 屏幕震动
- 基线：CGC `core1.20.1`（提交 `ec57583`，已含 PR #2 合并结果），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/3（待审查）
- 运行时测试状态：**尚未进行运行时/游戏内验证**；未提供测试服务器 / 枪包；待测项见 [TESTING.md](../../TESTING.md)

## 功能提交

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F19 屏幕震动 | ✅ 已完成 | `ed5c179 feat: implement F19 screen shake` | 见下方“F19 实现说明” |

## F19 实现说明

- 数据：`core/api/extension/ScreenShakeData`、`ScreenShakeEntryData`、`ScreenShakeType` 解析 `gunsmithlib_extension.screen_shake` 的 `on_shoot`、`on_hit`、`on_impact`、`on_explosion`（为空回退 `on_impact`），默认值沿用上游（`base_power=20`、`range=32`、`magnitude_yaw=0.5`、`magnitude_pitch=1`、`magnitude_roll=0.5`、`intensity=1.3`、`restitution=0.08`、`drag=0.3`、`translation_magnitude_x/y/z=0`）；通过现有 F01 `GunsmithLibSharedDataExtension` 挂载，非法类型在加载阶段报错；`GunsmithLibExtensions` 新增枪械数据查询入口。
- 服务端 `core/feature/screenshake/ScreenShakeSystem`：
  - 通过 CGC 自定义事件系统监听 `GunFireEvent`（开火）、`ProjectileHitBlockEvent`（命中方块 / 环境）、`ProjectileHitEntityFinishEvent`（命中实体后的 `on_hit` / `on_impact`）。
  - 爆炸：CGC 1.20.1 暂无爆炸事件，`core/mixin/TempExplodeMixin` 在 `_TempExplode#explode` 入口按启用的爆炸数据调用 `ScreenShakeSystem.onExplosion`；爆炸弹丸在方块 / 实体命中处不再重复触发 `on_impact`。
  - 强度：`power = min(45, max(1 - distanceSqr / range^2, 0) * base_power)`，`range <= 0` 不触发；遍历 `ServerLevel.players()` 按眼位距离筛选范围并为每个接收玩家单独计算后经 CGC `SendUtils.sendMessageToPlayer` 下发；`on_hit` 仅对玩家目标发送，震源位置按上游逻辑沿目标视线偏移 `range / 100`。
  - 网络：`core/network/message/S2CMessageScreenShake` 实现 CGC `IMessage`；平台侧 `forge/ForgeNetworkRegistry` 沿用 CGC-Mixin-Overrider 的做法通过 `CustomGunForge.networkAdapter` 注册（消息 ID 1100，避开 CGC 内部 0 起 ID 与 Overrider 的 1000/1001），未在本模组内另建 `SimpleChannel` / `NetworkRegistry`。
  - 平台接线：`forge/ForgeScreenShakeRegistration` 在 `FMLCommonSetupEvent` 注册网络消息与服务端事件处理器、在 `FMLClientSetupEvent`（内部类延迟加载客户端类）注册客户端事件处理器。
- 客户端：
  - `client/feature/screenshake/ScreenShakeHandler` 自实现弹簧-阻尼积分（每 tick 10 次迭代，`restitution` / `drag` 下限 0.005，渲染时按 `partialTick` 做位移 / 速度 / 加速度插值；`intensity` 缩放有效振幅，旋转幅值上限 `45 × intensity` 度、平移幅值上限 `1.8 × intensity` 格；速度冲量沿用上游公式 `mag * rand - rand * 0.5` 并对 0 分量跳过）。
  - `ScreenShakeHandlers` 轮转维护最多 32 个并行处理器，复用时清空旧旋转与平移状态。
  - `ScreenShakeSystemClient` 注册 CGC `EventType.CLIENT_TICK_EVENT`（推进模拟）与 `EventType.COMPUTE_CAMERA_ANGLES_EVENT`（将 x/y/z 旋转位移叠加到 yaw/pitch/roll；通过 `CameraAccessor` 调用原版 `Camera#move(z, y, x)` 应用平移位移）。
  - `client/mixin/CameraAccessor` 为原版 `Camera#move` 的 `@Invoker` 访问器，已加入 `cgcmgunlibclient.mixins.json`。
- 不依赖 Ritchie's Projectile Library：未引入编译期 / 运行时依赖，自实现弹簧阻尼以满足相同数据与模拟语义，因此未做可选 RPL 兼容（上游旋转模拟由 RPL 负责，本实现同时补齐旋转弹簧模拟）。
- 与上游的差异 / 修复：
  - 上游 `ScreenShakeHandler#applyConstraints` / `applyTranslateConstraints` 对 z 轴判定误用 y 轴，本实现修正为各自轴向。
  - 上游复用时仅清空 RPL 旋转效果，本实现 `clear()` 同时清空旋转与平移状态。
  - 上游对 0 分量仍可能叠加随机冲量，本实现按轴跳过 0 分量。
  - 服务端按距离筛选范围为实际玩家位置（眼位）而非实体追踪列表，更贴合 `range` 截断语义。
- 平台 API 新增：Forge `FMLCommonSetupEvent` / `FMLClientSetupEvent`、`CustomGunForge.networkAdapter`（CGC 未公开扩展消息注册入口的临时做法，沿用 Overrider 模式）、CGC `GunFireEvent` / `ProjectileHitBlockEvent` / `ProjectileHitEntityFinishEvent` / `IComputeCameraAnglesEvent` / `EventType.CLIENT_TICK_EVENT` / `SendUtils` / `IMessage`、原版 `Camera#move` Invoker、CGC 内部 `_TempExplode#explode` Mixin；未新增第三方依赖。
- 已知限制：未进行运行时验证；相机位移依赖在 CGC 相机角度事件中修改相机位置，若其他模组在同一事件之后重置相机位置可能覆盖震动位移；爆炸依赖 CGC 内部 `_TempExplode` 签名（CGC 后续重构需同步调整 Mixin）；`on_hit` / 距离衰减以服务端实体眼位近似客户端相机位置；消息 ID 1100 为临时约定，待 CGC 提供公开消息注册 API 后应迁移。
- 调试：服务端触发与客户端接收均输出 `[cgcmgunlib-debug] screen shake trigger=... pos=(...) targets=...` / `[cgcmgunlib-debug] screen shake received trigger=...` debug 日志。

## 测试状态

- 尚未进行运行时验证；未启动游戏 / 未创建测试服务器。F19 需含 `gunsmithlib_extension.screen_shake` 的枪包数据按 [TESTING.md](../../TESTING.md) 验证。
