[English](#English)

# 内容与配方
> wiki 版本：`0.0.0`.6

## 内容方块与物品

注册以下建筑方块、对应 `BlockItem` 与音符盒乐器声音（沿用 `gunsmithlib` 命名空间以兼容上游资源 / 数据包）：

| 注册名 | 类型 | 说明 |
| --- | --- | --- |
| `gunsmithlib:gun_steel_block` | 普通方块 / 方块物品 | 音符盒乐器声音 `gunsmithlib:note_block_instrument.gun_steel_block`，乐器 `iron_xylophone` |
| `gunsmithlib:giga_ammo_block` | 可朝向方块（默认朝上） / 方块物品 | 音符盒乐器声音 `gunsmithlib:note_block_instrument.giga_ammo_block` |

- 两个方块均可在创造模式“建筑方块”标签页中找到，并加入 `forge:storage_blocks`、`minecraft:mineable/pickaxe`、`minecraft:needs_stone_tool` 标签。
- 放置音符盒时，将对应方块放在音符盒**下方**即可在音符盒发声时使用自定义乐器声音。
- 两个物品均为粒子纹理回退方块物品：高级 Tooltip 在没有自定义 Lore 时提示其可作为粒子纹理使用。
- CGC 枪械 / 配件物品的物品粒子默认取 `gunsmithlib:gun_steel_block` 的粒子模型，弹药物品取 `gunsmithlib:giga_ammo_block` 的粒子模型，避免 `builtin/entity` 模型缺失粒子图标的问题。
- 本模组不附带原 GunsmithLib 的美术 / 音效资产；模型与声音路径沿用 `gunsmithlib` 命名空间，贴图与音频文件需由资源包提供（`assets/gunsmithlib/textures/block/...`、`assets/gunsmithlib/sounds/note_block_instrument/...`）。

## 锻造台内容 ID 转换配方

配方类型 `gunsmithlib:smithing_transform_tacz_content_id`：

```json
{
  "type": "gunsmithlib:smithing_transform_tacz_content_id",
  "template": { "item": "minecraft:netherite_upgrade_smithing_template" },
  "base": { "type": "forge:partial_nbt", "item": "customgun:gun", "nbt": { "gun_rl": "namespace:old_gun" } },
  "addition": { "item": "minecraft:netherite_ingot" },
  "tacz_content_type": "gun",
  "result_id": "namespace:new_gun"
}
```

- `tacz_content_type`：`gun` / `ammo` / `attachment`（不区分大小写）
- `result_id`：转换后的内容 ID；产物为复制输入物品并改写内容 ID，枪械同时按目标枪械数据初始化默认开火模式
- 枪械有子弹时仅在转换前后弹药种类一致且总弹药量不超过目标枪械总弹容量时才能转换；弹尽时总是允许转换

## 战利品函数与条件

战利品函数：

| ID | 字段 | 说明 |
| --- | --- | --- |
| `gunsmithlib:init_gun_info` | `gun_id`，可选 `ammo`（数量提供器，默认 `0`） | 设置枪械 ID，并初始化默认开火模式、总弹药量与热量 |
| `gunsmithlib:init_ammo_info` | `ammo_id` | 设置弹药 ID |
| `gunsmithlib:init_attachment_info` | `attachment_id` | 设置配件 ID |

战利品条件：

| ID | 字段 | 说明 |
| --- | --- | --- |
| `gunsmithlib:is_gun_installed` | `gun_id` | 对应枪械是否已安装 |
| `gunsmithlib:is_ammo_installed` | `ammo_id` | 对应弹药是否已安装 |
| `gunsmithlib:is_gun_installed_in_database` | `attachment_id` | 对应配件是否已安装（沿用上游实际注册 ID，注意前缀为 `is_gun_`） |

Java API：`GunContentType`、`GunRecipeSerializers`、`GunLootFunctions` 提供类型 ID 读写、配方序列化器常量与战利品函数 / 条件构建器。

# English
> wiki version: `0.0.0`.6

## Content blocks and items

The following building blocks, their `BlockItem`s and note block instrument sounds are registered (using the `gunsmithlib` namespace to stay compatible with upstream resources / data packs):

| Registry name | Type | Notes |
| --- | --- | --- |
| `gunsmithlib:gun_steel_block` | Block / block item | Note block sound `gunsmithlib:note_block_instrument.gun_steel_block`, instrument `iron_xylophone` |
| `gunsmithlib:giga_ammo_block` | Directional block (defaults to up) / block item | Note block sound `gunsmithlib:note_block_instrument.giga_ammo_block` |

- Both blocks appear in the vanilla Building Blocks creative tab and are added to `forge:storage_blocks`, `minecraft:mineable/pickaxe` and `minecraft:needs_stone_tool` tags.
- Place the block **below** a note block to use the custom instrument sound when the note block plays.
- Both items are particle texture fallback block items: their advanced tooltip shows a hint when no custom lore is present.
- CGC gun / attachment item particles use the `gunsmithlib:gun_steel_block` particle model and ammo item particles use `gunsmithlib:giga_ammo_block`, avoiding missing particle icons from `builtin/entity` models.
- This mod does not bundle original GunsmithLib art / audio assets; model and sound paths use the `gunsmithlib` namespace, and textures / audio files must be supplied by a resource pack (`assets/gunsmithlib/textures/block/...`, `assets/gunsmithlib/sounds/note_block_instrument/...`).

## Smithing table content ID transform recipe

Recipe type `gunsmithlib:smithing_transform_tacz_content_id`:

```json
{
  "type": "gunsmithlib:smithing_transform_tacz_content_id",
  "template": { "item": "minecraft:netherite_upgrade_smithing_template" },
  "base": { "type": "forge:partial_nbt", "item": "customgun:gun", "nbt": { "gun_rl": "namespace:old_gun" } },
  "addition": { "item": "minecraft:netherite_ingot" },
  "tacz_content_type": "gun",
  "result_id": "namespace:new_gun"
}
```

- `tacz_content_type`: `gun` / `ammo` / `attachment` (case-insensitive)
- `result_id`: the resulting content ID; the output copies the input stack and rewrites its content ID, and for guns initializes the default fire mode from the target gun data
- A gun holding ammo can only be transformed when the ammo type matches and its total ammo does not exceed the target gun's total magazine capacity; an empty gun can always be transformed

## Loot functions and conditions

Loot functions:

| ID | Fields | Description |
| --- | --- | --- |
| `gunsmithlib:init_gun_info` | `gun_id`, optional `ammo` (number provider, default `0`) | Sets gun ID and initializes default fire mode, total ammo and heat |
| `gunsmithlib:init_ammo_info` | `ammo_id` | Sets ammo ID |
| `gunsmithlib:init_attachment_info` | `attachment_id` | Sets attachment ID |

Loot conditions:

| ID | Fields | Description |
| --- | --- | --- |
| `gunsmithlib:is_gun_installed` | `gun_id` | Whether the gun is installed |
| `gunsmithlib:is_ammo_installed` | `ammo_id` | Whether the ammo is installed |
| `gunsmithlib:is_gun_installed_in_database` | `attachment_id` | Whether the attachment is installed (keeps the upstream registered ID, note the `is_gun_` prefix) |

Java API: `GunContentType`, `GunRecipeSerializers` and `GunLootFunctions` provide content ID access, the recipe serializer constant and loot builders.
