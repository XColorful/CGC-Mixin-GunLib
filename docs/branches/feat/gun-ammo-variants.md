# feature/gun-ammo-variants

- 范围：TODO「玩法系统」F08 多弹种 / 枪械变体系统
- 基线：CGC `core1.20.1`（提交 `8820f2d`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 功能提交：`e35a933 feat: implement F08 gun ammo variants`
- 文档 / 测试 / Wiki：后续 docs commit 更新 `TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md` 与本文件；本地 wiki 仓库 `D:\Github\CGC-Mixin-GunLib.wiki` 提交 `613e8f4 docs: document gun ammo variants and variant wheel`（`GunsmithLib-extension.md` 版本 `.18` → `.19`；无新增页面，`Home.md` / `_Sidebar.md` 无需改动）；分支与本地 wiki 均已推送
- 运行时测试状态：**尚未进行运行时 / 游戏内验证**；未启动游戏、未创建测试服务器 / 测试枪包。待测项见 [TESTING.md](../../TESTING.md) 的「当前测试」F08 小节
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/16（待审查）

## 功能清单

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| 变体集合数据包与解析 | ✅ 已完成（未运行时验证） | `e35a933` | 读取 `data/<namespace>/gunsmithlib/gun_ammo_variant_sets/<name>.json`，支持 `master` / `priority` / `parts`（`name` / `priority` / `variants`）与字符串 / `auto`·`semi`·`burst` 变体；单文件解析失败记录错误并跳过 |
| 优先级排序、合并与冲突检测 | ✅ 已完成（未运行时验证） | `e35a933` | 复刻上游排序特殊值与两遍合并逻辑，同枪多集合 / 同名部位合并去重；重复优先级抛 `GunVariantSetPriorityConflictException` |
| 服务端重载与 S2C 同步 | ✅ 已完成（未运行时验证） | `e35a933` | `ADD_SERVER_RELOAD_LISTENER_EVENT` 注册监听器；`DATAPACK_SYNC_EVENT` 向玩家下发原始 JSON 与显示 redirection（消息 ID `1107`） |
| 运行时部位 / 变体 / 开火模式切换 | ✅ 已完成（未运行时验证） | `e35a933` | `gunsmithlib:selected_part` / `gunsmithlib:ammo_variant_storage` 读写；切换保留弹药、打断换弹、卸弹并返还、刷新修饰器缓存、发送切换 / 重载 / 缓存同步消息；开火模式变更后按变体映射自动替换枪械 ID |
| 渲染连续性与显示 redirection | ✅ 已完成（未运行时验证） | `e35a933` | 同集合枪械覆写 `switchItemNeedReset` 返回 `false`，避免 CGC 收枪 / 拔枪重置；按 `master` 生成并同步 F20 `GunDisplayRedirection` 映射 |
| 客户端按键与轮盘 | ✅ 已完成（未运行时验证，无新美术资产） | `e35a933` | 注册「切换部位 / 弹种」按键（默认 `X`），短按切下一部位、长按 `0.5s` 打开 `GunVariantSelectWheelScreen`；轮盘显示 F20 `variant_name` / `variant_icon`（缺省回退弹药名 / 图标与背包弹药数），打开时隐藏准心 |
| 脚本常量与 `previous_*` | ✅ 已完成（未运行时验证） | `e35a933` | 复用既有 `GUNSMITHLIB_INPUT_VARIANT_SWITCHED` / `GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED` 常量，由客户端切换流程触发状态机输入并在触发期间写入 `previous_*`，结束后清空跟踪基线 |
| JEI 变体组查询 | ⏸ 留给 F30（阻塞） | — | CGC 尚未提供 JEI 兼容，按 TODO 阻塞项不实现 |

## 改动文件

