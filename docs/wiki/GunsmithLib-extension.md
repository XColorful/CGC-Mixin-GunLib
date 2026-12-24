[English](#English)

# GunsmithLib 数据扩展
> wiki 版本：`0.0.0`.9

## 数据位置

以下 CGC 资源 JSON 可通过 `gunsmithlib_extension` 对象添加扩展数据：

- 枪械数据 `cgc_data/guns/*.json`
- 弹药索引 `cgc_index/ammo/*.json`
- 配件数据 `cgc_data/attachments/*.json`
- 客户端枪械显示 `assets/*/display/guns/*.json`

未建模的字段会完整保留并随 CGC 数据同步下发，供后续功能或脚本读取。

## 字段

| 字段 | 类型 | 适用位置 | 说明 |
| --- | --- | --- | --- |
| `hidden` | boolean | 枪械数据 | 兼容 GunsmithLib 枪械隐藏标记；CGC 原生仍以索引 `hide_in_game` 控制创造标签页显示 |
| `attribute_modifiers` | array | 枪械数据 / 配件数据 | 枪械与配件的属性修饰器，见下文 |
| `raytrace_control` | object | 枪械数据 / 弹药索引 | 控制子弹忽略 / 阻挡的方块，见下文 |
| `ricochet` | object | 枪械数据 / 弹药索引 | 控制子弹跳弹，见下文 |
| `screen_shake` | object | 枪械数据 | 开火 / 命中 / 命中环境 / 爆炸触发的镜头震动，见下文 |
| `damage_source_control` | object | 枪械数据 / 弹药索引 | 替换子弹与爆炸伤害类型、注入伤害类型标签，见下文 |
| `potion_effects` | array | 枪械数据 / 配件数据 / 弹药索引 | 命中施加与爆炸药水云使用的药水效果列表，见下文 |
| `area_effect_cloud_duration` | integer | 枪械数据 / 配件数据 / 弹药索引 | 爆炸药水云持续时间（刻），默认 `600`，见下文 |
| `area_effect_cloud_min_size_rate` | number | 枪械数据 / 配件数据 / 弹药索引 | 爆炸药水云结束时保留的最小半径比例，默认 `0`，见下文 |
| `descriptional_affixes` | object | 客户端枪械显示 | Tooltip 描述性词缀文本行，见下文 |

扩展 JSON 类型错误会在资源加载阶段报错并在日志中定位到对应资源。

## 枪械属性（`attribute_modifiers`）

```json5
"gunsmithlib_extension": {
  "attribute_modifiers": [
    {
      "attribute": "gunsmithlib:headshot_multiplier",
      "id": "928c3d3d-b850-4604-824b-b31a4dc01b38",
      "name": "Scope",
      "amount": 0.5,
      "operation": "ADDITION"
    }
  ]
}
```

- 适用位置：枪械数据 / 配件数据；`attribute` 支持原版与 `gunsmithlib:*` 属性，`id` 为 UUID 字符串，`name` 可选（默认 `Gun / Attachment`），`amount` 可为数字或数字字符串，`operation` 可选（`ADDITION` / `MULTIPLY_BASE` / `MULTIPLY_TOTAL`，默认 `ADDITION`，大小写不敏感）
- 合并规则：枪械与已安装配件（含内置配件）的修饰器按 `(属性, 运算模式)` 合并后作为主手物品属性；`ADDITION` / `MULTIPLY_BASE` 数值相加，`MULTIPLY_TOTAL` 按 `(1 + a) × (1 + b) - 1` 合并；枪械物品 NBT 含 `AttributeModifiers` 列表时跳过枪械自身修饰器，仅叠加配件；未知属性在加载后跳过，非法条目在资源加载阶段报错
- 属性（默认值 / 范围）：
  - `gunsmithlib:bullet_damage`：0 / 任意实数，单个弹片射击伤害
  - `gunsmithlib:armor_piercing_ratio`：0 / [0, 1]，穿甲率
  - `gunsmithlib:headshot_multiplier`：1 / 任意实数，爆头倍率
  - `gunsmithlib:bullet_speed`：0 / 任意实数，子弹速度（格/刻）
  - `gunsmithlib:horz_recoil` / `gunsmithlib:vert_recoil`：1 / 任意实数，横向 / 纵向后坐力倍率
  - `gunsmithlib:rpm`：300 / [1, 1200]，射速（发/分钟）
  - `gunsmithlib:ammo_capacity`：30 / [0, 2147483647]，弹匣容量（仅物品属性生效，背包供弹时忽略）
  - `gunsmithlib:reload_speed`：1 / [0, +∞)，换弹速度倍率
  - `gunsmithlib:aim_lock_range`：0 / [0, 1024]；`gunsmithlib:aim_lock_angle`：0 / [0, 360]，火控锁定属性（仅注册，火控玩法接入前不生效）
- 联动：`bullet_damage`、`headshot_multiplier`、`armor_piercing_ratio`、`bullet_speed`、`rpm`、`horz_recoil`、`vert_recoil`、`reload_speed` 与 `ammo_capacity` 分别接入 CGC 修饰器缓存、换弹进度与弹匣容量；COMMON 配置 `use_attack_damage`（默认 `true`，`config/cgcmgunlib-common.toml`）开启时，枪械基础伤害先按 `minecraft:generic.attack_damage` 求值，再作为 `gunsmithlib:bullet_damage` 基础值
- 配件 Tooltip 追加 `作为配件安装时：` 及属性修饰器文本；枪械 Tooltip 的伤害 / 穿甲 / 爆头数值修正待 CGC 提供基础信息部件后实现（当前可能由原版属性行显示合并属性）

## Crossfire 状态效果

- 注册状态效果 `gunsmithlib:crossfire`（“交叉火力”，BENEFICIAL，浅灰）
- 每级按 `crossfire_buff_power × (amplifier + 1)` 提升 `gunsmithlib:bullet_damage`（`MULTIPLY_TOTAL`），默认 `crossfire_buff_power = 0.3`，即 I 级 +30%、II 级 +60%
- `crossfire_buff_power` 为 COMMON 配置（默认 `0.3`，范围 `Double.MIN_NORMAL` ~ `Double.MAX_VALUE`）；配置在属性修饰值计算时实时读取
- 复用原版状态效果属性修饰器生命周期（施加、`forceAddEffect`、更新、到期 / 移除 / 清除）；效果图标与名称按原版同步，伤害在服务端按射手属性结算（`bullet_damage` 与上游一致不同步）

## 描述性词缀（`descriptional_affixes`）

```json
"gunsmithlib_extension": {
  "descriptional_affixes": {
    "before": ["gunsmithlib.affix.before_example"],
    "replace": ["gunsmithlib.affix.custom_only"],
    "after": ["gunsmithlib.affix.after_example"]
  }
}
```

- `before` / `after` / `replace`：字符串数组，元素为本地化键；缺失字段不渲染
- 渲染顺序：`before` → `replace`（未配置 `replace` 时改用内置词缀）→ `after`
- 默认在文本前加 `gunsmithlib.affix.prefix` 前缀；对应本地化文本以 `§|` 开头时视为自带前缀，不再重复添加
- 内置词缀：提前安装 TaCZ Arcana 提示、爆炸、可编程爆炸、破片 / 集群炸弹、异常状态、辅助瞄准 / 导弹、可充电、高温、盾牌（按 CGC 扩展原始数据与枪械数据自动判断；对应玩法系统尚未实现时仅反映数据）
- 详细占位符与配置见 [客户端 Tooltip 与占位符](Client-tooltip-and-placeholders)

## 射线检测控制（`raytrace_control`）

```json
"gunsmithlib_extension": {
  "raytrace_control": {
    "ignores": ["#tacz:bullet_ignore", "minecraft:glass"],
    "obstructs": ["minecraft:iron_bars"]
  }
}
```

- `ignores`：子弹射线忽略的方块列表，默认为 `["#tacz:bullet_ignore"]`（映射为 CGC 方块穿透标签）
- `obstructs`：必定阻挡子弹的方块列表，默认为空
- 列表项支持方块 ID 或 `#namespace:tag` 方块标签
- 优先级：`obstructs` > `ignores` > CGC 全局方块穿透规则；枪械数据优先于弹药索引

## 跳弹（`ricochet`）

```json
"gunsmithlib_extension": {
  "ricochet": {
    "min_angle_of_incidence": 10,
    "max_ricochet_times": 1,
    "gravity_scale": 1,
    "min_bounciness": 0.25,
    "max_bounciness": 1
  }
}
```

- `min_angle_of_incidence`：最小入射角（度），入射角更小时不反弹，默认 `0`
- `max_ricochet_times`：最大反弹次数，默认 `1`
- `gravity_scale`：首次反弹后的重力缩放，默认 `1`
- `min_bounciness` / `max_bounciness`：按入射角插值的子弹弹力范围，默认 `0.25` ~ `1`
- 方块材质弹力按方块标签 / 声音类型估算（金块 0.6，黏液 / 蜂蜜 / 细雪 0，沙子 0.05，羊毛 0.1，泥土 / 草 0.125，木头 0.25，铜 0.75，金属 / 铁砧 0.8，远古残骸 0.9，下界合金块 0.95，默认 0.5）；反弹后速度不超过 0.1 时视作嵌入
- 优先级：枪械数据优先于弹药索引；可被 `ProjectileHitBlockEvent` 取消或 `RicochetEvent` 取消 / 调整弹力

## 屏幕震动（`screen_shake`）

```json
"gunsmithlib_extension": {
  "screen_shake": {
    "on_shoot": { "base_power": 20, "range": 32, "magnitude_yaw": 0.5, "magnitude_pitch": 1, "magnitude_roll": 0.5 },
    "on_hit": { "magnitude_yaw": 0.3, "magnitude_pitch": 0.6, "magnitude_roll": 0.3 },
    "on_impact": { "range": 24 },
    "on_explosion": { "base_power": 30, "translation_magnitude_x": 0.05, "translation_magnitude_y": 0.05, "translation_magnitude_z": 0.05 }
  }
}
```

- `on_shoot`：开火时对射手与范围内玩家触发
- `on_hit`：子弹命中玩家时仅对该命中玩家触发
- `on_impact`：子弹命中方块 / 实体时对范围内玩家触发
- `on_explosion`：子弹爆炸时对范围内玩家触发，为空时回退 `on_impact`
- 条目参数（括号内为默认值）：`base_power`（20）、`range`（32 格）、`magnitude_yaw`（0.5）、`magnitude_pitch`（1）、`magnitude_roll`（0.5）、`intensity`（1.3）、`restitution`（0.08）、`drag`（0.3）、`translation_magnitude_x` / `translation_magnitude_y` / `translation_magnitude_z`（0）
- 震动强度按目标到震源距离平方衰减并受 `range` 截断，单次强度上限 45；`intensity` 同时缩放有效振幅与上限（旋转上限 `45 × intensity` 度，相机位移上限 `1.8 × intensity` 格）
- 客户端最多同时维护 32 个震动处理器，以弹簧-阻尼模拟衰减并随时间抖动；`translation_magnitude_*` 对应相机左右 / 上下 / 前后方向位移
- 本模组内置弹簧-阻尼模拟，不需要安装 Ritchie's Projectile Library

## 伤害来源控制（`damage_source_control`）

```json
"gunsmithlib_extension": {
  "damage_source_control": {
    "master_type": "minecraft:on_fire",
    "master_type_ap": "minecraft:on_fire",
    "master_type_explosion": "minecraft:explosion",
    "inject_is": ["#minecraft:bypasses_armor"],
    "inject_is_not": ["#minecraft:is_fire"]
  }
}
```

- `master_type`：替换子弹普通伤害的伤害类型；`master_type_ap`：替换穿甲段伤害的伤害类型（保留兼容，上游已标记弃用）；`master_type_explosion`：替换爆炸伤害的伤害类型。值为伤害类型资源位置，未注册或非法类型记录日志并保留原伤害类型
- `inject_is` / `inject_is_not`：向最终伤害源注入 / 屏蔽伤害类型标签的数组；**仅支持 `#namespace:tag`**，条目以 `#` 开头写入标签，非 `#` 条目在资源加载阶段记录错误日志并忽略；`inject_is_not` 优先于 `inject_is`，覆盖判定不传递到未显式注入的标签
- 命中玩家目标为创造模式时跳过 `#minecraft:bypasses_invulnerability` 注入
- 子弹命中与爆炸均可注入；枪械数据优先于弹药索引
- COMMON 配置 `remove_explosion_iframe`（`config/cgcmgunlib-common.toml`，默认 `true`）：为 `true` 时 CGC 枪械爆炸伤害源自动注入 `#minecraft:bypasses_cooldown`，使爆炸无视受击无敌帧
- 替换为其他伤害类型后，原 CGC 伤害类型自带的 `customgun:*` 标签不再自动具备，需要时通过 `inject_is` 显式注入

## 药水效果与 3D 药水云（`potion_effects`）

```json
"gunsmithlib_extension": {
  "potion_effects": [
    {
      "effect_id": "minecraft:slowness",
      "duration": 100,
      "level": 2,
      "is_ambient": false,
      "visible": true,
      "show_icon": true,
      "chance": 0.5,
      "max_stack_level": 4,
      "force": false,
      "area_cloud_chance": 1,
      "area_cloud_level": 1
    }
  ],
  "area_effect_cloud_duration": 200,
  "area_effect_cloud_min_size_rate": 0.25
}
```

- `potion_effects`：药水效果对象数组；必填 `effect_id`（状态效果资源位置），`duration` 默认 `20` 刻，`level` 默认 `1`，`is_ambient` 默认 `false`，`visible` 默认 `true`，`show_icon` 默认 `true`，`chance` 默认 `1`，`max_stack_level` 默认 `0`（不叠加，直接覆盖为配置等级），`force` 默认 `false`；可选 `area_cloud_chance` / `area_cloud_level`（爆炸药水云检定用，缺省回退 `chance` / `level`）
- 汇总与缓存：子弹发射时汇总枪械数据、已安装 / 内置配件与弹药索引中的效果并缓存到子弹（随子弹 NBT 保存 / 读取）；`area_effect_cloud_duration`（默认 `600` 刻）与 `area_effect_cloud_min_size_rate`（默认 `0`）在各扩展间取最大值
- 命中施加：子弹命中生物时按 `chance` 判定后施加效果；`max_stack_level > 0` 时按已有等级叠加等级并夹取到上限；`force: true` 绕过生物的效果免疫（如亡灵对中毒 / 再生）强制施加
- 爆炸药水云：子弹爆炸时，若配置了效果且 `area_effect_cloud_duration > 0`，在爆炸位置生成 `gunsmithlib:area_effect_cloud_3d`，初始半径等于爆炸范围，持续指定刻数并线性收缩到初始半径的 `min_size_rate` 比例；范围判定为 3D 球体，客户端显示球形粒子且不显示原版 2D 圆盘粒子
- 药水云生成时按 `area_cloud_chance` / `area_cloud_level` 逐条检定效果；全部检定失败时不生成药水云；云内效果由原版药水云逻辑施加，`force` 在云内不生效

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`：通过物品查询 CGC 索引实例
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`：构造仅用于查询数据的物品
- `Gunsmith.magicReload`：按 CGC 供弹语义即时装填（仅弹匣供弹，支持 `MagicReloadOptions.ALLOW_OVERFLOW`）
- `Gunsmith.getProximityMuzzlePos` / `hasScope`：枪口近似位置与瞄具检测
- 通过 `GunsmithLibExtensions.get` 可从 CGC 数据对象读取扩展数据

# English
> wiki version: `0.0.0`.9

## Data locations

The following CGC resource JSON files accept a `gunsmithlib_extension` object:

- Gun data: `cgc_data/guns/*.json`
- Ammo index: `cgc_index/ammo/*.json`
- Attachment data: `cgc_data/attachments/*.json`
- Client gun display: `assets/*/display/guns/*.json`

Fields without dedicated handling are preserved verbatim and synced through CGC's existing data synchronization.

## Fields

| Field | Type | Location | Description |
| --- | --- | --- | --- |
| `hidden` | boolean | Gun data | Compatible with GunsmithLib's gun hidden flag; CGC still uses index `hide_in_game` for creative tab visibility |
| `attribute_modifiers` | array | Gun data / Attachment data | Attribute modifiers on guns and attachments, see below |
| `raytrace_control` | object | Gun data / ammo index | Controls blocks ignored / obstructed by bullets, see below |
| `ricochet` | object | Gun data / ammo index | Controls bullet ricochet, see below |
| `screen_shake` | object | Gun data | Camera shake on shoot / hit / impact / explosion, see below |
| `damage_source_control` | object | Gun data / ammo index | Replaces bullet and explosion damage types and injects damage type tags, see below |
| `potion_effects` | array | Gun data / Attachment data / ammo index | Potion effect list for hit application and explosion area effect clouds, see below |
| `area_effect_cloud_duration` | integer | Gun data / Attachment data / ammo index | Explosion area effect cloud duration in ticks, default `600`, see below |
| `area_effect_cloud_min_size_rate` | number | Gun data / Attachment data / ammo index | Minimum radius ratio remaining when the explosion cloud expires, default `0`, see below |
| `descriptional_affixes` | object | Client gun display | Tooltip descriptive affix text lines, see below |

Invalid extension JSON types fail resource loading with the offending resource and field reported in the log.

## Gun attributes (`attribute_modifiers`)

```json5
"gunsmithlib_extension": {
  "attribute_modifiers": [
    {
      "attribute": "gunsmithlib:headshot_multiplier",
      "id": "928c3d3d-b850-4604-824b-b31a4dc01b38",
      "name": "Scope",
      "amount": 0.5,
      "operation": "ADDITION"
    }
  ]
}
```

- Locations: gun data / attachment data; `attribute` accepts vanilla and `gunsmithlib:*` attributes, `id` is a UUID string, `name` is optional (default `Gun / Attachment`), `amount` accepts a number or numeric string, `operation` is optional (`ADDITION` / `MULTIPLY_BASE` / `MULTIPLY_TOTAL`, default `ADDITION`, case-insensitive)
- Merge rules: gun and installed attachment (including built-in) modifiers are merged by `(attribute, operation)` into mainhand item attributes; `ADDITION` / `MULTIPLY_BASE` amounts are summed, `MULTIPLY_TOTAL` uses `(1 + a) × (1 + b) - 1`; if gun item NBT already has an `AttributeModifiers` list, gun modifiers are skipped and only attachments are added; unknown attributes are skipped after loading, invalid entries fail resource loading
- Attributes (default / range):
  - `gunsmithlib:bullet_damage`: 0 / any real number, gunshot damage per shrapnel
  - `gunsmithlib:armor_piercing_ratio`: 0 / [0, 1], armor piercing ratio
  - `gunsmithlib:headshot_multiplier`: 1 / any real number, headshot multiplier
  - `gunsmithlib:bullet_speed`: 0 / any real number, bullet speed in blocks/tick
  - `gunsmithlib:horz_recoil` / `gunsmithlib:vert_recoil`: 1 / any real number, horizontal / vertical recoil multiplier
  - `gunsmithlib:rpm`: 300 / [1, 1200], rounds per minute
  - `gunsmithlib:ammo_capacity`: 30 / [0, 2147483647], magazine capacity (item attribute only; ignored for inventory-fed guns)
  - `gunsmithlib:reload_speed`: 1 / [0, +∞), reload speed multiplier
  - `gunsmithlib:aim_lock_range`: 0 / [0, 1024]; `gunsmithlib:aim_lock_angle`: 0 / [0, 360], fire-control lock attributes (registered only; inactive until fire-control gameplay is implemented)
- Integration: `bullet_damage`, `headshot_multiplier`, `armor_piercing_ratio`, `bullet_speed`, `rpm`, `horz_recoil`, `vert_recoil`, `reload_speed` and `ammo_capacity` feed the CGC modifier cache, reload progress and magazine capacity respectively; when the COMMON config `use_attack_damage` (default `true`, `config/cgcmgunlib-common.toml`) is enabled, base gun damage is evaluated through `minecraft:generic.attack_damage` before being used as the base for `gunsmithlib:bullet_damage`
- Attachment tooltips append `When Installed:` and the attribute modifier lines; gun tooltip damage / armor piercing / headshot number adjustments are deferred until CGC provides a base info part (merged attributes may currently appear as vanilla attribute lines)

## Crossfire effect

- Registers status effect `gunsmithlib:crossfire` ("Crossfire", BENEFICIAL, light gray)
- Each level scales `gunsmithlib:bullet_damage` by `crossfire_buff_power × (amplifier + 1)` (`MULTIPLY_TOTAL`); default `crossfire_buff_power = 0.3`, i.e. +30% at level I and +60% at level II
- `crossfire_buff_power` is a COMMON config (default `0.3`, range `Double.MIN_NORMAL` ~ `Double.MAX_VALUE`); the value is read live when attribute modifier values are computed
- Uses the vanilla effect attribute modifier lifecycle (apply, `forceAddEffect`, update, expiration / removal / clearing); effect icon and name sync via vanilla, damage is calculated server-side from shooter attributes (`bullet_damage` is not synced, matching upstream)

## Descriptive affixes (`descriptional_affixes`)

```json
"gunsmithlib_extension": {
  "descriptional_affixes": {
    "before": ["gunsmithlib.affix.before_example"],
    "replace": ["gunsmithlib.affix.custom_only"],
    "after": ["gunsmithlib.affix.after_example"]
  }
}
```

- `before` / `after` / `replace`: string arrays of localization keys; missing fields are not rendered
- Render order: `before` → `replace` (or built-in affixes when `replace` is absent) → `after`
- The `gunsmithlib.affix.prefix` prefix is added by default; localized text starting with `§|` is treated as already prefixed
- Built-in affixes: TaCZ Arcana install hint, explosive, programmable ammo, fragments / cluster bomb, debuff, aim assist / missile, chargeable, heat, shield (inferred from raw CGC extension JSON and gun data; data-only while the corresponding gameplay systems are not implemented)
- See [Client tooltip and placeholders](Client-tooltip-and-placeholders#English) for placeholders and configuration

## Raytrace control (`raytrace_control`)

```json
"gunsmithlib_extension": {
  "raytrace_control": {
    "ignores": ["#tacz:bullet_ignore", "minecraft:glass"],
    "obstructs": ["minecraft:iron_bars"]
  }
}
```

- `ignores`: blocks ignored by bullet ray tracing; defaults to `["#tacz:bullet_ignore"]` (mapped to CGC's block passthrough tag)
- `obstructs`: blocks that always obstruct bullets; empty by default
- Entries accept block IDs or `#namespace:tag` block tags
- Priority: `obstructs` > `ignores` > CGC global block passthrough rules; gun data takes priority over ammo index

## Ricochet (`ricochet`)

```json
"gunsmithlib_extension": {
  "ricochet": {
    "min_angle_of_incidence": 10,
    "max_ricochet_times": 1,
    "gravity_scale": 1,
    "min_bounciness": 0.25,
    "max_bounciness": 1
  }
}
```

- `min_angle_of_incidence`: minimum angle of incidence in degrees; smaller angles do not ricochet, default `0`
- `max_ricochet_times`: maximum number of ricochets, default `1`
- `gravity_scale`: gravity multiplier after the first ricochet, default `1`
- `min_bounciness` / `max_bounciness`: bullet bounciness range interpolated by incidence angle, default `0.25` ~ `1`
- Material bounciness is estimated from block tags / sound type (gold block 0.6, slime / honey / powder snow 0, sand 0.05, wool 0.1, dirt / grass 0.125, wood 0.25, copper 0.75, metal / anvil 0.8, ancient debris 0.9, netherite block 0.95, default 0.5); post-ricochet speed <= 0.1 embeds the bullet
- Priority: gun data over ammo index; a `ProjectileHitBlockEvent` or `RicochetEvent` handler can cancel or adjust bounciness

## Screen shake (`screen_shake`)

```json
"gunsmithlib_extension": {
  "screen_shake": {
    "on_shoot": { "base_power": 20, "range": 32, "magnitude_yaw": 0.5, "magnitude_pitch": 1, "magnitude_roll": 0.5 },
    "on_hit": { "magnitude_yaw": 0.3, "magnitude_pitch": 0.6, "magnitude_roll": 0.3 },
    "on_impact": { "range": 24 },
    "on_explosion": { "base_power": 30, "translation_magnitude_x": 0.05, "translation_magnitude_y": 0.05, "translation_magnitude_z": 0.05 }
  }
}
```

- `on_shoot`: triggered for the shooter and nearby players when firing
- `on_hit`: triggered only for the hit player when a bullet hits a player
- `on_impact`: triggered for nearby players when a bullet hits a block / entity
- `on_explosion`: triggered for nearby players when a bullet explodes; falls back to `on_impact` when empty
- Entry parameters (defaults in parentheses): `base_power` (20), `range` (32 blocks), `magnitude_yaw` (0.5), `magnitude_pitch` (1), `magnitude_roll` (0.5), `intensity` (1.3), `restitution` (0.08), `drag` (0.3), `translation_magnitude_x` / `translation_magnitude_y` / `translation_magnitude_z` (0)
- Strength falls off with squared distance from the source and is cut off by `range`, capped at 45; `intensity` scales both effective amplitude and caps (rotation cap `45 × intensity` degrees, camera translation cap `1.8 × intensity` blocks)
- The client keeps up to 32 concurrent shake handlers simulated with a spring-damper; `translation_magnitude_*` correspond to camera left-right / up-down / forward-backward offsets
- The spring-damper simulation is built into this mod; Ritchie's Projectile Library is not required

## Damage source control (`damage_source_control`)

```json
"gunsmithlib_extension": {
  "damage_source_control": {
    "master_type": "minecraft:on_fire",
    "master_type_ap": "minecraft:on_fire",
    "master_type_explosion": "minecraft:explosion",
    "inject_is": ["#minecraft:bypasses_armor"],
    "inject_is_not": ["#minecraft:is_fire"]
  }
}
```

- `master_type`: damage type replacing the normal bullet damage; `master_type_ap`: damage type replacing armor-piercing damage (kept for compatibility, deprecated upstream); `master_type_explosion`: damage type replacing explosion damage. Values are damage type resource locations; unregistered or invalid types log an error and keep the original damage type
- `inject_is` / `inject_is_not`: tag arrays injected into / excluded from the final damage source; **only `#namespace:tag` entries are supported**, entries starting with `#` are written as tags, non-`#` entries log an error during resource loading and are ignored; `inject_is_not` takes priority over `inject_is`, and overrides are not transitive beyond explicitly injected tags
- When the hit target is a creative-mode player, `#minecraft:bypasses_invulnerability` injection is skipped
- Applies to both bullet hits and explosions; gun data takes priority over the ammo index
- COMMON config `remove_explosion_iframe` (`config/cgcmgunlib-common.toml`, default `true`): when `true`, CGC gun explosion damage sources automatically receive `#minecraft:bypasses_cooldown` so explosions ignore hurt invulnerability ticks
- Replacing the damage type removes the original CGC `customgun:*` tags; inject them explicitly through `inject_is` when needed

## Potion effects and 3D area effect clouds (`potion_effects`)

```json
"gunsmithlib_extension": {
  "potion_effects": [
    {
      "effect_id": "minecraft:slowness",
      "duration": 100,
      "level": 2,
      "is_ambient": false,
      "visible": true,
      "show_icon": true,
      "chance": 0.5,
      "max_stack_level": 4,
      "force": false,
      "area_cloud_chance": 1,
      "area_cloud_level": 1
    }
  ],
  "area_effect_cloud_duration": 200,
  "area_effect_cloud_min_size_rate": 0.25
}
```

- `potion_effects`: array of potion effect objects; `effect_id` (status effect resource location) is required; `duration` defaults to `20` ticks, `level` to `1`, `is_ambient` to `false`, `visible` to `true`, `show_icon` to `true`, `chance` to `1`, `max_stack_level` to `0` (no stacking, overwritten with the configured level), `force` to `false`; optional `area_cloud_chance` / `area_cloud_level` (used for explosion cloud rolls, fall back to `chance` / `level`)
- Aggregation and caching: effects from gun data, installed / built-in attachments and the ammo index are aggregated when the bullet is launched and cached on the bullet (saved / loaded with bullet NBT); `area_effect_cloud_duration` (default `600` ticks) and `area_effect_cloud_min_size_rate` (default `0`) take the maximum across extensions
- Hit application: when a bullet hits a living entity, each effect is rolled against `chance` and applied; when `max_stack_level > 0`, levels stack with the existing level and clamp to the cap; `force: true` bypasses effect immunity (e.g. undead immunity to poison / regeneration)
- Explosion area effect cloud: when the bullet explodes with configured effects and `area_effect_cloud_duration > 0`, `gunsmithlib:area_effect_cloud_3d` spawns at the explosion position with initial radius equal to the explosion range, lasts the configured ticks and shrinks linearly to `min_size_rate` of the initial radius; range checks use a 3D sphere and the client renders spherical particles instead of the vanilla 2D disc particles
- On cloud spawn, effects are rolled individually with `area_cloud_chance` / `area_cloud_level`; no cloud is spawned if all rolls fail; effects inside the cloud are applied by vanilla area effect cloud logic, where `force` does not apply

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`: query CGC index instances from item stacks
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`: create item stacks for data lookup only
- `Gunsmith.magicReload`: instant reload following CGC ammo feed semantics (magazine feed only, supports `MagicReloadOptions.ALLOW_OVERFLOW`)
- `Gunsmith.getProximityMuzzlePos` / `hasScope`: approximate muzzle position and scope detection
- `GunsmithLibExtensions.get` reads extension data from CGC data objects
