# feature/client-display-and-ammo-hud

- 范围：TODO「客户端显示」F20 客户端显示扩展、「客户端 HUD」F21 弹药类型 HUD 与过热视听反馈
- 基线：CGC `core1.20.1`（提交 `43bcfe5`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`b458e6d feat: implement F20 client display extension`、`6aa9a75 feat: implement F21 ammo type HUD and overheat feedback`
- 文档 / 测试 / Wiki：本分支后续 docs commit 更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md`、`docs/wiki/Client-tooltip-and-placeholders.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 同步更新同名两页（`GunsmithLib-extension.md` 版本 `.14` → `.15`，`Client-tooltip-and-placeholders.md` 版本 `.10` → `.11`；无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F20 / F21 小节
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/12（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F20 客户端显示扩展 | ✅ 已完成（细节见限制） | `b458e6d` | 解析并暴露客户端显示扩展字段 `hide_heat_bar_overlay` / `current_ammo_display_type` / `variant_name` / `variant_icon` / `unlock_transparency` / `fire_control_hud_version`；电池 HUD 以 action bar 百分比文本降级呈现；`unlock_transparency` 映射 CGC `enable_transparency`；提供显示 redirection 与显示实例模型 / 状态机覆盖 API；`hide_heat_bar_overlay` 与 `fire_control_hud_version` 仅解析保存（CGC 无对应显示物 / F12 未实现） |
| F21 弹药类型 HUD 与过热视听反馈 | ✅ 已完成（细节见限制） | `6aa9a75` | 客户端配置 `hud_ammo_type_name_option` / `hud_ammo_type_icon_option`（`DISABLE` / `ENABLE` / `STYLED`，默认 `STYLED`）；枪械 HUD 文本追加弹药类型名称，`IRenderGuiEvent` 在 action bar 左侧绘制 `×` + 槽位贴图图标；`STYLED` 图标降级为统一颜色 tint（未新增着色器资源）；枪械 data `enable_overheat_feedback` 开启后过热锁定期间客户端每 2 tick 生成 `POOF` 烟雾、服务端在过热锁定瞬间播放 `FIRE_EXTINGUISH`（音量 1、音调 0.8） |

## 改动文件

### F20（`b458e6d`）

- 新增（core API / 数据）：`core/api/extension/CurrentAmmoDisplayType.java`、`core/api/extension/GunDisplayExtensionData.java`
- 修改（core）：`core/api/extension/GunsmithLibSharedDataExtension.java`（显示扩展字段承载与 getter）、`core/api/extension/GunsmithLibExtensions.java`（`getGunDisplayExtensionData`）
- 新增（client API）：`client/api/display/EnhancedGunDisplay.java`、`EnhancedGunDisplayInstance.java`、`GunDisplayExtensionApi.java`
- 新增（client 逻辑）：`client/feature/display/GunDisplayRedirection.java`、`client/feature/display/EnergyWeaponHudClient.java`
- 修改（client）：`client/feature/energy/EnergyWeaponVisuals.java`（`isEnabledFor` 按 `current_ammo_display_type`；`getDisplayBatteryPercent`）
- 新增（client Mixin）：`client/mixin/GunDisplayMixin.java`、`GunDisplayInstanceMixin.java`、`AssetsInstanceManagerMixin.java`、`GunHudBuilderMixin.java`
- 修改（资源）：`core/src/main/resources/cgcmgunlibclient.mixins.json`

### F21（`6aa9a75`）

- 新增（client 配置）：`client/config/AmmoTypeHudMode.java`；修改 `client/config/GunLibClientConfig.java`（两个枚举配置项与 getter）
- 新增（client 逻辑）：`client/feature/display/AmmoTypeHudClient.java`、`client/feature/overheat/OverheatFeedbackClient.java`
- 修改（client 逻辑）：`client/feature/display/EnergyWeaponHudClient.java`（消息链到 `AmmoTypeHudClient.decorateMessage`）、`client/feature/GunLibClientFeatures.java`（注册 `AmmoTypeHudClient` / `OverheatFeedbackClient`）
- 新增（client Mixin）：`client/mixin/GuiOverlayMessageAccessor.java`
- 新增（core 逻辑）：`core/feature/overheat/OverheatFeedbackSystem.java`
- 修改（core 数据）：`core/api/extension/GunsmithLibSharedDataExtension.java`（`enable_overheat_feedback` 字段与 getter）、`core/api/extension/GunsmithLibExtensions.java`（`enableOverheatFeedback(GunData)`）
- 新增（core Mixin）：`core/mixin/DefaultGunFireOverheatMixin.java`
- 修改（资源）：`core/src/main/resources/cgcmgunlib.mixins.json`、`core/src/main/resources/cgcmgunlibclient.mixins.json`

