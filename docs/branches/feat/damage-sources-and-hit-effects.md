# feature/damage-sources-and-hit-effects

- 范围：TODO「玩法系统」F05 伤害来源控制、F06 药水效果与 3D 药水云
- 基线：CGC `core1.20.1`（提交 `f0991ebbb`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`376af97 feat: implement F05 damage source control`、`62a2944 feat: implement F06 potion effects and 3D area effect cloud`
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F05 / F06 小节
- Wiki：本分支更新 `GunsmithLib-extension.md`（wiki 版本 `.8` → `.9`）并同步至本地 `D:\Github\CGC-Mixin-GunLib.wiki`（提交 `bf9be6d docs: document damage source control and potion effect extensions`）；分支与本地 wiki 均已推送；`Home.md` / `_Sidebar.md` 无新增页面，无需改动
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/6（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F05 伤害来源控制 | ✅ 已完成（细节见限制） | `376af97` | 覆盖普通 / 穿甲 / 爆炸伤害类型，运行时注入 / 屏蔽伤害类型标签，`remove_explosion_iframe` 配置 |
| F06 药水效果与 3D 药水云 | ✅ 已完成（细节见限制） | `62a2944` | `potion_effects` 解析与汇总、命中施加（含 `force`）、爆炸生成 3D 药水云 |

## 改动文件

### F05

- 新增（core）：`core/api/extension/DamageSourceControlData.java`、`core/api/damage/InjectedDamageSource.java`、`core/feature/damage/DamageSourceTags.java`、`core/feature/damage/DamageSourceControlSystem.java`、`core/mixin/DamageSourceMixin.java`、`core/mixin/ExplosionDamageSourceAccessor.java`、`core/mixin/TempExplodeProjectileExplosionMixin.java`
- 修改（core）：`core/api/extension/ExtensionJson.java`（`getString`）、`core/api/extension/GunsmithLibSharedDataExtension.java`（`damage_source_control` 字段与 getter）、`core/config/GunLibConfig.java`（`remove_explosion_iframe`）、`core/src/main/resources/cgcmgunlib.mixins.json`
- 新增（forge-compat）：`forge/ForgeDamageSourceRegistration.java`；修改 `forge/CgcmGunLibForge.java`

### F06

- 新增（core）：`core/api/extension/PotionEffectData.java`、`core/api/effect/MobEffectForceApplicable.java`、`core/api/entity/PotionEffectHolder.java`、`core/entity/AreaEffectCloud3D.java`、`core/feature/potion/PotionEffectAggregator.java`、`core/feature/potion/PotionEffectSystem.java`、`core/init/registry/ModEntities.java`、`core/mixin/AreaEffectCloudMixin.java`、`core/mixin/GunProjectilePotionMixin.java`、`core/mixin/TempExplodePotionCloudMixin.java`
- 修改（core）：`core/api/extension/ExtensionJson.java`（`getFloat`）、`core/api/extension/GunsmithLibSharedDataExtension.java`（`potion_effects` / `area_effect_cloud_duration` / `area_effect_cloud_min_size_rate`）、`core/src/main/resources/cgcmgunlib.mixins.json`、`core/src/main/resources/cgcmgunlib.forge.mixins.json`
- 新增（forge-compat）：`forge/ForgePotionRegistration.java`、`forge/mixin/LivingEntityForceEffectMixin.java`；修改 `forge/CgcmGunLibForge.java`
- 补注（F05 补全）：`DamageSourceControlData` 两个私有解析方法补充 AI 标记（随 F06 提交）

## F05 实现说明

- 数据解析：`GunsmithLibSharedDataExtension` 新增 `damage_source_control` 对象解析：
  - `master_type` / `master_type_ap` / `master_type_explosion`：可选伤害类型资源位置；非法资源位置在资源加载阶段记录 error 日志并忽略。
  - `inject_is` / `inject_is_not`：字符串数组，仅解析 `#namespace:tag` 为 `TagKey<DamageType>`；非 `#` 开头条目（具体伤害类型）在资源加载阶段记录 error 日志“只支持 #tag，不支持注入伤害类型值”并忽略，非法 tag 同样记录 error 并忽略（与上游不支持具体伤害类型一致；日志时机改为加载阶段以避免每次命中刷屏）。
