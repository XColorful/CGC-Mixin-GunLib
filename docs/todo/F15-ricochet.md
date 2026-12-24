# F15 跳弹系统

## 功能

- 枪械 / 弹药数据 `gunsmithlib_extension.ricochet` 支持 `min_angle_of_incidence`（最小入射角阈值，低于/高于阈值不反弹，具体按法线夹角判定）、`max_ricochet_times`（最大反弹次数，默认 1）、`gravity_scale`（首次反弹后的重力缩放）、`min_bounciness` / `max_bounciness`（按入射角在最小 / 最大弹性间插值的子弹弹性，默认 0.25~1）。
- 子弹命中方块时按反射公式 `R = I - 2(I·N)N` 计算反射速度，结合命中方块材质弹性（内置按方块标签与 `SoundType` 映射，金块 0.6、金属 / 铁砧 0.8、泥土 / 草 0.125、羊毛 0.1、沙子 0.05、黏液 / 蜂蜜 / 细雪 0 等，默认 0.5）与子弹弹性相乘；低于速度阈值则视作嵌入不反弹，首次反弹应用重力缩放。
- 反弹位置会沿法线推出半个碰撞箱，服务端向附近客户端同步位置 / 速度 / 重力缩放；提供 `RicochetEvent` 与 `RicochetBounciness` 内部事件，允许外部修改材质弹性或取消跳弹；反弹计数按弹丸弱引用维护。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/ricochet/RicochetData.java`、`RicochetSystem.java`、`BuiltinMaterialBounciness.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/api/common/RicochetEvent.java`、`common/internal/InternalEvent.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/tacz/EntityKineticBulletAccessor.java`（读写 `gravity`）。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ `AmmoHitBlockEvent`（可取消命中）、`EntityKineticBullet` 速度 / 重力字段与客户端 RPC。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：在 CGC 弹丸命中方块路径做反射计算与同步，材质弹性可复用 SoundType 表）：

- CGC 方块命中在 `core/projectile/impact/ProjectileImpactManager.java`（`impactTick` 处理实体 / 方块命中并可能减少穿透或丢弃弹丸）及 `ProjectilePhysicsManager` 中处理；可在命中处理前 Mixin / 替换流程，读取 `GunProjectile` 的速度 `getDeltaMovement()`、碰撞箱尺寸与 `GunProjectile.StateCache`，按 `RicochetData` 计算反射速度并 `setPos` / `setDeltaMovement`，避免进入默认命中 / 丢弃逻辑。`GunProjectile` 有 `extraStateTag` / 状态缓存可在弹丸实体上持久化反弹次数与重力缩放。
- 服务端位置 / 速度修正需同步客户端：CGC `GunProjectile` 有自身同步机制（可参考 `_GunProjectileSync` / 网络消息；若没有公开接口则通过 `INetworkAdapter` 注册消息并用 `SendUtils.sendMessageToAllPlayersNearby` 发送）。注意 CGC 弹丸设置 `setShouldReceiveVelocityUpdates(false)`，客户端位置与速度可能依赖服务端包 / 本地模拟，要实现类似上游 RPC 的反射同步并验证防抖。
- 材质弹性可直接复用上游 `BuiltinMaterialBounciness` 的 `BlockState#getSoundType` 与方块标签表；若允许外部定制，可提供本仓库事件或 CGC 自定义事件。CGC `AmmoConfig` / `RaytraceType` 的穿透标签可用于过滤可命中方块，和 F16 射线控制同时生效时需明确先后顺序。
- 不确定项：CGC 命中流程是否有可取消的 `IBulletVictimBlockEvent` / `ProjectileHitBlockEvent` 能拦住默认伤害而不终止整个 tick，需读 `ProjectileImpactManager` 实现确认；CGC 的 `GunProjectile` 客户顿模拟策略与 TaCZ 不同，跳弹后的轨迹平滑需实测。
