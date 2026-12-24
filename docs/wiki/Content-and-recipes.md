[English](#English)

# 内容与配方
> wiki 版本：`0.0.0`.4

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

# English
> wiki version: `0.0.0`.4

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
