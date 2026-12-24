# F29 数据驱动配方与战利品函数

## 功能

- **锻造台内容 ID 转换配方**：注册配方序列化器 `gunsmithlib:smithing_transform_tacz_content_id`（`SmithTableTransformTaCZContentIdRecipe`，继承原版 `SmithingTransformRecipe`），配方 JSON 在 `template` / `base` / `addition` 之外指定 `tacz_content_type`（`GUN` / `AMMO` / `ATTACHMENT`）与 `result_id`；产物为复制输入物品并改写其枪械 / 弹药 / 配件内容 ID 的枪械内容物品。
- 匹配规则：在父类锻造匹配基础上，若输入是枪械，必须卸净子弹或转换前后弹药类型一致且当前总弹药量不超过目标枪械总容量，避免转换吞弹 / 溢出；组装时通过 `TaCZContentType` 调用 TaCZ 接口设置新内容 ID（枪械同时设置开火模式）。
- **战利品函数**：`gunsmithlib:init_gun_info`（指定 `gun_id`，可选弹药数量 `NumberProvider`）、`gunsmithlib:init_ammo_info`、`gunsmithlib:init_attachment_info`，用于给战利品掉落物品初始化枪械 / 弹药 / 配件信息；**战利品条件**：`gunsmithlib:is_gun_installed`、`gunsmithlib:is_ammo_installed`、`gunsmithlib:is_attachment_installed_in_database`（注意代码中注册的 condition ID 实际为 `gunsmithlib:is_gun_installed_in_database`，以 `GunLootFunctions.java` 为准），判断指定内容 ID 是否已安装 / 在数据库中。
- `TaCZContentType` 枚举封装枪械 / 弹药 / 配件内容 ID 的读写与按 ID 创建物品，供配方与战利品函数复用。

## GunsmithLib 源码

- 配方：`src/main/java/mod/chloeprime/gunsmithlib/api/common/recipe/GunRecipeSerializers.java`、`SmithTableTransformTaCZContentIdRecipe.java`、`api/common/TaCZContentType.java`、`mixin/common/minecraft/SmithingTransformRecipeAccessor.java`。
- 战利品：`src/main/java/mod/chloeprime/gunsmithlib/api/common/GunLootFunctions.java`、`common/loot/InitGunInfo.java`、`InitAmmoInfo.java`、`InitAttachmentInfo.java`、`IsGunInstalled.java`、`IsAmmoInstalled.java`、`IsAttachmentInstalledInDatabase.java`；`GunsmithLib.java` 的 `commonSetup` 调用 `GunLootFunctions.init()`。
- 数据生成：`data/common/GunsmithLibRecipeProvider.java`、`GunsmithLibLootProvider.java`、`GunsmithLibDatagen.java`。

## 当前状态

- ✅ 已在本仓库实现（2026-12-24，分支 `feat/content-and-compat`）：
  - `GunContentType`：CGC 内容类型枚举（`GUN` / `AMMO` / `ATTACHMENT`），使用 CGC `IGun` / `IAmmo` / `IAttachment` 数据访问接口读写内容 ID，空 ID 判定使用 CGC `ResourceTag.NULL_LOCATION`；按 ID 构造物品复用 `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`，枪械按目标索引初始化默认开火模式。
  - 配方 `gunsmithlib:smithing_transform_tacz_content_id`（`SmithTableTransformTaCZContentIdRecipe` 继承原版 `SmithingTransformRecipe`），通过 CGC `IRegistrarFactory.createRecipeSerializers` 注册；匹配规则复用 `Gunsmith.getGunInfo`、`GunInfo#getTotalAmmo` / `#getTotalMagazineSize` 与 `GunData#getAmmoLocation`，组装时复制输入并改写内容 ID、枪械初始化默认开火模式。
  - 战利品函数 `gunsmithlib:init_gun_info` / `init_ammo_info` / `init_attachment_info` 与条件 `gunsmithlib:is_gun_installed` / `is_ammo_installed` / `is_gun_installed_in_database`（配件条件沿用上游实际 ID），通过 CGC `IRegistrarFactory.create` 注册到 `BuiltInRegistries.LOOT_FUNCTION_TYPE` / `LOOT_CONDITION_TYPE`；内容存在性查询复用 `ResourceApi` 索引实例接口，枪械初始化复用 `GunInfo#setFireMode` / `#setTotalAmmo` 与 `IGunStateAccess#setHeatCount`。
  - 未添加示例数据文件 / 数据生成器；未做游戏内运行时验证。
  - API 命名差异：`TaCZContentType` 改为 `GunContentType`；序列化器与战利品注册 ID 保持上游 `gunsmithlib:*` 命名空间。

## 能否接到 CGC

**结论：已完成（配方与战利品函数 / 条件均已接入 CGC 注册抽象与数据 API）。**

依据（实现方式：用 CGC 配方注册器 + 兼容层实现配方序列化器，物品信息读写改为 CGC 数据访问接口；战利品注册走 compat 平台注册）：

- 配方：CGC 已有跨平台配方注册抽象 `core/init/registry/ModRecipe.java`（`IRegistrarFactory.createRecipeSerializers` / `createRecipes`）及数据驱动工作台配方 `TableRecipe` / `TableRecipeSerializer` 作为跨版本序列化器写法参考（不同 MC 版本配方序列化器从 `JsonObject + FriendlyByteBuf` 演进为 `Codec`，需放在 compat 层或按 CGC 兼容封装处理）。配方本体可继承原版 `SmithingTransformRecipe` 或 CGC 兼容层等价实现；`TaCZContentType` 改为 CGC 内容类型枚举，使用 CGC 的物品数据访问接口读写内容 ID：枪械用 `GunDataAccessor` / `IGun`（`core/api/item/gun/`、`core/api/item/gun/IGun.java`），弹药 / 配件用对应 item 数据访问器；组装时的弹药匹配与容量检查从 CGC `ResourceApi`（`getGunIndexInstance` / `GunData.getAmmoLocation` 等）读取，枪械总弹药 / 容量用 `IGunAmmoDataAccess`，并根据 CGC 弹药消费 / 膛内弹语义实现“卸净才能转换 / 同弹种可保留”规则。
- 战利品函数 / 条件：CGC 现有 `core` 代码未发现战利品注册抽象（`core/init/registry` 无 loot 注册器，core 中搜索不到 LootFunction 相关实现）；需要在 addon 的 compat / 平台模块直接对 Forge / NeoForge 的 `LootItemFunctionType` / `LootItemConditionType` 或 `Registries.LOOT_FUNCTION_TYPE` 等注册（按 CLAUDE 规则记录并报告新增平台 API），并评估跨版本战利品 JSON 格式差异。函数内部初始化枪械 / 弹药 / 配件 NBT 使用 CGC 数据访问接口（枪械 ID 与弹药数、配件 ID、弹药 ID），条件通过 CGC `ResourceApi` 查询内容是否已加载。
- 数据生成：上游 datagen 可按 CGC 项目约定改为手写资源 JSON 或平台 datagen；示例配方路径 `run/tacz/debug/data/...` 仅开发环境参考。
- 不确定项：CGC `TableRecipe` 数据层是否计划承接锻造台 / 生存配方（CGC 文档称尚未实现完整生存模式配方，工作台界面已移除，但配方序列化器注册能力存在）；若要求配方能被实际游戏内锻造台使用，只需原版 `RecipeSerializer` 可用即可，但 CGC 是否有统一 `CustomRecipeType` 约束需确认；战利品函数与配方兼容层放 `forge-compat` / `neoforge` 各分支的实现成本需评估。
