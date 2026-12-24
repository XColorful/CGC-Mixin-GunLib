# feature/behavior-fixes-config

- 范围：TODO「修复与可选配置」F31 行为修复与可选配置
- 基线：CGC `core1.20.1`（提交 `67507c7`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`eaa26e4 feat: implement F31 behavior fixes and optional config`
- 文档 / 测试 / Wiki：本分支后续 docs commit 更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md`、`docs/wiki/Client-tooltip-and-placeholders.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 同步更新对应页面（`GunsmithLib-extension.md` wiki 版本 `.12` → `.13`，`Client-tooltip-and-placeholders.md` `.9` → `.10`；无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/10（待审查）
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包 / 测试模组。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F31 小节

## 功能清单

| 功能 | 状态 | 说明 |
| --- | --- | --- |
| `alt_ap_formula`（COMMON 默认 `true`） | ✅ 已完成（未运行时验证） | Mixin `_ProjectileHit#_executeProjectileHitEntity`，以临时护甲 / 韧性的 `MULTIPLY_TOTAL = -armorIgnoreRatio` 修饰器 + 单次全额伤害替代 CGC 两段穿甲结算；`armorIgnorePercent == 1` 时补上唯一一次伤害 |
| `remove_explosion_iframe`（COMMON 默认 `true`） | 沿用既有实现 | F05 已实现（`DamageSourceControlSystem#injectExplosionDamageSource` 注入 `DamageTypeTags.BYPASSES_COOLDOWN`），本分支不重复注入 |
| `use_attack_damage`（COMMON 默认 `true`） | 沿用既有实现 | F02 已实现（`GunAttributeCombatSystem#applyDamage`），本分支不重复实现 |
| `enable_special_hurt`（COMMON 默认 `true`） | ✅ 已完成（未运行时验证） | `SpecialHurtable` + `LivingEntitySpecialHurtMixin` / `MobSpecialHurtMixin` + `EntityUtilsSpecialHurtMixin`；标签 `gunsmithlib:use_special_hurt` 的 `Mob` 走 `super.hurt` / `super.actuallyHurt` / `super.setHealth`；异常加入不支持集合并 warn 回退；覆盖 CGC 子弹 / 近战 / 爆炸伤害入口 |
| `enable_remove_interception`（COMMON 默认 `true`） | ✅ 已完成（未运行时验证） | `EntityRemoveInterceptionMixin` 拦截服务端 `Entity#setRemoved` 对 `IGunProjectile` 的 `shouldDestroy()`；`SuspiciousBehaviorFirewall` 扫描调用栈中游戏层 `Enemy` / `Goal` / `Behavior` 类或外部类，安全前缀额外包含 `dev.xcolorful.` / `dev.xcolorful.customgun.` |
| `interact_key_inferencing`（COMMON 默认 `true`） | ✅ 已完成（未运行时验证） | `InteractKeyAutoInferencing` + `InheritanceChecker` 按基类方法签名动态解析运行时方法名；`InteractFilterDataInferenceMixin` 挂 CGC `InteractFilterData.canInteract` 最后回退；覆盖方块 `use`、非 Mob 实体 `interact`、`Mob.mobInteract`，楼梯委托其模型方块类 |
| `improve_tracer_rotation_stability`（COMMON 默认 `true`） | ⚠️ 已实现（有限制，未运行时验证） | `ServerEntityTracerTrackingMixin` 重定向 `ServerEntity#sendChanges` 中 `packet1` 广播（`Consumer.accept` ordinal 3）：非 `trackDelta` 的 `IGunProjectile` 丢弃 `ClientboundTeleportEntityPacket`，未安装 `taczexpands` 时同时丢弃 `ClientboundMoveEntityPacket` |
| `improve_tracer_start_position_when_aiming`（CLIENT 默认 `true`） | ⚠️ 已实现（视觉未验证） | `TracerStartPositionFixClient` 监听客户端 `ENTITY_JOIN_LEVEL_EVENT`，按 F14 `Rangefinder.clip` 缓存射程；`GunProjectileRendererTracerMixin` 重定向 `_renderTracer` 第一人称偏移平移（`PoseStack.translate` ordinal 0），近距离按 `min(range, 50)` 修正起点，装瞄具且瞄准时 `offset.y` 按瞄准进度插值到 `-0.75`；配置关闭时整项补偿不生效 |
| `CantAimWhenGunItemIsInCooldown`（客户端常开） | ✅ 已完成（未运行时验证） | `CantAimWhenGunItemIsInCooldownClient` 监听 `CLIENT_PLAYER_TICK_EVENT` 与客户端侧 `ShooterSwitchAimEvent`：主手物品处于原版物品冷却时取消 / 阻止瞄准，通过 CGC `cgc$aim(false)` 走自身 C2S 同步，不直接改服务端状态 |

