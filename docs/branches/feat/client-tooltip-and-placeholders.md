# feature/client-tooltip-and-placeholders

- 范围：TODO「客户端界面与显示」F22 客户端 Tooltip 扩展、F23 PAPI / Textshow 占位符
- 基线：CGC `core1.20.1`（提交 `b372baf`，已含 PR #3 / F19 合并结果），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/4（待审查）
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F22 / F23 小节
- Wiki：已同步至 `D:\Github\CGC-Mixin-GunLib.wiki`（提交 `b77b2c3 docs: document client tooltip and placeholders`，已推送），新增页面 `Client-tooltip-and-placeholders.md`

## 功能提交

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F22 客户端 Tooltip 扩展 | ✅ 已完成（部分项延后） | `34e7bf5 feat: implement F22 client tooltip extension` | 见下方「F22 实现说明」 |
| F23 PAPI / Textshow 占位符 | ✅ 已完成（部分项延后） | `2d0992d feat: implement F23 PAPI-style placeholders` | 见下方「F23 实现说明」 |

## F22 实现说明

- 数据：新增 `core/api/extension/DescriptionalAffixData`，在 `GunsmithLibSharedDataExtension` 解析 `descriptional_affixes` 的 `before` / `after` / `replace` 字符串数组；缺少字段为可选，非法类型在资源加载阶段抛错并定位到显示扩展。
- Shift 展开枪械 Tooltip：
  - `client/feature/tooltip/ExpandableGunTooltip` 定义默认最多 3 行（`DEFAULT_MAX_LINES = 3`）；超过 3 行且未按住 Shift 时保留前 3 行并追加 `gunsmithlib.message.press_sheft_to_expand_tooltip` 提示（LIGHT_PURPLE），按住 Shift 显示全部行。
  - `client/mixin/GunDescriptionPartMixin` 在 CGC `GunDescriptionPart.build` 的 TAIL 修改 `context.view.desc` 并按新行宽调用 `context.widenMaxWidth`，复用 CGC 原本的换行和宽度计算。
- Tooltip 事件 API（`client/api/tooltip`）：
  - `GunTooltipContext` 包装 `ClientGunTooltip` 与可选 `GunInfo`。
  - `GunTooltipEvent` 继承 CGC `CustomEvent`，含 `Initialize`、`ComputeSize`、`ComputeWidth`（`pumpWidth` / `setWidth`）、`ComputeHeight`（`pumpHeight` / `setHeight`）；按运行时事件精确类通过 CGC `EventPoster` 分发，监听需注册到具体子类。
  - `RenderGunTooltipTextEvent` 提供 `RenderContext`（`Font` / `x` / `MutableInt y0` / `Matrix4f` / `MultiBufferSource.BufferSource`）、`enqueue(RenderFunc)` 与 `pumpHeight(int)`，覆盖以下阶段：`BeforeDescription`（DESCRIPTION 前）、`AfterDescription`（STATE_INFO 前）、`AfterAmmoInfo`（BASE_INFO 前）、`AfterBaseInfo`（ENCHANTMENT_INFO 前）、`AfterExtraDamageInfo`（GUIDE_TIP 前）、`AfterUpgradeTip`（DETAIL_INFO 前）、`AfterPackInfo`（全部部件后，不可取消）。
  - `client/mixin/ClientGunTooltipMixin` 构造 TAIL 触发 `Initialize`；`getWidth` / `getHeight` RETURN 触发尺寸事件；`renderText` / `renderImage` 用 `@Redirect` 拦截 CGC `GunTooltipPart.renderText` / `renderImage` / `measureHeight`，按 `GunTooltipMask` 部件映射阶段事件，在部件前执行额外渲染并按 `enqueue` 返回值累加高度；取消阶段会跳过对应部件的文本、图片与高度。
  - `client/feature/tooltip/TooltipEventHooks` 负责事件构造、分发、阶段映射与 `RenderContext` 装配（`context.textFont` 等字段缺失时回退 `Minecraft.font`、`new Matrix4f()`、`renderBuffers().bufferSource()`）。
