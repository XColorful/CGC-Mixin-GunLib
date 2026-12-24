# F03 从创造标签页隐藏

## 功能

- 枪械 data 的 `gunsmithlib_extension` 中支持 `hidden: true`（默认 false），使配置的枪械不出现在 TaCZ 创造模式标签页中。
- 仅作用于枪械 data（`GunsmithLibGunDataExtension.hidden`），不影响弹药、配件或枪械数据本身。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/GunsmithLibGunDataExtension.java`：`hidden` 字段与 `isHidden()`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/HideFromCreativeTabSystem.java`：创造标签页过滤实现。
- `src/main/resources/docs/gunpack_extensions.md`：“从创造标签页中隐藏”。

## 当前状态

- GunsmithLib 7.3.0 已实现并由 TaCZ 创造标签页调用过滤；CGC Mixin GunLib 无需迁移实现。

## 能否接到 CGC

**结论：CGC 已内置等价功能（✅ CGC 已内置）。**

依据：

- CGC 的 index 基类 `core/src/main/java/dev/xcolorful/customgun/core/resource/data/index/_DataIndex.java` 已提供 `hideInGame` 字段及 `getHideInGame()` / `setHideInGame()`，`GunIndex`、`AttachmentIndex`、`AmmoIndex`、`BlockIndex` 都会读取并写回 `hide_in_game`。
- 创造标签页 `core/api/minecraft/tab/GunTab.java`、`AttachmentTab.java`、`AmmoTab.java` 在构建物品列表时跳过 `getHideInGame()` 的条目（例如 `GunTab.java:35`）。
- 差异说明：GunsmithLib 把 `hidden` 放在 gun data 的 `gunsmithlib_extension` 中，CGC 放在 gun index 的 `hide_in_game` 中。若要求兼容 GunsmithLib 枪包原字段，可在 F01 的扩展数据解析完成后，把 `hidden` 映射到对应 `GunIndex` 的 `setHideInGame(true)`；这只是兼容字段转换，核心隐藏能力已内置。