- 新增（core 数据 / 注册 / 运行时，共 9 个）：`core/feature/variant/GunAmmoVariantSet.java`、`GunVariantSorting.java`、`GunVariantRegistry.java`、`GunVariantSetPriorityConflictException.java`、`GunAmmoVariantSetLoader.java`、`GunVariantSyncSystem.java`、`AmmoVariantStorage.java`、`AmmoVariantSystem.java`、`ChangeGunIdOption.java`
- 新增（core 网络消息，8 个）：`core/network/message/S2CMessageSyncVariantSets.java`、`C2SMessageSwitchNextPart.java`、`C2SMessageSelectVariant.java`、`C2SMessageQueryVariantAmmo.java`、`S2CMessageVariantAmmoCount.java`、`S2CMessageVariantSwitched.java`、`S2CMessageCancelReload.java`、`S2CMessageRefreshGunCache.java`
- 新增（core Mixin，2 个）：`core/mixin/GunItemVariantMixin.java`、`GunActionManagerVariantMixin.java`
- 新增（客户端，9 个）：`client/feature/variant/GunVariantClientSystem.java`、`client/gui/GunVariantSelectWheelScreen.java`、`client/input/SwitchPartOrAmmoTypeKey.java`、`client/mixin/AnimStateContextVariantMixin.java`；`client/network/message/_S2CMessageSyncVariantSets.java`、`_S2CMessageVariantSwitched.java`、`_S2CMessageCancelReload.java`、`_S2CMessageRefreshGunCache.java`、`_S2CMessageVariantAmmoCount.java`（客户端网络消息 5 个）
- 新增（forge-compat）：`forge/ForgeVariantRegistration.java`
- 修改（既有 core）：`client/feature/GunLibClientFeatures.java`、`client/input/GunLibInputKeys.java`、`client/internal/ClientGunScriptingState.java`、`core/src/main/resources/cgcmgunlib.mixins.json`、`core/src/main/resources/cgcmgunlibclient.mixins.json`、`core/src/main/resources/assets/gunsmithlib/lang/en_us.json`、`zh_cn.json`
- 修改（既有 forge-compat）：`forge/CgcmGunLibForge.java`、`forge/ForgeNetworkRegistry.java`、`forgeclient/ForgeClientKeyRegistration.java`（新增按键注册）
- 文档 / 测试：`docs/branches/feat/gun-ammo-variants.md`、`TODO.md`、`TESTING.md`、`docs/wiki/GunsmithLib-extension.md`

## 实现方式