- 子弹命中段：
  - 通过 CGC 公开事件 `ProjectileHitEntityEvent` 的可变 `Context`（`getBulletDamage` / `setBulletDamage`、`getPiercerDamage` / `setPiercerDamage`）在事件阶段替换普通 / 穿甲伤害源；CGC 在事件之后由 `_ProjectileHit#_executeProjectileHitEntity` 读取同一 `Context` 构造的伤害源执行 `hurt`，因此无需 Mixin `_ProjectileHit`，也避免内部实现耦合。
  - 新伤害源使用 `new DamageSource(holder, old.getDirectEntity(), old.getEntity(), old.sourcePositionRaw())` 保留直接 / 造成实体与伤害源位置；按世界 `Registries.DAMAGE_TYPE` 解析目标类型，未知伤害类型记录 error 日志并保留原伤害源。
  - `master_type_ap` 按任务要求保留支持（上游自 6.4 标记弃用）；与上游差异：穿甲段标签注入不再受 `alternative_armor_piercing_formula` 配置影响，普通段与穿甲段都会注入（该配置属于 F31，本分支未实现）。
- 标签注入封装：新增 `DamageSourceTags.injectIs / injectIsNot`（对应上游 `cn.chloeprime.commons.rpg.DamageSources`）；`DamageSourceMixin` 在 `DamageSource#is(TagKey)` HEAD 覆盖结果：
  - 非传递性：仅覆盖显式注入的 tag；`inject_is_not` 优先于 `inject_is`。
  - 命中段对创造模式目标跳过 `DamageTypeTags.BYPASSES_INVULNERABILITY` 的注入（`inject_is` 列表），避免穿无敌伤害击杀创造玩家；`inject_is_not` 不跳过（与上游一致）。
  - 生效验证点（待游戏内确认）：`#minecraft:is_fire` + 抗火效果应拦截伤害；`#minecraft:bypasses_armor` 应忽略护甲；`#minecraft:bypasses_cooldown` 应无视 `invulnerableTime`；`#minecraft:bypasses_invulnerability` 应对非创造无敌目标生效（例如跳过图腾 / `Invulnerable` 实体），但创造玩家因跳过注入仍不受伤害；`inject_is_not` 覆盖上述任意 tag 的判定。
- 爆炸段：
  - `TempExplodeProjectileExplosionMixin` 目标为 CGC `_TempExplode$ProjectileExplosion` 私有嵌套类构造器 TAIL；通过 `ExplosionDamageSourceAccessor`（`@Mutable @Accessor("damageSource")`）替换原版 `Explosion` 的最终 `damageSource` 字段。
  - `master_type_explosion` 存在时以爆炸原伤害源的直接 / 造成实体重建伤害源（原始为空时回退 exploder / owner，对应上游 `modifyExplosionDamageSource`）；随后向最终爆炸伤害源注入 `inject_is` / `inject_is_not`。
  - `GunLibConfig` 新增 COMMON 配置 `remove_explosion_iframe`（默认 `true`，沿用上游注释）；为 `true` 时向所有 CGC 枪械爆炸伤害源注入 `DamageTypeTags.BYPASSES_COOLDOWN`。只接入该 F31 配置项，未展开 F31 其他项。
