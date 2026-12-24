# feature/attributes-and-crossfire

- 范围：TODO「基础与数据扩展」F02 枪械属性系统与属性修饰器、「玩法系统」F07 Crossfire 状态效果
- 基线：CGC `core1.20.1`（提交 `1b995db`，已含 PR #4 / F22-F23 合并结果），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/5（待审查）
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F02 / F07 小节
- Wiki：已同步至 `D:\Github\CGC-Mixin-GunLib.wiki`（提交 `3825f59 docs: document gun attributes and crossfire effect`，已推送），更新 `GunsmithLib-extension.md`、`Home.md`、`Content-and-recipes.md`、`Client-tooltip-and-placeholders.md`（wiki 版本 `.7` → `.8`）

## 功能提交

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F02 枪械属性系统与属性修饰器 | ✅ 已完成（部分项延后） | `7eb4209 feat: implement F02 gun attribute system` | 见下方「F02 实现说明」 |
| F07 Crossfire 状态效果 | ✅ 已完成 | `0cb9ef4 feat: implement F07 Crossfire effect` | 见下方「F07 实现说明」 |

## F02 实现说明

- 属性注册：新增 `core/api/attribute/GunAttributes` 与 `PercentBasedAttribute`，经 CGC `IRegistrarFactory.create(ModSounds.LEGACY_NAMESPACE, BuiltInRegistries.ATTRIBUTE)` 注册到 `gunsmithlib` 命名空间：
  - `bullet_damage`（默认 0，任意实数，不同步）
  - `armor_piercing_ratio`（默认 0，[0, 1]，百分比语义，不同步）
  - `headshot_multiplier`（默认 1，任意实数，百分比语义，不同步）
  - `bullet_speed`（默认 0，任意实数，同步）
  - `horz_recoil` / `vert_recoil`（默认 1，任意实数，百分比语义，同步）
  - `rpm`（默认 300，[1, 1200]，同步）
  - `ammo_capacity`（默认 30，[0, 2147483647]，不同步；不挂接到实体）
  - `reload_speed`（默认 1，[0, +∞)，百分比语义，同步）
  - `aim_lock_range`（默认 0，[0, 1024]，同步）与 `aim_lock_angle`（默认 0，[0, 360]，同步）：与上游 `FireControlAttributes` 一致，仅注册并挂接到生物实体，待 F12 火控玩法接入后使用
  - 数值范围、默认值、百分比语义与同步标记沿用 GunsmithLib 7.3.0；`attribute.name.gunsmithlib.*` 与 `.desc` 双语文本沿用上游文案
- 数据解析：新增 `core/api/extension/AttributeModifierData`，在既有 `GunsmithLibSharedDataExtension` 构造时解析 `gunsmithlib_extension.attribute_modifiers`；`GunsmithLibSharedDataExtension` 仅新增字段与 `getAttributeModifiers()`：
  - 字段：必填 `attribute`（资源位置）与 `id`（UUID），可选 `name`（默认 `Gun / Attachment`）、`operation`（`ADDITION` / `MULTIPLY_BASE` / `MULTIPLY_TOTAL`，默认 `ADDITION`，大小写不敏感）；`amount` 接受 JSON 数字或数字字符串
  - 非数组、非对象条目、缺失必填字段、非法 UUID / 资源位置 / 运算模式 / 数字均在资源加载阶段抛错并定位到 `gunsmithlib_extension.attribute_modifiers[i]` 字段
  - 属性 ID 通过 CGC `EntityUtils._Attribute.resolveAttributeLocation` 解析，兼容原版 `generic.` 前缀差异；未知属性在烘焙时跳过（不阻止资源加载）
- 枪械 + 配件合并：新增 `core/feature/attribute/GunAttributeModifierAggregator`：
  - 读取枪械 `GunData` 扩展与全部已安装配件（遍历 `AttachmentCategory`，排除 `NONE`；`getAttachmentLocation` 为 `NULL_LOCATION` 时回退 `getBuiltinAttachmentLocation`，同时覆盖内置配件）
  - 按 `(Attribute, Operation)` 合并：`ADDITION` / `MULTIPLY_BASE` 数值相加，`MULTIPLY_TOTAL` 按 `(1 + a) × (1 + b) - 1` 合并；保留首个修饰器的 UUID 与名称
  - 枪械物品 NBT 根标签已含 `AttributeModifiers` 列表时跳过枪械自身修饰器、仅叠加配件修饰器（与上游一致）
  - 未实现配件物品 NBT `AttachmentAttributeModifiers` 列表覆盖（上游 TaCZ 运行时兼容逻辑，CGC 配件以资源索引数据为准），见「F02 延迟 / 限制」