- 数据模型：`GunAmmoVariantSet` 以 record 保存 `parts` / `priority` / `masterId` / `allGunIds` / `partByName` / `partToIndex`；`Part` 持有 `variants` 与 `gunIdToIndex`，`getVariantFromGunId` 在空部位时返回兜底 `FireModeInvariantVariant` 避免越界；`Variant` 为 sealed 接口，含 `FireModeInvariantVariant`（单枪械 ID）与 `FireModeVariantVariant`（`FireModeType` → 枪械 ID，解析时拒绝重复枪械 ID）。与上游一致使用对象身份相等（`equals` / `hashCode`），`partToIndex` 使用 `IdentityHashMap`；JSON 解析手写 Gson 校验 `master` / `priority` / `parts` / `name` / `variants` 及 `auto`·`semi`·`burst` 键，类型错误抛 `IllegalArgumentException`。
- 排序与合并：`GunVariantSorting` 复刻上游 `transformPriorityStrings` 特殊值（`tacz` / `std` / `master` / `main` 与空白字符映射）及冲突检测消息；`GunVariantRegistry.mergeByGunId` 复刻两遍收集（集合交叉引用）、按集合优先级排序、按部位名合并变体（`variantEq` 以固定枪械 ID 或动态变体枪械 ID 集合去重），`byGunId` 以 volatile 不可变快照替换整张表；`buildDisplayRedirectionMap` 以 `master`（缺省首部位首个变体枪械 ID）→ 集合内全部枪械 ID 生成 F20 redirection。
- 数据包加载与同步：`GunAmmoVariantSetLoader` 继承 `SimplePreparableReloadListener`，使用 `FileToIdConverter("gunsmithlib/gun_ammo_variant_sets", ".json")` 读取并保留原始 JSON 字符串；`GunVariantSyncSystem` 实现 `IEventHandler`，在 `FMLCommonSetupEvent`（`ForgeVariantRegistration`）注册到 CGC 事件器，处理 `ADD_SERVER_RELOAD_LISTENER_EVENT` 与 `DATAPACK_SYNC_EVENT`，向 `getRelevantPlayers()` 发送携带原始 JSON 与 redirection 的 `S2CMessageSyncVariantSets`（空集合也发送以清空客户端）。
- 运行时状态：`AmmoVariantStorage` 以 `gunsmithlib:ammo_variant_storage` 写入每个部位的 `selected_variant`（int）/ `stored_ammo`（int）/ `fire_mode`（string），手工读写 `CompoundTag` 不依赖 CGC 内部 NBT；`AmmoVariantSystem` 用 CGC `Gunsmith` / `GunInfo`、`IGun` 的 `GunDataAccessor`（`getGunLocation` / `setGunLocation`、显示位置读写、`setMagAmmoCount` / `setBarrelAmmoCount` / `setFireModeType`）、`IGunAmmoDataAccess` 与 `IGunStateAccess` 完成切换，不绕过 CGC 同步；切换部位时保存当前变体序号 / 总弹药 / 开火模式，返回时恢复保存弹药与上一变体；`setGunId` 的 `INTERRUPTS_RELOADING` 取消换弹并向本地玩家发 `S2CMessageCancelReload`（因 CGC 默认 `interruptReload` 为空实现，同时直接把 `ShooterProperty.reloadTimestamp` / `reloadStateType` 复位），`UNLOAD_BULLETS` 先把枪膛转成弹匣 +1 再调用 `unloadAmmo` 返还玩家，`PRESERVE_DISPLAY_LOCATION`（CGC 适配新增选项）把切换前显示位置写回 NBT；切换失败时回滚枪械 ID，成功后刷新 `ShooterGunModifierManager` 缓存，向附近与自身发 `S2CMessageRefreshGunCache` 并 `broadcastChanges`。
- 变体 / 开火模式切换：`switchToVariant` 按当前部位变体与当前开火模式选择目标枪械 ID；相同弹药类型只发切换动画消息（`isVariant=true, reloadInstead=false`），不同弹药类型同时打断换弹 / 卸弹并在消息中标记 `reloadInstead=true`；`GunActionManagerVariantMixin` 在 `GunActionManager#switchFireMode` 返回 `true` 后调用 `AmmoVariantSystem.onFireModeSelect`，对动态开火模式变体按新开火模式重新计算并替换枪械 ID，固定变体直接跳过；F13 取消事件导致返回 `false` 时不会误触发。
- 客户端切换：`GunVariantClientSystem` 处理 `S2CMessageVariantSwitched`，在本地主手设置新枪械 ID、更新状态机上下文；同弹药路径写入 `ClientGunScriptingState.previous_*` 并触发 `gunsmithlib:variant_switched` / `gunsmithlib:current_part_switched` 动画输入，结束后在 `finally` 中清空并调用新增的 `ClientGunScriptingState.onVariantSwitchFinished()` 重置主手跟踪基线；不同弹药路径清零本地弹药、刷新修饰器缓存并进入待执行重载队列（最多等待 `40` tick 直到同步换弹状态非 reloading 且 `clientStateLock()` 释放后调用 `ILocalShooterGetter...cgc$reload()`）；`S2CMessageCancelReload` 通过反射读取 `LocalPlayer` 的 `cgc$localReload` 字段调用 `LocalShooterReload.cancelReload()`；`S2CMessageRefreshGunCache` 更新附近实体主手枪械 ID 并刷新修饰器缓存。
- 渲染连续性：`GunItemVariantMixin` 覆写 `GunItem` 上的 `IAnimationItem#switchItemNeedReset`，对同一变体集合（`AmmoVariantSystem.hasVariantConnection`）返回 `false`，否则执行复刻的 `defaultSwitchItemNeedReset`；覆盖 CGC `LocalShooterDraw` / `FirstPersonRender` / `AnimGeoItemRenderer` 的收枪 / 拔枪判定。`GunDisplayRedirection` 在 F20 中按 redirection 将变体显示实例覆盖到 `master`，资源重载后由既有 `AssetsInstanceManagerMixin` 再次 `applyCurrent()`。
- 轮盘与按键：`SwitchPartOrAmmoTypeKey` 通过 CGC `IInputKeySubManager` + `CustomKeyMappingCreator` 注册按键（`IN_GAME` / `NONE` / 键盘 `X`，分类 `GunLibInputKeys.CATEGORY`），短按发 `C2SMessageSwitchNextPart`，长按 `500ms` 打开轮盘，换弹中忽略；`GunVariantClientSystem` 的 `CLIENT_TICK_EVENT` 驱动长按检测与待重载队列。`GunVariantSelectWheelScreen` 以 `Tesselator` + `position_color` 绘制扇形（每格 20 段三角带），优先显示 F20 `variant_name`（按本地化键 `Component.translatable`）与 `variant_icon`，否则用对应弹药物品作为图标并显示本地 / 服务端查询的背包可用弹药数（`Integer.MAX_VALUE` 显示 `∞`、`<= 0` 红色）；无枪械数据时显示暗红 ID 与 `?`（不引入上游 `unknown_entry.png`）；鼠标悬停按圆环扇形判定选中，松开按键或鼠标发送 `C2SMessageSelectVariant` 并关闭；`AnimStateContextVariantMixin` 在轮盘打开时把 `shouldHideCrossHair` 置为 `true`。
- 网络：沿用 CGC `IMessage` / `INetworkAdapter` / `SendUtils`；`ForgeNetworkRegistry` 在 `1100`–`1106` 之后注册 `1107`–`1114`：`1107` S2C 同步集合与 redirection、`1108` C2S 切下一部位、`1109` C2S 选择变体、`1110` C2S 查询变体弹药、`1111` S2C 返回弹药数、`1112` S2C 切换完成（含 `isVariant` / `reloadInstead` / 新旧枪械 ID / 旧弹药 / 旧枪膛）、`1113` S2C 取消本地换弹表现、`1114` S2C 刷新附近枪械 ID 与修饰器缓存。
- 平台接线：新增 `ForgeVariantRegistration` 在 `FMLCommonSetupEvent` 的 `enqueueWork` 中调用 `GunVariantSyncSystem::register`，由 `CgcmGunLibForge` 构造器挂载；客户端由 `GunLibClientFeatures.init()` 调用 `GunVariantClientSystem.register()`；`ForgeClientKeyRegistration` 在 `RegisterKeyMappingsEvent` 额外注册切换部位 / 弹种按键；语言文件新增按键、轮盘标题与两条失败提示。

