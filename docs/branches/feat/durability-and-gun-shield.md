# feature/durability-and-gun-shield

- 范围：TODO「玩法系统」F04 耐久度系统、F11 枪盾
- 基线：CGC `core1.20.1`（提交 `f0991ebbb`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`254094b feat: implement F04 durability system`、`79c6718 feat: implement F11 gun shield`
- 文档 / 测试 / Wiki：本分支 `docs: record F04/F11 implementation, tests and wiki` 提交更新了 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 提交 `7dbeb57 docs: document durability and gun shield extensions`（wiki 版本 `.9` → `.10`）；`Home.md` / `_Sidebar.md` 无新增页面，无需改动；分支与本地 wiki 均已推送
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F04 / F11 小节
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/7（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F04 耐久度系统 | ✅ 已完成（细节见限制） | `254094b` | 解析 `durability` 扩展，让枪械 / 配件进入原版耐久体系（可损坏、自定义耐久条颜色、修理材料、附魔 / 铁砧），射击 / 开火按 `damage_cases` 扣减枪械与已安装配件耐久，耗尽时保持 / 破坏 / 变换 |
| F11 枪盾 | ✅ 已完成（细节见限制） | `79c6718` | 解析 `shield` 扩展，按枪械与已安装配件最大角度及瞄准 / 换弹状态格挡原版与子弹伤害，播放格挡音效并触发枪械动画，兼容 `isBlocking` / `isDamageSourceBlocked`、近战击退与斧头破盾 |

## 改动文件

### F04

- 新增（core）：`core/api/extension/DurabilityData.java`、`core/feature/durability/DurabilitySystem.java`、`core/mixin/ItemDurabilityMixin.java`、`core/mixin/ItemStackDurabilityMixin.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`（`durability` 字段与 getter）、`core/src/main/resources/cgcmgunlib.mixins.json`
- 新增（forge-compat）：`forge/ForgeDurabilityRegistration.java`；修改 `forge/CgcmGunLibForge.java`

### F11

- 新增（core）：`core/api/extension/ShieldData.java`、`core/feature/shield/ShieldBehavior.java`、`core/feature/shield/ShieldBulletSystem.java`、`core/feature/shield/ShieldVanillaDamageSystem.java`、`core/mixin/LivingEntityShieldMixin.java`、`core/mixin/PlayerShieldMixin.java`、`core/network/message/S2CMessageGunAnimation.java`、`client/network/message/_S2CMessageGunAnimation.java`、`client/feature/shield/GunAnimationTriggerClient.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`（`shield` 字段与 getter）、`core/init/registry/ModSounds.java`（`SHIELD_BLOCKS_BULLET`）、`core/src/main/resources/assets/gunsmithlib/sounds.json`（引用原版 `item.shield.block` event，不新增音频文件）、`core/src/main/resources/assets/gunsmithlib/lang/en_us.json`、`zh_cn.json`、`core/src/main/resources/cgcmgunlib.mixins.json`
- 新增（forge-compat）：`forge/ForgeShieldRegistration.java`；修改 `forge/CgcmGunLibForge.java`、`forge/ForgeNetworkRegistry.java`（消息 ID `1101`）

## F04 实现说明

- 数据解析：`GunsmithLibSharedDataExtension` 新增 `durability` 对象解析为 `DurabilityData`：
  - `max_durability` 默认 `1500`，小于 `1` 或类型错误在资源加载阶段抛出；`max_durability_modifiable` 默认 `false`（仅解析保留）；`breaks_on_durability_exhausted` 默认 `false`。
  - `transform_to_on_durability_exhausted`：解析为 CGC 内容资源位置；非法资源位置记录 error 日志并置空，不阻塞加载。
  - `bar_color_at_min` / `bar_color_at_max`：接受 1（灰度）/ 3（RGB）/ 4（RGBA）个数值，夹取到 0–255；`getBarColor(float)` 按剩余耐久百分比线性插值返回 ARGB，只配置一端时返回 `null` 沿用原版颜色。
  - `damage_cases` 默认 `{"gunsmithlib:fire": 1}`，内置 case 常量 `CASE_SHOOT = "gunsmithlib:shoot"`、`CASE_FIRE = "gunsmithlib:fire"`；值要求整数，非正数不扣耐久。
  - `repair_material` 在 core 内解析为 `RepairMaterial`（物品集 + `TagKey<Item>` 集），支持 `{"item": ...}`、`{"tag": ...}`、数组嵌套与裸字符串；不引入 Forge `CraftingHelper`，自定义 ingredient 类型在资源加载阶段抛出并定位字段。