- 平台接线（`forge-compat/.../forge`）：
  - `ForgeConfigRegistration`：模组构造阶段直接实例化 CGC `ForgeModConfigSpecBuilder`，调用 `GunLibConfig.init` 后 `buildAndRegister(ModConfigType.COMMON)`（`config/cgcmgunlib-common.toml`）
  - `ForgeAttributeRegistration`：`GunAttributes.registerAll(modEventBus)`；监听 `EntityAttributeModificationEvent` 将 `ENTITY_ATTRIBUTES`（10 个实体属性，不含 `ammo_capacity`）挂接到 `event.getTypes()` 返回的全部生物类型；在 `FMLCommonSetupEvent` 中 `enqueueWork` 注册 `GunAttributeCombatSystem`；向 `MinecraftForge.EVENT_BUS` 注册 `ForgeAttributeEvents`：
    - `ItemAttributeModifierEvent`（仅 `EquipmentSlot.MAINHAND`）：写入枪械 + 配件合并后的属性修饰器
    - `ItemTooltipEvent`：追加配件属性说明文本
  - `CgcmGunLibForge` 构造阶段依次调用 `ForgeConfigRegistration.register()`、`ForgeAttributeRegistration.register(modEventBus)`、`ForgeEffectRegistration.register(modEventBus)`
  - 属性注册与配置注册均在模组构造阶段完成；CGC 事件处理器延迟到 `FMLCommonSetupEvent` 注册，避免读取未完成构造的 CGC 静态字段
- 战斗数值接入：新增 `core/feature/attribute/GunAttributeMath`、`GunAttributeCombatSystem` 与两个 core Mixin：
  - `GunAttributeMath.evaluateWithBase(LivingEntity, Attribute, double)` 读取 `AttributeInstance.getModifiers()` 并在给定 base 上按原版公式求值（ADDITION 加算、MULTIPLY_BASE 乘 base、MULTIPLY_TOTAL 连乘），通过 `Attribute.sanitizeValue` 限制范围；**不修改** `AttributeInstance` 的 base 值，因此不触发额外属性同步、不与 CGC `LivingShooterAttribute` 清理冲突
  - `GunAttributeCombatSystem` 实现 `ICustomEventHandler`，在 `ShooterGunModifierCacheEvent`（`ShooterGunModifierManager.postChangeEvent` 内、写回射手缓存之前）读取当前 `ShooterGunModifierCache` 并以缓存值为 base 应用射手属性修饰器：
    - 伤害：对 `IDamageCalculationModifier` 的每个 `_DistanceDamageData` 条目求值；`use_attack_damage`（默认 `true`）开启时先以条目伤害为 base 求值 `Attributes.ATTACK_DAMAGE`，再以结果为 base 求值 `gunsmithlib:bullet_damage`；仅在数值变化时写回新条目列表
    - 爆头：`IHeadshotMultiplierModifier` 以缓存值为 base 求值 `headshot_multiplier`
    - 穿甲：`IArmorIgnoreModifier` 以缓存值为 base 求值 `armor_piercing_ratio`
    - 子弹速度：`IBulletSpeedModifier` 缓存值为米/秒（`_DefaultGunFire` 中 `/20` 转米/刻）；先 `/20` 转为上游属性语义的格/刻作为 base 求值 `bullet_speed`，再 `*20` 写回缓存
    - 射速：`IRpmModifier` 以缓存值为 base 求值 `rpm` 并四舍五入
    - 后坐力：复制 `IRecoilDataModifier` 缓存对象，按以 1.0 为 base 求值的 `vert_recoil` / `horz_recoil` 缩放 pitch / yaw 曲线各条目的 `range`（客户端相机后坐力 `GunCameraHelper` 读取该缓存）
  - 弹匣容量：`GunItemMixin`（`@Mixin(GunItem.class, remap=false)`）新增 `GunItem#getMagAmmoLimit(ItemStack)` 覆写 `GunDataAccessor` 接口默认方法（Mixin 0.8.5 不支持接口方法注入）；`GunAttributeMath.computeMagAmmoLimit` 先按 CGC 7.3.0 原版逻辑计算基础容量（`GunData.getDefaultMagSize()` / `getExtendedMagAmmoSize()` 按 `MagazineCategory` 索引），再以基础容量为 base 通过 `ItemStack.getAttributeModifiers(MAINHAND)` 求值 `ammo_capacity`（四舍五入并 clamp 到 `[0, Integer.MAX_VALUE]`）；`GunDataAccessor#useInventoryAmmo` 为 true 时直接返回基础容量
  - 换弹速度：`DefaultGunActionMixin`（`@Mixin(_DefaultGunAction.class, remap=false)`）`@Redirect` `tickReload` 中的 `System.currentTimeMillis()`，按以 1.0 为 base 求值的 `reload_speed` 缩放已流逝时间（`speed == 0` 时进度停留在起始阶段，移除修饰器后恢复）