## 改动文件

- 修改（core 配置 / 入口）：
  - `core/config/GunLibConfig.java`：新增 `alt_ap_formula`、`enable_special_hurt`、`enable_remove_interception`、`interact_key_inferencing`、`improve_tracer_rotation_stability` 默认常量、配置字段与 getter
  - `client/config/GunLibClientConfig.java`：新增 `improve_tracer_start_position_when_aiming` 默认常量、配置字段与 getter
  - `client/feature/GunLibClientFeatures.java`：客户端初始化注册 `TracerStartPositionFixClient` 与 `CantAimWhenGunItemIsInCooldownClient`
  - `core/src/main/resources/cgcmgunlib.mixins.json`、`core/src/main/resources/cgcmgunlibclient.mixins.json`：注册新增 Mixin
- 新增（core 逻辑 / Mixin）：
  - `core/feature/behavior/SpecialHurtable.java`、`SuspiciousBehaviorFirewall.java`、`InheritanceChecker.java`、`InteractKeyAutoInferencing.java`
  - `core/mixin/ProjectileHitAltArmorPierceMixin.java`、`LivingEntitySpecialHurtMixin.java`、`MobSpecialHurtMixin.java`、`EntityUtilsSpecialHurtMixin.java`、`EntityRemoveInterceptionMixin.java`、`ServerEntityTracerTrackingMixin.java`、`StairBlockAccessor.java`
- 新增（core 客户端）：
  - `client/feature/tracer/TracerStartPositionFixClient.java`
  - `client/feature/behavior/CantAimWhenGunItemIsInCooldownClient.java`
  - `client/mixin/GunProjectileRendererTracerMixin.java`、`InteractFilterDataInferenceMixin.java`
- 无 forge-compat 平台代码新增；无新增网络消息、资源 / 美术 / 音效二进制资产或第三方依赖

## 实现说明

### `alt_ap_formula`

