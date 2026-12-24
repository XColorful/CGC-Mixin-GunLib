# F22 客户端 Tooltip 扩展

## 功能

- **Shift 展开枪械 Tooltip**：原版只显示前 3 行（`subList` 截断），超过 3 行时按住 Shift 显示全部，否则在末尾追加“按住 Shift 展开 Tooltip”提示。
- **Tooltip API**：`GunTooltipEvent` 在初始化、计算宽度 / 高度时可修改尺寸；`RenderGunTooltipTextEvent` 在描述前 / 后、弹药信息后、基础信息后、额外伤害信息后、升级提示后、整合包信息后等阶段提供可取消的渲染插入点，支持按高度 `enqueue` 自定义渲染器。
- 枪械 Tooltip 按属性修正显示伤害 / 穿甲率 / 爆头倍率；显示弹药量可被脚本显示属性 `gunsmithlib_displayed_ammo_amount` 修改；每次渲染前刷新文本。
- **弹药 Tooltip 换行修复**：弹药物品的本地化文本含 `\n` 时，将单个 Translatable 组件拆分为多行独立组件，避免换行不生效。
- **描述性词缀**：在 gun display `descriptional_affixes` 中配置 `before` / `after` / `replace` 文本行，并内置根据枪械数据自动判断的词缀（爆炸、可编程爆炸、子母弹、负面效果、弹药类型、充能、过热、枪盾等），在基础信息后以“§|”前缀格式渲染；未安装 TaCZ Arcana 且枪械使用其弹药类型扩展时显示安装提示（配置 `hint_arcana_installation`）。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/client/gui/ExpandableGunTooltip.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/api/client/GunTooltipEvent.java`、`RenderGunTooltipTextEvent.java`、`GunTooltipContext.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/client/tacz/MixinClientGunTooltip.java`：截断展开、属性数值替换、事件注入、弹药量显示属性、每次渲染刷新。
- `src/main/java/mod/chloeprime/gunsmithlib/client/eventhandler/AmmoTooltipNewLineFix.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/client/gunpack_extension/descriptial_affix/DescriptionalAffixData.java`、`client/tooltip/DescriptionalGunAffix.java`、`YouShouldInstallArcanaAffix.java`、`common/gunpack_extension/gun/arcana_check/ArcanaCheckSystem.java`、`ArcanaExtras.java`。
- 配置：`client/GunsmithClientConfig.HINT_ARCANA_INSTALLATION`。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 Mixin TaCZ `ClientGunTooltip` 内部方法与字段、TaCZ `GunTooltipPart` 顺序与 `ItemTooltipEvent`。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办）。**

依据（实现方式：Mixin CGC Tooltip 部件与 `ClientGunTooltip`，新增本仓库 Tooltip 事件 API）：

- CGC 的枪械 Tooltip 由 `client/gui/tooltip/gun/ClientGunTooltip.java` 按 `GunTooltipMask`（`DESCRIPTION`、`STATE_INFO`、`BASE_INFO`、`ENCHANTMENT_INFO`、`GUIDE_TIP`、`DETAIL_INFO`）顺序遍历，调用 `TooltipPart<T>.build / measureHeight / renderText / renderImage`（`client/api/gui/tooltip/TooltipPart.java`、`client/gui/tooltip/gun/GunTooltipPart.java`、`GunDescriptionPart.java`、`GunBaseInfoPart.java`、`GunStateInfoPart.java` 等）；`GunDescriptionPart.getGunDescriptionLineWidth()` 已有明确注释作为 Mixin 点，可在此实现文本换行 / 展开。Tooltip 组件注册见 `client/init/ClientTooltipRegistry.java`。
- CGC 没有 GunsmithLib 式 `GunTooltipEvent` / `RenderGunTooltipTextEvent`；可在本仓库新增同构事件并用 Mixin `ClientGunTooltip.renderText` 或各 `TooltipPart` 调用点触发；Shift 展开可 Mixin 文本列表截断 / `TooltipPart.renderText` 实现。属性数值修正（F02）可 Mixin `GunBaseInfoPart` / `GunStateInfoPart` 或通过新事件修改显示数值。
- 弹药 Tooltip：CGC 有 `ClientAmmoTooltip` 与 `AmmoTooltipPart` / 各 `Ammo*Part`（`client/gui/tooltip/ammo/`），可 Mixin 其文本构建或监听 `IItemTooltipEvent`（`client/api/event/IItemTooltipEvent.java`，提供玩家、物品栈、tooltip 列表与 flags）做 `\n` 拆分，实现比 TaCZ 更直接。
- 描述性词缀：`descriptional_affixes` 走 F20 的 `GunDisplay` 扩展数据；内置词缀的判断逻辑可基于 CGC `GunData` / 扩展数据重写；Arcana 检测用 `CustomGun.getMcRegistry().isModLoaded("taczexpands")`，但 CGC 没有 TaCZ Arcana 的 `ArcanaExtras` 数据，需要按 CGC 枪包兼容数据或保留宽松检测。
- 不确定项：CGC Tooltip 的 `GunTooltipMask` / `visibleParts` 与 TaCZ `GunTooltipPart` 的显示顺序 / 开关机制不同，事件阶段需重新映射（如 `AfterAmmoInfo` 对应 CGC 哪个 part）；CGC 枪械 Tooltip 是否已有文本行数限制和 Shift 展开需确认；跨版本 `GuiGraphics` / `Font` 参数差异需通过兼容层处理。
