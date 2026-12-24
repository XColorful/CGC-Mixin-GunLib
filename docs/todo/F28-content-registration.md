# F28 内容注册（存储方块 / 音符盒 / 粒子回退）

## 功能

- 注册两个建筑方块及其 `BlockItem`：
  - `gunsmithlib:gun_steel_block`：普通方块 `SimpleCustomInstrumentBlock`，作为音符盒乐器时播放自定义声音 `note_block_instrument.gun_steel_block`，对应 `NoteBlockInstrument.IRON_XYLOPHONE`。
  - `gunsmithlib:giga_ammo_block`：可朝向方块 `SimpleCustomInstrumentDirectionalBlock`（默认朝上，支持旋转 / 镜像 / 放置朝向），音符盒乐器播放 `note_block_instrument.giga_ammo_block`。
- 两者物品均使用 `ParticleTextureBlockItem`（继承 `BlockItem`）：高级 Tooltip 中提示该方块可作为粒子纹理使用（没有自定义 Lore 时显示 `gunsmithlib.message.particle_block_hint`）；在创造模式“建筑方块”标签页展示。
- 作为 TaCZ 内容物品粒子贴图的回退：`ContentItemParticleTextureFixSystem` 把枪械 / 配件物品指向 `gun_steel_block`、弹药物品指向 `giga_ammo_block`，`ContentItemParticleTextureFixMixin` 包装 `ItemOverrides.resolve`，让物品实体粒子图标取对应方块的粒子模型，避免 TaCZ 内容物品使用缺失模型导致黑紫粒子。
- 附带数据生成：方块状态、方块 / 物品标签、配方、战利品表等 datagen 类（`GunsmithLibDatagen`、`GunsmithLibBlockStateProvider`、`GunsmithLibRecipeProvider` 等）。

## GunsmithLib 源码

- 注册：`src/main/java/mod/chloeprime/gunsmithlib/GunsmithLib.java`（`Blocks`、`Items`、`SoundEvents`）。
- 方块与物品：`common/block/SimpleCustomInstrumentBlock.java`、`SimpleCustomInstrumentDirectionalBlock.java`、`common/item/ParticleTextureBlockItem.java`。
- 粒子回退：`client/bugfix/tacz/ContentItemParticleTextureFixSystem.java`、`mixin/client/tacz/bugfix/ContentItemParticleTextureFixMixin.java`。
- 数据生成：`src/main/java/mod/chloeprime/gunsmithlib/data/`。

## 当前状态

- ✅ 已在本仓库实现（2026-12-24，分支 `feat/content-and-compat`）：
  - 通过 CGC `IRegistrarFactory` 注册 `gunsmithlib:gun_steel_block`、`gunsmithlib:giga_ammo_block`（默认朝上可朝向方块）、对应 `ParticleTextureBlockItem` 与 `note_block_instrument.*` 音效（沿用 `gunsmithlib` 命名空间以兼容上游资源 / 数据包）。
  - 创造标签页：Forge `BuildCreativeModeTabContentsEvent` 加入原版“建筑方块”标签页。
  - 音符盒自定义乐器：core 提供跨平台 `CustomInstrumentBlock` 接口，`forge-compat` 的 `NoteBlockMixin` 在 `NoteBlock#triggerEvent` 的声音播放点替换为自定义乐器声音；不引入 kuroutils 依赖。
  - 粒子纹理回退：核实 CGC 枪械 / 弹药 / 配件物品使用 `builtin/entity` 模型，粒子图标为缺失贴图，因此已实现 `ContentItemParticleTextureFixSystem` 与客户端 `ItemOverridesMixin`，枪械 / 配件取 `gun_steel_block`、弹药取 `giga_ammo_block` 的粒子图标。
  - 方块状态 / 模型 / 掉落表 / 配方 / 标签 / 语言 / `sounds.json` 以资源 JSON 提供；未包含原美术与音效资产（无贴图与音频文件），需由资源包提供。
  - 已知限制：未做游戏内运行时验证；音符盒自定义乐器仅对放在音符盒下方的方块生效（与原版乐器选择逻辑一致）。

## 能否接到 CGC

**结论：已完成（粒子回退部分经核实 CGC 枪械 / 弹药 / 配件物品同样使用 `builtin/entity` 模型、粒子图标缺失，已一并实现）。**

依据（实现方式：使用 CGC 注册抽象注册方块 / 物品 / 音效，平台特定音符盒乐器回调放 compat 模块）：

- CGC 有跨平台注册设施：`core/api/init/registry/IRegistrarFactory.java` 提供 `createBlocks`、`createItems`、`createSounds`、`createBlockEntities` 等，`core/init/registry/ModBlocks.java` / `ModItems.java` / `ModSounds.java` 是现有用法示例；本仓库可经 CGC registrar 注册两个方块、对应 `BlockItem` 与两个 `SoundEvent`（`note_block_instrument.*`），并在创造标签页注册（CGC `ModCreativeTabs` / 界面分类或使用原版 `BuildCreativeModeTabContentsEvent` 兼容层）。
- 音符盒自定义乐器回调：上游依赖 Forge `IForgeBlock#getNoteBlockSound` 与 kuroutils `CustomInstrumentBlock`（1.20.1 平台 API）。CGC core 禁止平台 import，应在 compat 模块实现对应平台 mixin / 兼容接口（CGC 跨版本差异：高版本音符盒乐器 / 声音更多由数据驱动或 Block 方法名不同），并按 CLAUDE 要求报告新增平台 API；项目兼容政策也不建议为两个装饰方块引入 kuroutils 编译依赖，可直接自写平台适配。
- `ParticleTextureBlockItem` 可移植为 CGC `BlockItem` 子类，高级 Tooltip 提示可用原版 `appendHoverText` 或 CGC Tooltip 兼容层；注意 CGC 跨版本 `appendHoverText` 签名变化。
- 粒子回退部分：上游修复针对 TaCZ 内容物品（枪 / 配件 / 弹药物品）使用缺失 block model 作为粒子图标而显示黑紫方块。已核实 CGC 枪械 / 弹药 / 配件物品使用 `builtin/entity` 物品模型，`BakedModel#getParticleIcon` 返回缺失贴图，同样存在黑紫粒子问题，因此已一并迁移 `ContentItemParticleTextureFixSystem` 与客户端 `ItemOverrides` 注入。
- 不确定项：CGC `IRegistrarFactory` 是否已有方块属性 / 物品属性的跨版本封装需核对 `ModBlocks` 用法；CGC 现有创造标签页创建方式与 `ItemType` 体系需要把新物品接入哪个标签页；音符盒乐器的音效注册名需保留原命名空间或改用 addon 命名空间（取决于资源兼容策略）。
