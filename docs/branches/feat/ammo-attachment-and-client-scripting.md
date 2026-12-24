# feature/ammo-attachment-and-client-scripting

- 范围：TODO「脚本系统」F26 弹药与配件逻辑脚本、F27 客户端动画脚本与 HUD 绘制 API
- 基线：CGC `core1.20.1` 合并提交 `efaf76f`（F24/F25 脚本分支），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`5edc5cf feat: implement F26 ammo and attachment logic scripting`、`1406fcf feat: implement F27 client animation scripting and HUD API`
- 文档 / 测试 / Wiki：本分支后续 docs commit（本文件所在提交）更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 同步更新 `GunsmithLib-extension.md`（wiki 版本 `.17` → `.18`，无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/15（待审查）
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未准备带脚本的测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F26 / F27 小节

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| 扩展 `script` / `script_param` 解析与烘焙 | ✅ 已完成（未运行时验证） | `5edc5cf` | `GunsmithLibSharedDataExtension` 解析 `gunsmithlib_extension.script` 与 `script_param`，`ScriptBakery` 经 CGC `ResourceApi.getDataScript` 取脚本表并经 `Suppliers.memoize` 延迟缓存；参数 Map 烘焙为 `LuaTable`；提供 `forGun` / `forAmmo` / `forAttachment` |
| 弹药脚本（`AmmoScripting`） | ✅ 已完成（未运行时验证） | `5edc5cf` | 属性修改调用 `gunsmithlib_ammo_modify_property`（上游 `gunsmithlib_ammo_<method>`）；命中事件监听 `ProjectileHitEntityEvent`（Pre，LOWEST）、`ProjectileHitEntityFinishEvent` / `ProjectileKillEntityEvent`（Post）；复用 `AmmoHitEntityEventLua` 并写回 `baseDamage` / `headshotMultiplier` / `isHeadshot` |
| 配件脚本（`AttachmentScripting`） | ✅ 已完成（未运行时验证） | `5edc5cf` | 固定顺序 `MAGAZINE`（EXTENDED_MAG）→ `MUZZLE` → `LASER` → `GRIP` → `SCOPE` → `STOCK` → 其余模组槽位；枪械属性主方法 `gunsmithlib_attachment_modify_property`，兼容回退 `gunsmithlib_modify_attachment_property`；配件自身属性调用 `gunsmithlib_modify_attachment_property` |
| 弹药 / 配件属性接入 CGC | ✅ 已完成（部分复杂修饰器未接入） | `5edc5cf` | 监听 `ShooterGunModifierCacheEvent` 修改缓存标量（ADS / BULLET_SPEED / FIRE_ASPECT / RPM / EFFECTIVE_RANGE / WEIGHT / 4 类 INACCURACY）；`GunScriptManager#evalByScript` RETURN 混入在枪械脚本后继续修改运行时标量（ARMOR_IGNORE_PERCENT / HEADSHOT_MULTIPLIER / PIERCE_COUNT / KNOCKBACK_STRENGTH）；`ScriptPropertyModification` 串联弹药 → 枪械 → 配件 |
| 脚本 API v2 弹药 / 配件内容补全 | ✅ 已完成（未运行时验证） | `5edc5cf` | `AmmoScriptingAPI` / `AttachmentScriptingAPI` 空射手保护、`get_ammo_info` / `get_attachment_info`、`synced_data()` 客户端只读 / 服务端可写并广播刷新、`damage_attachment(amount)` 接入 F04 `DurabilitySystem`；逻辑脚本 `damage_weapon` / `damage_attachment` 接入 F04 |
| 客户端动画脚本扩展 | ✅ 已完成（未运行时验证） | `1406fcf` | `GunsmithLibAnimationScriptExtension` 实现 `previous_gun_id` / `previous_ammo_amount` / `previous_has_bullet_in_barrel` / `previous_total_ammo_amount`（`ClientGunScriptingState`）、`gui_graphics()`、`gui_graphics_in_world(...)`、`world_pos_to_screen_pos(...)`、`get_camera_fov()` / `get_camera_v_fov()` / `get_camera_h_fov()`，`translate` 无参走 `Language#getOrDefault` |
| HUD 绘制钩子 | ✅ 已完成（未运行时验证） | `1406fcf` | `RenderHudHook` 在 CGC `RENDER_GUI_EVENT`（HUD 后）调用 `gunsmithlib_render_hud(context, gui)`，在 `RENDER_LEVEL_STAGE_EVENT` 的 `AFTER_LEVEL`（世界后、手部前）以临时 GUI 正交投影与关闭深度测试调用 `gunsmithlib_render_hud_before_hand(context, gui)`，结束后恢复投影 / 排序 / 模型视图栈 / 深度测试与着色器颜色；仅主手带脚本枪械触发 |
| `GuiGraphicsAPI` / `InWorldGuiGraphics` | ✅ 已完成（未运行时验证） | `1406fcf` | 新增 `GuiGraphicsAPI` 接口、`InWorldGuiGraphics` 接口、`AbstractGuiGraphicsAPIImpl`、`GuiGraphicsAPIImpl`、`InWorldGuiGraphicsImpl`（世界锚定、距离 / FOV 缩放、裁剪与变换栈、`visible()`）；`GuiGraphicsAccessor` 暴露 `GuiGraphics#innerBlit`；复用 F25 `TextStyleBuilder` |
| 显示属性脚本修改 | ✅ 已完成（未运行时验证） | `1406fcf` | `GunDisplayProperties`、`MaybeInanimatable`、`ModifyDisplayPropertyHook`、`GunBarCache`；`gunsmithlib_displayed_ammo_amount` 接入 CGC HUD（`_GunHudBuilder`）与 Tooltip（`GunStateInfoPart`）；`gunsmithlib_durability_bar_length` / `gunsmithlib_durability_bar_color` 通过客户端 `ItemStackDisplayPropertyMixin` 接入 F04 耐久条；仅客户端 Mixin，服务端不执行脚本 |
| 状态机脚本表与不可动画上下文 | ✅ 已完成（未运行时验证） | `1406fcf` | `EnhancedLuaStateMachine`、`LuaAnimStateMachineMixin`、`LuaAnimStateMachineBuilderMixin` 捕获并附加脚本表；`InanimatableContext`、`ClientGunScriptingAPI`、`AnimScriptReady`、`AnimStateContextInanimatableMixin` 为无状态机上下文提供显示属性脚本调用并禁止动画方法（抛 `UnsupportedOperationException`） |
| 世界投影与 FOV | ✅ 已完成（未运行时验证） | `1406fcf` | `WorldToScreenProjection` 在 `AFTER_ENTITIES` 用 `RenderSystem.getProjectionMatrix() * event.getModelViewMatrix()` 缓存视图投影矩阵与相机位置，提供 `worldToScreen` / `screenPixelsPerBlock`；`GameRendererFovClientMixin` 在 `getFov(..., useFovSetting=true)` RETURN 捕获世界 FOV |
| F24 状态机输入常量 | ✅ 已导出（部分未驱动） | `1406fcf` | `GUNSMITHLIB_INPUT_*` 常量已在 F24 注入客户端 / 逻辑脚本；F27 复核未新增映射；F08 变体 / 部位切换与旧版充能触发未接入 CGC 状态机 |

