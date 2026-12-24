# feat/content-and-compat

- 范围：TODO「内容与兼容」类别（F28、F29；F30 阻塞、F32 不适用，保持原状）
- 基线：CGC `core1.20.1`（提交 `f0991ebbb`）与 PR #1 合并后的 `core1.20.1` 状态，上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 运行时测试状态：**尚未进行运行时/游戏内验证**；未提供测试服务器 / 枪包；待测项见 [TESTING.md](../../TESTING.md)

## 功能提交

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F28 内容注册（存储方块 / 音符盒 / 粒子回退） | ✅ 已完成 | `feat: implement F28 content registration` | 见下方“F28 实现说明” |

## F28 实现说明

- 通过 CGC `IRegistrarFactory` 注册 `gunsmithlib:gun_steel_block`（`SimpleCustomInstrumentBlock`）、`gunsmithlib:giga_ammo_block`（`SimpleCustomInstrumentDirectionalBlock`，默认朝上，支持旋转 / 镜像 / 放置朝向）、对应 `ParticleTextureBlockItem` 与两个 `note_block_instrument.*` 音效；沿用 `gunsmithlib` 命名空间以兼容上游资源 / 数据包。
- 创造标签页：Forge 平台层监听 `BuildCreativeModeTabContentsEvent`，将两个方块物品加入原版“建筑方块”标签页。
- 音符盒自定义乐器：core 定义跨平台 `CustomInstrumentBlock` 接口；`forge-compat` 的 `NoteBlockMixin` 在 `NoteBlock#triggerEvent` 的 `Level.playSeededSound` 调用点按原版乐器选择逻辑查找自定义乐器方块并替换声音（上游依赖 kuroutils，本仓库不引入额外编译依赖）。
- 粒子纹理回退：核实 CGC 枪械 / 弹药 / 配件物品使用 `builtin/entity` 模型，`ItemOverrides.resolve` 返回模型的粒子图标为缺失贴图，因此同样存在黑紫粒子问题；移植上游 `ContentItemParticleTextureFixSystem` 与 `ItemOverrides` 注入（`ItemOverridesMixin`，在 `resolve` 返回处包装 `BakedModel` 代理以拦截 `getParticleIcon`，未引入 MixinExtras），枪械 / 配件指向 `gun_steel_block`、弹药指向 `giga_ammo_block`。
- 资源：添加方块状态、方块 / 物品模型、掉落表、合成配方与配方进度、方块 / 物品标签、语言与 `sounds.json`；按仓库规则**未包含原 GunsmithLib 美术 / 音效资产**（无贴图与 `.ogg` 文件），贴图与音频需由资源包提供。
- 平台 API 新增：Forge `BuildCreativeModeTabContentsEvent`、`FMLJavaModLoadingContext.get().getModEventBus()`、Mixin `NoteBlock#triggerEvent` / `Level.playSeededSound`（`Level` 目标使用 SRG 映射）；客户端 `ItemOverrides#resolve` 注入。未新增第三方依赖。

## 测试状态

- 尚未进行运行时验证；未创建测试服务器。F28 需自备贴图 / 音频资源包验证方块外观、粒子回退与音符盒声音；具体步骤见 `TESTING.md`。