- 弹药 Tooltip 换行修复：`client/feature/tooltip/AmmoTooltipNewLineFix` 监听 CGC `EventType.ITEM_TOOLTIP_EVENT`，对弹药物品的 `MutableComponent` + `TranslatableContents` 读取 `I18n.get(key)`，含 `\n` 时按行拆为多个 `Component.literal(line).withStyle(component.getStyle())`。
- 描述性词缀：`client/feature/tooltip/DescriptionalGunAffix` 监听 `ComputeWidth` / `ComputeHeight` 与 `RenderGunTooltipTextEvent.AfterBaseInfo`。
  - 配置了 `descriptional_affixes` 时按 `before` → `replace`（未配置 `replace` 时改用内置词缀）→ `after` 顺序收集本地化键；本地化文本以 `§|` 开头时不重复加 `gunsmithlib.affix.prefix` 前缀。
  - 内置词缀基于 CGC `GunData` 与扩展原始 JSON 自动判断：爆炸（`ExplosionData.enableExplode`）、可编程爆炸（爆炸 + `proximity_fuse_distance > 0` / `airburst_rangefinder_max_distance` / `airburst_distances`）、破片 / 集群炸弹（`gun_explosive.fragments`，`config_id` 指向爆炸枪械时为集群）、异常状态（枪械或弹药扩展 `potion_effects[].effect_id` 为 HARMFUL `MobEffect`）、辅助瞄准 / 导弹（`fire_control.angular_range > 0`，小于 12 为 `aim_assist`，否则 `fire_control`）、可充电（`battery` / `battery_v2` 扩展或当前开火模式存在 `_ChargingData`）、高温（`GunData` 有热量数据且显示扩展未设置 `hide_heat_bar_overlay=true`）、盾牌（枪械扩展 `shield.block_vanilla_damage_angle` / `block_bullet_damage_angle > 0`）、Arcana 安装提示（配置 `hint_arcana_installation` 开启、未加载 `taczexpands`、`arcana_extras.ammo_types` 非空）。
  - 本地化键新增于 `assets/gunsmithlib/lang/zh_cn.json` / `en_us.json`，保留上游拼写 `explosive_prgrammable` 与 `press_sheft_to_expand_tooltip`。
- 配置：`client/config/GunLibClientConfig` 通过 CGC `IModConfigSpecBuilder` 注册 `hint_arcana_installation`（默认 `true`）；`forgeclient/ForgeClientConfigRegistration` 在模组构造阶段（CONFIG_LOAD 之前）直接实例化 CGC `ForgeModConfigSpecBuilder` 并调用 `buildAndRegister(ModConfigType.CLIENT)`，避免在 Forge 并行构造阶段读取 CGC 静态字段；由 `CgcmGunLibForgeClient.init()` 调用。
- 客户端入口：`client/feature/GunLibClientFeatures` 统一注册 Tooltip / 占位符处理器；`forge/ForgeClientFeatureRegistration` 监听 `FMLClientSetupEvent` 并通过内部类延迟加载客户端入口；`CgcmGunLibForge` 注册该事件监听。`cgcmgunlibclient.mixins.json` 添加 `ClientGunTooltipMixin` 与 `GunDescriptionPartMixin`。

### F22 延迟 / 限制

