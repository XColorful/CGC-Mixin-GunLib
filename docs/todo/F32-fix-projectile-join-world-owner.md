# F32 1.20.1 弹丸生成事件 / 归属修复

## 功能

- `ProjectileJoinWorldOwnerFixMixin`（注明 **MC 1.20.1 Only**）：Mixin 原版 `PlayMessages.SpawnEntity#lambda$handle$2`，在客户端收到实体生成包并调用 `Entity.setUUID` 时捕获其中的 `Projectile`，处理结束后调用 `BulletCreateEventDistributor.onBulletCreate0(new EntityJoinLevelEvent(entity, entity.level()), true)`。
- 用途：在 1.20.1 的生成包流程中，`EntityJoinLevelEvent` 触发时弹丸 owner / 枪械信息可能尚未完整初始化，导致依赖客户端 `BulletCreateEvent` 的功能（如客户端曳光起点缓存、粒子、脚本 / 事件监听）拿不到完整弹丸上下文；此修复在实体 UUID 设置完成后补发子弹创建事件并处理归属信息，并由 `BulletCreateEventDistributor` 分发给事件监听者（同时为 `MixinBullet` 等逻辑提供客户端子弹创建入口）。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/minecraft/ProjectileJoinWorldOwnerFixMixin.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/BulletCreateEventDistributor.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/api/common/BulletCreateEvent.java`。

## 当前状态

- GunsmithLib 7.3.0 已在 1.20.1 实现；属于对 TaCZ 1.20.1 客户端生成包与 TaCZ 子弹创建事件时序的专用修复。CGC Mixin GunLib 无需迁移实现。

## 能否接到 CGC

**结论：不适用于 CGC（❌ 不适用）。**

依据：

- 该修复直接 Mixin 原版 1.20.1 网络包处理器 `PlayMessages.SpawnEntity`（Forge 专用、`remap = false`），并以 `Projectile` + TaCZ 的 `BulletCreateEventDistributor` / `EnhancedKineticBullet` 为前提；CGC 弹丸为 `GunProjectile`，由 CGC 自身网络同步与生成流程创建（`core/entity/projectile/GunProjectile.java`、`core/projectile/ProjectileManager.java`、CGC `NetworkHandler` / `INetworkAdapter`），不依赖 TaCZ 的 `BulletCreateEventDistributor` 与 TaCZ 子弹生成时序。
- CGC 的弹丸事件体系独立：有 `GunProjectileEvent`、`ProjectileHitEntityEvent`、`ProjectileHitBlockEvent`、`ProjectileKillEntityEvent` 等，且有自身的实体同步 / 初始数据机制；上游 `BulletCreateEventDistributor` 和 `BulletCreateEvent` 不是 CGC 接口。若 CGC 客户端同样存在“实体加入世界时 owner / 枪械信息未就绪”的需求，应通过 CGC 自身网络与客户端事件（例如 Mixin CGC 弹丸同步 / 客户端生成流程）补发 CGC 事件，而不是移植这个 1.20.1 Forge 包处理器 Mixin。
- 不确定项：CGC 客户端 `GunProjectile` 生成时 owner / 显示数据初始化是否完整未在当前文档调研阶段实测；如后续 CGC 侧脚本 / 粒子依赖客户端子弹创建事件且时序确实缺失，可在 F24 中按 CGC 的弹丸网络消息单独补钩子。此修复本身不迁移。
