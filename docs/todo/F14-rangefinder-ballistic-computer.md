# F14 测距仪与弹道计算机

## 功能

- 提供测距 API `Rangefinder.clip(shooter, start, direction, pierce, maxRange)`，返回命中结果与距离；考虑子弹穿透数量，按方块检测得出预估射程（主要用于 PAPI、曳光起点修正、空爆装表与弹道计算）。
- 注册并渲染测距标记实体 `RangefinderMarker`，供客户端显示测距结果；`RangefinderAPI` / `RangefinderSupport` 提供公共编程接口。
- 客户端弹道计算机按键（`BallisticComputerKey` / `GunsmithLibInput`）：按下后执行测距（结果供空爆 / 火控等使用），并播放 `gunsmithlib:ballistic_computer` 音效；空爆武器可通过按键把测距结果写入枪械自定义空爆距离（与 F13 联动）。
- 客户端 `RangefinderPapi` 把测距结果显示为占位符（见 F23）；`MixinRangefinderManager` 在客户端维护测距相关状态。

## GunsmithLib 源码

- API：`src/main/java/mod/chloeprime/gunsmithlib/api/util/Rangefinder.java`、`api/common/RangefinderAPI.java`、`common/util/RangefinderSupport.java`。
- 实体：`src/main/java/mod/chloeprime/gunsmithlib/common/entity/RangefinderMarker.java`。
- 客户端输入：`client/input/BallisticComputerKey.java`、`client/input/GunsmithLibInput.java`、`mixin/common/tacz/MixinRangefinderManager.java`。
- 联动：`common/gunpack_extension/gun/explosive/AirburstSystem.java`（`onBallisticComputerPressed`）、`client/bugfix/tacz/TracerStartPosFixStatics.java`、`api/common/scripting_v2/content/RangefinderExtension.java`。
- 音效：`GunsmithLib.java` 的 `SoundEvents.BALLISTIC_COMPUTER`；配置：`GunsmithClientConfig.PAPI_RANGEFINDING_DISTANCE`。

## 当前状态

- GunsmithLib 7.3.0 已实现；测距核心基于 TaCZ 的方块射线检测（`BlockRayTrace` / `EntityKineticBullet` 穿透规则）与客户端 `RangefinderManager`。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：基于 CGC 射线工具实现 clip，并用 CGC 输入 / 注册 / 网络 API 接入按键与标记）：

- CGC 已有 `core/util/RayTraceUtils.java`、`core/util/BlockRayTrace.java` 与 `ClipContext` 射线检测封装，可按 `AmmoConfig.PASS_THROUGH_BLOCKS`、`RaytraceType.BLOCK` / `RaytraceType.ENTITY` 的穿透标签以及 F16 射线检测控制实现带穿透次数的 `Rangefinder.clip`；方块过滤与实体过滤可复用 `ProjectilePhysicsManager` 的过滤思路，但不要把全局静态过滤器写死在测距中。
- 标记实体可用 `IRegistrarFactory.createEntityTypes` 注册，客户端通过 `ClientEntityRendererRegistry` 注册渲染器；若仅客户端可见则需同步给附近玩家（参照上游 `S2CSyncLockedTarget` 或使用 CGC `INetworkAdapter` / `SendUtils` 发送位置数据），需注意 CGC 跨版本实体注册与渲染层差异。
- 客户端按键可用 `client/api/input/IInputKeyManager.java`、`CustomInputKey`、`IInputKeyEvent`；音效通过 `IRegistrarFactory.createSounds` 注册；脚本 API（`RangefinderAPI` / `RangefinderExtension`）与 PAPI 分别见 F24 / F25 / F23。
- 不确定项：CGC 是否已有测距相关内部类或脚本 API 需确认；`RangefinderMarker` 仅在客户端存在还是作为真实实体同步，需根据 CGC 渲染与网络模型决定；`TracerStartPosFixStatics` 依赖 `BulletCreateEvent` 与客户端穿透缓存，迁移曳光起点修正时必须联动 F31。