- `ProjectileHitAltArmorPierceMixin`（`@Mixin(value = _ProjectileHit.class, remap = false)`）重定向 CGC `_ProjectileHit#_executeProjectileHitEntity` 中两次 `EntityUtils.hurt`（字节码 ordinal 0 / 1）。
- 开启时：第一段 redirect 以 `hitEvent.context.getBaseDamage()` 与爆头倍率计算 `fullDamage`（与 CGC 原 `damage * (1 - armorIgnorePercent)` / `damage * armorIgnorePercent` 共用同一全额基数）；对 `LivingEntity` 临时添加 UUID 固定的 `AttributeModifier(Attributes.ARMOR / ARMOR_TOUGHNESS, -armorIgnorePercent, MULTIPLY_TOTAL)`，调用一次 `EntityUtils.hurt(target, source, fullDamage)`，并在 `finally` 中移除修饰器；第二段 redirect 直接返回 `false`（不再执行穿甲段）。
- CGC 原逻辑在 `armorIgnorePercent == 1` 时跳过第一段 hurt（条件为 `armorIgnorePercent < 1`）而只执行第二段；本实现此时在第二段 redirect 中以 `hitEvent.context.getBulletDamage()`（为空回退原 `source`）作为伤害源补上替代公式的唯一一次全额伤害，避免满穿甲率下完全无伤害。`armorIgnorePercent <= 0` 或目标非 `LivingEntity` 时直接 `EntityUtils.hurt(..., fullDamage)`，不加修饰器。
- 与 F05 的协调：F05 `DamageSourceControlSystem` 在 `ProjectileHitEntityEvent` 阶段替换 `context.bulletDamage`（`master_type`）与 `context.piercerDamage`（`master_type_ap`）并注入标签；替代公式的单次命中使用 `bulletDamage`（即 `master_type`）。因此 `alt_ap_formula=true` 时 `master_type_ap` 以及仅作用于穿甲段的伤害类型 / 标签配置不再参与实际命中，与上游只使用非穿甲段伤害源的语义一致；`alt_ap_formula=false` 时恢复 CGC 原两段行为，两段各自使用 F05 替换后的伤害源。F05 的代码未作改动。
- 关闭配置时不修改 CGC 原本两段 `EntityUtils.hurt`（仍分别传入原 `originalAmount`）。

### `enable_special_hurt`

- `SpecialHurtable`：静态不支持类型集合 `UNSUPPORTED_TYPES`（同步 `LinkedHashSet`）、实体类型标签 `gunsmithlib:use_special_hurt`（`TagKey<EntityType<?>>`）、`cgcm$usingSpecialHurt` / `cgcm$beginSpecialHurt` / `cgcm$endSpecialHurt` 与三个函数引用接口；`cgcm$addUnsupportedTypeForSpecialHurt` 将类型加入集合并输出带堆栈的 warn 日志。
- `LivingEntitySpecialHurtMixin`：实现 `SpecialHurtable`；`hurt` 中两处 `actuallyHurt` 调用分别用 `@Redirect` ordinal 0 / 1 拦截，`actuallyHurt` 中 `setHealth` 调用用 `@Redirect` 拦截；仅当特殊受伤标记为真时改走 `SpecialHurtable` 的包装函数，否则保持原 `actuallyHurt` / `setHealth` 调用。`LivingEntity` 的 `cgcm$usingSpecialHurt()` 恒为 `false`（只有 `Mob` 可按标签启用）。
- `MobSpecialHurtMixin`：实现 `SpecialHurtable`；`cgcm$usingSpecialHurt()` 同时检查 `enable_special_hurt` 配置、不支持类型集合与实体类型标签；包装函数分别调用 `super.hurt` / `super.actuallyHurt` / `super.setHealth` 以绕过子类重写，捕获 `Exception` 时记录不支持类型并回退普通虚调用；`hurt` 包装在进入 / 退出时维护特殊流程标记（含 `finally`）。
- `EntityUtilsSpecialHurtMixin`：在 CGC `EntityUtils.hurt(Entity, DamageSource, float)` HEAD 注入；仅配置开启、服务端世界且目标为 `usingSpecialHurt` 为真的 `SpecialHurtable` 时调用 `getSpecialHurtFunction1()`，否则走原逻辑。CGC 的 `_ProjectileHit`（子弹）、`_DefaultGunAttack`（近战）与 `_TempExplode`（爆炸）均调用该入口，因此本实现同时覆盖三类伤害（上游 TaCZ Mixin 仅包装子弹命中）；原版 / 其他模组不经过 `EntityUtils.hurt` 的伤害不受影响。
- 标签文件未随模组内置，需要数据包在 `data/gunsmithlib/tags/entity_types/use_special_hurt.json` 中声明目标实体类型后生效（与上游一致）。

### `enable_remove_interception`

