# F02 枪械属性系统与属性修饰器

## 功能

- 注册一组 `gunsmithlib:*` 实体 / 物品属性：`bullet_damage`、`armor_piercing_ratio`、`headshot_multiplier`、`bullet_speed`、`horz_recoil`、`vert_recoil`、`rpm`、`ammo_capacity`、`reload_speed`；火控另有 `aim_lock_range`、`aim_lock_angle`（见 F12）。
- 在枪械 / 配件的 `gunsmithlib_extension.attribute_modifiers` 中配置原版或模组属性修饰器，并在手中持枪时把枪械与已安装配件的修饰器合并应用到玩家实体（`ItemAttributeModifierEvent`，处理覆盖与同类合并）。
- `MiscAttributeAdapter` 将属性作用到实际战斗数值：子弹伤害 / 爆头倍率、子弹速度、穿甲率；RPM、弹匣容量与换弹速度接入 TaCZ 枪械逻辑；默认值按主手枪械面板定期刷新。
- 配置 `use_attack_damage`（默认 true）：枪械基础伤害先经过 `minecraft:generic.attack_damage`，再作为 `gunsmithlib:bullet_damage` 的基础值。
- 在枪械 Tooltip 中按属性修正显示伤害、穿甲率、爆头倍率；配件 Tooltip 列出属性修饰器文本。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/GunsmithLib.java`：属性注册。
- `src/main/java/mod/chloeprime/gunsmithlib/api/common/GunAttributes.java`：公开属性常量。
- `src/main/java/mod/chloeprime/gunsmithlib/common/MiscAttributeAdapter.java`：伤害 / 爆头 / 穿甲 / 子弹速度 / RPM / 容量 / 默认值适配；`USE_ATTACK_DAMAGE`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/attribute/GunsmithLibAttributeModifierEntry.java`、`GunAttachmentAttributeAggregator.java`：数据解析、枪械 + 配件合并与 Tooltip 文本。
- `src/main/java/mod/chloeprime/gunsmithlib/common/util/PercentBasedAttribute.java`、`common/internal/GunAttributeSyncState.java`。
- 相关 Mixin：`mixin/common/minecraft/MixinLivingEntity.java`、`MixinPlayer.java`、`common/tacz/MixinModernKineticGunItem.java`、`MixinAbstractGunItem.java`、`mixin/client/tacz/RecoilAttributeMixin.java`。
- 文档：`src/main/resources/docs/attributes.md`、`docs/gunpack_extensions.md` 的“属性修饰器”一节。

## 当前状态

- GunsmithLib 7.3.0 已实现；硬依赖 TaCZ 的 `ModernKineticGunItem` / `AttachmentDataUtils` / 缓存属性与 `GunProperties`。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办）。**

依据（实现方式：注册 CGC 跨版本属性 + Mixin CGC 修饰器缓存与伤害 / 射速读取链路）：

- CGC 已有成熟的射击修饰器计算框架：`core/api/entity/shooter/modifier/ShooterGunModifierCache.java`、`core/entity/shooter/modifier/ShooterGunModifierManager.java`、`core/api/item/attachment/modifier/AttachmentModifierType.java` 与 `IAttachmentModifier`，按枪械数据与配件修饰器计算 RPM、后坐力、伤害、穿甲、爆头、射速有效距离等；`ShooterGunModifierCacheEvent` 可在计算后修改缓存。
- CGC 当前只在 `core/entity/shooter/LivingShooterAttribute.java` 把重量修饰器写进原版 `Attributes.MOVEMENT_SPEED`；没有把枪械属性注册为通用实体属性，也没有 `ItemAttributeModifierEvent` 式的枪 + 配件属性合并。可在本仓库注册跨版本属性（经 CGC 平台兼容层 / `core/api/init` 注册设施），Mixin `ShooterGunModifierManager` / 缓存事件将 `gunsmithlib:*` 属性与 `attribute_modifiers` 叠加进缓存。
- 伤害、穿甲、爆头、子弹速度落在 CGC `GunProjectile` 构造与 `ProjectileHitEntityEvent` / `_ProjectileHit` 等路径；可比照 `MiscAttributeAdapter` 在 CGC 对应事件中读取属性或修改缓存。RPM、弹容量、换弹速度可分别挂接 CGC 的 `ShooterGunModifierCache` 类型（RPM、MAGAZINE_CATEGORY 等）与 `IGunAmmoDataAccess` / 装填管理，但需注意 CGC 属性缓存不是完整原版 `AttributeMap`，不能直接复用 TaCZ `IGunOperator.getCacheProperty()`。
- `use_attack_damage` 需按 CGC 的伤害基准（`_DistanceDamageData` 与修饰器缓存）重新定位；属性 Tooltip 可用 CGC `ClientGunTooltip` / `TooltipPart` 修改（见 F22），配件 Tooltip 文本需另写。
- 不确定项：`horz_recoil` / `vert_recoil` / `reload_speed` 在 CGC 的对应修饰器类型与计算阶段需逐项核对；CGC 已有减重速度等移动属性逻辑，新增 `AttributeModifier` 时须避免和 `LivingShooterAttribute` 的清理时机冲突。