- 限制 / 待审查点：
  - 命中段未使用 Mixin `_ProjectileHit`，依赖 `ProjectileHitEntityEvent` 恰好在伤害执行前发布且执行路径从 `Context` 读取伤害源；CGC 后续若改动该流程需同步。
  - `master_type` 替换为其他伤害类型后，CGC 原伤害类型自带的 `customgun:bullet_damage` / `customgun:pierce_damage` / `customgun:bypass_damage` 标签（见 CGC `EntityMixin#isInvulnerableTo`）不再自动具备；需要这些行为时应在 `inject_is` 手动注入对应标签。此点未改变 CGC 的护甲 / 附魔豁免逻辑本身。
  - `_TempExplode` 在 CGC 1.20.1 已标记 `@Deprecated`（临时复刻 TaCZ 爆炸）；私有嵌套类名与构造器签名变化会使 `TempExplodeProjectileExplosionMixin` 失效，需随 CGC 重构更新。
  - 对 `Explosion#damageSource` final 字段的可变访问器需运行时验证（Mixin `@Mutable @Accessor` 在 JRE 17 下移除 final 修饰）。
  - 创造模式跳过仅覆盖命中段；爆炸段在爆炸构造时无受击目标上下文（与上游一致）。
  - 未知伤害类型 ID 在每次命中 / 爆炸时记录 error 日志，可能导致重复日志；资源加载只校验格式不校验注册表存在性。
  - `_ProjectileHit` 中重置无敌帧的代码在 CGC 仍处于注释状态，本分支未改动；穿甲两段伤害的 i-frame 表现仍受 CGC 当前逻辑影响。

## F06 实现说明

- 数据解析：`GunsmithLibSharedDataExtension` 新增：
  - `potion_effects` 数组解析为 `PotionEffectData`：必填 `effect_id`（资源位置，非法则加载报错）；`duration` 默认 20、`level` 默认 1、`is_ambient` 默认 false、`visible` 默认 true、`show_icon` 默认 true、`chance` 默认 1、`max_stack_level` 默认 0、`force` 默认 false；可选 `area_cloud_level` / `area_cloud_chance`（缺省回退 `level` / `chance`）；非对象条目、非数组、类型错误在资源加载阶段抛出并定位到 `gunsmithlib_extension.potion_effects[i]`。
  - `area_effect_cloud_duration` 默认 600（刻）、`area_effect_cloud_min_size_rate` 默认 0（float）。
  - `PotionEffectData` 提供 `save()` / `load(CompoundTag)` 供子弹 NBT 缓存使用。
  - 效果 ID 经 CGC `IMcRegistry.getMobEffect(ResourceLocation)` 解析（1.20.1 为 `MobEffect` 而非新版 `Holder<MobEffect>`）；未知效果运行时返回 false 忽略。
- 汇总与子弹缓存：
  - `PotionEffectAggregator` 按枪械数据 → 已安装 / 内置配件（遍历 `AttachmentCategory`，排除 `NONE`，`getAttachmentLocation` 为空回退 `getBuiltinAttachmentLocation`）→ 弹药索引汇总 `potion_effects`；`area_effect_cloud_duration` / `min_size_rate` 在各扩展间取最大值（每个扩展默认 600 / 0，与上游一致）。与上游 `allOf(gun)` 的差异是按任务要求额外纳入弹药索引。
  - `GunProjectilePotionMixin`（`@Mixin(GunProjectile.class)`，覆写自 Entity 的 NBT 方法经 refmap 映射到 `m_7380_` / `m_7378_`）在 7 参构造器 TAIL（仅服务端）汇总并缓存到实例字段（实现 `PotionEffectHolder`）；`addAdditionalSaveData` / `readAdditionalSaveData` 将效果列表与药水云参数写入 / 读取 `cgcmgunlib_potion_*` NBT 键（不改 CGC 原有 `extraDataTag` / `extraStateTag`）。客户端不同步效果列表（仅服务端需要命中施加与爆炸生成）。
