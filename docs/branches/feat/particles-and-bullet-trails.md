# feature/particles-and-bullet-trails

- 范围：TODO「玩法系统」F17 命中 / 开火粒子与 AAA Particles 兼容、F18 弹道轨迹（AAA 粒子）
- 基线：CGC `core1.20.1`（提交 `b8371a7`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`0b3a753 feat: implement F17 hit and shoot particles with AAA compatibility`、`2656dde feat: implement F18 AAA bullet trails`
- 文档 / 测试 / Wiki：本分支后续 docs commit 更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 提交 `ecf3a51 docs: document particles and bullet trails extensions`（`GunsmithLib-extension.md` wiki 版本 `.13` → `.14`；无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动客户端 / 服务端、未准备带 `hit_particles` / `shoot_particles` / `bullet_trails` 的测试枪包、未安装 AAA Particles 实测。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F17 / F18 小节
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/11（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F17 命中 / 开火粒子与 AAA Particles 兼容 | ✅ 已完成（部分限制） | `0b3a753` | 解析枪械 / 弹药 `hit_particles`、`shoot_particles`（枪械优先回退弹药）；命中方块 / 实体与自爆生成原版 / AAA 粒子，`explosive_particle_alternate` 按爆炸半径缩放、受 F13 安全距离阻止并替换原版爆炸包隐藏粒子；客户端开火生成第一 / 第三人称 AAA 粒子；AAA 为反射可选兼容 |
| F18 弹道轨迹（AAA 粒子） | ✅ 已完成（部分限制） | `2656dde` | 解析 `bullet_trails` 与 `hide_vanilla_bullet_trails`（默认 `true`）；客户端枪射物加入世界时缓存轨迹配置并在下一客户端 tick 绑定 AAA 粒子；安装 AAA 且配置轨迹时在 `GunProjectileRenderer#_renderTracer` 头部取消 CGC 原版曳光 |

## 改动文件

### F17

- 新增（core API / 数据）：`core/api/extension/AAAParticleData.java`、`HitParticleData.java`
- 新增（core 兼容代理）：`core/compat/aaap/AaaParticleProxy.java`
- 新增（core 逻辑）：`core/feature/particle/HitParticleSystem.java`
- 新增（core 混入）：`core/mixin/TempExplodeHitParticleMixin.java`、`TempExplodeExplosionParticleMixin.java`
- 新增（core 网络 / 客户端）：`core/network/message/S2CMessageNoParticleExplosion.java`；`client/network/message/_S2CMessageNoParticleExplosion.java`；`client/feature/particle/ShootParticleClientSystem.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`、`GunsmithLibExtensions.java`、`client/feature/GunLibClientFeatures.java`、`core/src/main/resources/cgcmgunlib.mixins.json`
- 新增 / 修改（forge-compat）：新增 `forge/ForgeParticleRegistration.java`；修改 `forge/CgcmGunLibForge.java`、`forge/ForgeNetworkRegistry.java`

### F18

- 新增（core 逻辑 / 客户端）：`client/feature/particle/BulletTrailClientSystem.java`
- 新增（core 混入）：`client/mixin/GunProjectileRendererBulletTrailMixin.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`、`GunsmithLibExtensions.java`、`client/feature/GunLibClientFeatures.java`、`core/src/main/resources/cgcmgunlibclient.mixins.json`

## 实现方式

### F17 命中 / 开火粒子与 AAA Particles 兼容