## 实现方式

### F20 客户端显示扩展

- 数据解析：`GunsmithLibSharedDataExtension` 在既有 `ResourcePojoMixin` 统一解析 `gunsmithlib_extension` 时调用 `GunDisplayExtensionData.fromJson(rawJson)`；存在任一显示字段（含 `descriptional_affixes`，词缀仍由 F22 的 `DescriptionalAffixData` 解析）即创建，否则返回 `null`。类型错误按 `ExtensionJson` 严格校验并在资源加载阶段抛错；`current_ammo_display_type` 仅接受 `default` / `battery` / `counter`（忽略大小写），`variant_icon` 使用 `ResourceLocation.tryParse` 校验（保持原始值，约定包含 `textures/` 与 `.png`），`fire_control_hud_version` 默认 `2`。
- 显示字段语义：
  - `hide_heat_bar_overlay`：解析保存并通过 `GunDisplayExtensionApi.hideHeatBarOverlay` 暴露；CGC 1.20.1 没有 TaCZ `HeatBarOverlay`（`GunHeatOverlay` 为空占位），当前无视觉效果。
  - `current_ammo_display_type`：`EnergyWeaponVisuals.HUD.isEnabledFor` 分支判定——`DEFAULT` 仅能量武器（V1 / V2）显示电池 HUD，`BATTERY` 强制所有枪械显示，`COUNTER` 关闭电池 HUD。CGC 无上游电池 HUD 贴图（属 CC-BY-NC-ND 资产，未引入），`EnergyWeaponHudClient` 通过 `_GunHudBuilder#getMessage` 的 Mixin 将 CGC 原弹药计数消息替换为 `百分比%` + 备弹 + 原开火模式括号样式文本；能量武器百分比与备弹换算复用 `EnergyWeaponVisuals.HUD`，强制电池模式的普通枪械按 `(弹匣 + 枪管 + 虚拟备弹) / 总弹容量` 百分比显示。
  - `variant_name` / `variant_icon`：解析保存并通过 `GunDisplayExtensionApi` 暴露；枪械变体系统 F08 尚未实现，暂无调用方。
  - `unlock_transparency`：经 `GunDisplayMixin` 注入 `GunDisplay#getEnableTransparency` 的 RETURN，原值为 `false` 且字段为 `true` 时返回 `true`，复用 CGC 第一人称 `entityTranslucent` 行为（与上游 `unlock_transparency` 等价）。
  - `fire_control_hud_version`：解析保存并通过 `GunDisplayExtensionApi.getFireControlHudVersion` 暴露；火控 HUD（F12）尚未实现，当前无视觉效果。
- 显示实例扩展与 redirection：`EnhancedGunDisplay` / `EnhancedGunDisplayInstance` 由 `GunDisplayMixin` / `GunDisplayInstanceMixin` 实现，向 public API 暴露显示扩展。`GunDisplayRedirection` 维护「主枪械 ID → 变体枪械 ID 列表」数据，`setRedirectionData` 立即应用；对每个变体 `GunDisplayInstance` 保存主显示实例覆盖（`cgcm$acceptOverride`），`getGunModel` / `getAnimStateMachine` 在 RETURN 返回覆盖实例的值；`AssetsInstanceManagerMixin` 在 `_AssetsInstanceManager#reload` RETURN 重新挂载覆盖关系，避免客户端资源重载后丢失。供后续 F08 变体系统调用。

### F21 弹药类型 HUD

