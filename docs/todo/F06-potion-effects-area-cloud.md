# F06 药水效果与 3D 药水云

## 功能

- 在枪械 / 配件 / 弹药数据中配置 `potion_effects` 数组，支持 `effect_id`、`duration`（默认 20）、`level`（默认 1）、`is_ambient`、`visible`、`show_icon`、`chance`（默认 1）、`max_stack_level`、`force`（绕过抗性 / 免疫判定），以及药水云专用覆盖 `area_cloud_chance`、`area_cloud_level`。
- 子弹发射时汇总枪械 / 配件 / 弹药扩展上的药水效果并缓存到子弹；命中生物后按概率与等级施加，`force` 走 `MobEffectForceApplicable` 强制添加流程。
- 爆炸子弹消散时，若配置了药水效果且 `area_effect_cloud_duration > 0`，在命中位置生成自定义 `AreaEffectCloud3D`（半径等于爆炸半径），持续 `area_effect_cloud_duration`（默认 600），按 `area_effect_cloud_min_size_rate`（默认 0）收缩；3D 云按球体距离而非仅水平距离判定影响，并取消 2D 粒子生成。
- 数据中的 `area_effect_cloud_duration` / `area_effect_cloud_min_size_rate` 也作用于爆炸药水云的统一配置。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/potion_effect/PotionEffectData.java`、`PotionEffectBehavior.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/entity/AreaEffectCloud3D.java`、`src/main/java/mod/chloeprime/gunsmithlib/GunsmithLib.java`（注册 `area_effect_cloud_3d`）。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/minecraft/MixinAreaEffectCloud.java`、`MixinLivingEntity.java`、`MixinMob.java`：3D 距离判定与强制添加效果。
- `src/main/java/mod/chloeprime/gunsmithlib/common/internal/MobEffectForceApplicable.java`、`EnhancedKineticBullet.java`、`MixinBullet.java`。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “药水效果” 一节。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ `EntityKineticBullet` 数据缓存与 `EntityHurtByGunEvent.Post`、`EntityLeaveLevelEvent` 判断爆炸结束。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：在 CGC 弹药命中 / 爆炸事件中施加药水效果，并注册自定义药水云实体）：

- CGC 已有药水效果应用模板：`core/gun/attack/_DefaultGunAttack.java` 的近战 `_TargetEffectData` 路径会通过 `IMcRegistry.getMobEffect_orHolder` 取效果并 `victim.addEffect(MobEffectInstance)`。枪械远程命中可在 `ProjectileHitEntityEvent`（`core/api/event/projectile/ProjectileHitEntityEvent.java`，服务端触发、可取消）对 victim 按概率 / 等级添加效果；`force` 需仿照上游 Mixin `LivingEntity` 实现强制添加（CGC 侧可用 Mixin 通用 `LivingEntity` 或在 compat 层处理）。
- `GunProjectile`（`core/entity/projectile/GunProjectile.java`）带有 `DataCache` / `StateCache` 与 NBT 保存，可在子弹创建时按枪械 / 弹药 / 配件扩展汇总药水效果并写入 `extraDataTag` / 自定义字段；爆炸结束可通过 `ProjectileImpactManager` / `_TempExplode` 的爆炸完成路径或监听 `ProjectileKillEntityEvent` / 实体移除事件触发药水云生成。
- CGC 的 `IRegistrarFactory.createEntityTypes` / `IRegistrar.registerEntity` 可注册自定义 `AreaEffectCloud3D` 实体（`core/api/init/registry/IRegistrarFactory.java`、`ModEntities.java`）；客户端需在 `ClientEntityRendererRegistry` 注册渲染器（可复用原版 `AreaEffectCloudRenderer`）。CGC 若未提供 `MobEffect` 注册专用 helper，可用 `IRegistrarFactory.create(modId, Registry)` 注册。
- 不确定项：CGC `_TempExplode` 的爆炸是否走原版 `Explosion` 并在服务端结束时可挂接；3D 药水云的半径 / 高度判定需按 CGC 支持的 MC 版本调整 Mixin `AreaEffectCloud#tick`；`MobEffectInstance` 构造函数 / `Holder` 差异需通过平台兼容层处理。