## 已知限制 / 待审查点

- **未做运行时验证**：全部代码仅通过 `compileJava` / `reobfJar` 构建，未启动客户端 / 服务端、未创建数据包与测试枪包；数据包解析与合并、优先级冲突、登录 / `/reload` 同步、Mixin 注入（`GunItemVariantMixin` / `GunActionManagerVariantMixin` / `AnimStateContextVariantMixin`）、NBT 持久化、轮盘渲染 / 鼠标命中、按键长按与重载时序、动画连续性及脚本 `previous_*` 均待游戏内实测。
- **JEI（F30）未实现**：按 TODO 阻塞项处理，未引入 JEI 编译依赖，也未提供变量组查询分类；待 CGC 提供 JEI 兼容后接入。
- **F22 Tooltip 无专用变体接口**：上游仅在轮盘与 JEI 中读取 `variant_name` / `variant_icon`，不在 Tooltip 中显示变体名；本分支未私自扩展 F22 事件结构，当前 Tooltip 不额外显示变体名称。
- **客户端换弹时序靠等待与反射**：不同弹药切换后的自动换弹最多等待 `40` tick 直到 `synced reload state` 非 reloading 且 `clientStateLock()` 释放；CGC 没有 TaCZ 的同步背包弹药属性，轮盘通过本地背包扫描 + 服务端 `C2SMessageQueryVariantAmmo` 回填弹药数；取消本地换弹通过反射读取 `LocalPlayer#cgc$localReload` 字段，升级 CGC 后需核对字段名与 `LocalShooterReload#cancelReload` 可见性。
- **换弹打断依赖 CGC 内部状态复位**：CGC 默认 `interruptReload` 为空实现，本分支直接重置 `ShooterProperty.reloadTimestamp` / `reloadStateType` 并额外发送 `S2CMessageCancelReload`；若 CGC 调整换弹状态机或同步时序，可能出现客户端表现不一致，需实测验证。
- **渲染连续性 Mixin 基于 CGC 方法名**：`GunItemVariantMixin` 覆写 `GunItem#switchItemNeedReset`、`GunActionManagerVariantMixin` 注入 `GunActionManager#switchFireMode`、`AnimStateContextVariantMixin` 注入 `AnimStateContext#shouldHideCrossHair`，均使用 `remap = false` 依赖 CGC 保留的方法名（与 F20 redirection 依赖 `AssetsInstanceManagerMixin` 一致）；refmap 不会为这些 CGC 方法生成映射，升级 CGC 后需重新核对方法签名与注入点。
- **显示 redirection 依赖 F20 挂载**：`master` 缺失时回退首个变体枪械 ID，若 `master` 不存在或对应 display 未加载会跳过该组覆盖；`AssetsInstanceManagerMixin` 在资源重载后调用 `GunDisplayRedirection.applyCurrent()`，但客户端登录 / `/reload` 时 `S2CMessageSyncVariantSets` 与 CGC 显示资源加载的先后顺序未实测。
- **PRESERVE_DISPLAY_LOCATION 为补充选项**：上游 `ChangeGunIdOption` 仅有 `INTERRUPTS_RELOADING` / `UNLOAD_BULLETS`；本分支为满足「可选保留原枪 ID（显示）」增加 `PRESERVE_DISPLAY_LOCATION`，写入 CGC `setGunDisplayLocation`，标准切换流程不自动启用，需由调用方（脚本 / 扩展 / 未来配置）显式传入并实测。
- **无新美术 / 音频资产**：轮盘扇形与占位符程序化绘制，未使用上游 `unknown_entry.png` 或槽位贴图；`variant_icon` 需要资源包提供完整 `textures/...` + `.png` 路径（由 F20 解析，本分支只消费结果）。
- **F03 / F04 兼容**：未修改 F03 创造标签隐藏与 F04 耐久逻辑；枪械 ID 切换只调用 CGC `setGunLocation`，物品 NBT 中的耐久 / 配件 / 脚本同步数据随物品栈保留；切枪 / 丢枪 / 拾取 / 复制沿用物品栈 NBT 生命周期，未额外添加物品事件 Mixin；是否需要额外清理 `gunsmithlib:ammo_variant_storage` 中的过期部位尚未定义，按当前实现仅保留已切换部位记录。
- **可重复变体索引与空部位**：`getVariantFromGunId` 在部位没有任何变体时返回 `FireModeInvariantVariant(gunId)` 防止越界；`switchToNextPart` 遇到空部位会提示并中止；轮盘只在当前部位变体数 `> 1` 时打开，单变体部位仅支持短按切部位。