- 配置：`GunLibClientConfig` 新增 `HUD_AMMO_TYPE_NAME_OPTION` / `HUD_AMMO_TYPE_ICON_OPTION`，类型为 `AmmoTypeHudMode`（`DISABLE` / `ENABLE` / `STYLED`），默认 `STYLED`；通过 `IModConfigSpecBuilder.addConfig(String, E)` 枚举专用重载注册（Forge 实现为 `defineEnum`），避免 Forge 枚举配置回写循环。
- 名称：`AmmoTypeHudClient.decorateMessage` 从 `GunInfo` → `GunData.getAmmoLocation()` → `ResourceApi.getAmmoIndex` → `AmmoIndex.getNameLang()` 的本地化文本取弹药类型名称；CGC 枪械 HUD 是原版 action bar 文本，名称直接追加在消息后（空格分隔）。`DISABLE` 保持原消息；`ENABLE` 使用 `Component.literal(rawName)`（保留 `§` 格式与颜色）；`STYLED` 去除格式并统一为 `#D0D0D0`。无弹药索引 / 名称时不追加。F20 的电池消息与 CGC 原生消息都先由 `EnergyWeaponHudClient.modifyMessage` 生成，再统一经 `decorateMessage` 装饰，避免两个 Mixin 竞争同一注入点。
- 图标：取弹药索引对应的 `ClientAmmoIndexInstance` / `AmmoDisplay.getSlotTextureLocation()`（`NULL_LOCATION` 视为无图标）。`AmmoTypeHudClient` 注册 CGC `RENDER_GUI_EVENT`，仅当 `hud_ammo_type_icon_option != DISABLE`、当前 action bar 文本与记录的枪械 HUD 消息（含 `_GunHudState.SPECIAL_PREFIX` / `SPECIAL_SUFFIX`）一致且 `overlayMessageTime > 0` 时，在原版 action bar 文本左侧绘制 `×` 与 16×16 贴图；透明度按原版 `remaining * 255 / 20` 与文本同步淡出，`overlayMessageTime` 由 `GuiOverlayMessageAccessor`（`@Accessor`，refmap 已映射至 `f_92991_`）读取。`ENABLE` 原样显示贴图；`STYLED` 降级为 `RenderSystem.setShaderColor` 统一乘 `#D0D0D0`（未新增上游 `gunsmithlib:ammo_type` 着色器资源，也不含上游 TaCZ Presence 兼容判断）。

### F21 过热视听反馈

- 数据解析：`GunsmithLibSharedDataExtension` 解析 `enable_overheat_feedback`（boolean，默认 `false`，严格类型校验）并提供 getter；`GunsmithLibExtensions.enableOverheatFeedback(GunData)` 仅读取枪械 data，不回退弹药索引扩展。
- 客户端烟雾：`OverheatFeedbackClient` 注册 `PREPARE_CLIENT_TICK_EVENT`（等价上游 `LivingTickEvent` 的客户端逐实体判定），遍历 `ClientLevel#entitiesForRendering()` 中存活实体，主手枪械开启 `enable_overheat_feedback` 且 `hasOverheatLock` 为 true 时，按 `(level.getGameTime() + entity.hashCode()) % 2 == 0` 每 2 tick 在 `Gunsmith.getProximityMuzzlePos(living)` 生成 `ParticleTypes.POOF`，速度 `(0, 0.25, 0)`。
- 服务端音效：`DefaultGunFireOverheatMixin` 重定向 `_DefaultGunFire#doGunFire` 内 `IGun#setOverheatLock(ItemStack, boolean)` 调用（`remap = false`，注入点已按依赖 jar 字节码核对），记录调用前的锁状态并执行原调用；仅当锁由 `false` 变为 `true` 且射手非 null 时通过 `OverheatFeedbackSystem.tryPlayCooldownSound(livingShooter, gunItem)` 播放 `SoundEvents.FIRE_EXTINGUISH`（服务端 `level.playSound(null, x, eyeY, z, ..., shooter.getSoundSource(), 1.0F, 0.8F)`）。

## 已知限制 / 待审查点

