# F18 弹道轨迹（AAA 粒子）

## 功能

- 枪械 data / 弹药 index/data 的 `gunsmithlib_extension.bullet_trails` 配置 AAA Particles 弹道轨迹列表；每条只支持 AAA 粒子，必须设置 `is_aaa_particle: true`，否则被忽略；支持 `particle_id` 与 `aaa_particle_data`（`scale` 等）。
- `hide_vanilla_bullet_trails`（默认 `true`）在配置了子弹轨迹时隐藏 TaCZ 原版基于原版粒子的弹道拖尾，避免重叠；仅在安装 AAA Particles 时生效。
- 客户端在子弹创建时读取轨迹配置并缓存到子弹，在渲染 tick 将 AAA Effekseer 粒子绑定到子弹实体（`bindParticleZP`，随实体移动）；`MixinAmmoParticleSpawner` 取消原版 `AmmoParticleSpawner.addParticle` 的轨迹粒子。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/client/gunpack_extension/BulletTrailSystem.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/client/gunpack_extension/ClientEffekHelper.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/GunsmithLibSharedDataExtension.java`：`bullet_trails`、`hide_vanilla_bullet_trails`。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/client/tacz/MixinAmmoParticleSpawner.java`。
- 兼容：`src/main/java/mod/chloeprime/gunsmithlib/compat/aaap/AaaParticleProxy.java`。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “弹道轨迹”。

## 当前状态

- GunsmithLib 6.4.0 新增、7.3.0 保持；依赖 TaCZ 客户端子弹创建事件与 `AmmoParticleSpawner`、AAA Particles 可选模组。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：在 CGC 弹丸创建 / 客户端渲染阶段绑定可选 AAA 粒子，并隐藏原版曳光轨迹）：

- CGC 的曳光 / 子弹轨迹由 `client/renderer/entity/GunProjectileRenderer.java` 的 `_renderTracer` 绘制（读取 `GunProjectile.getIsTracer`、枪械 / 弹药 `GunDisplay` / `AmmoDisplay` 的 tracer 颜色与 `GunItemRenderer.State.muzzleRenderOffset`），不是 TaCZ 的 `AmmoParticleSpawner` 原版粒子；因此 `hide_vanilla_bullet_trails` 应迁移为在渲染器中按扩展配置跳过 CGC 自带曳光绘制，或提供条件判断，而不是照搬 `MixinAmmoParticleSpawner`。
- 弹丸创建 / 客户端同步：CGC 客户端通过实体渲染器拿到 `GunProjectile` 实例；可在 `GunProjectileRenderer` 首次渲染或 CGC 客户端 tick / 实体加入世界事件中读取 `GunProjectile` 的枪械位置与扩展数据，再通过可选 AAA 兼容层绑定粒子。CGC 的 `ProjectileEffectManager` / 客户端弹丸效果钩子（如 `IProjectileEffectRuntime` 的 moveEffect）也可作为绑定位置，需确认客户端每 tick 调用点。
- AAA Particles 依赖同样走 `IMcRegistry.isModLoaded("aaa_particles")` 与可选兼容模块 / 反射代理；未安装时忽略轨迹配置且保留 CGC 原版曳光。
- 不确定项：CGC 是否有自己的“隐藏子弹轨迹”或 tracer 开关（`GunDisplay` 可能有 tracer 配置）需核对；绑定 AAA 粒子到会高速移动的 `GunProjectile` 时，CGC 实体位置同步 / 客户端模拟策略与 TaCZ 不同，需实测轨迹是否抖动或滞后；CGC 高版本渲染管线（延迟渲染等）下渲染器钩子位置需按分支适配。
