[English](#English)

# GunsmithLib 数据扩展
> wiki 版本：`0.0.0`.7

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
| `raytrace_control` | object | 枪械数据 / 弹药索引 | 控制子弹忽略 / 阻挡的方块，见下文 |
| `ricochet` | object | 枪械数据 / 弹药索引 | 控制子弹跳弹，见下文 |
| `screen_shake` | object | 枪械数据 | 开火 / 命中 / 命中环境 / 爆炸触发的镜头震动，见下文 |
| `descriptional_affixes` | object | 客户端枪械显示 | Tooltip 描述性词缀文本行，见下文 |

扩展 JSON 类型错误会在资源加载阶段报错并在日志中定位到对应资源。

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

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`：通过物品查询 CGC 索引实例
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`：构造仅用于查询数据的物品
- `Gunsmith.magicReload`：按 CGC 供弹语义即时装填（仅弹匣供弹，支持 `MagicReloadOptions.ALLOW_OVERFLOW`）
- `Gunsmith.getProximityMuzzlePos` / `hasScope`：枪口近似位置与瞄具检测
- 通过 `GunsmithLibExtensions.get` 可从 CGC 数据对象读取扩展数据

# English
> wiki version: `0.0.0`.7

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
| `raytrace_control` | object | Gun data / ammo index | Controls blocks ignored / obstructed by bullets, see below |
| `ricochet` | object | Gun data / ammo index | Controls bullet ricochet, see below |
| `screen_shake` | object | Gun data | Camera shake on shoot / hit / impact / explosion, see below |
| `descriptional_affixes` | object | Client gun display | Tooltip descriptive affix text lines, see below |

Invalid extension JSON types fail resource loading with the offending resource and field reported in the log.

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

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`: query CGC index instances from item stacks
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`: create item stacks for data lookup only
- `Gunsmith.magicReload`: instant reload following CGC ammo feed semantics (magazine feed only, supports `MagicReloadOptions.ALLOW_OVERFLOW`)
- `Gunsmith.getProximityMuzzlePos` / `hasScope`: approximate muzzle position and scope detection
- `GunsmithLibExtensions.get` reads extension data from CGC data objects