## 测试方式与验证状态

- 构建验证（Git Bash，仓库根目录）：
  `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  结果：`BUILD SUCCESSFUL`；仅既有 `CgcmGunLibForge` / `ForgeClientKeyRegistration` 的 `FMLJavaModLoadingContext.get()` deprecation warning，无新增编译错误；产物 `forge-compat/build/libs/cgcmgunlib-0.0.0-forge-1.20.1.jar`。
- 运行时验证：**未执行**；未启动客户端 / 服务端、未准备 `gun_ammo_variant_sets` 测试枪包。需按 [TESTING.md](../../TESTING.md)「当前测试」F08 小节使用 `:forge-compat:reobfJar` 产物实测。
- 游戏内测试要点：见 `TESTING.md` F08 小节（区分「当前可测」与「需要测试枪包数据」）；可用 `/data get entity @s SelectedItem` 查看 `gunsmithlib:selected_part` / `gunsmithlib:ammo_variant_storage`，`/reload` 验证集合重载与冲突日志，控制设置检查「切换部位 / 弹种」按键；本功能未新增专用 debug 指令或 `[cgcmgunlib-debug]` 日志，加载 / 解析错误走既有日志。

## AI 标记统计

- F08 功能提交：新增 `@PureAiGenerated` 181 个、`@NeedHumanReview` 181 个（29 个新增 Java 文件 + `GunLibInputKeys` / `ClientGunScriptingState` 各 1 个新增方法；均成对、`NeedHumanReview` 紧邻 `PureAiGenerated` 上方；构造器按 `@Target` 规则不标注；修改既有方法按规范不新增标记）。