- 数据解析：`HitParticleData` 作为 `hit_particles` / `shoot_particles` / `bullet_trails` 共用条目类型，解析 `particle_id`（默认 `minecraft:explosion`）、`dx/dy/dz/speed/count`、`explosive_particle_alternate`、三态 `is_adaptive_block_particle` / `is_aaa_particle`、`aaa_particle_data`；`particle_id` 保留原始字符串，原版粒子经 `ParticleArgument.readParticle` 解码（支持 `minecraft:item minecraft:apple` 等元数据写法），AAA 粒子经 `ResourceLocation.tryParse` 取 id。`AAAParticleData` 解析 `scale`（默认 1）、`parameters` 浮点数组、`triggers` 整数数组；字段类型错误抛 `IllegalArgumentException` 并在资源加载阶段定位到 `gunsmithlib_extension.<field>[i]...`。`GunsmithLibSharedDataExtension` 在构造时解析，未配置 / JSON null 记为 `null`，显式空数组 `[]` 保留为空数组以支持覆盖回退。
- 扩展查询：`GunsmithLibExtensions.getHitParticles(GunData)` / `getShootParticles(GunData)` 走既有 `getGunOrAmmo`（枪械扩展非 null 优先，否则回退 `ResourceApi.getAmmoIndex(gunData.getAmmoLocation())`）；`getHitParticles(IGunProjectile, Entity)` 走既有 `getForProjectile`（优先枪射物缓存的枪械索引扩展，否则弹药索引实例扩展）。
- 激活规则：`HitParticleData.isActivated(isExplosionEvent)` 中 `is_aaa_particle: true` 仅在 `AaaParticleProxy.isInstalled()` 时生效、未安装跳过；`is_aaa_particle: false` 在安装 AAA 时跳过作为原版备选；缺省按原版粒子且不受 AAA 安装状态影响；`explosive_particle_alternate: true` 仅在爆炸事件生效。
- AAA 代理：`AaaParticleProxy` 不引入编译期依赖，`isInstalled()` 惰性检查 `CustomGun.getMcRegistry().isModLoaded("aaa_particles")` 后反射解析 `mod.chloeprime.aaaparticles.api.common.AAALevel#addParticle(Level, boolean, ParticleEmitterInfo)` 与 `ParticleEmitterInfo` 的 `create / position / rotation / scale / parameter / trigger / bindOnEntity / entitySpaceRelativePosition / useEntityVelocityAsRotation`（依据上游编译所用 AAA Particles 2.2.3 API）；未安装或解析异常熔断为未安装并记录一次 warn，调用期异常仅记录一次 warn 并跳过本次生成；`addParticle` 按 Y-up 法线旋转换算，`addParticleZP` / `bindParticleZP` 按 +Z 朝向换算。
- 命中粒子：`HitParticleSystem` 作为 `ICustomEventHandler` 注册 `ProjectileHitBlockEvent`（默认优先级）与 `ProjectileHitEntityEvent`（`EventPriority.LOWEST`，不接收已取消事件），由 `ForgeParticleRegistration` 在 `FMLCommonSetupEvent` 的 `enqueueWork` 中注册（同处调用 `ForgeNetworkRegistry.register()`）。
  - 命中方块：法线取 `BlockHitResult.getDirection()` 法线，以 `hitLocation + normal * 0.25` 为原版粒子位置；记录该枪射物已处理。
  - 命中实体（仅服务端）：位置取 `EntityHitResult.hitPos()`（为空回退 `bullet.position()`），法线取 `-bullet.getLookAngle()`（退化时向上）；记录已处理，按无方块命中处理（`is_adaptive_block_particle: true` 时跳过）。
  - 自爆 / 空爆 / 引信：`TempExplodeHitParticleMixin` 在 `_TempExplode#explode` 返回 `true` 后调用 `HitParticleSystem.onExplosion(hitPos, projectile, bullet)`；若直接命中事件已生成粒子（WeakHashMap 标记 `HIT_HANDLED`）则跳过避免重复；返回 `false`（被安全距离阻止等）清除标记供后续重试。
  - 生成：`hitPosAaa = hitLocation + normalize(-bullet.deltaMovement) * 0.125`。逐条跳过未激活条目；`explosive_particle_alternate` 条目若 `SafetyDistanceSystem.isExplosionBlockedBySafety(bullet, hitLocation)` 为真则跳过；AAA 条目在爆炸替换场景以「运行时 `getExplosionData(bullet).getExplodeScale()` / 枪械数据基础 `explodeScale`」比例缩放（支持配件修饰器覆盖，基础值非法时回退 1），调用 `AaaParticleProxy.addParticle(serverLevel, true, id, hitPosAaa, normal, scale, data)`；原版条目按 `is_adaptive_block_particle` 处理方块命中（`false` 跳过、`true` 用 `BlockParticleOption(ParticleTypes.BLOCK, state)`、缺省用配置粒子），实体命中时 `true` 跳过，最后对 `serverLevel.players()` 逐个 `sendParticles(player, particle, explosiveParticleAlternate, ...)`（对应上游 `isFar` 长距离标记）。爆炸事件判定使用 `projectile.getExplosionData(bullet).getEnableExplode()`。