- `EntityRemoveInterceptionMixin`（`@Mixin(Entity.class)`）在 `setRemoved(RemovalReason)` HEAD 注入：配置开启、服务端、`this instanceof IGunProjectile`、`reason.shouldDestroy()`（`KILLED` / `DISCARDED`）且 `SuspiciousBehaviorFirewall.isUnderSuspiciousContext()` 为真时 `ci.cancel()`。
- `SuspiciousBehaviorFirewall`：`StackWalker.RETAIN_CLASS_REFERENCE` 遍历调用栈类，`ClassValue<Boolean>` 缓存判定结果；`isSuspiciousClass` 先要求类与 `Entity.class` 位于同一 `ModuleLayer`（避免引入 Forge `FMLLoader`，core 保持平台无关），再排除安全前缀（任务列表 + `dev.xcolorful.` / `dev.xcolorful.customgun.`，保证 CGC 自身 `discard` 清理不被拦截），最后检查类及其外部类是否实现 `Enemy` / `Goal` / `Behavior`。
- 仅拦截 `IGunProjectile`，对普通实体与其他模组弹丸无影响；客户端不拦截。

### `interact_key_inferencing`

- `InheritanceChecker<T>`：不硬编码 SRG / Mojang 方法名，构造时沿基类层次按「返回类型 + 参数类型数组 + 修饰符谓词」定位目标基类方法（`BlockBehaviour.use` 为 public、`Entity.interact` 为 public、`Mob.mobInteract` 为 protected），记录运行时解析出的实际方法名与基类；`isInherited` 用 `ClassValue` 缓存，从子类向上扫描 `getDeclaredMethods()` 判断是否在基类之外重写了同名同参方法，因此在开发环境（Mojang mappings）与运行时（SRG）均可解析；`Mob.mobInteract` 与 `Entity.interact` 参数相同，通过 `protected` / `public` 修饰符区分。
- `InteractKeyAutoInferencing`：`Block` 检查 `BlockBehaviour.use`，`Entity` 检查 `interact`，`Mob` 检查 `mobInteract`；`StairBlock` 通过 `StairBlockAccessor`（`@Invoker(value = "getModelBlock", remap = false)`，Forge 为楼梯添加的私有方法）委托其模型方块类判断；配置关闭时恒返回 `false`。
- `InteractFilterDataInferenceMixin`（client Mixin，`remap = false`）：在 CGC `InteractFilterData.canInteract(BlockState)` / `canInteract(Entity)` 的 `RETURN` 注入；仅当原返回 `false`、配置开启、实体 / 方块 ID 不在显式 `BLOCK_FILTER` / `ENTITY_FILTER` 名单且不在黑名单标签时，才使用推断结果把返回值改为 `true`。因此显式黑白名单、黑名单 / 白名单标签、`DEFAULT_RESULT=true` 均保持原优先级，推断只作为默认 `false` 的最后回退（与上游直接 `original || inference` 相比不会覆盖显式黑名单）。

### `improve_tracer_rotation_stability`

- `ServerEntityTracerTrackingMixin`（`@Mixin(ServerEntity.class)`）重定向 `sendChanges` 中 ordinal 3 的 `Consumer.accept`，对应 1.20.1 `ServerEntity#sendChanges` 的 `packet1` 广播（`Pos` / `Rot` / `PosRot` / `Teleport` 包）；`@Shadow` 的 `entity` / `trackDelta` 经 reobf 映射为 `f_8510_` / `f_8512_`。
- 配置开启且 `entity instanceof IGunProjectile && !trackDelta` 时：丢弃 `ClientboundTeleportEntityPacket`（对应曳光倾斜修复）；若未安装 `taczexpands`（TaCZ Arcana）同时丢弃 `ClientboundMoveEntityPacket`（对应榴弹弹道粒子下坠过快修复）；其余包原样广播。CGC `ModEntities.GUN_PROJECTILE` 已配置 `setShouldReceiveVelocityUpdates(false)` 与 `updateInterval(4)`，客户端 `GunProjectile` 本地模拟运动，丢弃位置修正包与上游 TaCZ 修复的前提一致。