- Tooltip：新增 `core/feature/attribute/GunAttributeTooltip`，由 `ForgeAttributeEvents#onItemTooltip` 调用：
  - 配件 Tooltip 末尾追加空行、`gunsmithlib.item.modifiers.attachment`（`作为配件安装时：` / `When Installed:`）与属性修饰器行；沿用上游格式：`ADDITION` 原值、`MULTIPLY_*` ×100 显示百分比、`Attributes.KNOCKBACK_RESISTANCE` ×10、正值蓝色加算 / 负值红色减算、数值为 0 跳过
  - 枪械 Tooltip 的伤害 / 穿甲 / 爆头数值修正延后（见下文）；由于 `ItemAttributeModifierEvent` 也参与原版 Tooltip 属性收集，枪械 Tooltip 可能自动出现原版属性修饰器行
- 配置：`core/config/GunLibConfig` 经 CGC `IModConfigSpecBuilder` 注册 `use_attack_damage`（默认 `true`，common 配置）
- 与 CGC `LivingShooterAttribute` 的关系：CGC 仅通过 `EntityUtils._Attribute` 临时管理 `Attributes.MOVEMENT_SPEED` 上的 `WEIGHT_SPEED` 修饰器；本实现既不修改任何 `AttributeInstance` base 值，也不写入 `MOVEMENT_SPEED`，因此不会与其清理时机冲突

### F02 延迟 / 限制

- **枪械 Tooltip 数值修正延后**：上游通过 Mixin TaCZ `ClientGunTooltip` 修改显示伤害 / 穿甲 / 爆头文本；CGC `GunBaseInfoPart` 当前为空实现（仅作为注入点），没有对应文本或公开数值替换 API，因此本分支仅实现 F22 事件 API 与配件属性 Tooltip。待 CGC 提供基础信息部件 / API 后接入。
- **配件 NBT 覆盖未实现**：上游 `getAttachmentAttributeModifiers` 在配件物品 NBT 含 `AttachmentAttributeModifiers` 列表时覆盖配件资源扩展；CGC 配件以资源索引数据存储，本分支仅按资源索引读取配件扩展，未解析该 TaCZ 兼容 NBT 标签。枪械 NBT `AttributeModifiers` 覆盖已实现。
- **不写入实体属性 base / 不移植 `GunAttributeSyncState`**：上游每 2 tick 将枪械面板值写入实体属性 base 并在离开枪械模式时重置；本分支改为在 `ShooterGunModifierCacheEvent` 中按枪械缓存值作为 base 求值，避免 base 改写、周期同步与清理问题。影响：实体属性 panel base 保持属性默认值（`bullet_damage` 0、`headshot_multiplier` 1、`rpm` 300 等），直接调用 `LivingEntity#getAttributeValue` 的外部扩展得到的是默认 base 加修饰器结果，未经本模组的战斗路径 `GunAttributeCombatSystem` 求值；本模组自己的射击 / 爆头 / 穿甲 / 子弹速度 / RPM / 后坐力 / 换弹 / 弹匣容量路径均已按枪械缓存 base 求值。
- **近战不套用射击属性**：与上游一致，近战路径不经过 `ShooterGunModifierCache` 伤害条目，不受 `bullet_damage` / `armor_piercing_ratio` / `headshot_multiplier` / `bullet_speed` 影响。
- **换弹仅缩放进度时钟**：`reload_speed` 缩放 `tickReload` 进度计算；客户端换弹动画 / 手部动画速度缩放（上游 `AnimationSpeedScaler` / `getReloadTime`）未实现，待 CGC 提供对应动画速度接口后补充。
- **子弹速度单位换算**：`gunsmithlib:bullet_speed` 按上游语义（格/刻）求值后转换回 CGC 缓存的米/秒；全局 `SyncConfig.PROJECTILE_SPEED_MULTIPLIER` 仍由 CGC `_DefaultGunFire` 在缓存值之外应用，顺序与上游一致。
- **火控属性仅注册**：`aim_lock_range` / `aim_lock_angle` 已注册并挂接实体，但 F12 火控玩法尚未实现，暂无消费路径。
- **弹匣容量基础逻辑复制**：`GunAttributeMath.computeBaseMagAmmoLimit` 复制 CGC 7.3.0 `GunDataAccessor#getMagAmmoLimit` 逻辑；CGC 后续调整弹匣容量来源或 `MagazineCategory` 时需同步更新该方法。
- **工具链限制**：Mixin 0.8.5 不支持接口 mixin 注入，因此通过 `GunItemMixin` 在 `GunItem` 上覆写接口默认方法 `getMagAmmoLimit`；`DefaultGunActionMixin` 的重定向依赖 CGC `_DefaultGunAction#tickReload` 静态签名与 `System.currentTimeMillis()` 调用点，CGC 重构换弹逻辑时需同步。