- 隐藏原版爆炸粒子：`HitParticleSystem.isHidingExplodeParticle(bullet)` 在存在任意「当前激活且 `explosive_particle_alternate: true`」条目时返回 `true`；`TempExplodeExplosionParticleMixin` 在 `_TempExplode#createExplosion` HEAD 计算结果存入 `ThreadLocal`，`@Redirect`（`remap = true`）`ServerGamePacketListenerImpl#send(Packet)`：隐藏时把 `ClientboundExplodePacket` 转为 `S2CMessageNoParticleExplosion`（保留爆炸坐标、威力、`toBlow` 方块列表、击退向量）经 `SendUtils.sendMessageToPlayer` 下发，否则原样发送；RETURN 清除 `ThreadLocal`。服务端网络 ID `1105`（S2C，`ForgeNetworkRegistry` 注册）；客户端 `_S2CMessageNoParticleExplosion.onReceive` 构造原版 `Explosion(level, null, ...)` 并 `finalizeExplosion(false)`（保留音效与方块结算，跳过粒子）后按包中击退向量叠加到玩家 `deltaMovement`。
- 开火粒子：`ShootParticleClientSystem` 监听 `GunFireEvent`（CGC 本地开火与 S2C 开火消息均会触发），仅客户端逻辑侧且 `AaaParticleProxy.isInstalled()` 时处理；用 `Gunsmith.getGunInfo(gunItem)` 读 `shoot_particles`（枪械优先回退弹药），仅处理 `Boolean.TRUE.equals(isAaaParticle())` 且 `particle_id` 可解析的条目。射手优先 `event.getLivingShooter()`，否则 `minecraft.cameraEntity`；位置为 `user.getEyePosition() + offset`，朝向 `user.getViewVector(partial)`。第一人称（相机实体 == 射手且 `CameraType.FIRST_PERSON`）将 `GunItemRenderer.State.muzzleRenderOffset` 按与 CGC 第一人称曳光相同的相机旋转（`Axis.YN.rotationDegrees(cameraYRot + 180)`、`Axis.XN.rotationDegrees(cameraXRot)`）变换到世界轴；其他情况使用上游固定局部偏移 `(0.06, -0.08, 0.8)` 与由偏航角 / 视线方向构造的模型基矩阵 `[localX, localY, localZ]`（`localX = (1,0,0).rotateY(-(180 + yRot))`，`localZ = front`，`localY = localX × localZ`）；调用 `AaaParticleProxy.addParticleZP(user.level(), false, id, spawnPos, front, 1.0F, aaaData)`，`aaa_particle_data.scale` 与基础 scale 相乘。
- 注册 / 客户端接线：`ForgeParticleRegistration` 接入 `CgcmGunLibForge` 构造的 `modEventBus`；`GunLibClientFeatures.init()` 追加 `ShootParticleClientSystem.register()`；`cgcmgunlib.mixins.json` 追加两个 `_TempExplode` Mixin（`remap = false`）。

### F18 弹道轨迹（AAA 粒子）