## 改动文件

### F26（`5edc5cf`）

- 新增（core 脚本）：`core/scripting/ScriptBakery.java`、`core/scripting/ScriptGunModifierHook.java`、`core/scripting/ammo/AmmoScripting.java`、`core/scripting/attachment/AttachmentScripting.java`
- 新增（core Mixin）：`core/mixin/GunScriptManagerScriptingMixin.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`、`core/api/scripting/content/AmmoScriptingAPI.java`、`core/api/scripting/content/AttachmentScriptingAPI.java`、`core/scripting/GunsmithLibLogicScriptExtension.java`、`core/scripting/ScriptLuaUtil.java`、`core/scripting/ScriptPropertyModification.java`、`core/src/main/resources/cgcmgunlib.mixins.json`
- 修改（forge-compat）：`forge/ForgeScriptRegistration.java`（FMLCommonSetup 注册 `AmmoScripting`、`ScriptGunModifierHook`）

### F27（`1406fcf`）

- 新增（client API）：`client/api/scripting/GunDisplayProperties.java`、`MaybeInanimatable.java`、`content/GuiGraphicsAPI.java`、`content/InWorldGuiGraphics.java`
- 新增（client 内部 / 脚本实现）：`client/internal/EnhancedLuaStateMachine.java`、`InanimatableContext.java`、`ClientGunScriptingState.java`、`client/scripting/ClientGunScriptingAPI.java`、`AnimScriptReady.java`、`WorldToScreenProjection.java`、`client/scripting/content/AbstractGuiGraphicsAPIImpl.java`、`GuiGraphicsAPIImpl.java`、`InWorldGuiGraphicsImpl.java`、`client/scripting/hooks/GunBarCache.java`、`ModifyDisplayPropertyHook.java`、`RenderHudHook.java`
- 新增（client 特性入口）：`client/feature/scripting/ClientScriptingFeature.java`
- 新增（client Mixin）：`client/mixin/LuaAnimStateMachineMixin.java`、`LuaAnimStateMachineBuilderMixin.java`、`AnimStateContextInanimatableMixin.java`、`GuiGraphicsAccessor.java`、`GameRendererFovClientMixin.java`、`ItemStackDisplayPropertyMixin.java`、`GunHudAmmoDisplayMixin.java`、`GunTooltipAmmoDisplayMixin.java`
- 修改（client）：`client/scripting/GunsmithLibAnimationScriptExtension.java`、`client/feature/GunLibClientFeatures.java`、`core/src/main/resources/cgcmgunlibclient.mixins.json`

