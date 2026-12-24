# F11 枪盾

## 功能

- 在枪械或配件的 `gunsmithlib_extension.shield` 中配置 `block_vanilla_damage_angle`（格挡原版伤害的角范围）、`block_bullet_damage_angle`（格挡子弹伤害的角范围）、`condition`（`when_aiming` / `when_not_aiming` / `always`）、`disable_shield_when_reloading`（换弹时停用，优先级高于 condition）、`undisableable_by_axes`（不可被斧头破盾）。
- 格挡时按伤害来源方向与玩家朝向夹角判定；枪械与已安装配件的枪盾配置可叠加取最大角度；格挡成功时触发枪械动画，并播放 `gunsmithlib:shield_blocks_bullet` 子弹格挡音效。
- 让持有枪盾的玩家在 `isBlocking` / `isDamageSourceBlocked` 中等价于“举盾”，从而兼容原版格挡判定与斧头破盾机制（可在配置中禁止破盾）。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/shield/ShieldData.java`、`ShieldBehavior.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/minecraft/MixinLivingEntity.java`：`isDamageSourceBlocked` 与 `isBlocking` 注入枪盾。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/minecraft/MixinPlayer.java`、`MixinLivingEntityFireSelect.java` 等：瞄准 / 换弹 / 斧头破盾相关判定。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/tacz/MixinBullet.java` / `MixinLivingEntity.java` 的 `onBulletHitEntity`：子弹格挡判定与事件处理。
- `src/main/java/mod/chloeprime/gunsmithlib/GunsmithLib.java`：注册 `SHIELD_BLOCKS_BULLET` 音效。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “枪盾”。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 Mixin 原版 `LivingEntity` 与 TaCZ `EntityHurtByGunEvent`。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：读取枪械 / 配件扩展数据，在 CGC 受击与子弹命中链路中做角度格挡判定）：

- CGC 已有完整的受击事件与伤害链：`ILivingAttackEvent`、`ILivingHurtEvent`、`ILivingDamageEvent`（可取消）、`ProjectileHitEntityEvent`（可取消）、`LivingShooterEvent` 等（`core/api/event/`），以及 `ShooterProperty.isAiming` / `reloadStateType.isReloading()`（`core/api/entity/ShooterProperty.java`）；可在服务端事件中按 `ShieldData` 与 `ShieldBehavior` 的几何角度逻辑取消伤害 / 命中，并发送格挡动画 / 音效。
- 原版 `isBlocking` / `isDamageSourceBlocked` 可通过 Mixin 原版 `LivingEntity` 接入，读取 CGC 的 `IGunGetter.fromMainHand`、`ShooterProperty` 与枪盾扩展判断；斧头破盾可通过 Mixin 相应原版方法或事件拦截（需验证 MC 各版本斧头破盾是在 `Player.attack` 中判定 `isDamageSourceBlocked` 还是 `isBlocking`）。
- 音效可通过 `IRegistrarFactory.createSounds` 注册；格挡动画可触发 CGC `client/animation/statemachine` 的动画事件或 `GunAnimStateContext`（动画名 / 脚本联动需核对 CGC 动画系统）。
- 不确定项：CGC 子弹伤害经过 `_ProjectileHit`，要在命中时取消需落在 `ProjectileHitEntityEvent`（若 `cancel` 返回 true 会跳过伤害与命中效果，符合拦截预期）或 Mixin `_ProjectileHit`；原版近战 / 弹射物伤害走 `ILivingAttackEvent` / `ILivingHurtEvent`，需注意事件触发顺序与 CGC 其他护甲 / 玩家复活兼容的交互。