- 数据解析：`GunsmithLibSharedDataExtension` 追加 `bullet_trails`（`HitParticleData[]`，复用条目解析与校验）与 `hide_vanilla_bullet_trails`（`ExtensionJson.getBoolean`，默认 `true`）；`GunsmithLibExtensions.getBulletTrails(IGunProjectile, Entity)` 走 `getForProjectile`（枪械优先回退弹药）；`hideVanillaBulletTrails(IGunProjectile, Entity)` 仅在选中的枪械 / 弹药扩展配置了非空 `bullet_trails` 时读取其 `hide_vanilla_bullet_trails`，未配置轨迹时返回 `false`（对应上游 `forGunOrAmmo` + `bulletTrails != null` 语义）。
- 客户端轨迹缓存与绑定：`BulletTrailClientSystem` 实现 `IEventHandler`，在 `GunLibClientFeatures.init()` 注册 `EventType.ENTITY_JOIN_LEVEL_EVENT` 与 `EventType.CLIENT_TICK_EVENT`。枪射物实体加入客户端世界且 AAA 已安装时读取 `bullet_trails`，过滤 `is_aaa_particle == true` 且 id 可解析的条目，按实体 `WeakHashMap` 缓存并把每个条目放入待绑定队列；下一 `CLIENT_TICK_EVENT` 消费队列，跳过已死亡 / 已移除 / 非客户端实体，调用 `AaaParticleProxy.bindParticleZP(entity, id, Vec3.ZERO, 1.0F, aaaData)` 随实体移动并以其速度作为朝向。AAA 未安装时清空队列并跳过；`bullet_trails` 中 `is_aaa_particle` 缺省 / `false` 的条目被忽略。
- 隐藏 CGC 原版曳光：`BulletTrailClientSystem.hideVanillaTrailCached(entity)` 在 AAA 未安装时直接返回 `false`，否则按实体弱缓存 `hideVanillaBulletTrails(...)` 结果。`GunProjectileRendererBulletTrailMixin`（`@Mixin(GunProjectileRenderer.class)`，默认 remap）在 `_renderTracer` HEAD 注入（`cancellable = true`、`remap = false`，因 `_renderTracer` 无混淆映射），返回 `true` 时 `ci.cancel()` 跳过 CGC 自带曳光；未隐藏时照常执行方法体及 F31 `GunProjectileRendererTracerMixin` 对第一人称平移的重定向（HEAD 取消与内部重定向自然共存）。`cgcmgunlibclient.mixins.json` 追加该 Mixin。
- 无新增网络包；F18 全部客户端侧逻辑，依赖 CGC 已同步的扩展数据。

## 已知限制 / 待审查点