## 实现方式

- F26 数据脚本：`ScriptBakery.bake` 读取 `ResourceApi.getDataScript`（CGC 服务端数据脚本管理器）；客户端无数据脚本时返回空，因此客户端不执行逻辑脚本。`GunsmithLibSharedDataExtension` 在构造时解析 `script`（严格资源位置）与 `script_param`（必须为 JSON 对象，数值转 `Double`，支持嵌套 List / Map），以 `Suppliers.memoize` 缓存烘焙结果；`getScriptParams()` 在未配置时返回空表。
- F26 属性链路：`AmmoScripting.modifyProperty` 从枪械数据 `ammoLocation` 解析弹药，调用 `gunsmithlib_ammo_<method>`；`AttachmentScripting.modifyGunProperty` 按固定槽位顺序遍历已安装配件，以 `AttachmentScriptingAPI` 调用主方法并回退旧方法名，脚本异常记录日志并保留当前链值。缓存事件 `ShooterGunModifierCacheEvent` 在服务端修改标量修饰器；`GunScriptManagerScriptingMixin` 在 `evalByScript` 返回后修改运行时标量；两组属性不重叠，并以 `ThreadLocal` 防重入。`ScriptPropertyModification` 爆炸 / 能量扩展属性改为按弹药 → 枪械 → 配件顺序串联，并保持无修改时返回 null / 原值的语义。
- F26 事件：`AmmoScripting` 按 CGC 精确事件类分发分别注册 `ProjectileHitEntityEvent` / `ProjectileHitEntityFinishEvent` / `ProjectileKillEntityEvent`；命中前调用 `gunsmithlib_ammo_pre_hit_entity` 并写回 CGC `context`，命中完成 / 击杀调用 `gunsmithlib_ammo_post_hit_entity`；客户端事件由 logical side 与 level 侧判断跳过。`AmmoScriptingAPI` / `AttachmentScriptingAPI` 的 `shooter_states()` 空射手返回 null；`damage_attachment` / 逻辑脚本 `damage_weapon` / `damage_attachment` 走 F04 `DurabilitySystem` 并仅服务端执行。
- F27 状态机脚本：`LuaAnimStateMachineBuilderMixin` 捕获 `setLuaScripts` 的表并在 `build()` RETURN 附加到实现 `EnhancedLuaStateMachine` 的 `LuaAnimStateMachine`（`LuaAnimStateMachineMixin`）；`AnimScriptReady` 从 `ClientResourceApi.getGunDisplayInstance(stack)` 的动画状态机取脚本与已有上下文，否则创建 `ClientGunScriptingAPI`（`InanimatableContext`）；`AnimStateContextInanimatableMixin` 在 `checkStateMachine` HEAD 拦截不可动画上下文。`ClientGunScriptingState` 跟踪客户端主手同一 ItemStack 的 gun id 变化作为 `previous_*` 兜底，并提供显式 setter 供未来 F08 使用。
- F27 渲染钩子：`ClientScriptingFeature` 注册 `CLIENT_TICK_EVENT`、`RENDER_GUI_EVENT`、`RENDER_LEVEL_STAGE_EVENT`。`RENDER_GUI_EVENT` 调 `RenderHudHook.onRenderHud`；`RENDER_LEVEL_STAGE_EVENT` 的 `AFTER_ENTITIES` 缓存世界视图投影，`AFTER_LEVEL` 在未按 F1 时调 `renderBeforeHand`，通过 `withHudMode` 临时设置与 HUD 一致的正交投影、单位模型视图与关闭深度测试，执行 `gunsmithlib_render_hud_before_hand` 后恢复原投影 / `VertexSorting` / 模型视图栈 / 深度测试与着色器颜色。两个钩子均以 `GuiGraphicsAPIImpl` 封装 GUI，仅主手脚本枪械触发。
- F27 GUI：`GuiGraphicsAPIImpl` / `InWorldGuiGraphicsImpl` 从 GunsmithLib 7.3.0 移植并适配 CGC 1.20.1 `GuiGraphics` 与 `GuiGraphicsAccessor#invokeInnerBlit`；`InWorldGuiGraphicsImpl.at` 通过 `WorldToScreenProjection` 和 `screenPixelsPerBlock` 计算锚点、距离/FOV 自动缩放，所有绘制在锚点变换与用户变换栈内执行并恢复 pose / scissor 状态。
- F27 显示属性：`ModifyDisplayPropertyHook` 通过 `AnimScriptReady` 调用动画脚本 `gunsmithlib_modify_display_property(context, id, original)`；`GunBarCache` 以弱键 Map 按帧（游戏时间 + partial tick）缓存耐久条长度与颜色，并用 `ThreadLocal` 计数防止 `getBarColor` 递归。`GunHudAmmoDisplayMixin` / `GunTooltipAmmoDisplayMixin` 重定向弹药量读取；`ItemStackDisplayPropertyMixin` 在 `isBarVisible` / `getBarWidth` / `getBarColor` RETURN 修改 F04 耐久条（客户端 Mixin 配置，服务端不加载）。