- 原版耐久体系接入（不引入平台类型）：
  - `ItemDurabilityMixin`（`@Mixin(Item.class)`）新增具体方法 `getMaxDamage(ItemStack)` 与 `isDamageable(ItemStack)` 覆写 Forge `IForgeItem` 默认实现，绕开 `Item#getMaxDamage()` 在 1.20.1 为 final 的限制；仅对 `IGun` / `IAttachment` 且存在 `durability` 数据的物品栈返回配置值，其余回退 `self.getMaxDamage()` / `self.canBeDepleted()`。
  - `canBeDepleted` HEAD 对枪械 / 配件返回 `true`；`getBarColor` HEAD 返回自定义颜色；`isValidRepairItem` HEAD 按 `repair_material` 匹配物品或标签。
  - `ItemStackDurabilityMixin`（`@Mixin(ItemStack.class)`）在 `hurt` RETURN 拦截损坏结果：先尝试变换（`transform_to_on_durability_exhausted`），变换成功返回 `false` 阻止后续 `hurtAndBreak` 销毁；`breaks_on_durability_exhausted = false` 时把 damage 夹到上限并返回 `false`；否则保持 `true` 让原版销毁物品。
  - 变换通过 CGC `GunContentType.GUN.setId` + `initDefaultFireMode`（枪械）或 `GunContentType.ATTACHMENT.setId`（配件）完成，不直接改 NBT。
- 扣耐久流程：`DurabilitySystem` 注册为 CGC 自定义事件处理器，同时监听 `ShooterFireEvent`（映射 `gunsmithlib:shoot`）与 `GunFireEvent`（映射 `gunsmithlib:fire`），仅服务端结算且要求存在生物射手：
  - 主手枪械与每个已安装配件（遍历 `AttachmentCategory`，排除 `NONE`）分别读取各自扩展的 `damage_cases` 扣减；未配置 `durability` 的部件不扣。
  - `damageGun` 调 `hurtAndBreak(amount, owner, broken -> broken.broadcastBreakEvent(MAIN_HAND))`，随后对 `ServerPlayer` 执行 `inventoryMenu.broadcastChanges()` 同步物品栏。
  - `damageAttachment` 从枪械配件槽读取物品栈，`hurtAndBreak` 后：若物品栈变空则 `removeAttachment` 并 `ShooterGunModifierManager.postChangeEvent` 刷新修饰器；否则通过 `installAttachment` 写回，校验失败时回退 `setAttachmentCustomDataTag`；若变换导致内容 ID 变化再触发一次 `postChangeEvent`；最后同步物品栏。
