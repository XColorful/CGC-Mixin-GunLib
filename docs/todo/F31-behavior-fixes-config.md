# F31 行为修复与可选配置

## 功能

GunsmithLib 带有一组可配置修复 / 兼容行为（`Config.java` 与 `GunsmithClientConfig.java`）：

- **备用穿甲公式 `alt_ap_formula`（默认 true）**：开启后枪械穿甲不再分两段受伤：先给目标临时附加 `Attributes.ARMOR` 与 `Attributes.ARMOR_TOUGHNESS` 的 `MULTIPLY_TOTAL = -armorIgnore` 属性修饰器，再只造成一次全额伤害，并取消第二段穿甲伤害；解决神化等模组的魔法护甲 / 动态减伤对穿甲段生效问题。
- **爆炸无视无敌帧 `remove_explosion_iframe`（默认 true）**：向爆炸伤害源注入 `DamageTypeTags.BYPASSES_COOLDOWN`，使爆炸伤害绕过受击无敌帧（与 F05 共用注入实现）。
- **枪械伤害受攻击伤害属性影响 `use_attack_damage`（默认 true）**：伤害计算先读取 `minecraft:generic.attack_damage`，再叠加 `gunsmithlib:bullet_damage` 属性（属 F02 属性系统）。
- **特殊受伤 `enable_special_hurt`（默认 true）**：实体类型标签 `gunsmithlib:use_special_hurt` 中的 `Mob` 在受击时走 `SpecialHurtable`：通过 Mixin `LivingEntity` / `Mob` 以 `super.hurt` / `super.actuallyHurt` / `super.setHealth` 绕过该生物类自身重写导致的问题；若调用异常则把该实体类型加入不支持集合并自动回退普通受伤调用，日志提示。
- **拦截可疑删除子弹 `enable_remove_interception`（默认 true）**：`MixinEntity#setRemoved` 在服务端对 TaCZ `EnhancedKineticBullet`（`EntityKineticBullet`）取消 `shouldDestroy()` 的移除请求，条件为调用栈中存在“可疑上下文”：位于游戏层、类名不在安全前缀（`com.mojang.`、`net.minecraft.`、`net.minecraftforge.`、`net.neoforged.`、`net.fabricmc.`、`com.tacz.`、`mod.chloeprime.`、`cn.chloeprime.`），且类或其外部类实现 `Enemy`、`Goal`、`Behavior`（`SuspiciousBehaviorFirewall`）。用于防止 AI / 行为系统意外删除飞行中的子弹。
- **交互键自动推断 `interact_key_inferencing`（默认 true）**：`InteractKeyAutoInferencing` 用反射 / `InheritanceChecker` 检查方块 `use`、实体 `interact`、`Mob.mobInteract` 是否被重写，自动把可交互方块 / 实体加入交互键可交互范围（楼梯委托其模型方块类），`Mixin` 挂到 TaCZ `InteractKeyConfigRead.canInteractBlock/Entity`；缺少自动推断是 TaCZ 原版交互键的主要不足。
- **提升曳光旋转稳定性 `improve_tracer_rotation_stability`（默认 true）**：`TracerStartPosFixDisableBulletTrackingMixin` 包装 `ServerEntity.sendChanges`，对非 `trackDelta` 的子弹丢弃 `ClientboundTeleportEntityPacket`（修复曳光弹倾斜），并在未安装 Arcana 时丢弃 `ClientboundMoveEntityPacket`（修复榴弹弹道粒子下坠快于实际轨迹）。
- **开镜时改善曳光起点 `improve_tracer_start_position_when_aiming`（客户端默认 true）**：装瞄具且瞄准开火时，让曳光从瞄具下方开始而不是瞄准镜中心；`TracerStartPosFixStatics` 在客户端子弹创建事件中按子弹速度 / 寿命与穿透数调用 `Rangefinder.clip` 缓存射程，再由 `TracerStartPosFixMixin` 调整渲染起点。
- **物品冷却中禁止瞄准 `CantAimWhenGunItemIsInCooldown`**（客户端常开）：玩家正在瞄准且主手物品处于原版物品冷却中时取消瞄准；在客户端 tick 与瞄准按键按下后检查。
- **Arcana 安装提示 `hint_arcana_installation`（客户端默认 true）**：枪械使用了 TaCZ Arcana 的弹药类型扩展但未安装 Arcana（`taczexpands`）时，在 Tooltip 显示提示（见 F22）。
- **HUD 弹药类型选项 `hud_ammo_type_name_option` / `hud_ammo_type_icon_option`**：见 F21。
- **PAPI 测距上限 `papi_rangefinding_distance`（默认 128）**：见 F23。
- **官方火控方块目标 `official_fire_control_on_blocks`（默认 true） / 校准次数 `official_fire_control_on_block_calibration_passes`（默认 4）**：见 F12。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/Config.java`、`client/GunsmithClientConfig.java`。
- 穿甲与爆炸帧：`mixin/common/tacz/AlternativeArmorPierceFormulaMixin.java`、`mixin/common/tacz/MixinProjectileExplosion.java`、`common/gunpack_extension/shared/damage_source_control/DamageSourceControlSystem.java`。
- 特殊受伤：`common/util/SpecialHurtable.java`、`mixin/common/minecraft/MixinLivingEntity.java`、`MixinMob.java`、`mixin/common/tacz/MixinBullet.java`。
- 删除拦截：`mixin/common/minecraft/MixinEntity.java`、`common/internal/SuspiciousBehaviorFirewall.java`、`common/internal/EnhancedKineticBullet.java`。
- 交互推断：`common/util/InteractKeyAutoInferencing.java`、`common/util/InheritanceChecker.java`、`mixin/common/tacz/interactkey/TacInteractKeyAutoInferenceMixin.java`、`StairBlockAccessor.java`。
- 曳光起点 / 稳定：`client/bugfix/tacz/TracerStartPosFixStatics.java`、`mixin/client/tacz/bugfix/TracerStartPosFixMixin.java`、`mixin/common/tacz/bugfix/TracerStartPosFixDisableBulletTrackingMixin.java`。
- 冷却禁瞄：`client/eventhandler/CantAimWhenGunItemIsInCooldown.java`。

## 当前状态

- GunsmithLib 7.3.0 已实现；多数修复依赖 TaCZ 内部类 / 事件与 Mixin 原版机制。CGC Mixin GunLib 尚未实现（部分修复在 CGC 中需要按 CGC 实现重写或核对）。

## 能否接到 CGC

**结论：部分可接入 CGC（待办）。**

逐项判断与 CGC 证据（实现方式：按项 Mixin CGC 对应位置或接入 CGC 事件 / 属性 / 配置）：

- **`alt_ap_formula`（可接入）**：CGC 穿甲结算在 `core/projectile/impact/_ProjectileHit.java`，按 `armorIgnorePercent` 拆非穿甲 / 穿甲两段造成伤害；可 Mixin 该处仿照上游在受伤前给目标 `Attributes.ARMOR` / `ARMOR_TOUGHNESS` 加瞬态 `MULTIPLY_TOTAL` 修饰器并只造成一次全额伤害（配合 F05 的伤害源控制需协调两段伤害源语义）。需核对 CGC 的 `EntityUtils.hurt` 与护甲穿透减伤公式是否相同。
- **`remove_explosion_iframe`（可接入）**：与 F05 共用爆炸伤害源标签注入；CGC `_TempExplode` / `ProjectileExplosion` 可 Mixin 注入 `BYPASSES_COOLDOWN`。注意 CGC `_ProjectileHit` 中重置无敌帧代码目前被注释，测试时要区分子弹命中与爆炸帧行为。
- **`use_attack_damage`（部分可接入）**：归 F02，需在 CGC 伤害修饰器 / `_ProjectileHit` 前读取 `Attributes.ATTACK_DAMAGE` 作为基础值，CGC 没有 `MiscAttributeAdapter` 等价的 `EntityHurtByGunEvent.Pre`，需按缓存 / 事件重接。
- **`enable_special_hurt`（可接入）**：CGC 子弹命中在 `_ProjectileHit.java` 调用 `victimEntity.hurt(...)`；可移植 `SpecialHurtable` + `MixinMob` / `MixinLivingEntity` 的 `super` 调用包装，并通过 Mixin CGC 命中伤害调用点判断 `gunsmithlib:use_special_hurt` 标签；需确认 CGC 跨版本 `LivingEntity.hurt/actuallyHurt` 签名与是否存在其他伤害处理入口（近战 `_DefaultGunAttack` 也用 `EntityUtils.hurt`，上游只挂了子弹路径 Mixin，是否覆盖近战需确认）。
- **`enable_remove_interception`（可接入）**：`SuspiciousBehaviorFirewall` 逻辑与 TaCZ 无关，只需把目标实体判断从 `EnhancedKineticBullet` 改为 CGC `GunProjectile` / `IGunProjectile`，并在安全前缀加入 `dev.xcolorful.` / `dev.xcolorful.customgun.`；Mixin 原版 `Entity#setRemoved` 在 CGC 中同样可拦截。需确认 CGC 是否有自有的弹丸清理 / 回收路径调用 `discard` 且调用栈可能被误判（如 `EntityUtils` 辅助类需归入安全前缀）。
- **`interact_key_inferencing`（部分可接入）**：CGC 已有交互键过滤框架 `client/config/sync/InteractFilterData.java`（ResourceLocation 黑白名单 + 标签 + `DEFAULT_RESULT=false`）、`client/input/player/InteractKey.java`、`core/config/SyncConfig.java` 的 4 个交互键名单配置、`InteractKeyType` 标签；但没有 `InheritanceChecker` 自动推断。可把推断作为 `InteractFilterData.canInteract` 的最后回退，并用 CGC 配置 builder 增加 `interact_key_inferencing` 开关。注意上游通过混淆名反射 `Block.use` / `Entity.interact` / `Mob.mobInteract`，CGC 跨版本（Mojang mappings / 高版本改名）需用方法引用 / 版本兼容层替代或按分支重映射，不能直接照抄反射名。
- **`improve_tracer_rotation_stability`（部分可接入，需核对）**：CGC 弹丸实体 `ModEntities.GUN_PROJECTILE` 配置了 `updateInterval(4)` 且 `setShouldReceiveVelocityUpdates(false)`（`core/init/registry/ModEntities.java`），移动同步与出生同步走 CGC 自己链路；上游通过 Mixin 原版 `ServerEntity.sendChanges` 丢弃子弹的传送 / 移动包，CGC 中需确认 `GunProjectile` 是否同样发出这些包、丢弃后是否导致客户端位置与命中判定偏差（CGC 客户端弹丸渲染 `GunProjectileRenderer` 依赖实体位置），不能直接照搬。
- **`improve_tracer_start_position_when_aiming`（部分可接入，需核对）**：CGC `GunProjectileRenderer._renderTracer` 已使用 `GunItemRenderer.State.muzzleRenderOffset` 做第一人称枪口偏移（`client/renderer/entity/GunProjectileRenderer.java`），需实测开镜时曳光是否仍从瞄准镜中心发出；若存在问题，可按 CGC 摄像机 / 瞄具状态机 + 射线缓存（F14）实现起点补偿。
- **`CantAimWhenGunItemIsInCooldown`（可接入）**：CGC 有客户端 tick 事件 `IClientPlayerTickEvent`（`client/api/event/`）、瞄准状态切换事件 `ShooterSwitchAimEvent`（`core/api/event/shooter/ShooterSwitchAimEvent.java`，get/setIsAiming）与瞄具输入管理；可监听 tick 及输入事件，当主手物品 `player.getCooldowns().isOnCooldown(mainHand.getItem())` 为真时退出瞄准（需核对 CGC 客户端瞄准状态 / 调用的正确 API，避免直接改服务端状态）。
- **配置项归属**：`hint_arcana_installation` F22、HUD 选项 F21、PAPI 距离 F23、火控方块目标 F12、`crossfire_buff_power` F07；客户端配置项建议用 CGC `IModConfigSpecBuilder` 的客户端配置（`ModConfigType`）或 addon 自有配置实现。
- 不确定项：CGC 各版本原版方法名、事件与内部 Mixin 目标差异较大（尤其 1.21+ 的伤害 / 物品 / 网络类变化），逐项实现时必须按分支编译并核对；上游 `SpecialHurtable` 仅针对部分 `Mob` 重写，CGC 若已有更通用的 `EntityUtils.hurt` 包装应优先复用而不重复注入。
