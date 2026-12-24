[English](#English)

# GunsmithLib 数据扩展
> wiki 版本：`0.0.0`.4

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

扩展 JSON 类型错误会在资源加载阶段报错并在日志中定位到对应资源。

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

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`：通过物品查询 CGC 索引实例
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`：构造仅用于查询数据的物品
- `Gunsmith.magicReload`：按 CGC 供弹语义即时装填（仅弹匣供弹，支持 `MagicReloadOptions.ALLOW_OVERFLOW`）
- `Gunsmith.getProximityMuzzlePos` / `hasScope`：枪口近似位置与瞄具检测
- 通过 `GunsmithLibExtensions.get` 可从 CGC 数据对象读取扩展数据

# English
> wiki version: `0.0.0`.4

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

Invalid extension JSON types fail resource loading with the offending resource and field reported in the log.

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

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`: query CGC index instances from item stacks
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`: create item stacks for data lookup only
- `Gunsmith.magicReload`: instant reload following CGC ammo feed semantics (magazine feed only, supports `MagicReloadOptions.ALLOW_OVERFLOW`)
- `Gunsmith.getProximityMuzzlePos` / `hasScope`: approximate muzzle position and scope detection
- `GunsmithLibExtensions.get` reads extension data from CGC data objects