- 限制 / 待审查点：
  - **未做运行时验证**：`Item` 新增方法覆写 Forge 接口默认方法、`ItemStack#hurt` RETURN 注入、`hurtAndBreak` 回调与物品栏同步、附件 NBT 写回 / 替换、变换后物品 NBT 与开火模式、经验修补 / 耐久 / 铁砧行为均需按 TESTING.md 实测。
  - `max_durability_modifiable` 仅解析保存，脚本修改耐久显示属性（F27）未实现；JEI 铁砧修理配方（F30）未实现（仅接入原版铁砧 `isValidRepairItem`）。
  - 与上游一致，变换后不重置 damage 值（物品已处于 max damage，继续使用会再次触发变换 / 破坏判定）；变换仅支持枪械 → 枪械、配件 → 配件，目标类型不符时按 `breaks_on_durability_exhausted` 处理。
  - 枪械损坏走 `broadcastBreakEvent(MAIN_HAND)` 后由原版清理，没有额外处理已安装配件的掉落 / 回收；配件破损时只移除并刷新，不产生掉落物；`transform` 枪械时已安装配件数据原样保留，是否会与新枪械槽位冲突未验证。
  - 仅对 CGC `IGun` / `IAttachment` 生效；无生物射手（如发射器）或事件无射手时不扣耐久；创造模式物品是否扣耐久依赖原版 `hurtAndBreak` 语义，需实测。
  - `repair_material` 不支持 Forge 自定义 ingredient 类型（如带 NBT 的自定义材料）；遇到时资源加载报错而非静默忽略。
  - 调用 `installAttachment` 写回带耐久 / 变换的配件依赖其接受已存在槽位的替换语义，失败时回退直接写 `setAttachmentCustomDataTag`，需确认不会覆盖其它槽位或导致内容 ID 不一致。
  - 新增平台 / CGC API 用法：Mixin 注入 `Item#canBeDepleted / getBarColor / isValidRepairItem`、新增 `getMaxDamage(ItemStack) / isDamageable(ItemStack)`、`ItemStack#hurt` RETURN、`ItemStack#hurtAndBreak / shrink / setDamageValue`、`ServerPlayer#inventoryMenu.broadcastChanges`、CGC `GunContentType#setId / initDefaultFireMode`、`IGunAttachmentDataAccess#get / install / remove / setAttachmentCustomDataTag`、`ShooterGunModifierManager#postChangeEvent`、`ShooterFireEvent` / `GunFireEvent`、`TagKey<Item>` / `BuiltInRegistries.ITEM`。core 无平台 import（仅在注释字符串中提到 Forge 名称）。

## F11 实现说明

- 数据解析：`GunsmithLibSharedDataExtension` 新增 `shield` 对象解析为 `ShieldData`：
  - `block_vanilla_damage_angle` / `block_bullet_damage_angle`：默认 `0`（度），运行时转为单侧半角弧度（`deg / 2`）；`condition` 默认 `when_aiming`，仅接受 `when_aiming` / `when_not_aiming` / `always`（大小写不敏感），未知值及上游脚本条件 `custom` 在资源加载阶段抛出；`disable_shield_when_reloading` 默认 `true`；`undisableable_by_axes` 默认 `false`（`canBeDisabledByAxes()` 取反）。
  - 通过 `fromGun(GunInfo)` / `fromAttachment(AttachmentInfo)` 读取对应扩展；未配置时返回 `null`。
- 几何与状态判定（`ShieldBehavior`）：
  - 仅检查主手物品为 CGC 枪械的玩家 / 生物；先检查 `Player#getCooldowns().isOnCooldown(mainHandItem.item)`，冷却中完全不能格挡。
  - 候选为枪械本身 + 所有已安装配件（`AttachmentCategory` 排除 `NONE`），逐项检查条件：换弹中且 `disable_shield_when_reloading` 为 `true` 时停用（优先级高于 `condition`）；否则 `condition == ALWAYS || (condition == WHEN_AIMING) == isAiming`；条件通过者按对应角度字段取最大值。
  - 状态来自 CGC `ShooterProperty`：`reloadStateType.isReloading()` 与 `isAiming`。
  - 夹角判定：`offset = sourcePos - eyePosition`，长度 `<= 1e-3` 返回 `false`；`offset.dot(lookAngle) / length >= cos(angle)` 时格挡；弧度角 `<= 1e-4` 视为未配置格挡。
  - 来源位置 `getBetterSourcePosition`：优先 `DamageSource#sourcePositionRaw()`，否则取直接实体位置（`LivingEntity` 加 `0.75 × bbHeight`），无直接实体返回 `null`。
  - 格挡成功：播放 `ModSounds.SHIELD_BLOCKS_BULLET`（`sounds.json` 将 `gunsmithlib:shield_blocks_bullet` 引用为原版 `item.shield.block` event，无新增音频文件），向 `ServerPlayer` 发送 `S2CMessageGunAnimation`（消息 ID `1101`），客户端 `GunAnimationTriggerClient` 取主手枪械显示实例的动画状态机 `trigger(animationKey)`；`debugLog` 输出 `[cgcmgunlib-debug] gun shield blocked kind=... entity=...`。
