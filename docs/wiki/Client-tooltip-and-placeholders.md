[English](#English)

# 客户端 Tooltip 与占位符
> wiki 版本：`0.0.0`.12

## 枪械 Tooltip 展开

- 枪械描述超过 3 行时，默认只显示前 3 行并在末尾显示“按住左 Shift 查看详情”提示；按住左 Shift 时显示全部描述行
- 描述不超过 3 行时不截断、不显示提示
- 提示文本本地化键：`gunsmithlib.message.press_sheft_to_expand_tooltip`（沿用上游键名拼写）

## 弹药 Tooltip 换行修复

- 弹药物品的本地化 Tooltip 文本包含 `\n` 时会被拆分为多行独立文本，样式保持不变

## 描述性词缀

- 通过枪械显示扩展 `gunsmithlib_extension.descriptional_affixes` 配置 `before` / `after` / `replace`，以及根据 CGC 枪械数据自动判断的内置词缀，详见 [GunsmithLib 数据扩展](GunsmithLib-extension#描述性词缀descriptional_affixes)
- 内置词缀在基础信息后渲染，默认带 `| ` 前缀；渲染顺序为 `before` → `replace`（未配置 `replace` 时为内置词缀）→ `after`
- 本地化键：`gunsmithlib.affix.prefix`、`arcana_hint`、`explosive`、`explosive_prgrammable`、`frag`、`cluster`、`debuff`、`aim_assist`、`fire_control`、`chargeable`、`heat`、`shield`（沿用上游键名拼写）

## 占位符

占位符注册在 CGC `PlaceholderManager` 中，可用于 CGC 模型文字 / 文本渲染的 `%key%` 语法。每个占位符同时提供 `gunsmithlib:<name>` 与裸键 `<name>` 两种写法（例如 `%gunsmithlib:player_pos%`、`%player_pos%`）。

| 名称 | 示例输出 | 说明 |
| --- | --- | --- |
| `rangefinder_result` | `42.50` | 按当前枪械估算最大射程并沿视线测距（复用 F14 测距规则，受射线检测控制与可穿透实体影响），保留 2 位小数；未命中返回估算射程 |
| `airburst_distance` | `150.0` | 当前空爆距离（含弹道计算机存入的自定义距离与所选挡位），保留 1 位小数；无数据返回 `0.0` |
| `ammo_stock` | `120` | 主手枪械备用弹药数；未持枪归零 |
| `player_pos` | `12.3, 64.0, -4.5` | 玩家脚底坐标，精度 1 位小数 |
| `target_pos` | `12.3, 64.0, -4.5` | 瞄准命中点坐标，精度 1 位小数 |
| `heat_percent` | `35` | 枪械热量百分比整数 `0`–`100` |
| `block_light` | `7` | 玩家位置方块光照 `0`–`15` |
| `sky_light` | `15` | 玩家位置天空光照 `0`–`15` |
| `realtime_light` | `15` | 玩家位置实时总光照 `0`–`15` |
| `realtime_sky_light` | `11` | 扣除天空变暗后的实时天空光照 `0`–`15` |
| `theoretical_light` | `15` | 玩家位置理论光照 `0`–`15` |
| `target_name` | `Zombie` | 瞄准实体名称（不含格式字符） |
| `target_size` | `0.6` | 瞄准实体包围盒参考大小，精度 1 位小数 |
| `charge_progress` | `80` | 当前枪械蓄力进度百分比整数 `0`–`100` |

- 无玩家 / 无可瞄准目标 / 无对应数据时，多数占位符输出 `-`
- 瞄准类占位符（`target_pos` / `target_name` / `target_size`）通过客户端 tick 缓存的射线检测结果更新，仅主手持有枪械时刷新
- 光照占位符取玩家身体与头部探测位置光照的较大值，区块未加载时按 `0` 处理
- 本模组未提供 Textshow 原生接入；CGC 占位符仅在 CGC 自身调用 `PlaceholderManager` 的文本渲染路径生效
- `airburst_distance` 与弹道计算机共用枪械 NBT `gunsmithlib:airburst_index` / `gunsmithlib:airburst_rangefinder_stored_distance`，弹道计算机按键与空爆 HUD 见 [GunsmithLib 数据扩展](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#爆炸弹药gun_explosive)

## 配置

客户端配置位于 `config/cgcmgunlib-client.toml`：

| 配置项 | 默认值 | 范围 | 说明 |
| --- | --- | --- | --- |
| `hint_arcana_installation` | `true` | 布尔值 | 枪械使用 TaCZ Arcana 弹药类型扩展且未安装 `taczexpands` 时显示安装提示词缀 |
| `papi_rangefinding_distance` | `128.0` | `0`–`1024` | 瞄准目标缓存的最大射线检测距离；`0` 时不缓存目标 |
| `improve_tracer_start_position_when_aiming` | `true` | 布尔值 | 第一人称曳光起点修正（近距离与开镜瞄准），详见 [GunsmithLib 数据扩展](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#行为修复与可选配置) |
| `hud_ammo_type_name_option` | `STYLED` | `DISABLE` / `ENABLE` / `STYLED` | 枪械 HUD 追加弹药类型名称：`DISABLE` 保持 CGC 原样、`ENABLE` 保留原色、`STYLED` 统一 `#D0D0D0`；详见 [GunsmithLib 数据扩展](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#客户端显示扩展与弹药类型-hud) |
| `hud_ammo_type_icon_option` | `STYLED` | `DISABLE` / `ENABLE` / `STYLED` | 枪械 HUD 弹药类型图标（action bar 文本左侧 `×` + 槽位贴图）：`DISABLE` 不显示、`ENABLE` 原样、`STYLED` 统一颜色 tint；详见 [GunsmithLib 数据扩展](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#客户端显示扩展与弹药类型-hud) |
| `official_fire_control_on_blocks` | `true` | 布尔值 | 官方火控瞄准方块目标时的落点预测与校准（需枪械配置 `fire_control` 且开镜瞄准）；详见 [GunsmithLib 数据扩展](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#火控与制导fire_control) |
| `official_fire_control_on_block_calibration_passes` | `4` | `0`–`2147483647` | 方块落点校准迭代次数；次数越高越准确、客户端开销略增 |

## Tooltip 事件 API

本模组通过 CGC 自定义事件系统发布 Tooltip 事件，监听时需注册到具体事件子类：

- `GunTooltipEvent.Initialize`：Tooltip 视图构建完成后触发
- `GunTooltipEvent.ComputeWidth` / `ComputeHeight`：可 `pumpWidth` / `setWidth` 或 `pumpHeight` / `setHeight` 调整尺寸
- `RenderGunTooltipTextEvent.BeforeDescription` / `AfterDescription` / `AfterAmmoInfo` / `AfterBaseInfo` / `AfterExtraDamageInfo` / `AfterUpgradeTip` / `AfterPackInfo`：对应 CGC Tooltip 部件渲染阶段，可 `enqueue` 自定义渲染器并使用 `pumpHeight` 留空；取消阶段事件会跳过对应 CGC 部件的文本、图片与高度

# English
> wiki version: `0.0.0`.12

## Gun tooltip expansion

- When a gun description exceeds 3 lines, only the first 3 lines are shown by default with a "Hold Left Shift to view details" hint appended; holding Left Shift shows all description lines
- Descriptions of 3 lines or fewer are not truncated and show no hint
- Hint localization key: `gunsmithlib.message.press_sheft_to_expand_tooltip` (keeps the upstream key spelling)

## Ammo tooltip newline fix

- When localized ammo tooltip text contains `\n`, it is split into multiple independent lines while preserving styles

## Descriptive affixes

- Configure `before` / `after` / `replace` via gun display extension `gunsmithlib_extension.descriptional_affixes`, plus built-in affixes inferred from CGC gun data; see [GunsmithLib data extension](GunsmithLib-extension#descriptive-affixes-descriptional_affixes)
- Built-in affixes render after base info with the `| ` prefix by default; order is `before` → `replace` (or built-in affixes when `replace` is absent) → `after`
- Localization keys: `gunsmithlib.affix.prefix`, `arcana_hint`, `explosive`, `explosive_prgrammable`, `frag`, `cluster`, `debuff`, `aim_assist`, `fire_control`, `chargeable`, `heat`, `shield` (keep the upstream key spelling)

## Placeholders

Placeholders are registered in CGC `PlaceholderManager` and can be used with `%key%` syntax in CGC model / text rendering. Every placeholder is available as both `gunsmithlib:<name>` and bare `<name>` (e.g. `%gunsmithlib:player_pos%`, `%player_pos%`).

| Name | Example output | Description |
| --- | --- | --- |
| `rangefinder_result` | `42.50` | Estimates max range from the current gun and ray-traces along the view (reusing F14 rangefinder rules, affected by ray-trace control and pierceable entities); 2 decimal places, returns estimated max range on a miss |
| `airburst_distance` | `150.0` | Current airburst distance (including ballistic-computer stored distance and the selected preset), 1 decimal place; returns `0.0` when unavailable |
| `ammo_stock` | `120` | Reserve ammo of the main-hand gun; resets to zero when not holding a gun |
| `player_pos` | `12.3, 64.0, -4.5` | Player foot position, 1 decimal place |
| `target_pos` | `12.3, 64.0, -4.5` | Aimed hit position, 1 decimal place |
| `heat_percent` | `35` | Gun heat percentage as an integer `0`–`100` |
| `block_light` | `7` | Block light level at the player, `0`–`15` |
| `sky_light` | `15` | Sky light level at the player, `0`–`15` |
| `realtime_light` | `15` | Real-time total light level at the player, `0`–`15` |
| `realtime_sky_light` | `11` | Real-time sky light after sky darken, `0`–`15` |
| `theoretical_light` | `15` | Theoretical light level at the player, `0`–`15` |
| `target_name` | `Zombie` | Aimed entity name without formatting codes |
| `target_size` | `0.6` | Aimed entity bounding box referential size, 1 decimal place |
| `charge_progress` | `80` | Current gun charge progress percentage as an integer `0`–`100` |

- Placeholders return `-` when there is no player / aimed target / required data
- Target placeholders (`target_pos` / `target_name` / `target_size`) update from the client-tick cached ray trace and only refresh while holding a gun in the main hand
- Light placeholders take the maximum light at the player's body and head probe positions; unloaded chunks are treated as `0`
- Native Textshow integration is not provided; CGC placeholders only take effect in CGC text rendering paths that call `PlaceholderManager`
- `airburst_distance` shares gun NBT `gunsmithlib:airburst_index` / `gunsmithlib:airburst_rangefinder_stored_distance` with the ballistic computer; see the ballistic computer key and airburst HUD in [GunsmithLib data extension](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#explosive-ammo-gun_explosive)

## Configuration

Client configuration lives in `config/cgcmgunlib-client.toml`:

| Option | Default | Range | Description |
| --- | --- | --- | --- |
| `hint_arcana_installation` | `true` | boolean | Show the install hint affix for guns using TaCZ Arcana ammo type extensions when `taczexpands` is not installed |
| `papi_rangefinding_distance` | `128.0` | `0`–`1024` | Maximum ray-trace distance for the aimed target cache; `0` disables target caching |
| `improve_tracer_start_position_when_aiming` | `true` | boolean | First-person tracer start correction (close-range and scope aiming); see [GunsmithLib data extension](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#behavior-fixes-and-optional-configs) |
| `hud_ammo_type_name_option` | `STYLED` | `DISABLE` / `ENABLE` / `STYLED` | Appends the ammo type name to the gun HUD: `DISABLE` keeps CGC's original HUD, `ENABLE` keeps original colors, `STYLED` uses unified `#D0D0D0`; see [GunsmithLib data extension](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#client-display-extension-and-ammo-type-hud) |
| `hud_ammo_type_icon_option` | `STYLED` | `DISABLE` / `ENABLE` / `STYLED` | Gun HUD ammo type icon (`×` + slot texture left of the action bar text): `DISABLE` hides it, `ENABLE` shows it as-is, `STYLED` applies a unified color tint; see [GunsmithLib data extension](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#client-display-extension-and-ammo-type-hud) |
| `official_fire_control_on_blocks` | `true` | boolean | Drop prediction and calibration when aiming at blocks with fire control (requires gun `fire_control` data and aiming); see [GunsmithLib data extension](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/GunsmithLib-extension#fire-control-and-homing-fire_control) |
| `official_fire_control_on_block_calibration_passes` | `4` | `0`–`2147483647` | Calibration iteration count for block impact prediction; higher is more accurate at slightly higher client cost |

## Tooltip event API

Tooltip events are published through CGC's custom event system; register listeners against the concrete event subclasses:

- `GunTooltipEvent.Initialize`: fired after the tooltip view is built
- `GunTooltipEvent.ComputeWidth` / `ComputeHeight`: adjust dimensions with `pumpWidth` / `setWidth` or `pumpHeight` / `setHeight`
- `RenderGunTooltipTextEvent.BeforeDescription` / `AfterDescription` / `AfterAmmoInfo` / `AfterBaseInfo` / `AfterExtraDamageInfo` / `AfterUpgradeTip` / `AfterPackInfo`: map to CGC tooltip part render stages; enqueue custom renderers with `enqueue` and reserve space with `pumpHeight`; cancelling a stage skips that CGC part's text, image and height