- 命中施加：
  - `PotionEffectSystem` 注册到 CGC `ProjectileHitEntityFinishEvent`（服务端），对 `LivingEntity` 目标逐条调用 `PotionEffectData#applyTo`：按 `chance` 掷骰（`chance < 1` 时 `random.nextFloat() > chance` 失败，与上游一致）；`level` 写入 `MobEffectInstance` 的 amplifier 为 `max(0, level - 1)`；`max_stack_level > 0` 时按“已有等级 + 配置等级”夹取到 `[1, max_stack_level]`；`is_ambient` / `visible` / `show_icon` 传入 `MobEffectInstance`。
  - 普通添加走 `LivingEntity#addEffect(instance, cause)`（受 Forge `MobEffectEvent.Applicable` / `canBeAffected` 约束）；`force=true` 走核心接口 `MobEffectForceApplicable`，由 forge 平台层 `LivingEntityForceEffectMixin` 直接操作 `activeEffects` 并发布 `MobEffectEvent.Added`，绕过 Forge 1.20.1 `forceAddEffect` 同样附加的 `canBeAffected` 检查（与上游 `forceAddEffectPrime` 一致）。
- 3D 药水云：
  - 注册实体类型 `gunsmithlib:area_effect_cloud_3d`（`ModEntities`，经 `IRegistrarFactory.createEntityTypes`，`ForgePotionRegistration` 挂接 mod event bus）；配置沿用上游：`MobCategory.MISC`、`fireImmune`、`sized(6, 6)`、`clientTrackingRange(10)`、`updateInterval(Integer.MAX_VALUE)`。
  - `AreaEffectCloud3D` 继承原版 `AreaEffectCloud`：碰撞箱尺寸改为 `2r × 2r` 立方体并在 `setRadius` 时补偿 Y 使碰撞箱中心保持在云中心；`getRandom()` 暴露实体随机源；客户端 `tick` 使用球面均匀方向与 `(1/6)πr³` 粒子数生成球形粒子（等待期 2 个、半径 0.2，与上游一致）。
  - `AreaEffectCloudMixin`：客户端在 `AreaEffectCloud#tick` 调用 `Entity#tick()` 之后取消剩余原版逻辑，禁用 2D 地面粒子；服务端 `@Redirect` `LivingEntity#getX()`，把 `dx²+dz² <= r²` 等价转换为 `dx²+dy²+dz² <= r²`（`dy` 以云中心 `getY() + getBbHeight()/2` 为基准），实现球体距离判定。
  - `TempExplodePotionCloudMixin` 在 `_TempExplode#explode` 返回 true 时调用 `PotionEffectSystem#onExplosion`：若子弹缓存了效果且 `area_effect_cloud_duration > 0`，在 `hitPos` 生成半径等于 `_ExplosionData#getExplodeScale()` 的 `AreaEffectCloud3D`，`duration = area_effect_cloud_duration`、`waitTime = 0`、`radiusPerTick = -radius × (1 - max(0, min_size_rate)) / duration`；逐条按 `area_cloud_chance` / `area_cloud_level` 通过检定后将效果写入云；至少一条效果检定成功才 `addFreshEntity`（与上游 5.3.0+ 一致，不生成空云）。
  - 客户端渲染器：1.20.1 原版不存在 `AreaEffectCloudRenderer`（原版 `EntityRenderers` 为 `AREA_EFFECT_CLOUD` 注册 `NoopRenderer::new`）；`ForgePotionRegistration` 通过 `FMLClientSetupEvent` 的延迟内部类调用 `EntityRenderers.register(..., NoopRenderer::new)`，粒子完全由 `AreaEffectCloud3D#tick` 生成。
