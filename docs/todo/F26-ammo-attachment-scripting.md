# F26 弹药与配件逻辑脚本

## 功能

- 在枪械 / 弹药 / 配件 data 的 `gunsmithlib_extension` 中配置 `script`（脚本 ResourceLocation）与 `script_param`（`Map<String, Object>` 参数表）；`ScriptBakery` 从枪包脚本中取出对应脚本表并把参数烘焙为 LuaTable，按 `GunsmithLibSharedDataExtension` 延迟缓存。
- **弹药脚本（`AmmoScripting`）**：在枪械读取属性时调用弹药脚本的 `gunsmithlib_ammo_<method>` 修改属性值；在命中实体前 / 后及击杀事件时调用 `gunsmithlib_ammo_pre_hit_entity` / `gunsmithlib_ammo_post_hit_entity`，传入 `AmmoScriptingAPI`（弹药 ID / index、枪械脚本 API、射手状态、脚本参数）与 Lua 命中事件。
- **配件脚本（`AttachmentScripting`）**：按固定顺序（`EXTENDED_MAG`、`MUZZLE`、`LASER`、`GRIP`、`SCOPE`、`STOCK` 及模组追加的配件类型）调用每个已安装配件脚本的 `gunsmithlib_modify_attachment_property` 链式修改枪械属性；Also `gunsmithlib_modify_attachment_property` 可修改配件自身属性（7.2 耐久度等）。`AttachmentScriptingAPI` 提供配件类型 / ID / index / 物品栈、射手状态、`synced_data()`（基于配件物品 NBT 的同步数据，服务端可写客户端只读）、`damage_attachment(amount)`（7.2 消耗配件耐久），以及 `getGunApi` 等驼峰别名。
- 脚本 API 的 Lua 入口封装由 `MixinModernKineticGunItem` 接在 TaCZ 枪械物品属性读取方法上，弹药 / 配件脚本与枪械自身逻辑脚本共用 LuaJ 环境。

## GunsmithLib 源码

- 烘培与公共字段：`src/main/java/mod/chloeprime/gunsmithlib/common/scripting/ScriptBakery.java`、`common/gunpack_extension/shared/GunsmithLibSharedDataExtension.java`。
- 弹药：`src/main/java/mod/chloeprime/gunsmithlib/common/scripting/ammo/AmmoScripting.java`、`api/common/scripting_v2/content/ammo/AmmoScriptingAPI.java`、`api/common/scripting_v2/content/AmmoHitEntityEventLua.java`。
- 配件：`src/main/java/mod/chloeprime/gunsmithlib/common/scripting/attachment/AttachmentScripting.java`、`api/common/scripting_v2/content/attachment/AttachmentScriptingAPI.java`、`common/impl/scripting_v2/content/ItemSyncedDataImpl.java`。
- 枪械属性挂钩：`src/main/java/mod/chloeprime/gunsmithlib/mixin/common/tacz/MixinModernKineticGunItem.java`、`common/util/GunPartIterator.java`、`api/util/AmmoInfo.java`、`AttachmentInfo.java`。
- 文档：`src/main/resources/docs/scripting_v2.md`、`api_classes/synced_data.md`。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ `CommonAssetsManager.getScript` 与 `ModernKineticGunItem` 属性读取 Mixin、`EntityHurtByGunEvent` / `EntityKillByGunEvent`。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办；依赖 F01 数据扩展、F24/F25 脚本适配层，配件耐久另依赖 F04）。**

依据（实现方式：扩展数据解析 `script` / `script_param`，把弹药 / 配件脚本挂到 CGC 属性与命中链路，脚本 API 包装 CGC `GunScriptApi`）：

- F01 的 `GunsmithLibSharedDataExtension` 已包含 `script` / `script_param` 解析；CGC 的 `ScriptManager` 按 `data/<ns>/scripts/*.lua` 加载并生成 `DataScript` 表（`core/resource/data/script/DataScript.java`、`core/resource/data/ScriptManager.java`），可复用其脚本查找 / 缓存，为弹药与配件实例（扩展字段或 `AttachmentIndexInstance` 等）保存已解析脚本表与参数表。注意 CGC 现有 `GunIndexInstance` 只解析枪械的 `scriptLocation` + `scriptParam`，弹药 / 配件没有现成 `script` 字段，需要扩展数据挂载。
- 属性修改挂钩：上游 Mixin `ModernKineticGunItem` 拦截 `AttachmentDataUtils` 等属性读取；CGC 对应位置是 `core/api/entity/shooter/modifier/ShooterGunModifierCache.java`、`core/entity/shooter/modifier/ShooterGunModifierManager.java` 与 `AttachmentModifierType` / `IAttachmentModifier`，可在缓存计算前 / 后按配件顺序、弹药调用脚本修改属性，并触发 `ShooterGunModifierCacheEvent`。需逐项核对 CGC 修饰器 ID / 类型与上游 `GunProperties` / 属性 ID 的映射（如伤害、穿甲、爆头、射速、弹容量、后坐力等）。
- 事件：弹药脚本的命中前后与击杀事件可对应 CGC `ProjectileHitEntityEvent`、`ProjectileHitEntityFinishEvent`、`ProjectileKillEntityEvent`；`AmmoScriptingAPI` / `AttachmentScriptingAPI` 需要封装 CGC `GunScriptApi` / `IGunScriptApi`、`IGunStateAccess`、`IGunAttachmentDataAccess`，并保留上游方法名作为兼容别名。`synced_data()` 在 CGC 中需实现物品 NBT 同步（参照 F25 的 `synced_data` 评估）；`damage_attachment` 接入 F04 耐久系统与 `IGunAttachmentDataAccess`。
- 不确定项：CGC 的脚本加载器与 TaCZ `CommonAssetsManager.getScript` 路径 / 资源索引格式不同（CGC 支持 `data/<ns>/scripts` 与旧目录），需要确认枪包脚本资源和脚本表中 `script` 字段的解析方式一致；CGC `ShooterGunModifierCache` 的计算阶段是否允许在同类修饰器多次链式修改、脚本异常隔离与上游一致需测试；弹药脚本针对“弹药 index”还是“弹药 data”存储（上游在弹药扩展里）需对应 CGC 资源类。