### `improve_tracer_start_position_when_aiming`

- `TracerStartPositionFixClient` 监听 CGC `EventType.ENTITY_JOIN_LEVEL_EVENT`（客户端侧 Forge `EntityJoinLevelEvent`，在自定义 spawn 数据读取后触发）；当配置开启、实体为 `IGunProjectile`、`shooter`（`Projectile#getOwner`）非空且初速度非零时，计算 `maxRange = deltaMovement.length() * effectiveLifetime`（`lifetimeTicks > 0 ? lifetimeTicks : 10`），调用 F14 `Rangefinder.clip(shooter, projectile.position(), deltaMovement.normalize(), pierce, maxRange).getLengthOrDefault(maxRange)`，以弱键 `WeakHashMap` 缓存射程；未缓存时默认按 `50.0` 处理（即原 CGC 行为）。
- `GunProjectileRendererTracerMixin`（`@Mixin(GunProjectileRenderer.class)`）重定向 `_renderTracer` 中第一次 `PoseStack.translate(DDD)V`（ordinal 0，第一人称枪口偏移处）。CGC 原逻辑为 `offset * max(0, 50 - disToEye) / 50`；本实现按 `rangeReducer = max(0, min(cachedRange, 50) - disToEye) / 50` 缩放 `x/y/z`，等效上游把测距常量 50 替换为 `min(range, 50)`。若 `shooter` 为本地玩家且主手当前枪械有瞄具（`AttachmentCategory.SCOPE` 的已安装位置为空时回退内置瞄具位置），读取 `ILocalShooter#cgc$getRenderAimingProgress(partialTicks)`，将 `offset.y` 由原值按进度 `Mth.lerp` 到 `-0.75` 后乘以新的 reducer，使开镜时曳光从瞄具下方发出。
- 与上游差异：上游配置 `improve_tracer_start_position_when_aiming` 只门控开镜下移，低射程 50 常量修正始终生效；本实现按 F31 开关语义统一门控整项补偿（配置关闭时事件不缓存射程且渲染平移保持原值）。

### `CantAimWhenGunItemIsInCooldown`

- `CantAimWhenGunItemIsInCooldownClient` 注册两个入口：`EventType.CLIENT_PLAYER_TICK_EVENT`（`TickHandler`，Forge 客户端玩家 tick END 阶段）与 `ShooterSwitchAimEvent.class`（客户端自定义事件）。
- tick 检查：本地玩家非空且非旁观者、`ILocalShooter#cgc$isAim()` 为真、`player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem())` 为真时调用 `cgc$aim(false)`；`aim(false)` 会触发 `ShooterSwitchAimEvent`（isAiming=false）并由 CGC 发送 C2S 瞄准状态包，本实现不直接改服务端数据。
- 瞄准切换事件：仅处理逻辑侧为 CLIENT 且 `getIsAiming()` 为真的事件；若 `getLivingShooter()` 是 `LocalPlayer` 且其主手物品 `getGunItem().getItem()` 处于物品冷却，`event.setCanceled(true)` 阻止进入瞄准状态（CGC `LocalShooterAim.aim` 在事件取消后直接返回，不发送 C2S）。
- 上游为客户端常开、无配置项，本实现保持一致；CGC 本体目前不调用 `ItemCooldowns.addCooldown`，因此本行为仅在其它模组 / 加载器 / 数据包对枪械物品施加原版物品冷却时实际触发。

## 已知限制 / 待审查点