- **Tooltip 数值修正未实现**：上游的显示伤害 / 穿甲率 / 爆头倍率属性修正依赖 F02 属性系统，显示弹药量脚本属性依赖 F27 脚本显示属性；CGC `GunBaseInfoPart` 当前没有对应实现，CGC 也没有公开的 Tooltip 数值替换 API，因此本分支只提供事件 API 供后续功能 / 扩展实现。后续接入 F02 / F27 或 CGC 提供对应 API 时再补充。
- **每次渲染前刷新文本未实现**：CGC `ClientGunTooltip.Context` 在构造时构建一次视图；原版 Tooltip 列表通常按帧重新构造，因此常规打开 Tooltip 时仍会刷新。本分支未额外 Mixin 每次 `renderText` 前重建 `Context`。
- 内置词缀只反映数据存在性：F06（药水云）、F09 / F10（能量武器）、F11（枪盾）、F12（火控）、F13（爆炸扩展）玩法系统尚未实现，词缀判断不代表拥有完整玩法行为；枪盾检测仅读取枪械扩展，未合并配件扩展；旧 TaCZ 外部 Fire Control Extension 格式未检测。
- Arcana 安装提示仅依据扩展原始 JSON `arcana_extras.ammo_types` 与 `taczexpands` 模组加载状态，未调用 TaCZ Arcana 的 `ArcanaExtras` API（CGC 无此数据）。
- 阶段事件映射基于 CGC `GunTooltipMask` 顺序；CGC 后续若调整 Tooltip 渲染循环或字段签名，`ClientGunTooltipMixin` / `GunDescriptionPartMixin` 需要同步更新。
- 取消阶段会同时隐藏对应部件图片（借用 `renderImage` 的 `hiddenMasks` 状态）；取消 `AfterDescription` 等阶段等价于隐藏映射到的下一个 CGC 部件，而非仅取消该阶段新增文本。

## F23 实现说明

- 占位符 API 与注册：
  - `client/api/papi/Papi` 为 `Function<ItemStack, String>` 形状的上游兼容接口。
  - `client/feature/papi/ClientPlaceholders` 通过 CGC `IPlaceholderManager.register(IPlaceholderParser)` 注册 14 个占位符，每个同时注册 `gunsmithlib:<name>` 与裸键 `<name>` 两个 `IPlaceholderParser` 别名（可用 CGC 文本 `%gunsmithlib:<name>%` 或 `%<name>%`）：`rangefinder_result`、`airburst_distance`、`ammo_stock`、`player_pos`、`target_pos`、`heat_percent`、`block_light`、`sky_light`、`realtime_light`、`theoretical_light`、`realtime_sky_light`、`target_name`、`target_size`、`charge_progress`。
  - 语义：
    - `rangefinder_result`：估算最大射程 =（`ShooterGunModifierCache` 的 `IBulletSpeedModifier` 子弹速度，缺失时回退 `GunData` 子弹速度）× `SyncConfig.getProjectileSpeedMultiplier()` × `_BulletData.getLifetimeSeconds()`；沿视线调用 `TargetRaycast.clip`，结果 `%.2f`，未命中返回估算射程；按 `gameTime + partialTick` 缓存，无玩家 / 非枪械返回 `0`。
    - `airburst_distance`：只读读取枪械扩展 `gun_explosive` 原始 JSON；优先若 `airburst_rangefinder_max_distance > 0` 且 NBT `gunsmithlib:airburst_rangefinder_stored_distance > 0` 则用存储距离，否则按 NBT `gunsmithlib:airburst_index` 从 `airburst_distances` 取挡位；`%.1f`，无数据返回 `0.0`。
    - `ammo_stock`：客户端 tick 缓存主手枪械备用弹药；`useDummyAmmo` 时取 `getDummyAmmoCount`，否则取 `getInventoryAmmoCount(player, gun)`；未持枪归零。
    - `player_pos` / `target_pos`：`%.1f, %.1f, %.1f`（`Locale.ROOT`），无目标返回 `-`。
    - `target_name` / `target_size`：读取 `PapiTargetCache` 的 `EntityHitResult`；名称用 `ChatFormatting.stripFormatting(getDisplayName().getString())`，大小为 `entity.getBoundingBox().getSize()`（`%.1f`）；无实体目标返回 `-`。
    - `heat_percent`：要求 `IGun.hasHeat(stack)` 且 `_HeatData` 非空、`maxHeat > 0`；返回 `floor(cur / max * 100 + 1e-7)` 并 clamp 到 `0..100`。
    - `charge_progress`：按当前开火模式取 `GunData.getChargingData()` 的 `_ChargingData`，`maxCharge != 0` 时读取 `ILocalShooterGetter.fromLocalPlayer(player).cgc$getChargeProgress()`，返回 `round(abs(progress / maxCharge) * 100)` 并 clamp 到 `0..100`；缺数据 / 无玩家返回 `-`。
    - 5 个光照占位符：`LightSampler` 取玩家身体位置 `player.getPosition(partial)` 与头部探测 `player.getLightProbePosition(partial)` 两点光照较大值；THEORETICAL=`getRawBrightness(pos, 0)`，BLOCK=`getBrightness(BLOCK, pos)`，SKY=`getBrightness(SKY, pos)`，REALTIME=`getMaxLocalRawBrightness(pos)`，REALTIME_SKY=`max(0, getBrightness(SKY,pos) - getSkyDarken())`；未加载区块按 `0`，无玩家返回 `-`。
    - 无数据的占位符返回 `-`，与上游 `Papi.FALLBACK_TEXT` 一致（`rangefinder_result` / `airburst_distance` 使用上游特殊默认值 `0` / `0.0`）。
