# F07 Crossfire 状态效果

## 功能

- 注册状态效果 `gunsmithlib:crossfire`（中文“交叉火力”），类别 `BENEFICIAL`、颜色浅灰。
- 每级提高枪械子弹伤害：`crossfire_buff_power` 配置（默认 0.3，即每级 +30% `gunsmithlib:bullet_damage` 倍率，乘法叠加）。
- 效果通过 `AttackDamageMobEffect` 重写属性修饰值计算：`multiplier * (amplifier + 1)`，并给 `gunsmithlib:bullet_damage` 挂 `AttributeModifier.Operation.MULTIPLY_TOTAL` 修饰器（基础值为 0）。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/GunsmithLib.java`：`MobEffects.GUN_DAMAGE` 注册 `crossfire`。
- `src/main/java/mod/chloeprime/gunsmithlib/api/common/GunEffects.java`：公开常量 `GUN_DAMAGE`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/util/AttackDamageMobEffect.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/Config.java`：`crossfire_buff_power`。
- 语言文件：`src/main/resources/assets/gunsmithlib/lang/zh_cn.json`、`en_us.json`。

## 当前状态

- GunsmithLib 7.3.0 已实现；实际伤害加成依赖 F02 的 `gunsmithlib:bullet_damage` 属性在 `MiscAttributeAdapter` 中接入伤害计算。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办，前置依赖 F02 属性系统）。**

依据（实现方式：注册状态效果，并在伤害结算处按效果等级乘算子弹伤害）：

- CGC 已具备药水效果读取与 `MobEffectInstance` 使用场景（如 `core/gun/attack/_DefaultGunAttack.java` 的 `_TargetEffectData`），但没有 `gunsmithlib:*` 属性；F02 实现后可用 `IRegistrarFactory.create(modId, Registry)` 或兼容层注册 `MobEffect`，沿用 `AttackDamageMobEffect` 的按等级乘算方案。
- 若不在属性层复用，也可直接在 `_ProjectileHit` / `ProjectileHitEntityEvent` 服务端读取射手 `LivingEntity.getEffect(...)`，按 `amplifier + 1` 乘算非穿甲 / 穿甲伤害；优点是不依赖属性系统，缺点是 Tooltip 伤害显示与近战分支需另外同步。
- 需要为效果注册 lang 文本（CGC 资源命名空间）并考虑 `forceAddEffect` 等其它模组施加路径；效果 ID `gunsmithlib:crossfire` 可保持兼容，但 CGC 注册命名空间通常为 `customgun` 或扩展模组 ID，是否注册为 `gunsmithlib` 命名空间需确认（不同 modid 注册同名 namespace 合法但命名空间归属需与 CGC 资源策略一致）。不确定项：CGC 的药水效果注册设施未发现专用 helper，需走平台兼容层。