## 已知限制 / 待审查点

- **未做运行时验证**：全部改动仅通过 `:forge-compat:compileJava :forge-compat:reobfJar` 编译 / 重混淆验证，未启动客户端 / 服务端或创建测试枪包。需重点实测：所有新 Mixin 目标在 1.20.1 实际加载（尤其 `GunScriptManagerScriptingMixin#evalByScript` RETURN 注入、`LuaAnimStateMachineBuilderMixin` 的泛型回调与 `GunTooltipAmmoDisplayMixin` 的两处 `build` 重定向）、`ScriptBakery` 在资源重载 / 脚本缓存时机、LuaJ 对 Java 接口默认方法 / 继承方法（`get_ammo_info`、`get_attachment_info`、`get_attachment_type` 等）的反射、`synced_data` 配件广播、`damage_attachment` 与 F04 耐久扣除、`RenderHudHook` 的投影 / 深度恢复与 HUD 时序、`WorldToScreenProjection` 与开镜 FOV、`ItemStackDisplayPropertyMixin` 与原版 / F04 耐久条叠加。
- **F26 未接入的修饰器**：`DAMAGE_CALCULATION`、`BULLET_EXPLOSION`、`RECOIL_DATA`、`MELEE`、`MUZZLE`、`MAGAZINE_CATEGORY` 为复杂或非标量修饰器，未接入 legacy `modify_property` 链；目前只覆盖缓存阶段标量与运行时标量。缓存阶段属性 id 映射为 `ads` / `ammo_speed` / `fire_aspect` / `rpm` / `effective_range` / `weight_modifier` / `aim_inaccuracy` / `sneak_inaccuracy` / `prone_inaccuracy` / `other_inaccuracy`；运行时映射为 `armor_ignore` / `head_shot` / `pierce` / `knockback`。与上游 `GunProperties` 名称存在差异，后续需按枪包脚本实际约定核对。
- **F26 属性执行顺序**：CGC `GunScriptManager#evalByScript` 先执行枪械脚本，再经 RETURN 混入执行弹药 / 配件脚本，因此运行时阶段弹药脚本晚于枪械脚本；缓存阶段在 CGC 计算完配件缓存后执行。`ScriptPropertyModification`（爆炸 / 能量扩展属性）顺序为弹药 → 枪械 → 配件。若枪械脚本自身也修改同一属性，最终叠加顺序与上游 TaCZ 可能不同。
- **F26 配件方法名兼容**：上游枪械属性链方法名为 `gunsmithlib_attachment_<luaMethodName>`（`modify_property` 时即 `gunsmithlib_attachment_modify_property`），任务文档提到 `gunsmithlib_modify_attachment_property`；实现优先主方法名并回退 `gunsmithlib_modify_attachment_property`。配件自身属性方法仅提供 `AttachmentScripting.modifyAttachmentProperty` API，尚未接入 F04 `max_durability_modifiable`（上游需服务端 FakePlayer 上下文；当前 F04 耐久上限仍取配置值）。
- **F26 脚本参数与客户端**：`script_param` 经由 `CoerceJavaToLua` 烘焙顶层值，嵌套 List / Map 会成为 Java userdata（与上游同实现），脚本访问嵌套表需注意；客户端无数据脚本（`ResourceApi.getDataScript` 仅服务端），逻辑脚本在客户端直接返回原值。
- **F26 弹药解析**：弹药脚本按枪械 data 的 `ammoLocation` 解析，未覆盖单发子弹实际使用的弹药物品与枪械配置不一致的特殊情况；命中事件中枪械解析优先主手匹配 `gunLocation`，否则回退子弹缓存 `ScriptEventBridge.gunInfoFromBullet`；无射手 / 非玩家子弹可能跳过脚本。
- **F27 `previous_*`**：F08 变体切换尚未实现，`ClientGunScriptingState` 仅在客户端 tick 发现同一 `ItemStack` 的 gun id 改变时自动记录上一把枪 id / 弹匣 / 枪膛状态，并在主手切换物品栈 / 离开枪械时清空；与上游在 `triggerAnimation` 前后立即写入并清空的生命周期不同。已提供 `setPreviousGunId` / `setPreviousAmmoInfo` 供 F08 接入，真实 `gunsmithlib:variant_switched` / `current_part_switched` 触发时序待 F08 接入后复测。
- **F27 HUD / 渲染**：`gunsmithlib_render_hud_before_hand` 挂在 CGC `RENDER_LEVEL_STAGE_EVENT` 的 `AFTER_LEVEL`；1.20.1 下临时投影 / 模型视图与深度恢复基于与上游相同的 `RenderSystem` 调用，`finally` 中恢复深度测试为启用（假定原状态启用，未查询原状态）。`gunsmithlib_render_hud` / `before_hand` 传入的 `gui` 为 `GuiGraphicsAPI` 实现，`InWorldGuiGraphics` 通过 `gunsmithlib_extension():gui_graphics_in_world(...)` 获取，与上游一致。延迟渲染 / 光影 / 不同 GUI 缩放下的实际表现未验证。
- **F27 显示属性**：`ItemStackDisplayPropertyMixin` 为客户端专用，确保服务端不运行脚本，但也意味着专用服务端 / 无客户端场景不会执行显示脚本；`ModifyDisplayPropertyHook` 的脚本异常仅记录 warn 并回退原值；`GunBarCache` 以游戏时间 + partial tick 判帧，资源重载或跨维度时缓存依赖弱引用与时间戳，未实测。`MaybeInanimatable` 仅为标记注解，不可动画上下文通过 `InanimatableContext` + `AnimStateContextInanimatableMixin` 在调用动画方法时抛出 `UnsupportedOperationException`。
- **F27 状态机输入**：`GUNSMITHLIB_INPUT_*` 常量在客户端与逻辑脚本可见（F24），但 `GUNSMITHLIB_INPUT_VARIANT_SWITCHED` / `CURRENT_PART_SWITCHED` / `BEGIN_CHARGING` 的运行时触发依赖 F08 / 旧版蓄力系统，当前未自动驱动；枪盾 `SHIELD_BLOCKS_*` 仍由 F11 发送路径按需触发（需实测）。`stats` / 对象动画速度缩放（`AnimationSpeedScaler`）未移植，任务未强制要求。
- **F27 `world_pos_to_screen_pos`**：依赖 `AFTER_ENTITIES` 阶段 `RenderSystem` 投影矩阵和 CGC 事件模型视图矩阵；若光影 / 其他模组在前后修改投影矩阵，结果可能偏移，待实测。相机未渲染过一帧前返回 `null`。
- **网络与资产**：未新增网络消息 ID（现有 1100–1106 未改动）；F26 `synced_data` 继续复用 CGC 物品 NBT 同步；未新增美术 / 音频二进制资产；未新增第三方运行时依赖（客户端使用 MC / Forge 自带的 Guava `MapMaker`，LuaJ 仍为 `compileOnly` 且由 CGC jarJar 提供）。
- **core 平台边界**：core 未 import `net.minecraftforge.*` / `net.neoforged.*` / Bukkit；所有客户端类仅列入 `cgcmgunlibclient.mixins.json` 并通过 `GunLibClientFeatures.init()` 注册；F26 / F27 无平台侧新 import。待审查点：新增 `GuiGraphicsAPI` / `InWorldGuiGraphics` / `GuiGraphicsAPIImpl` / `InWorldGuiGraphicsImpl` / 8 个客户端 Mixin 与 2 个客户端脚本钩子类。

