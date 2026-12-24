# F09 能量武器 V1（旧版 battery）

## 功能

- 在枪械 data 的 `gunsmithlib_extension.battery` 中开启旧版充电武器：`energy_per_shot`（每次射击消耗 FE）、`charge_power`（充电功率 FE/t）、`needs_reload_on_full_heat`（完全过热后需要换弹解除过热锁，类似 Helldivers 2 镰刀）。
- 为带 `battery` 配置的枪械附加 Forge Energy `IEnergyStorage` 能力，能量值存于枪械 NBT（`gunsmithlib:energy_stored`）；过热且需要换弹时把弹匣弹药转移为备弹并禁止换弹，换弹完成则清除过热与热量。
- 客户端显示为电池模式（与 `current_ammo_display_type` 联动），相关过热视听反馈由 `enable_overheat_feedback` 控制（见 F21）。
- 上游自 6.2.0 起标记 `@Deprecated`，`ChargeableTriggerSystem` 的充能触发已废弃并提示改用 TaCZ 自带充能系统；7.3.0 仍保留用于旧枪包兼容。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/energy/EnergyWeaponData.java`、`EnergyWeaponBehavior.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/GunsmithLibGunDataExtension.java`：`battery` 字段（deprecated）。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/ChargeableTriggerSystem.java`（已废弃的充能触发兼容）。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/OverheatFeedback.java`。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “开启武器充电功能”。

## 当前状态

- GunsmithLib 7.3.0 仍支持旧版 `battery`，但已弃用；CGC Mixin GunLib 尚未实现。CGC 本体已有热量 / 充能机制，但没有旧版 `battery` 能量字段与换弹散热逻辑。

## 能否接到 CGC

**结论：可接入 CGC（待办，旧版兼容，优先级低于 F10）。**

依据（实现方式：读取旧版 `battery` 扩展字段，在 CGC 枪械 NBT 中保存 FE 能量并挂接射击 / 过热 / 换弹状态）：

- CGC 状态接口 `core/api/item/gun/IGunStateAccess.java` 已提供 `getChargeType`、`hasHeat` / `getHeatCount` / `setHeatCount`、`hasOverheatLock` / `setOverheatLock` 等；`GunData` 的 `_HeatData` / `_ChargingData` 与 `LivingShooterHeat` 已有热量与充能流程。旧版 `battery` 的“过热锁 + 换弹解除”可在 `ShooterReloadFeedEvent` / `ShooterReloadFinishEvent` 或开火事件中读写 `IGunStateAccess` 完成。
- 能量存储方面，CGC 没有内置 `battery` 数据字段，需要在 F01 扩展数据中解析 `battery`，用枪械自定义 NBT（经 `GunDataAccessor` / 兼容 NBT 机制）存 FE；可充放电能力由平台兼容模块注册（CGC core 禁止平台 import，需实现 Forge / NeoForge / 后续版本能力包装）。`needs_reload_on_full_heat` 与换弹禁止逻辑可比照上游 `EnergyWeaponBehavior`，但 CGC 的换弹事件 / 状态机与 TaCZ `GunReloadEvent` 不同，必须按 CGC `ShooterReloadEvent`（可取消）与 `ReloadState` 重做。
- 旧版电池显示与 `current_ammo_display_type`、`OverheatFeedback` 分别归 F20 / F21；脚本旧接口不在优先范围。
- 不确定项：上游已声明该版本不推荐新包使用且部分充能触发不生效；是否要为旧枪包维持完整 FE 能力（会引入跨版本能量 API 兼容成本）需在实际需求确认后决定，必要时只保留换弹散热 + 热量锁定语义。