- **未做运行时验证**：全部代码仅通过编译 / 重混淆构建验证，未启动游戏 / 服务端、未安装 AAA Particles、未准备测试枪包；Mixin 注入点、AAA 反射 API 签名、粒子位置 / 朝向、隐藏原版爆炸包后的客户端结算、隐藏曳光与 F31 共存均待游戏内实测。
- **AAA 反射兼容未实测**：`AaaParticleProxy` 按上游 GunsmithLib 7.3.0 编译所用 AAA Particles 2.2.3 公开 API 反射解析，未在本地实际 jar 上运行；若 AAA 实际版本方法签名 / 返回类型（链式方法是否返回自身）不同，会在解析或调用阶段失败并熔断为未安装（记录一次 warn），此时行为回退为原版粒子 / 保留原版曳光。`parameters` 未限制为 4 个，按配置数组依次传入。
- **AAA 双端依赖**：服务端命中 AAA 粒子由服务端 `AaaParticleProxy.addParticle(serverLevel, ...)` 判断并调用；若仅客户端安装 AAA（或专用服务端未安装 / 反射失败）则服务端命中 AAA 粒子被跳过，专用服务端日志会出现一次 AAA API 解析 warn，原版命中粒子仍正常。开火 / 弹道轨迹为客户端侧生成，仅客户端安装即可工作。
- **`explosive_particle_alternate` 判定差异**：爆炸事件使用 CGC `IGunProjectile#getExplosionData(bullet).getEnableExplode()` 判定（上游为 TaCZ 子弹 `getExplosion()` 标记）；安全距离内跳过采用 `continue` 而非上游 `return`（其他条目仍会继续处理）。
- **自爆命中位置差异**：自爆 / 空爆 / 引信由 `_TempExplode#explode` 的 `hitPos` 触发，使用 `-lookAngle` 法线与速度反方向偏移；上游自爆事件使用 `EntityHitResult(bullet, bullet.position())`，位置略有差异。自爆按无方块命中处理（`is_adaptive_block_particle: true` 的原版条目跳过），与上游一致。
- **隐藏原版爆炸包**：`TempExplodeExplosionParticleMixin` 假设 `_TempExplode#createExplosion` 中 `ServerGamePacketListenerImpl#send` 调用点唯一且 RETURN 总会清除 `ThreadLocal`；`@Redirect` 已显式 `remap = true`（`@Mixin(remap = false)` 下 MC 成员需单独 remap，已核对 refmap 生成 `send` → `m_9829_`）。客户端以 `Explosion(level, null, ...)` + `finalizeExplosion(false)` 复刻原版 `handleExplosion` 的方块结算 / 音效并手动叠加击退，未确认与 CGC / 其他模组对 `ClientboundExplodePacket` 的处理完全一致；自定义消息 `S2CMessageNoParticleExplosion` 替代原版包后，监听原版爆炸包的第三方模组将接收不到该次爆炸包。
- **开火粒子位置**：第一人称复用 CGC `GunItemRenderer.State.muzzleRenderOffset` 与相机旋转还原（与上游 `ShootParticleSystem` 使用模型基矩阵的写法不同），第三人称固定偏移与模型基矩阵照搬上游；开火事件时机、射手 / 相机实体判定（旁观、第三人称、其他玩家开火同步）与枪口偏移精度未实测；仅处理 `is_aaa_particle: true` 条目，缺省或 `false` 的 `shoot_particles` 条目被忽略。
- **F18 轨迹读取时机**：轨迹配置在枪射物加入客户端世界事件时读取并缓存，若该事件早于 CGC 扩展数据同步到达，该子弹将不生成 AAA 轨迹（缓存后不会在渲染阶段重读）；绑定延迟一个客户端 tick（`EventType.CLIENT_TICK_EVENT`，上游使用渲染 tick 前事件），且不主动解绑 / 清理 AAA 绑定粒子，依赖 AAA `bindOnEntity` 随实体生命周期结束。`hide_vanilla_bullet_trails` 仅在 AAA 已安装且解析成功、且所选扩展配置了非空 `bullet_trails` 时生效；此时即使所有轨迹条目因 `is_aaa_particle` 非 `true` 被忽略，`hide_vanilla_bullet_trails` 仍按扩展字段为 `true` 隐藏原版曳光（与上游一致，待审查是否需要改为「至少有一条有效轨迹才隐藏」）。
- **Mixin 共存 / 签名**：`GunProjectileRendererBulletTrailMixin` 与 F31 `GunProjectileRendererTracerMixin` 同时作用于 `GunProjectileRenderer#_renderTracer`，前者 HEAD 取消、后者重定向第一人称平移，编译通过未注入失败告警尚未在运行时验证；`_renderTracer` 为私有方法且无混淆映射，使用 `remap = false`，若 CGC 更新方法签名会运行期注入失败。
- **网络 ID**：F17 新增 S2C `S2CMessageNoParticleExplosion` 使用 ID `1105`（`S2C_NO_PARTICLE_EXPLOSION_MESSAGE_ID`），与既有 `1100`–`1104` 不冲突；`ForgeNetworkRegistry` 仍通过 `CustomGunForge.networkAdapter` 私有桥接注册，待 CGC 提供公开扩展消息 API 后迁移。F18 无新增消息。
- **平台 API 新增报告**（供跨版本评估）：core 未引入 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import，仅使用原版 / CGC API；新增原版 / CGC API 使用包括 `ParticleArgument.readParticle` / `BuiltInRegistries.PARTICLE_TYPE`、`BlockParticleOption` / `ParticleTypes.BLOCK`、`ServerLevel.sendParticles(ServerPlayer, ...)`、`ClientboundExplodePacket` getters、`ServerGamePacketListenerImpl.send` / `player`、`Explosion(Level, Entity, double, double, double, float, List<BlockPos>)` / `finalizeExplosion(boolean)`、`FriendlyByteBuf.writeBlockPos/readBlockPos/writeVarInt`、`ClientRenderUtils` / `ClientRenderHelper` / `Camera` / `CameraType`、`EventType.ENTITY_JOIN_LEVEL_EVENT` / `CLIENT_TICK_EVENT`、`GunFireEvent` / `ProjectileHitBlockEvent` / `ProjectileHitEntityEvent`、`_TempExplode`、`GunProjectileRenderer`、`GunItemRenderer.State.muzzleRenderOffset`、`ResourceApi` / `IGunProjectile` 缓存、`SendUtils.sendMessageToPlayer`、`IMessage`；Forge 侧沿用 `FMLCommonSetupEvent` / `IEventBus` 与既有 `ForgeNetworkRegistry` 适配器；未新增第三方依赖、未新增美术 / 音频二进制资产。AAA Particles 仅反射调用，无编译期依赖。
- **源数据兼容**：`hit_particles` / `shoot_particles` / `bullet_trails` 非数组、条目非对象、`aaa_particle_data` 非对象或 `parameters` / `triggers` 元素类型错误会抛错并定位字段；`particle_id` 无法解析的原版粒子在首次使用时记录 warn 并跳过该条；AAA 粒子 id 非法资源位置直接跳过。`aaa_particle_data` 为空 / null 时按默认 scale 1 且无参数 / 触发器生成。