- **未做运行时验证**：全部代码仅通过编译 / 重混淆构建验证，未启动游戏 / 服务端；客户端 Mixin 注入、`@Accessor`、action bar 文本与图标位置 / 淡出 / 着色、配置枚举生成与加载、过热烟雾与音效触发均需按 `TESTING.md` 实测。
- **F20 `hide_heat_bar_overlay`**：CGC 1.20.1 没有热量条 overlay，仅解析保存并暴露 getter，无视觉效果。
- **F20 `fire_control_hud_version`**：仅解析保存与暴露 getter；火控 HUD（F12）尚未实现，当前无效果。
- **F20 `variant_name` / `variant_icon`**：仅解析保存与暴露；变体系统（F08）尚未实现，无调用方。`GunDisplayRedirection` 提供覆盖 API 与刷新，但当前没有任何代码调用 `setRedirectionData`；覆盖后的模型 / 状态机复用待 F08 / 游戏内测试。
- **F20 电池 HUD 降级**：未引入上游电池 HUD 贴图，改为 action bar 百分比文本；备弹显示沿用 CGC 原规则并在能量武器上取 `getBackupAmmoDisplay`，外观与上游贴图 HUD 不同；强制 `BATTERY` 模式的普通枪械仅按弹容量占比估算百分比。`EnergyWeaponVisuals#getBatteryPercent` 为 0–100 整数。
- **F20 显示扩展解析范围**：显示字段通过通用 `ResourcePojoMixin` 解析，因此非显示资源的 `gunsmithlib_extension` 含同名字段也会被解析并暴露；`current_ammo_display_type` / `variant_icon` 非法值会在资源加载阶段抛错。
- **F21 弹药类型名称**：名称仅追加到 CGC action bar 文本；长名称未做上游的缩放 / 截断，可能超出 action bar 可用宽度；`ENABLE` 依赖 CGC action bar 文本对 `§` 格式的解析。
- **F21 图标降级**：`STYLED` 未新增 `gunsmithlib:ammo_type` 着色器，降级为 `RenderSystem.setShaderColor` 统一颜色 tint；未实现 TaCZ Presence 不兼容检测（CGC 无对应模组判断）。图标仅在当前 action bar 字符串与记录的枪械 HUD 消息完全一致时绘制，期间若被其他 action bar 消息覆盖则不显示；图标位置在文本左侧 `×` 前，与 GUI 缩放 / 超长文本 / 原版背景条的对齐待实测。`GuiOverlayMessageAccessor` 依赖混淆映射 `overlayMessageTime -> f_92991_`，需在 1.20.1 运行环境确认。
- **F21 过热音效触发范围**：仅覆盖 `_DefaultGunFire#doGunFire` 的过热锁定路径（锁由 false → true）；脚本侧（F24 未实现）直接设置过热锁、其他武器直接调用 `setOverheatLock` 的路径不会触发音效。CGC 自动降温解锁不播放音效（与上游一致）。
- **F21 过热烟雾位置**：复用 `Gunsmith.getProximityMuzzlePos(shooter)`，与上游等价但不含客户端 bob 补偿；烟雾为客户端 `POOF` 粒子，多人下每个客户端自行生成；遍历 `entitiesForRendering()` 可能包含旁观 / 非活跃实体，需实测性能与表现。
- **Mixin 与网络**：F20 新增 4 个客户端 Mixin（`GunDisplayMixin`、`GunDisplayInstanceMixin`、`AssetsInstanceManagerMixin`、`GunHudBuilderMixin`）；F21 新增 `GuiOverlayMessageAccessor` 与 core `DefaultGunFireOverheatMixin`；未修改既有 Mixin 文件，未新增网络消息（既有 1100–1105 不变），未新增第三方依赖、未新增美术 / 音频 / 着色器资产。
- **平台 API 新增报告**（供跨版本评估）：core 未引入 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import；F20 / F21 仅使用 Minecraft 原版 API 与 CGC API（`IRenderGuiEvent`、`GuiGraphics`、`GuiOverlayMessageAccessor` 原版字段访问、`Level#addParticle`、`Level#playSound`、`SoundEvents`、`ParticleTypes`、`IGun#setOverheatLock / hasOverheatLock`、`Gunsmith#getGunInfo / getProximityMuzzlePos`、`GunDisplay` / `GunDisplayInstance`、`_GunHudBuilder` / `_GunHudState`、`_AssetsInstanceManager`、`_DefaultGunFire`、`ClientResourceApi` / `ResourceApi`、`AmmoDisplay`、`AmmoIndex`）；无新增 Forge 侧 API 调用。

## 测试方式与验证状态

- 构建验证（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  结果：`F20` 与 `F21` 后均 `BUILD SUCCESSFUL`；仅既有 `CgcmGunLibForge` / `ForgeClientKeyRegistration` 的 `FMLJavaModLoadingContext.get()` deprecation warning 与既有源码 deprecation 提示。
- 运行时验证：**未执行**；未启动客户端 / 服务端、未准备含显示扩展 / 弹药类型 / 过热反馈的测试枪包。需按 [TESTING.md](../../TESTING.md)「当前测试」F20 / F21 小节使用 `forge-compat/build/libs/*.jar`（`reobfJar` 产物）实测。
- 游戏内测试要点：见 `TESTING.md` F20 / F21 小节（已区分「当前可测」与「需要测试枪包数据」；F20 客户端显示 redirection / 电池 HUD、F21 图标与过热反馈需对应枪包数据）。

## AI 标记统计

- F20 提交 `b458e6d`：新增 `@PureAiGenerated` 45 个、`@NeedHumanReview` 45 个。
- F21 提交 `6aa9a75`：新增 `@PureAiGenerated` 27 个、`@NeedHumanReview` 27 个。
- 合计：新增 `@PureAiGenerated` 72 个、`@NeedHumanReview` 72 个（均成对、`NeedHumanReview` 紧邻 `PureAiGenerated` 上方；构造器按注解 `@Target` 规则不标注；修改既有方法 / 字段按规范不新增标记）。