## 测试方式与验证状态

- 构建验证（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  结果：`BUILD SUCCESSFUL`（F26 / F27 代码修改后均执行成功；仅既有 `FMLJavaModLoadingContext.get()` 等 deprecation warning 与 “Some input files use or override a deprecated API”）；产物 `forge-compat/build/libs/cgcmgunlib-0.0.0-forge-1.20.1.jar`。
- 运行时验证：**未执行**；未启动客户端 / 服务端、未准备带脚本测试枪包。需按 [TESTING.md](../../TESTING.md)「当前测试」F26 / F27 小节使用 `:forge-compat:reobfJar` 产物实测。
- 游戏内测试要点：F26 需弹药索引 / 配件 / 枪械 `gunsmithlib_extension` 配置 `script` / `script_param` 及 `data/<ns>/scripts/*.lua`；F27 需客户端动画脚本 `assets/<ns>/scripts/*.lua`、`gunsmithlib_modify_display_property` 与 `gunsmithlib_render_hud*` 函数；未准备枪包时可先执行启动、资源校验、无脚本回归与专用服务端隔离测试。

## AI 标记统计

- F26 提交（`5edc5cf`）：新增 `@PureAiGenerated` 44 个、`@NeedHumanReview` 44 个（均成对、`NeedHumanReview` 紧邻 `PureAiGenerated` 上方；构造器按 `@Target` 规则不标注；修改既有方法 / 字段不新增标记）。
- F27 提交（`1406fcf`）：新增 `@PureAiGenerated` 184 个、`@NeedHumanReview` 184 个。
- 本分支合计（`efaf76f..1406fcf`）：新增 `@PureAiGenerated` 228 个、`@NeedHumanReview` 228 个。