### F02 新增平台 / CGC API（供跨版本迁移评估）

- Forge：`EntityAttributeModificationEvent`、`ItemAttributeModifierEvent`、`ItemTooltipEvent`、`MinecraftForge.EVENT_BUS.register`、`FMLCommonSetupEvent`、`ModConfig.Type.COMMON`（经 CGC `ForgeModConfigSpecBuilder` / `ModConfigType.COMMON` 间接使用 `ModLoadingContext.registerConfig`）、`EquipmentSlot`、`AttributeModifier` / `Attribute` / `Attributes.ATTACK_DAMAGE`、`RangedAttribute` / `AttributeInstance`、`MobEffectCategory`（F07）
- CGC：`IRegistrarFactory.create(String, Registry<T>)`、`IRegistrar` / `IRegistryObject`、`BuiltInRegistries.ATTRIBUTE`、`ShooterGunModifierCacheEvent`、`ShooterGunModifierCache`、`IDamageCalculationModifier` / `IHeadshotMultiplierModifier` / `IArmorIgnoreModifier` / `IBulletSpeedModifier` / `IRpmModifier` / `IRecoilDataModifier`、`AttachmentModifierType`、`GunDataAccessor#getMagAmmoLimit` / `useInventoryAmmo`、`GunItem`、`_DefaultGunAction#tickReload`、`_DistanceDamageData`、`_RecoilData` / `_RecoilEntryData`、`GunData#getDefaultMagSize` / `getExtendedMagAmmoSize`、`MagazineCategory`、`AttachmentCategory`、`ResourceApi` / `AttachmentIndexInstance` / `GunIndexInstance`、`NBTUtils.getCustomData`、`CustomGun.getEventRegister()` / `ICustomEventHandler`、`EntityUtils._Attribute.resolveAttributeLocation`
- core 模块未新增 `net.minecraftforge.*` / `net.neoforged.*` import（平台接线位于 `forge-compat/.../forge`）；未新增第三方依赖或原始资源

## F07 实现说明

