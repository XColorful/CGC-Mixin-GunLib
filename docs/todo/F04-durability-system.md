# F04 耐久度系统

## 功能

- 为枪械与配件提供可配置耐久：`durability` 数据块支持 `max_durability`（默认 1500）、`max_durability_modifiable`、`breaks_on_durability_exhausted`、`transform_to_on_durability_exhausted`、`bar_color_at_min` / `bar_color_at_max`、`damage_cases`（默认开火损失 1，内置 case `gunsmithlib:shoot` / `gunsmithlib:fire`）、`repair_material`。
- 监听射击（`GunShootEvent`）与开火（`GunFireEvent`）按 case 扣除物品耐久；耗尽时可断裂或变换为另一物品；附件损坏时触发卸载 / 移除流程。
- 使带耐久配置的枪械 / 配件可被原版损坏、附魔（如经验修补）与铁砧材料修理；物品耐久条支持自定义颜色；显示属性可由脚本修改长度 / 颜色（见 F27）。
- 提供 JEI 铁砧修理配方（见 F30）。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/durability/DurabilityData.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/durability/DurabilitySystem.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/durability/BuiltinDurabilityDamageCases.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/minecraft/MixinItem.java`、`MixinItemHighPriority.java`、`MixinItemStack.java`：`isDamageable` / `canBeDepleted` / 耐久条颜色与修理材料。
- `src/main/java/mod/chloeprime/gunsmithlib/compat/jei/DurabilitySystemJeiPlugin.java`（JEI 兼容，评估见 F30）。
- 文档：`src/main/resources/docs/gunpack_display_extensions.md`、`modifiable_display_properties.md`、`changelogs/7.2.0.md`。

## 当前状态

- GunsmithLib 7.2.0 新增、7.3.0 保持；依赖原版 `ItemStack` 的 damage 值与工具耐久而 TaCZ 枪械 / 配件物品默认未实现 `isDamageable`，通过高优先级 Mixin 让带配置的物品进入原版耐久体系。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：在 CGC 枪械 / 配件物品上接入原版耐久而或自定义 NBT 耐久，并监听 CGC 射击 / 开火事件）：

- CGC 枪械 `GunItem`（`core/item/gun/GunItem.java`）与配件物品当前没有 GunsmithLib 耐久配置，构造时也不声明耐久。可在本仓库 Mixin `GunItem` 与配件物品（或通过跨版本物品兼容层 / Mixin `ItemStack` 的 `isDamageable`、`getMaxDamage`、`hurtAndBreak` 行为）让带 `durability` 数据的物品按 `ItemStack` damage 值工作；原版 `Item.isBarVisible` / `getBarColor` / `isValidRepairItem` 再用 Mixin 接入 `DurabilityData`。
- 扣耐久触发点：CGC 有 `ShooterFireEvent`、`GunFireEvent`（`core/api/event/shooter/ShooterFireEvent.java`、`core/api/event/gun/GunFireEvent.java`）以及射击 / 冷却逻辑，可覆盖 `GunsmithLib` 的 `GunShootEvent` + `GunFireEvent` 双 case；附件损坏后的卸载可调用 CGC `IGunAttachmentDataAccess` / 配件安装 API（`core/api/item/gun/IGunAttachmentDataAccess.java`），但需核对 CGC 附件物品是否持有独立的 `ItemStack` 耐久以及是否有掉落 / 回收流程。
- 脚本可修改耐久条颜色 / 长度（F27）可通过 Mixin `Item` 原版方法读取显示属性钩子；若 CGC 跨版本兼容层有物品渲染 / 耐久条 hook 可优先复用。
- 不确定项：CGC 的 `GunItem` 是否允许继承可损坏系统（各 MC 版本物品数据组件差异大，需按分支处理）；`transform_to_on_durability_exhausted` 涉及改变枪械 ID / 物品栈，应使用 CGC 的 `GunDataAccessor` 设置器与同步机制，不能直接改 NBT 绕过。
