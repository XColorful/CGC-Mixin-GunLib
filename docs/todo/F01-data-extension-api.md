# F01 数据扩展与 Gunsmith API

## 功能

- 在枪械 data、弹药 index/data、配件 data 以及客户端 gun display JSON 中识别 `gunsmithlib_extension` 扩展对象，并反序列化为 `GunsmithLibGunDataExtension` / `GunsmithLibAmmoDataExtension` / `GunsmithLibAttachmentDataExtension` / `GunsmithLibGunDisplayExtension`。
- 通过 Mixin 给 TaCZ 的数据类补充扩展访问接口：`EnhancedGunData`、`EnhancedAmmoData`、`EnhancedAttachmentData`、`EnhancedGunDisplay`、`EnhancedGunDisplayInstance`。
- 公共字段包括属性修饰器、药水效果、药水云尺寸、命中 / 开火粒子、弹道轨迹、隐藏原版轨迹、跳弹、射线检测控制、伤害来源控制、`script` / `script_param`、耐久度、`attribute_modifiers` 等。
- 提供对外 Java 工具 API：`Gunsmith` 的 `getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`、按 ID 构造查询用物品、`magicReload`、`getProximityMuzzlePos`、`hasScope`；以及 `GunInfo`、`AmmoInfo`、`AttachmentInfo`、`MagicReloadOptions`、`AABB` 等数据结构。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/api/util/Gunsmith.java`：`GunInfo` / `AmmoInfo` / `AttachmentInfo` 查询、物品构造、`magicReload`、枪口近似位置与瞄具检测。
- `src/main/java/mod/chloeprime/gunsmithlib/api/util/GunInfo.java`、`AmmoInfo.java`、`AttachmentInfo.java`、`MagicReloadOptions.java`、`AABB.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/GunsmithLibSharedDataExtension.java`：公共扩展字段与 `getBakedAttributeModifiers`、`getScript` 等。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/EnhancedGunData.java`、`GunsmithLibGunDataExtension.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/ammo/EnhancedAmmoData.java`、`GunsmithLibAmmoDataExtension.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/attachment/EnhancedAttachmentData.java`、`GunsmithLibAttachmentDataExtension.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/client/gunpack_extension/EnhancedGunDisplay.java`、`EnhancedGunDisplayInstance.java`、`GunsmithLibGunDisplayExtension.java`。
- 数据注入 Mixin：`src/main/java/mod/chloeprime/gunsmithlib/mixin/common/tacz/MixinGunData.java`、`MixinAttachmentData.java`、`MixinAmmoIndexPojo.java`、`MixinCommonAssetBuilder.java`；客户端 `mixin/client/tacz/MixinGunDisplay.java`、`MixinGunDisplayInstance.java`、`MixinClientIndexManager.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/internal/MagicReloadImpl.java`：即时装填实现（仅弹匣供弹模式、切枪 / 换弹 / 拉栓中拒绝、可选溢出、可消费背包 / 弹药能力）。

## 当前状态

- ✅ 已在本仓库实现（2026-12-24，分支 `feat/data-extension-and-gameplay`）：
  - `ResourcePojoMixin` 在 CGC 所有 `ResourcePojo`（枪械 / 弹药 / 配件数据及索引、客户端 `GunDisplay`）的 `readCustomKey` / `writeCustomValue` 中识别、解析并写回 `gunsmithlib_extension`，原始 JSON 完整保留并随 CGC 现有数据同步链路下发。
  - 统一使用 `GunsmithLibSharedDataExtension` 承载扩展数据（`raytrace_control`、`ricochet`、`hidden` 已建模，其余字段通过 `getProperty` 读取），未按 TaCZ 类型拆分 `Enhanced*` 包装接口。
  - 提供 `Gunsmith`、`GunInfo`、`AmmoInfo`、`AttachmentInfo`、`MagicReloadOptions` API；物品构造复用 CGC `GunBuilder` / `AmmoBuilder` / `AttachmentBuilder`，即时装填遵循 CGC `AmmoFeedType` / `BoltType` / 背包与虚拟备弹语义。
  - 已知限制：`getProximityMuzzlePos` 暂未包含上游客户端 bob 补偿；`script` / `script_param` 等未建模字段仅按原始 JSON 保留，供后续 F24–F27 读取；未做游戏内运行时验证。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 资源 POJO 的 `readCustomKey` / `writeCustomValue`，并给数据索引 / 实例挂接扩展接口）：

- CGC 的资源 POJO 基类 `core/src/main/java/dev/xcolorful/customgun/core/resource/ResourcePojo.java` 提供 `readCustomKey(JsonReader, String)`（默认 `skipValue`）与 `writeCustomValue(JsonWriter)` 钩子；`GunData`（`core/resource/data/data/GunData.java`）、`GunDisplay`（`client/resource/assets/display/GunDisplay.java`）等解析时把未知 key 交给 `readCustomKey`。可用 Mixin 在 `readCustomKey` 中识别 `gunsmithlib_extension`、在 `writeCustomValue` 中写回。
- CGC 的数据同步走 `_AllDataManager` 与 `S2CMessageSyncDataPack` / `SyncDataCache`（`core/resource/_AllDataManager.java`、`core/resource/network/SyncDataType.java`、`client/resource/network/SyncDataCache.java`），已有 JSON 缓存重载流程；`writeCustomValue` 写出的扩展数据会随同步链路下发，无需另建数据同步通道。
- 实例侧可在 `GunIndexInstance`（`core/resource/instance/data/GunIndexInstance.java`）等类上缓存解析后的扩展对象；对外查询可用现有 `ResourceApi`（`getGunIndexInstance`、`getGunData`、`getAttachmentIndexInstance` 等）封装出与 `Gunsmith` 等价的 API；物品构造可复用 `ModItems` 与 `GunBuilder` / 配件 / 弹药构建器，枪械查询可走 `IGunGetter.fromItemStack`。
- `script` / `script_param` 字段可先按原始数据挂在扩展对象上，供脚本系统（F24–F27）读取；`magicReload` 可基于 CGC `IGunAmmoDataAccess`、`IGunInventoryRuntime` 等实现，但需核对 CGC 的供弹类型、膛内弹与弹药消费语义，不能直接照搬 TaCZ `AbstractGunItem` 逻辑。
- 不确定项：CGC 的弹药 / 配件资源类名及 `readCustomKey` 调用是否覆盖所有目标 POJO（例如弹药 data vs index）需实现前逐一确认；GunDisplay 是客户端资源包 JSON，不走服务端数据同步，需单独 Mixin 读取。
