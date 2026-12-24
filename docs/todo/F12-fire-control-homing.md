# F12 火控与制导

## 功能

- 在枪械 data 的 `gunsmithlib_extension.fire_control` 中配置 `angular_range`（锁定角范围）、`range_override`（覆盖最大锁定距离，留空使用武器优势射程）、`torque`（制导每 tick 最大转向角度，留空则子弹发射时直接指向目标）、`torque_lerp_rate`（按角度差增加额外转向扭矩的比率）。
- 子弹创建时通过目标搜索器选择锁定目标：无 `torque` 的高速动能弹直接把速度矢量指向目标并在飞行中持续修正；有 `torque` 的低速弹由 `HomingProjectileBehavior` 每 tick 限制转向角度追踪目标，同时把子弹网络更新间隔缩短到 2 tick 以防止制导弹漂移。
- 属性 `gunsmithlib:aim_lock_range` / `aim_lock_angle` 可动态扩展锁定距离与角度（与枪械自身配置取最大值 / 叠加）；兼容旧 TaCZ Fire Control Extension 的数据格式，并检测到该模组时拒绝启动。
- 客户端提供火控准星与目标高亮视觉（`FireControlVisuals`、火控 HUD v1 / v2 按敌我变色、动画外环与远距离目标名），支持官方火控瞄准方块目标（`official_fire_control_on_blocks` 与落点校准次数配置），并有锁定目标同步网络包与开火模式 / 切换按键相关 Mixin。

## GunsmithLib 源码

- 数据与行为：`src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/fire_control/FireControlData.java`、`FireControlBehavior.java`、`HomingProjectileBehavior.java`、`OldFireControlData.java`、`FireControlAttributes.java`。
- 目标搜索：`src/main/java/mod/chloeprime/gunsmithlib/api/util/TargetSearcher.java`、`common/internal/TargetSearcherCache.java`。
- 客户端：`client/FireControlVisuals.java`、`client/network/...` / `network/S2CSyncLockedTarget.java`、`mixin/common/tacz/MixinLivingEntityFireSelect.java`、`mixin/client/tacz/MixinFireSelectKey.java`、`mixin/client/tacz/MixinBullet.java`（updateInterval），`client/gunpack_extension/GunsmithLibGunDisplayExtension.java` 的 `fire_control_hud_version`。
- 配置：`src/main/java/mod/chloeprime/gunsmithlib/client/GunsmithClientConfig.java` 的 `OFFICIAL_FIRE_CONTROL_ON_BLOCKS`、`OFFICIAL_FIRE_CONTROL_ON_BLOCK_CALIBRATION_PASSES`。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “火控”、`attributes.md`。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ 子弹创建事件、脚本目标搜索、TaCZ 火控键与 HUD。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 弹丸创建 / 物理 tick 实现制导，客户端事件实现瞄准 HUD 与按键）：

- CGC 的弹丸每 tick 由 `ProjectileProcessManager` / `ProjectilePhysicsManager` 推进（`core/projectile/process/ProjectileProcessManager.java`、`core/projectile/physics/ProjectilePhysicsManager.java`），`GunProjectile.setDeltaMovement` 及 `shootFromRotation` / `zeroingCalculation` 存在；可在子弹创建（`GunFireEvent` / `ShooterFireEvent` 或 `_GunProjectileConstructor`）时搜索目标并修改初速度，在 `physicTick` 前逐 tick 转向实现 `torque` + `torque_lerp_rate`，同时通过 Mixin 调整 CGC `ModEntities.GUN_PROJECTILE` 的 `updateInterval`（当前 4 tick）或同步逻辑避免高速漂移。
- 目标搜索可复用 CGC 射线工具 `core/util/RayTraceUtils.java` / `BlockRayTrace` 与实体筛选，结合 `ShooterGunModifierCache` 的有效射程以及 F02 属性 `aim_lock_range` / `aim_lock_angle`；锁定距离 / 角度最大值逻辑与 `TargetSearcher` 一致。
- 客户端瞄准与 HUD：CGC 有 `ShooterSwitchAimEvent`、`ShooterSwitchFireModeEvent`、`IInputKeyEvent`、`IRenderGuiEvent`、`IRenderLevelStageEvent`、`IComputeCameraAnglesEvent`，以及 `DefaultGunHud` / overlay 注册（`client/api/gui/overlay/IOverlayManager.java`）；`fire_control_hud_version` 作为 GunDisplay 扩展字段读取（F20）。锁定目标同步可用 CGC `INetworkAdapter` / `IMessage`。
- 与 F08 / F25 的耦合：目标搜索 API（`TargetSearcher`）会提供给脚本 v2；`official_fire_control_on_blocks` 是客户端瞄准方块时的落点预测，需要按 CGC 物理参数重写并避免与 CGC 瞄具归零 / 视角逻辑冲突。
- 不确定项：TaCZ Fire Control Extension 为 TaCZ 模组，CGC 无需检测它，可移除冲突检查或改为检测 CGC 侧等价扩展；CGC 弹丸命中 / 物理 tick 是否有可注册的 manager group 扩展点需确认，若没有则 Mixin `ProjectilePhysicsManager`。