- 子弹格挡（`ShieldBulletSystem`）：注册 CGC `ProjectileHitEntityEvent` 处理器，仅服务端；受击者取 `context.getVictimEntity()`，回退 `getHitResult_VictimEntity()`；命中位置取 `getEntityHitResult().hitPos()`（为空时回退子弹或受击者位置）；将命中位置与受击者视线夹角按 `block_bullet_damage_angle` 判定；成功则 `event.setCanceled(true)` 跳过 CGC 命中伤害与命中效果，并播放音效、发送 `gunsmithlib:shield_blocks_bullet` 动画。
- 原版伤害格挡（`ShieldVanillaDamageSystem`）：注册 CGC `EventType.LIVING_ATTACK_EVENT`（Forge `LivingAttackEvent` 桥接，可取消）处理器，仅服务端；用 `getBetterSourcePosition` 按 `block_vanilla_damage_angle` 判定，成功则取消事件并播放音效、发送 `gunsmithlib:shield_blocks_damage` 动画；若伤害不是 `DamageTypeTags.IS_PROJECTILE` 且直接实体为 `LivingEntity`，复刻举盾对攻击者的击退 `attacker.knockback(0.5, dx, dz)`；若受击者为 `Player`、攻击者 `canDisableShield()` 且格挡所用配置 `canBeDisabledByAxes()`，调用 `player.disableShield(true)`（`undisableable_by_axes: true` 时跳过）。
- 原版兼容 Mixin：
  - `LivingEntityShieldMixin`：`isDamageSourceBlocked` HEAD——`BYPASSES_SHIELD` 伤害类型交回原版；可用枪盾格挡返回 `true`，否则主手为 CGC 枪械时返回 `false`；`isBlocking` HEAD——以 `eyePosition + lookAngle` 作为测试来源位置，按 `block_vanilla_damage_angle` 判定返回 `true`。
  - `PlayerShieldMixin`：`@Redirect` `Player#disableShield` 中 `getUseItem()` 调用，当格挡原版伤害所用枪盾可被斧头破盾时改为返回主手武器，使破盾冷却施加到枪械而非空的 `useItem`；否则返回原 `getUseItem()`。
