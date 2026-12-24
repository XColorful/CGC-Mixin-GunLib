# F17 命中 / 开火粒子与 AAA Particles 兼容

## 功能

- 枪械 data 与弹药 index/data 可配置 `hit_particles`（枪械配置覆盖弹药配置）：每条支持 `particle_id`（含原版带元数据粒子，如 `minecraft:item minecraft:apple`）、`dx/dy/dz`、`speed`、`count`、`explosive_particle_alternate`（远渲染距离爆炸替换粒子，且配置后隐藏原版爆炸粒子）、`is_adaptive_block_particle`（命中方块时改用命中方块粒子，`false` 时命中方块不播，留空按原粒子播）、`is_aaa_particle`（`true` 时作为 AAA Particles 粒子，未安装 AAA 时忽略该条；`false` 时作为原版粒子且在安装 AAA 时跳过，实现备选粒子）与 `aaa_particle_data`（`scale`、`parameters` 4 个 Effekseer 动态输入、`triggers` 触发器）。
- 命中方块 / 实体时按命中法线偏移位置生成粒子；爆炸命中时按爆炸半径比例缩放 AAA 粒子；处于安全距离内时不播放爆炸替换粒子；配置爆炸替换粒子后通过 `MixinExplodeUtil` 接管爆炸包以隐藏原版爆炸粒子。
- 枪械 / 弹药可配置 `shoot_particles`（仅 AAA 粒子，`is_aaa_particle` 必须为 `true`）：客户端在开火时按第一人称枪口偏移或第三人称固定偏移、朝向与缩放生成 AAA 粒子。
- AAA Particles 为可选模组；未安装时 AAA 条目跳过，原版粒子 / 备选逻辑仍工作。

## GunsmithLib 源码

- 数据：`src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/hit_particle/HitParticleData.java`、`AAAParticleData.java`。
- 系统：`src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/hit_particle/HitParticleSystem.java`。
- 客户端：`client/gunpack_extension/ShootParticleSystem.java`、`ClientEffekHelper.java`。
- 兼容与 Mixin：`compat/aaap/AaaParticleProxy.java`、`AaaParticleProxyImpl.java`、`mixin/common/tacz/MixinExplodeUtil.java`。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “命中粒子”。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ 手枪子弹命中事件、`GunFireEvent`、`GunItemRendererWrapper.muzzleRenderOffset`，AAA Particles 在构建中作为可选依赖（gradle 中实现依赖并反射 / 代理隔离）。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：在 CGC 命中与开火事件中生成原版 / 可选 AAA 粒子，并隐藏被覆盖的原版爆炸粒子）：

- CGC 有服务端可用的命中事件 `ProjectileHitBlockEvent`、`ProjectileHitEntityEvent`（`core/api/event/`，带命中位置 / 方块或实体信息，可在服务端 `ServerLevel.sendParticles`），客户端开火可用 `ShooterFireEvent` / `GunFireEvent` 逻辑客户端分支或 `IClientPlayerTickEvent`；命中粒子可参照上游按 `GunInfo` / `AmmoInfo` 选择数据，枪械覆盖弹药优先级需与 F01 扩展数据一致。
- AAA Particles 兼容应遵守 CGC 兼容政策：`core` 不引入平台 / 可选模组 import；通过 `CustomGun.getMcRegistry().isModLoaded("aaa_particles")` 检测，用反射 / compat 模块调用 AAA 粒子新增接口（上游 `AaaParticleProxy` 已是代理隔离形状），或在 `gradle.properties` 声明 compileOnly 坐标、仅 compat 使用，避免硬依赖。
- 开火粒子需要枪口位置：CGC `GunItemRenderer` 有 `muzzleRenderOffset` 类似状态（`GunProjectileRenderer` 已读取 `GunItemRenderer.State.muzzleRenderOffset`）；第一人称 / 第三人称分支可参照上游 `ShootParticleSystem` 实现，但需核对 CGC 开火事件在客户端的触发时机与视角 / 相机实体。
- 隐藏原版爆炸粒子：CGC 爆炸在 `_TempExplode` 中生成 `ClientboundExplodePacket` 或客户端爆炸粒子，需 Mixin 对应发送 / 处理点，跳过原版爆炸包并按配置生成自定义爆炸粒子；`explosive_particle_alternate` 与 `SafetyDistanceSystem`（F13）联动，安全距离内不生成爆炸替换粒子。
- 不确定项：CGC 粒子注册 / 同步方式和 `IRenderLevelStageEvent` 客户端本地粒子生成时机需核对；`is_adaptive_block_particle` 需读取 `BlockHitResult` 方块状态，CGC 事件是否暴露足够信息（`ProjectileHitBlockEvent` 有 block / hit result）已具备；AAA 粒子注入 API 版本需按 AAA Particles 2.x 确认。