- 限制 / 待审查点：
  - **未做运行时验证**：实体类型 / 客户端渲染器注册（`NoopRenderer` 是否满足无缺失渲染器告警）、`AreaEffectCloudMixin` 的 `@Redirect` 是否精确匹配 1.20.1 原版 `AreaEffectCloud#tick` 中唯一一次 `LivingEntity#getX()` 调用、`Explosion#damageSource` 可变访问器、`GunProjectilePotionMixin` 构造器注入（`remap=false`）与覆写方法 refmap 映射、`LivingEntityForceEffectMixin` 的 `@Shadow` 映射均需按 TESTING.md 实测。
  - 药水云参数取各扩展最大值时每个扩展都有默认 `600` / `0`：若枪械配置了效果并设 `area_effect_cloud_duration=200`，同时装有带扩展（且未显式设置该字段）的配件，则取最大值仍为 `600`（上游行为相同）。
  - 弹药索引纳入汇总为本任务扩展；上游 `allOf` 仅枪械 + 配件，若后续对齐上游需确认。
  - 配件效果在子弹构造时从射手主手物品读取；无射手 / 直接创建的枪射物只汇总枪械与弹药扩展，不含配件。
  - 客户端不接收子弹上的药水效果缓存；若后续需要客户端显示效果预测，应改用 CGC `SyncedEntityData`（参考 `RicochetSyncKey`）同步。
  - 药水云内效果由原版 `AreaEffectCloud#tick` 以 `LivingEntity#addEffect` 施加，`force` 标志在药水云路径不生效（与上游一致）；`max_stack_level` 在云内也不按目标已有等级叠加（云只生成一次效果实例，随后由原版云逻辑重复施加）。`area_cloud_chance` / `area_cloud_level` 仅用于生成云时的效果检定 / 等级。
  - 爆炸药水云半径通过原版 `AreaEffectCloud#setRadius` 夹取到 `[0, 32]`；`explodeScale <= 0` 时仍可能生成半径 0 的云（仅当效果检定成功），实际无影响范围。
  - 仅在 `TempExplodePotionCloudMixin` 的 CGC `_TempExplode#explode` 成功路径生成云（含引信延迟爆炸）；其他模组 / 非 CGC 爆炸不生成。
  - 未验证 `AreaEffectCloud3D` 在区块保存 / 重载后的半径、位置与效果 NBT 行为（实体类型未调用 `noSave`，沿用上游登记方式）。
  - 新增平台 / CGC API 用法：`EntityRenderers.register`、`NoopRenderer`、`MobEffectEvent.Added`、`MinecraftForge.EVENT_BUS.post`、`LivingEntity#getEffect / addEffect / forceAddEffect`、`AreaEffectCloud` 系列、`EntityType.Builder`、CGC `IRegistrarFactory.createEntityTypes` / `register`、`SynchedEntityData` 之外未新增第三方依赖。

## 构建验证

- 命令：`cd D:/Github/CGC-Mixin-GunLib && JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
- 结果：**BUILD SUCCESSFUL**（`:core:compileJava` / `:core:processResources` / `:core:jar` / `:forge-compat:compileJava` / `:forge-compat:processResources` / `:forge-compat:jar` / `:forge-compat:reobfJar` 全部成功）
- 警告：保留原有 `CgcmGunLibForge.java` 中 `FMLJavaModLoadingContext.get()` 弃用警告；`TempExplodePotionCloudMixin` 使用 CGC 已弃用 `_TempExplode` 产生 deprecation 提示；git 提示部分新文件 LF 将在提交时转 CRLF
- 新代码注解：F05 提交新增 `@PureAiGenerated` 38 处、`@NeedHumanReview` 38 处；F06 提交新增各 80 处（含随 F06 补注的 F05 `DamageSourceControlData` 私有方法 2 处），合计各 118 处；均满足 `@NeedHumanReview` 紧邻 `@PureAiGenerated` 上方（构造器因注解 `@Target` 不包含 `CONSTRUCTOR` 未标注）
- **未进行运行时 / 游戏内验证**：上述所有 Mixin 注入点、伤害类型标签判定、配置生成、项目实体注册与客户端渲染、药水效果施加与强制添加、3D 药水云距离判定与粒子表现均需按 [TESTING.md](../../TESTING.md) 实测确认

## 测试状态

- 尚未启动游戏、未创建测试服务器或准备测试枪包；F05 / F06 待测项见 [TESTING.md](../../TESTING.md)「当前测试」小节；既有堆积测试保持不变。