- **未做运行时验证**：全部代码仅通过 `:forge-compat:compileJava` 与 `:forge-compat:reobfJar` 构建验证，未启动客户端 / 服务端；所有 Mixin 注入（具体 ordinal、追加目标方法参数捕获、`@Shadow` 映射）、配置读取、事件派发与视觉 / 伤害表现均需按 `TESTING.md` F31 小节实测。
- `alt_ap_formula`：`master_type_ap` 与仅作用于穿甲段的 `damage_source_control` 配置在替代公式开启时不参与实际命中（与上游一致）；`armorIgnorePercent == 1` 的补伤害路径使用 `context.bulletDamage()`，若 F05 未配置 `master_type` 则使用 CGC 默认 `customgun:bullet` 伤害源。瞬态修饰器使用固定 UUID，若目标在 `EntityUtils.hurt` 期间触发嵌套同 UUID 修饰器可能冲突（概率极低）。CGC 原 `_ProjectileHit` 两段伤害之间的无敌帧重置代码仍处于注释状态，关闭配置时的两段行为保持 CGC 原样。
- `enable_special_hurt`：仅捕获 `Exception`（与上游一致，`Error` 不捕获）；异常类型会永久加入静态 `UNSUPPORTED_TYPES` 直到重启；非 `Mob` 的 `LivingEntity`（如玩家）`usingSpecialHurt()` 恒为 `false`，不能通过标签启用。`EntityUtils.hurt` 入口覆盖近战 / 爆炸是相对上游的扩展；`LivingEntity.hurt` / `actuallyHurt` 的注入依赖 1.20.1 方法内调用点 ordinal（已用反编译确认两处 `actuallyHurt` 与一处 `setHealth`），高版本改动需按分支适配。
- `enable_remove_interception`：仅拦截 `shouldDestroy()` 的移除（`KILLED` / `DISCARDED`）；使用 `Entity.class` 所在 `ModuleLayer` 近似游戏层，若其它模组 / 加载器把行为类放在不同 ModuleLayer 将不会被判定为可疑；只检查 `Enemy` / `Goal` / `Behavior` 继承关系，不对其它调用栈做拦截；安全前缀中 `dev.xcolorful.` 会放行所有 CGC / 本模组类，属于有意避免拦截自身清理。
- `interact_key_inferencing`：方法定位依赖 1.20.1 的签名 / 修饰符（`BlockBehaviour.use` 6 参 public、`Entity.interact` public、`Mob.mobInteract` protected），未来 Minecraft 版本若签名或可见性变化会在 `InteractKeyAutoInferencing` 类初始化时抛出 `IllegalStateException`；`StairBlock#getModelBlock` 为 Forge 补丁方法，依赖 `remap = false` 的 `@Invoker`，无 Forge 环境或方法改名将失效；`StairBlock` 模型方块类推断与上游一致。推断结果为每类 `ClassValue` 缓存，首次判断有反射开销。显式黑名单优先于推断是相对上游的行为改进。
- `improve_tracer_rotation_stability`：仅丢弃 `sendChanges` 的 `packet1`（`Move` / `Teleport`），仍保留 `SetEntityMotionPacket`、`RotateHeadPacket` 等其它同步包；若其它模组 / 服务端插件在子弹飞行中通过服务端修改位置或速度，客户端可能因本地模拟而不接收该修正（与上游 TaCZ 修复相同的风险）；存在 `taczexpands` 时不丢弃 `ClientboundMoveEntityPacket`，但仍丢弃 `ClientboundTeleportEntityPacket`。需重点验证丢弃后客户端弹丸位置、命中判定与粒子轨迹是否与服务器一致。
- `improve_tracer_start_position_when_aiming`：射程缓存依赖客户端 `ENTITY_JOIN_LEVEL_EVENT` 触发时机及此时 `owner` / 初速度已同步；若事件未触发或 owner 未解析则回退默认 50（等同原 CGC 行为）；每发枪射物创建时执行一次 `Rangefinder.clip` 射线检测（包括实体射线），高射速多弹丸时可能有客户端性能开销（上游同样在子弹创建事件执行）；开镜补偿的视觉效果、瞄具检测（仅检查主手枪械 `SCOPE` 配件 / 内置配件，不判断瞄具是否被遮挡）及与 FOV / Iris 的配合需游戏内确认。
- `CantAimWhenGunItemIsInCooldown`：需要原版物品冷却存在于主手枪械物品上才会触发；CGC 本体未对枪械设置原版物品冷却，因此仅在其它模组 / 加载器施加冷却时可见；若瞄准期间主手切换到有冷却的物品，tick 也会取消当前瞄准（与上游逻辑一致）。
- 既有实现沿用：`remove_explosion_iframe`（F05）与 `use_attack_damage`（F02）本分支未修改，其配置与行为以对应分支记录为准。
- 平台 / 跨版本 API 报告：core 未引入 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import；本分支没有新增 forge-compat 平台代码，也没有新增第三方依赖、网络消息、美术 / 音效二进制资产。CGC API 使用 `IEventRegister` / `ICustomEventRegister` / `ICustomEventHandler` / `IEventHandler`（含客户端 `IClientPlayerTickEvent`、`IEntityJoinLevelEvent`）、`ILocalShooter` / `ILocalShooterGetter`、`ShooterSwitchAimEvent`、`IGunProjectile` / `IClientGunProjectile`、`IGun` / `IGunGetter`、`AttachmentCategory` / `ResourceTag`、`Rangefinder`、`CustomGun.getMcRegistry().isModLoaded`；Minecraft 1.20.1 API 使用 `Entity#setRemoved` / `level`、`LivingEntity#hurt / actuallyHurt / setHealth`、`ServerEntity#sendChanges`、`PoseStack#translate`、`BlockBehaviour#use`、`Entity#interact`、`Mob#mobInteract`、`StairBlock#getModelBlock`（Forge 补丁）、`Attributes.ARMOR / ARMOR_TOUGHNESS`、`AttributeModifier` / `AttributeModifier.Operation.MULTIPLY_TOTAL`、`StackWalker` 等；高版本分支需按跨版本维护约定重新核对这些方法后的映射与签名。