- 效果注册：新增 `core/api/effect/GunEffects`，经 CGC `IRegistrarFactory.create(ModSounds.LEGACY_NAMESPACE, BuiltInRegistries.MOB_EFFECT)` 注册 `gunsmithlib:crossfire`（公开常量 `GUN_DAMAGE`，对齐上游 `GunEffects.GUN_DAMAGE` 命名）；`ForgeEffectRegistration` 调用 `GunEffects.registerAll(modEventBus)` 挂接 Forge mod event bus，在 `CgcmGunLibForge` 构造阶段注册
- 效果实现：新增 `core/api/effect/AttackDamageMobEffect`（继承 `MobEffect`，重写 `getAttributeModifierValue(int amplifier, AttributeModifier modifier)` 返回 `multiplier × (amplifier + 1)`）；`crossfire` 实例参数为 `MobEffectCategory.BENEFICIAL`、颜色 `0xFFC0C0C0`（`Color.LIGHT_GRAY.getRGB()`，避免引入 `java.awt.Color`），向 `GunAttributes.BULLET_DAMAGE` 挂接 UUID `57de873d-44fe-4d65-b1e7-371143916e9e`、amount `0`、`AttributeModifier.Operation.MULTIPLY_TOTAL` 的属性修饰器
- 伤害公式：与上游 `AttackDamageMobEffect` 一致，每级提升倍率为 `crossfire_buff_power × (amplifier + 1)`（`amplifier 0` = I 级），配合 `GunAttributeCombatSystem` 以枪械伤害为 base 的 `MULTIPLY_TOTAL` 求值，等价于 I 级 `1 + 0.3`、II 级 `1 + 0.6`；默认 `crossfire_buff_power = 0.3`
- 配置：`GunLibConfig` 新增 `crossfire_buff_power`（COMMON，默认 `0.3`，范围 `Double.MIN_NORMAL` ~ `Double.MAX_VALUE`，注释沿用上游），`getCrossfireBuffPower()` 在效果属性修饰值计算时实时读取配置（`AttackDamageMobEffect` 持有 `DoubleSupplier`）
- 生命周期与同步：使用原版 `MobEffect#addAttributeModifier` / `MobEffectInstance` 属性修饰器流程（`onEffectAdded` / `onEffectUpdated` / `onEffectRemoved` 按 UUID 添加与移除），兼容 `forceAddEffect` 强制施加、等级更新、到期、手动移除与死亡 / 牛奶清除；效果实例与图标由原版网络包同步到客户端，伤害在服务端按射手属性结算（`bullet_damage` 与上游一致不标记同步）
- 与上游差异：效果 ID 与语言键保持 `gunsmithlib` 命名空间；仅按本模组 F02 求值路径影响射击伤害，不写入实体属性 base（原因同 F02 限制）；本分支未注册上游 `internal_do_not_use_0` 内部同步属性（CGC 不使用该背包弹药同步方案）

### F07 延迟 / 限制

- 仅通过属性修饰器作用于枪械射击伤害；不改变近战 / 爆炸 / 环境伤害（与上游一致）。
- 配置热改后不会主动刷新已存在效果实例已写入 `AttributeInstance` 的修饰器数值，需效果更新 / 重新施加后按新配置生效；`AttackDamageMobEffect` 持有 `GunLibConfig::getCrossfireBuffPower` 实时读取配置，行为与上游 `Config.CROSSFIRE_BUFF_POWER::get` 一致。
- 未实现 F06 药水效果与 3D 药水云（`potion_effects` / `MobEffectForceApplicable` 的 `forceAddEffectPrime` 等其他模组调用路径）；crossfire 本身通过原版 `forceAddEffect` 可正常施加。

## 构建验证

- 命令：`cd D:/Github/CGC-Mixin-GunLib && JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
- 结果：**BUILD SUCCESSFUL**（`:core:compileJava` / `:core:processResources` / `:core:jar` / `:forge-compat:compileJava` / `:forge-compat:processResources` / `:forge-compat:jar` / `:forge-compat:reobfJar` 全部成功）
- 警告：保留原有 `CgcmGunLibForge.java` 中 `FMLJavaModLoadingContext.get()` 弃用警告；`GunAttributes` 的 `Attribute#setSyncable`（1.20.1 原版方法）与 `GunEffects` 的字符串 UUID `AttributeModifier` 构造器产生弃用提示（`git` 行将 LF 转为 CRLF 的提示）
- 新代码注解：F02 新增 `@PureAiGenerated` 65 处、`@NeedHumanReview` 65 处；F07 新增各 7 处（构造方法因注解 `@Target` 不包含 `ElementType.CONSTRUCTOR` 未标注）；均满足 `@NeedHumanReview` 紧邻 `@PureAiGenerated` 上方
- **未进行运行时 / 游戏内验证**：属性注册与同步、Forge 事件触发、`GunItemMixin` / `DefaultGunActionMixin` 注入点、配置加载、Crossfire 效果生命周期与网络同步均需按 [TESTING.md](../../TESTING.md) 实测确认

## 测试状态

- 尚未启动游戏、未创建测试服务器或安装测试枪包；F02 / F07 待测项见 [TESTING.md](../../TESTING.md)「当前测试」小节；既有堆积测试保持不变。