- 平台挂接：`ForgeShieldRegistration` 在 `FMLCommonSetupEvent` 的 `enqueueWork` 中注册 `ShieldBulletSystem` / `ShieldVanillaDamageSystem`；`ForgeNetworkRegistry` 注册 `S2CMessageGunAnimation`（ID `1101`，`SERVER_TO_CLIENT`）；`ModSounds` 注册 `SHIELD_BLOCKS_BULLET`；`en_us` / `zh_cn` 补充 `subtitle.gunsmithlib.shield_blocks_bullet`。
- 限制 / 待审查点：
  - **未做运行时验证**：两个 Mixin 注入、`@Redirect` 对 `disableShield` 的匹配与 remapping、`ProjectileHitEntityEvent` 取消后的弹丸与命中表现、`LivingAttackEvent` 取消与击退 / 破盾流程、S2C 动画触发与状态机 key、音效 event 别名均待实测。
  - `condition: "custom"` 与自定义脚本条件（F24 / F25）未实现，遇到时资源加载报错；`isAiming` 直接取 `ShooterProperty.isAiming` 布尔值，与上游 TaCZ 状态可能存在边界差异。
  - 在 `ILivingAttackEvent` 阶段直接取消伤害，Forge 原版 `ShieldBlockEvent` 不会触发（依赖该事件的其他模组不会收到举盾通知），也未走原版 `blockedByShield` / `hurtCurrentlyUsedShield` 的完整流程，而是手工复刻击退与破盾。
  - 音效在子弹格挡与原版伤害格挡均播放（上游仅子弹格挡播放 `SHIELD_BLOCKS_BULLET`），如需区分请后续拆音效事件。
  - 子弹格挡使用命中位置 `hitPos` 作为来源方向（上游使用子弹位置），子弹在视线边缘的判定可能有差异；取消 `ProjectileHitEntityEvent` 会同时跳过该次命中效果，需确认与 CGC 其他命中处理器（如爆炸 / 药水 / 伤害源）的交互顺序。
  - 主手为枪械且未触发枪盾时 `isDamageSourceBlocked` 返回 `false`，可能影响副手持普通盾牌的格挡；`isBlocking` / `isDamageSourceBlocked` 仅按主手物品判断。穿透箭（`pierce`）在角度满足时仍会被格挡（与上游注释一致）。
  - 动画 key `gunsmithlib:shield_blocks_bullet` / `gunsmithlib:shield_blocks_damage` 需枪包动画状态机自行定义；未定义时触发为 no-op，且动画消息仅发给受击者本人（`ServerPlayer`），其他玩家看不到格挡动画。
  - `PlayerShieldMixin` 仅覆盖 `disableShield` 冷却目标；若其他路径（例如模组自定义破盾）不经过 `Player#disableShield`，`undisableable_by_axes` 不会生效。
  - 新增平台 / CGC API 用法：`LivingEntity#isBlocking / isDamageSourceBlocked` HEAD、`Player#disableShield` `@Redirect` `getUseItem`、`DamageSource#sourcePositionRaw / getDirectEntity`、`LivingEntity#knockback / getEyePosition / getLookAngle`、`Player#getCooldowns / canDisableShield / disableShield`、`DamageTypeTags.BYPASSES_SHIELD / IS_PROJECTILE`、`ModSounds` 注册与 `sounds.json` 的 `"type": "event"` 别名、CGC `ProjectileHitEntityEvent` / `EventType.LIVING_ATTACK_EVENT` / `ILivingAttackEvent` / `ShooterProperty` / `SendUtils` / `ClientResourceApi#getGunDisplayInstance` 与动画状态机 `trigger`。core 无平台 import。

## 构建验证

- 命令：`cd D:/Github/CGC-Mixin-GunLib && JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
- 结果：**BUILD SUCCESSFUL**（F04 提交前与 F11 提交前分别执行，`:core:compileJava` / `:core:processResources` / `:core:jar` / `:forge-compat:compileJava` / `:forge-compat:processResources` / `:forge-compat:jar` / `:forge-compat:reobfJar` 全部成功）
- 警告：保留原有 `CgcmGunLibForge.java` 中 `FMLJavaModLoadingContext.get()` 弃用警告及既有 deprecation 提示；部分新文件 LF 提交时提示将转 CRLF；refmap 已核对 `Item#canBeDepleted / getBarColor / isValidRepairItem`、`ItemStack#hurt`、`LivingEntity#isBlocking / isDamageSourceBlocked`、`Player#disableShield / getUseItem` 等映射存在
- 新代码注解：F04 提交新增 `@PureAiGenerated` 53 处、`@NeedHumanReview` 53 处；F11 提交新增 `@PureAiGenerated` 51 处、`@NeedHumanReview` 51 处；均满足 `@NeedHumanReview` 紧邻 `@PureAiGenerated` 上方（无参构造器因注解 `@Target` 不包含 `CONSTRUCTOR` 未标注）
- **未进行运行时 / 游戏内验证**：上述 Mixin 注入点、原版耐久与铁砧 / 附魔表现、事件触发时机、附件 NBT 写回、枪盾角度 / 动画 / 音效 / 网络同步均需按 [TESTING.md](../../TESTING.md) 实测确认

## 测试状态

- 尚未启动游戏、未创建测试服务器或准备测试枪包；F04 / F11 待测项见 [TESTING.md](../../TESTING.md)「当前测试」小节；既有堆积测试保持不变。