## 构建验证

- 命令（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
- 结果：**BUILD SUCCESSFUL**（`:core:compileJava` / `:core:processResources` / `:core:classes` / `:core:jar` / `:forge-compat:compileJava` / `:forge-compat:configureReobfTaskForReobfJar` / `:forge-compat:addMixinsToJar` / `:forge-compat:processResources` / `:forge-compat:classes` / `:forge-compat:jar` / `:forge-compat:reobfJar` 全部成功）
- 警告：仅既有 `CgcmGunLibForge.java` / `ForgeClientKeyRegistration.java` 的 `FMLJavaModLoadingContext.get()` deprecation warning 与既有源码 deprecation 提示；新文件 LF → CRLF 提示属仓库配置
- 新代码注解：功能提交 `eaa26e4` 新增 `@PureAiGenerated` 84 处、`@NeedHumanReview` 84 处（新增文件 78 对、修改的 `GunLibConfig` / `GunLibClientConfig` 新增 getter 6 对）；均满足 `@NeedHumanReview` 紧邻 `@PureAiGenerated` 上方（构造器因注解 `@Target` 不包含 `CONSTRUCTOR` 未标注；`SpecialHurtable` / `SuspiciousBehaviorFirewall` / `InteractKeyAutoInferencing` / `InheritanceChecker` 中使用全限定名形式，计入统计）
- **未进行运行时 / 游戏内验证**：上述所有 Mixin 注入、配置生成与切换、伤害 / 特殊受伤 / 拦截 / 交互推断 / 曳光 / 冷却禁瞄行为均需按 [TESTING.md](../../TESTING.md) 实测确认

## 测试方式与状态

- 未启动游戏、未创建测试服务器 / 测试枪包 / 测试模组；待测项见 [TESTING.md](../../TESTING.md)「当前测试」F31 小节（区分当前可测的配置 / 启动检查与需要枪包 / 数据包 / 测试模组的条目）。
- 既有 F02 / F05 测试项保持原样，`remove_explosion_iframe` 与 `use_attack_damage` 的回归验证分别沿用 F05 / F02 小节。
