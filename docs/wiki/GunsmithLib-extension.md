[English](#English)

# GunsmithLib 数据扩展
> wiki 版本：`0.0.0`.1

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
| `raytrace_control` | object | 枪械数据 / 弹药索引 | 见后续射线检测控制文档 |
| `ricochet` | object | 枪械数据 / 弹药索引 | 见后续跳弹文档 |

扩展 JSON 类型错误会在资源加载阶段报错并在日志中定位到对应资源。

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`：通过物品查询 CGC 索引实例
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`：构造仅用于查询数据的物品
- `Gunsmith.magicReload`：按 CGC 供弹语义即时装填（仅弹匣供弹，支持 `MagicReloadOptions.ALLOW_OVERFLOW`）
- `Gunsmith.getProximityMuzzlePos` / `hasScope`：枪口近似位置与瞄具检测
- 通过 `GunsmithLibExtensions.get` 可从 CGC 数据对象读取扩展数据

# English
> wiki version: `0.0.0`.1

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
| `raytrace_control` | object | Gun data / ammo index | See the raytrace control documentation |
| `ricochet` | object | Gun data / ammo index | See the ricochet documentation |

Invalid extension JSON types fail resource loading with the offending resource and field reported in the log.

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`: query CGC index instances from item stacks
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`: create item stacks for data lookup only
- `Gunsmith.magicReload`: instant reload following CGC ammo feed semantics (magazine feed only, supports `MagicReloadOptions.ALLOW_OVERFLOW`)
- `Gunsmith.getProximityMuzzlePos` / `hasScope`: approximate muzzle position and scope detection
- `GunsmithLibExtensions.get` reads extension data from CGC data objects
