# F05 伤害来源控制

## 功能

- 在枪械 / 弹药数据中配置 `damage_source_control`，可覆盖最终伤害类型：
  - `master_type`：替换非穿甲段（普通）伤害类型；`master_type_ap`：替换穿甲段伤害类型（上游自 6.4 起标记为弃用）；`master_type_explosion`：替换爆炸伤害类型。
  - `inject_is` / `inject_is_not`：只支持 `#tag`，在运行时向伤害源注入或屏蔽 `DamageTypeTags`（例如 `minecraft:bypasses_invulnerability`、`minecraft:is_fire` 等）。
- 对创造模式玩家跳过 `bypasses_invulnerability` 标签注入，避免穿无敌伤害自杀；伤害类型对象（非 tag）会记录错误日志而不支持。
- 爆炸伤害源可替换并注入标签；开启 `remove_explosion_iframe` 时向爆炸伤害源注入 `DamageTypeTags.BYPASSES_COOLDOWN`，使爆炸伤害无视受击无敌帧（见 F31）。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/damage_source_control/DamageSourceControlData.java`：配置字段、`#tag` / 伤害类型解析。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/damage_source_control/DamageSourceControlSystem.java`：`EntityHurtByGunEvent.Pre` 替换伤害来源与注入标签；`modifyExplosionDamageSource`、`injectExplosionDamageSource`。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/tacz/MixinProjectileExplosion.java`、`MixinExplodeUtil.java`：爆炸创建时替换 / 注入伤害源。
- `src/main/java/mod/chloeprime/gunsmithlib/Config.java`：`remove_explosion_iframe`。

## 当前状态

- GunsmithLib 7.3.0 已实现，依赖 TaCZ `EntityHurtByGunEvent` 可替换伤害源、以及 `cn.chloeprime.commons.rpg.DamageSources.injectIs/injectIsNot` 向 `DamageSource` 注入标签；CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 子弹命中伤害构造与爆炸创建，替换 `DamageSource` 并实现标签注入）：

- CGC 命中结算在 `core/src/main/java/dev/xcolorful/customgun/core/projectile/impact/_ProjectileHit.java`：先按 `armorIgnorePercent` 拆分非穿甲与穿甲伤害，再用 `ModDamageTypes.createDamage(registry, CustomDamageType.BULLET / PIERCER, direct, causing)` 构造两个 `DamageSource` 并依次 `hurt`。可在该处 Mixin 替换两段伤害源；CGC 的 `ProjectileHitEntityEvent` 提供 victim、causing、伤害值与爆头信息，但其伤害源不是可替换字段，事件本身不足以完成 `master_type` 替换。
- CGC 已有 `CustomDamageType` 枚举（`core/api/minecraft/damage/CustomDamageType.java`，含 `BULLET` / `PIERCER` / `BREAKER` / `OVERRIDER` 与 `isPierce` / `isBypass`）和 `ModDamageTypes.createDamage`；可直接用目标 `DamageType` 创建新伤害源。CGC 没有现成的 `DamageTypeTags` 动态注入工具，需要自建与 CGC 伤害源兼容的注入封装（例如参照上游 `DamageSources.injectIs` 的实现方式，并核对 CGC 各 MC 版本 `DamageSource.is(tag)` 调用路径）。
- CGC 爆炸在 `core/projectile/impact/_TempExplode.java` / `_WorldImpactHandler.java` 中调用 `ProjectileExplosion`（继承原版 `Explosion`）；可通过 Mixin 爆炸构造 / 影响流程修改爆炸 `DamageSource` 并注入标签。`remove_explosion_iframe` 的 `BYPASSES_COOLDOWN` 也在同一处处理，可合并实现。
- 差异与不确定项：上游 `master_type_ap` 已弃用，CGC 将普通 / 穿甲拆为两段伤害，是否继续支持 AP 独立覆盖需确认；上游标签注入基于 TaCZ 伤害源的 `injectIs/injectIsNot`，在 CGC 中必须验证 `DamageTypeTags.BYPASSES_INVULNERABILITY` 等原版标签在受伤判定中生效（且仍需保留创造模式跳过逻辑）；`_ProjectileHit` 中重置无敌帧的代码当前处于注释状态，会影响 `remove_explosion_iframe` 及穿甲两段伤害的实际表现。