- 客户端目标缓存：`client/feature/papi/PapiTargetCache` 监听 CGC `EventType.PREPARE_CLIENT_TICK_EVENT`（对应 Forge `ClientTickEvent` START 阶段），主手持有枪械时用 `TargetRaycast` 从眼位沿视线以 `papi_rangefinding_distance` 为最大距离做射线检测，缓存最近命中（MISS 不缓存），同时刷新 `level.updateSkyBrightness()` 并更新 `ammo_stock` 缓存；未持枪 / 无玩家时清空目标与备弹缓存。
- 射线检测：`client/feature/papi/TargetRaycast` 使用原版 `ClipContext(COLLIDER, NONE)` 检测方块，实体检测复用 CGC `RayTraceUtils.EntityTrace.rayTraceEntities`（过滤 shooter / 载具 / 非存活 / 不可拾取 / 旁观者，按距离排序，实体与方块按上游 `blockDistanceSqr + 0.125` 容忍度比较），命中结果记录 `HitResult` 与距离。
- 配置：`GunLibClientConfig` 新增 `papi_rangefinding_distance`（默认 `128.0`，范围 `0.0`–`1024.0`，由 CGC 构建器注册），`PapiTargetCache` 读取该值，`0` 时禁用目标缓存（`target_*` 返回 `-`）。
- 平台 API 新增（供跨版本迁移评估）：
  - Forge：`FMLClientSetupEvent`（F22 入口）；CGC `ForgeModConfigSpecBuilder` 直接实例化 + `IModConfigSpecBuilder.buildAndRegister(ModConfigType.CLIENT)`（内部 `ModLoadingContext.registerConfig`）。
  - CGC：`PlaceholderManager` / `IPlaceholderParser` / `CustomGun.getPlaceholderManager()`；`EventType.PREPARE_CLIENT_TICK_EVENT`、`EventType.ITEM_TOOLTIP_EVENT`、`EventPoster.getEventDispatcher` / `CustomEvent`；`ClientGunTooltip`、`GunTooltipMask`、`GunTooltipPart`、`GunDescriptionPart`（Mixin）；`IGun.hasHeat/getHeatCount/useDummyAmmo/getDummyAmmoCount/getInventoryAmmoCount`、`_HeatData.getMaxHeat`、`_ChargingData.getMaxCharge`、`ILocalShooterGetter.fromLocalPlayer().cgc$getChargeProgress()`、`ILivingShooterGetter.cgc$fromLivingEntity().cgc$getGunModifierCache()`、`IBulletSpeedModifier.getValue(cache, AttachmentModifierType.BULLET_SPEED)`、`SyncConfig.getProjectileSpeedMultiplier()`、`RayTraceUtils.EntityTrace.rayTraceEntities`、`Gunsmith.getGunInfo`、`ResourceApi` / `GunsmithLibExtensions`。
  - 原版：`Minecraft.getFrameTime()`、`Screen.hasShiftDown()`、`Font.drawInBatch`、`Component` / `TranslatableContents` / `I18n.get`、`ClipContext`、`HitResult` / `EntityHitResult` / `BlockHitResult`、`Entity.getEyePosition/getViewVector/getLookAngle/getBoundingBox/getPosition(float)/getLightProbePosition(float)`、`Level.isLoaded/getRawBrightness/getBrightness/getMaxLocalRawBrightness/getSkyDarken/updateSkyBrightness`、`ChatFormatting.stripFormatting`。
  - core 模块未新增 Forge / NeoForge import（平台接线位于 `forge-compat/.../forge` 与 `forgeclient`）；未新增第三方依赖。

