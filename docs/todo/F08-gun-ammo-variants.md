# F08 多弹种 / 枪械变体系统

## 功能

- 数据包文件 `data/<namespace>/gunsmithlib/gun_ammo_variant_sets/<name>.json` 定义武器变体集合：`master`（主武器 ID，决定模型与动画）、`priority`（集合优先级）、`parts`（部位列表，每个部位有 `name`、`priority`、`variants`）。
- `variants` 每项可为枪械 ID 字符串（与开火模式无关）或开火模式映射对象（`auto` / `semi` / `burst` -> 枪械 ID）。同一集合内所有枪械共享模型与状态机；支持多部位、优先级排序、合并同一武器的多个变体集合，以及优先级冲突检测（冲突会抛 `GunVariantSetPriorityConflictException`）。
- 运行时在枪械 NBT 保存当前部位 `gunsmithlib:selected_part` 和 `gunsmithlib:ammo_variant_storage`（各部位当前变体、保存的弹药量、开火模式）；切换部位 / 变体时保留弹药、打断换弹 / 卸弹、刷新修饰器缓存、触发切换动画；切换枪械 ID 后可选择是否保留原枪 ID 选项。
- 客户端提供长按 / 按键打开变体轮盘（`GunVariantSelectWheelScreen`）、切换部位或弹种按键、显示属性 `variant_name` / `variant_icon`（见 F20/F27），以及可选的 JEI 查询分类（见 F30）。

## GunsmithLib 源码

- 数据与注册：`src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/ammo_variant/GunAmmoVariantSet.java`、`GunAmmoVariantSetLoader.java`、`GunVariantRegistry.java`、`GunVariantSorting.java`、`GunVariantSetPriorityConflictException.java`。
- 运行时：`AmmoVariantSystem.java`、`AmmoVariantStorage.java`、`ChangeGunIdOption.java`。
- 客户端：`src/main/java/mod/chloeprime/gunsmithlib/client/gui/GunVariantSelectWheelScreen.java`、`client/input/SwitchPartOrAmmoTypeKey.java`、`client/input/GunsmithLibInput.java`；`client/gunpack_extension/GunsmithLibGunDisplayExtension.java` 的 `variant_name` / `variant_icon`。
- 混入：`mixin/client/tacz/MixinFirstPersonRenderEventHandler.java`（变体切换时保持武器不切换渲染）、`client/tacz/MixinFireSelectKey.java`、`common/tacz/MixinLivingEntityFireSelect.java`、`common/tacz/MixinScriptManager.java` 等。
- 客户端资源更新：`client/tacz/MixinClientIndexManager.java` / `GunsmithLibClient.applyDisplayRedirectionData`（display redirection）。
- 文档：`src/main/resources/docs/gun_variants.md`、`gunpack_display_extensions.md`。

## 当前状态

- GunsmithLib 7.3.0 已实现；服务端加载数据包并同步注册表到客户端（`GunAmmoVariantSetLoader`）。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：注册数据包重载监听器 + 客户端轮盘界面 + Mixin CGC 枪械状态 / 开火模式 / 渲染）：

- CGC 有服务端 / 客户端资源重载扩展事件 `IAddServerReloadListenerEvent`、`IAddClientReloadListenerEvent`（`core/api/event` / `client/api/event`）和 `INetworkAdapter` / `IMessage`；可注册变体集合数据包监听器并在数据包同步时下发集合原始 JSON（或参照 CGC `ResourceApi` / 数据同步缓存）。
- 切换枪械 ID 与弹药状态：CGC 枪械使用 `GunDataAccessor` / `IPojoItem` 的枪械位置设置与 `IGunAmmoDataAccess`、`IGunStateAccess` 读写弹药、膛内弹、开火模式；切换后可刷新 `ShooterGunModifierManager` 缓存（`core/entity/shooter/modifier/ShooterGunModifierManager.java`）并触发 CGC 动画状态（`client/animation/statemachine`、`GunAnimStateContext`），无需操作 TaCZ NBT。注意 CGC 的枪械位置 / 变体数据字段编码需在 addon 自定义 NBT 中保持兼容。
- 客户端 UI / 输入：可用 CGC 输入框架 `client/api/input/IInputKeyManager.java`、`CustomInputKey`、`IInputKeyEvent` 注册按键；轮盘界面可基于 CGC `client/api/gui/screen/IScreen` 或原版 `Screen` 实现；网络同步走 CGC `INetworkAdapter` / `SendUtils`。
- 渲染连续性：CGC 有 `GunItemRenderer` / `GunDisplayInstance`，切换模型时需 Mixin 或缓存显示逻辑，保证同一变体集合复用模型与状态机；`variant_name` / `variant_icon` 作为 `GunDisplay` 扩展字段读取（F20）。
- 不确定项：CGC 是否已有类似“display redirection”或模型缓存重定向机制需确认；多部位弹药存储在 CGC 枪械 NBT 中没有现成结构，需要 new NBT tag 并在切换 / 丢枪 / 拾取 / 复制时处理；脚本常量 `gunsmithlib_input_variant_switched` 等见 F27。