## 测试方式与验证状态

- 构建验证（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  结果：`BUILD SUCCESSFUL`（F17 单独构建与 F18 叠加构建均成功）；仅既有 `CgcmGunLibForge` / `ForgeClientKeyRegistration` 的 `FMLJavaModLoadingContext.get()` deprecation warning。
- 运行时验证：**未执行**；未启动客户端 / 服务端、未准备配置 `hit_particles` / `shoot_particles` / `bullet_trails` 的测试枪包、未安装 / 未准备 AAA Particles 测试环境。需按 [TESTING.md](../../TESTING.md)「当前测试」F17 / F18 小节使用 `forge-compat/build/libs/*.jar`（`reobfJar` 产物）实测；F17 / F18 均依赖具体枪包数据与（AAA 条目）AAA Particles 模组，建议先构造最小测试枪包（原版命中粒子 / 自适应方块粒子 / 爆炸替换粒子 / 第一人称与第三人称开火粒子 / 弹道轨迹与隐藏曳光），分别在未安装与安装 AAA Particles 环境执行对照测试。
- 游戏内测试要点：见 `TESTING.md` F17 / F18 小节（已区分「当前可测」「需要测试枪包数据」「需要 AAA Particles」）；服务端隐藏原版爆炸粒子可通过观察客户端爆炸音效 / 方块破坏仍在而无原版爆炸烟雾、以及服务端 debug 日志 / 数据包确认。

## AI 标记统计

- F17 提交：新增 `@PureAiGenerated` 79 个、`@NeedHumanReview` 79 个。
- F18 提交：新增 `@PureAiGenerated` 15 个、`@NeedHumanReview` 15 个。
- 合计：新增 `@PureAiGenerated` 94 个、`@NeedHumanReview` 94 个（均成对、`NeedHumanReview` 紧邻 `PureAiGenerated` 上方；构造器按注解 `@Target` 规则不标注；修改既有方法 / 字段按规范不新增标记）。