### F23 延迟 / 限制

- **Textshow 原生接入不适用 / 未实现**：CGC 没有 TaCZ `PapiManager`，占位符只接入 CGC `PlaceholderManager`（当前由 CGC `TextRender` 等 CGC 文本渲染路径调用）；依赖 TaCZ `PapiManager` 的 Textshow 原生入口无法自动工作。后续若 CGC 提供占位符查询 API，可再提供兼容入口。
- `airburst_distance` 为只读实现：仅读取扩展原始 JSON 与上游 NBT 键，未实现 F13 的空爆距离选择 / 弹道计算机 UI 与网络同步；若 F13 后续改用 CGC 自定义数据存储，需要同步调整读取来源。
- `ammo_stock` 不复用 CGC HUD 缓存（CGC 没有与 TaCZ `GunHudOverlay` 等价的公开缓存）：改为客户端 tick 在主手枪械上按 `IGun` 供弹语义计算；主手不是枪械时 `ammo_stock` 为 `0`（即使物品栏中存在枪械）。
- `rangefinder_result` 射程估算使用 CGC 子弹速度修饰与 `SyncConfig` 全局倍率，未考虑穿透、下坠等弹道细节（与上游「不考虑穿透」一致）；未实现 F14 的测距仪标记实体 / 弹道计算机。
- `target_size` 使用原版 `AABB.getSize()`（等价上游 `referential_size`）；不同实体碰撞箱与视觉模型大小可能不同。
- 与上游行为修正：`heat_percent` 补乘 100（上游漏乘导致 0–1）；`charge_progress` 补乘 100 并 clamp 0–100（上游漏乘）；目标缓存未持枪 / 无命中时主动清空（上游未持枪时保持旧缓存）；`ClientPlaceholders` 使用 `Locale.ROOT` 格式化避免本地化小数点差异。
- 客户端每 tick 射线检测和 `updateSkyBrightness` 在 `PREPARE_CLIENT_TICK_EVENT` 中同步执行；最大范围配置为 0 时仍会更新天空亮度与备弹缓存，但不做射线检测。
- 目标射线实体过滤排除 shooter / 载具 / 非存活 / 不可拾取 / 旁观者，方块检测使用 `ClipContext.Block.COLLIDER`、`Fluid.NONE`；与 CGC 子弹自身射线规则（F16 `raytrace_control`）不联动，测距占位符按视觉射线工作。

## 构建验证

- 命令：`cd D:/Github/CGC-Mixin-GunLib && JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
- 结果：**BUILD SUCCESSFUL**（`:core:compileJava` / `:core:jar` / `:forge-compat:compileJava` / `:forge-compat:jar` / `:forge-compat:reobfJar` 全部成功；仅保留原有 `FMLJavaModLoadingContext.get()` 弃用警告）。
- 新代码注解：F22 新增 `@PureAiGenerated` 127 处、`@NeedHumanReview` 127 处；F23 新增各 46 处；均满足 `@NeedHumanReview` 紧邻 `@PureAiGenerated` 上方（构造方法因注解 `@Target` 不包含 `ElementType.CONSTRUCTOR` 未标注）。
- **未进行运行时 / 游戏内验证**：Mixin 注入点（CGC `ClientGunTooltip` / `GunDescriptionPart` 方法签名与字节码调用点）、Forge 配置注册时机、客户端射线缓存与占位符解析均需按 [TESTING.md](../../TESTING.md) 实测确认。

## 测试状态

- 尚未启动游戏、未创建测试服务器或安装测试枪包；F22 / F23 待测项见 [TESTING.md](../../TESTING.md)「当前测试」小节。
- 原有 F19 屏幕震动未验证项已移至 [TESTING.md](../../TESTING.md)「堆积测试」。
