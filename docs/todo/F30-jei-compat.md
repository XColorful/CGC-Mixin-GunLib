# F30 JEI 兼容

## 功能

- **耐久度系统 JEI 铁砧配方**（`DurabilitySystemJeiPlugin`，7.2.0 新增）：遍历所有枪械 / 配件索引，为配置了 `durability` 的内容生成 JEI 原版铁砧配方：
  - 同类自修：两份损伤 3/4 耐久（同一物品）修复为损伤 1/2。
  - 材料修理：满损伤物品 + `repair_material` 材料修复为损伤 3/4 物品。
  - 依赖物品可损坏（`getMaxDamage` / `setDamageValue`）即 F04 耐久系统已生效。
- **多弹种 / 变体系统 JEI 查询**（`GunAmmoVariantSystemJeiPlugin`，7.2.0 新增）：注册自定义 recipe category `gunsmithlib:gun_ammo_variant_query`，把 `GunVariantRegistry` 中的每个变体集合展示为查询页面：
  - 输入槽显示各枪械对应弹药类型，通过 `GunVariantIconRenderer` 自定义渲染器在弹药图标位置绘制各枪械的 `variant_icon`（无图标则回退弹药图标；名称优先使用 `variant_name`，否则弹药名称，未知显示 `?`）；
  - 输出槽显示 master 枪械及所有可用变体枪械（部分隐藏在屏外槽位供 JEI 搜索）。
- 上游 7.2.0 起把 JEI 加入编译期依赖（`mezz.jei.api.*`，`@JeiPlugin` 自动发现）。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/compat/jei/DurabilitySystemJeiPlugin.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/compat/jei/GunAmmoVariantSystemJeiPlugin.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/compat/jei/client/GunAmmoVariantSystemQueryCategory.java`、`GunVariantIconRenderer.java`。
- 依赖的数据系统：`common/gunpack_extension/shared/durability/DurabilityData.java`（F04）、`common/gunpack_extension/gun/ammo_variant/GunVariantRegistry.java` / `GunAmmoVariantSet.java`（F08）、`client/gunpack_extension/GunsmithLibGunDisplayExtension.java`（F20）。
- 构建：`build.gradle` 中 JEI 编译期依赖与 `@JeiPlugin` 注解机制；文档：`changelogs/7.2.0.md`。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ 内容物品创建 API、JEI 插件 API、以及本模组 F04 / F08 数据系统。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：不能直接接入 CGC（阻塞，❌ 阻塞）。**

依据：

- CGC 官方兼容文档 [Mod compat framework](https://github.com/XColorful/Custom-Gun-Continued/wiki/Mod-compat-framework) 的兼容状态表明确写着：`JEI | ❌尚未兼容 | ⚠️需添加 JEI 物品注册 | 计划会兼容，但 CGC 尚未实现生存模式配方，兼容优先级与当前已覆盖场景相关`。CGC 尚未提供 JEI 物品注册 / 配方目录适配，也没有可供 JEI 分类使用的生存模式配方体系。
- CGC 本体虽保留配方数据层（`core/init/registry/ModRecipe.java` 的 `TableRecipe` 序列化 / 类型，以及 `core/recipe/TableRecipe.java`），但 `core` 中不存在任何 JEI 代码、JEI compat 模块或 JEI 插件；CGC Mixin Addon 的 TODO 中也把工作台 / JEI 相关项标记为阻塞（工作台方块与界面已移除为 `@Deprecated(forRemoval = true)` 空壳）。
- 这两个 JEI 插件本身依赖 TaCZ 内容物品与 JEI API 的注册/渲染接口；在 CGC 未提供 JEI 集成前，即使单独注册 JEI 插件，也缺少 CGC 物品作为 JEI 配方的统一注册与分类支持，且这两个插件还依赖本仓库尚未实现的 F04 耐久系统与 F08 变体系统。
- 暂不研究适配方式；待 CGC 本体实现 JEI 兼容 / 生存配方体系后重新评估。可先关注 CGC 后续 JEI 适配进展及新增 CGC 侧注入点。
