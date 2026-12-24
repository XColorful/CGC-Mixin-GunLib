# F10 能量武器 V2（battery_v2）

## 功能

- 在枪械 data 的 `gunsmithlib_extension.battery_v2` 中启用新版能量武器：`capacity`（容量）、`max_input_speed`（最大充电速度）、`max_output_speed`（最大放电速度），以及可选的 `dynamic_capacity`、`dynamic_max_input_speed`、`dynamic_max_output_speed`（开启后由脚本 / 属性动态计算，通过属性名 `gunsmithlib_energy_capacity` 等修改）。
- 能量以 long 存储于枪械 NBT `gunsmithlib:energy_v2_stored`；通过物品能力暴露可充放电接口（Forge `IEnergyStorage` 包装 `GunEnergyStorage` / `LongEnergyStorage`），内部具体消耗由逻辑脚本控制（脚本电池 API 见 F25）。
- 脚本可修改容量 / 输入 / 输出速度（`GunsmithLibGunProperties` 属性系统、`modifiable_properties.md`），并配合充电进度、过热反馈、`MagicLaser` 激光实体与客户端 `EnergyWeaponVisuals`、`LaserManager` / `MagicLaserRenderer` 渲染。
- 兼容旧版 `battery` 判断：存在 `battery_v2` 时不再按旧版 `battery` 行为处理。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/gun/energy_v2/EnergyWeaponV2Data.java`、`EnergyWeaponV2System.java`、`GunEnergyStorage.java`、`LongEnergyStorage.java`、`MutableLongEnergyStorage.java`。
- `src/main/java/mod/chloeprime/gunsmithlib/common/entity/MagicLaser.java`、`src/main/java/mod/chloeprime/gunsmithlib/client/EnergyWeaponVisuals.java`、`client/laser/LaserInstance.java`、`LaserManager.java`、`LaserType.java`、`MagicLaserModel.java`、`MagicLaserRenderer.java`、`MagicLaserUtils.java`。
- 服务端属性修改：`GunsmithLibGunProperties.java`、`GunsmithLibGunDataExtension.java`；脚本 API：`api/common/scripting_v2/content/BatteryExtension.java`、`ServerBatteryExtension.java`、`common/impl/scripting_v2/content/...`。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “能量武器 V2 系统”、`modifiable_properties.md`、`scripting_v2.md`。

## 当前状态

- GunsmithLib 6.2.0 新增、7.3.0 保持；依赖 Forge `AttachCapabilitiesEvent<ItemStack>` / `ForgeCapabilities.ENERGY`（通过 `CapabilityBasedModCompat` 思路处理不同版本能力）。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：在 CGC 枪械上挂接跨版本能量存储能力，Mixin / 事件接入脚本与客户端激光渲染）：

- CGC 已有跨版本能力注册基础设施（`core/init/CapabilityRegistry.java`、`core/api/minecraft/ICapabilityProvider.java`、`core/api/minecraft/capability/ISyncDataCapabilityProvider.java`），且 core 禁止平台 import；能量能力应由 compat 模块按 MC 版本包装 Forge / NeoForge 能量接口（Forge `IEnergyStorage` 与 NeoForge / 高版本 `IEnergyStorage` 或 transfer API 不同，需要适配层），能量数值可放在枪械自定义 NBT（经 CGC `GunDataAccessor` / NBT 规范）中。
- 动态容量 / 速度依赖脚本 / 属性修改：CGC 有 `GunsmithLibGunProperties` 对应能力吗？当前没有，需在 F25 脚本属性修改钩子上扩展（可复用 CGC `ShooterGunModifierCache` / `GunData` 字段或新增可脚本修改属性表）；`modifiable_properties` 的 `gunsmithlib_energy_capacity` 等属于脚本属性钩子，不是原版 Attribute。
- 激光视觉：`MagicLaser` 可作为 CGC 自定义实体经 `IRegistrarFactory.createEntityTypes` 注册，客户端 `ClientEntityRendererRegistry` 注册渲染器；激光每帧渲染可用 CGC `IRenderLevelStageEvent` / `IRenderFrameEvent` 或延迟渲染提交事件；HUD 充电进度可用 `IRenderGuiEvent` / overlay。
- 不确定项：CGC 高版本渲染管线（例如 deferred / renderpearl 变化）下 `MagicLaserRenderer` 需要按分支适配；能量存储是否需要与 CGC 现有弹药 / 换弹状态分离（上游 v2 仅存能量，脚本决定用途）需在脚本 API 设计时统一。
