# F13 爆炸弹药扩展（空爆 / 近炸 / 破片 / 安全距离）

## 功能

- 仅枪械 data 的 `gunsmithlib_extension.gun_explosive` 支持（配件暂不支持）：
  - `airburst_distances`（空爆距离挡位数组）、`airburst_distances_distribution`（随机误差比例，0 无误差，1 在 0~2× 设定距离间随机）、`airburst_rangefinder_max_distance`（中键测距装表上限，不填则仅支持预设挡位）。
  - `proximity_fuse_distance`（近炸引信探测距离；针对高速低寿命子弹设计，按球体近炸检测避免高速穿模）。
  - `prevent_destroying_loot_items`（爆炸不伤害掉落物实体）。
  - `fragments`：`config_id`（发射破片使用的完整枪械 ID）、`count`（默认 64）、`min_frag_velocity` / `max_frag_velocity`、`distribution`（`random` / `uniform`）；爆炸时在爆炸位置以指定枪械发射破片子弹。
  - `safety_distance` 与 `safety_distance_flags`：`prevents_airburst_rangefindinng`（上游拼写如此，阻止低于安全距离的空爆测距结果）、`prevents_proximity_fuse`（默认启用，阻止安全距离内近炸）、`prevents_explosion`（阻止安全距离内爆炸与破片）。
- 运行时支持脚本属性修改空爆距离、近炸距离、安全距离、破片数量、射程等（`GunsmithLibGunProperties`）；客户端有开火模式键 + Shift 切换空爆挡位与空爆 HUD 显示；弹道计算机按键可装表自定义测距距离。
- 空爆 / 近炸子弹到达设定条件时在指定位置爆炸，并可与药水效果、命中粒子、屏幕震动等扩展联动。

## GunsmithLib 源码

- 数据：`src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/explosive/GunExplosiveData.java`、`GunExplosiveFragData.java`、`FragDistribution.java`。
- 系统：`AirburstSystem.java`、`ProximityFuseSystem.java`、`FragSystem.java`、`SafetyDistanceSystem.java`、`SafetyDistanceFlag.java`、`SafetyDistanceFlags.java`。
- 客户端：`client/gunpack_extension/AirburstHUD.java`、`AirburstSelectInput.java`；输入与显示字段见 `client/input/GunsmithLibInput.java`。
- Mixin：`mixin/common/tacz/MixinBullet.java`（安全距离阻止爆炸、`explodeAt`）、`MixinProjectileExplosion.java`（`prevent_destroying_loot_items`）、`MixinExplodeUtil.java`。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “爆炸弹药扩展”。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ `EntityKineticBullet`、`AmmoHitBlockEvent` / `EntityHurtByGunEvent.Post`、`ExplodeUtil`、`ProjectileExplosion` 与 Lua 属性修改。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：在 CGC 弹丸状态与物理 / 命中管理中实现空爆、近炸、破片与安全距离，再用事件 / 网络接入 HUD 与输入）：

- CGC 有模块化弹丸流程：`core/projectile/process/ProjectileProcessManager.java`（`preTick → physicTick → impactTick → physicMove → lifetime`）、`ProjectilePhysicsManager`（射线检测 / 实体检测 / 移动）、`ProjectileImpactManager`（命中处理与爆炸）与 `_TempExplode` / `ProjectileExplosion`；可在 `physicTick` 前统计已飞行距离并在达到空爆距离 / 近炸距离时触发 `GunProjectile` 爆炸，或通过 Mixin 物理管理器插入检测逻辑。`GunProjectile`（`core/entity/projectile/GunProjectile.java`）已有 NBT / 状态缓存，可存空爆挡位索引、自定义测距、安全距离与累计飞行距离。
- 破片可复用 CGC 的枪械发射 / 弹丸创建链路（`GunAttackManager`、`GunFireEvent`、`GunProjectile` 构造），以 `config_id` 对应 `GunIndexInstance` 生成弹片；需注意上游使用假玩家 / 枪械物品发射，CGC 应改用其弹丸生成 API 并复制正确的伤害归属、阵营与射击参数。`prevent_destroying_loot_items` 可 Mixin `_TempExplode` / `ProjectileExplosion` 跳过 `ItemEntity` 受伤；安全距离判断可比照上游 Mixin，按 `GunProjectile` 已飞行距离与 `safety_distance_flags` 决定是否引信 / 爆炸。
- 事件与属性：空爆距离、近炸距离、安全距离、破片数量可接入 F25 脚本属性修改（`GunsmithLibGunProperties`）；爆炸本身继续走 CGC `_TempExplode` 并联动 F05 伤害源、F06 药水云、F17 粒子、F19 震屏。
- 客户端：空爆 HUD 可用 `IRenderGuiEvent` / overlay，空爆挡位切换可用 `IInputKeyEvent` / `ShooterSwitchFireModeEvent` 并发送 CGC 网络消息（`INetworkAdapter` / `SendUtils`）；测距装表与弹道计算机按键见 F14。
- 不确定项：近炸引信在高速下逐 tick 做球形检测对性能敏感，CGC 弹速与 tick 推进方式是否允许按上游算法直接迁移需实测；`GunProjectile` 的爆炸参数 / 引信延迟与 CGC `_TempExplode` 的 `maxDelaySeconds` 存在重叠，需明确谁负责引爆与去除重复爆炸。
