# F23 PAPI / Textshow 占位符

## 功能

- 通过 TaCZ 客户端模型 `PapiManager.addPapi` 注册 `%gunsmithlib:<name>%` 占位符，供枪械模型文字 / Textshow 等使用；`Papi` 本质是 `Function<ItemStack, String>`。
- 文档列出的占位符：`rangefinder_result`（预估射程，不考虑穿透）、`airburst_distance`（当前空爆距离）、`ammo_stock`（弹药储备整数）、`player_pos`（`x, y, z` 精度 0.1）、`target_pos`、`heat_percent`（0–100 整数）、`block_light`、`sky_light`、`realtime_light`、`realtime_sky_light`、`theoretical_light`（0–15）、`target_name`、`target_size`（参考大小，精度 0.1）；另有 6.2 / 7.0 扩展注册的 `charge_progress`（当前充能进度百分比）。
- 客户端每 tick 用“雪球探针”沿视线做射线检测（配置 `papi_rangefinding_distance`，默认 128，范围 0–1024），缓存当前瞄准的实体 / 方块目标供 `target_*` 占位符读取；`ammo_stock` 读取 TaCZ HUD 投射缓存，`heat_percent` 读取枪械热量 / 上限，`charge_progress` 读取客户端充能进度，`rangefinder_result` 按枪械估算最大射程并实时 `Rangefinder.clip`。

## GunsmithLib 源码

- 注册：`src/main/java/mod/chloeprime/gunsmithlib/client/papi/GunsmithLibPapas.java`、`client/papi/framework/Papi.java`、`PapiGroup.java`、`PapiTargetCache.java`、`Vector3dPapi.java`。
- 占位符实现：`client/papi/` 下的 `RangefinderPapi.java`、`AirburstDistancePapi.java`、`AmmoStockPapi.java`、`HeatPercentPapi.java`、`ChargeProgressPapi.java`、`PlayerPosPapi.java`、`TargetPosPapi.java`、`TargetNamePapi.java`、`TargetSizePapi.java`、`LightPapi.java`（含 5 种光照子项）。
- 配置：`client/GunsmithClientConfig.PAPI_RANGEFINDING_DISTANCE`。
- 文档：`src/main/resources/docs/textshow_papi_extension.md`；依赖 API：`client/papi/framework/PapiTargetCache.java`、`client/bugfix/tacz/TracerStartPosFixStatics.java` / `api/util/Rangefinder.java`。

## 当前状态

- GunsmithLib 7.3.0 已实现；依赖 TaCZ 客户端 `PapiManager` 与 `GunHudOverlay` 弹药缓存、客户端 `IClientPlayerGunOperator` 充能进度。CGC Mixin GunLib 尚未实现。

## 能否接到 CGC

**结论：部分可接入 CGC（待办）。**

依据（实现方式：用 CGC 占位符管理器注册解析器，基于 CGC 客户端状态实现目标缓存与占位符计算）：

- CGC 已有占位符系统：`core/api/text/placeholder/IPlaceholderParser.java`（`getPlaceholderKey()`、`parsePlaceholderKey(ItemStack)`）、`IPlaceholderManager.java`、`core/text/placeholder/PlaceholderManager.java`（注册表，键名禁止包含 `%`，`parse(text, itemStack)` 解析）、`client/renderer/model/TextRender.java` 在模型文字渲染时调用 `CustomGun.getPlaceholderManager().parse(text, gunItem)`；现有 `GunAmmoParser`、`ZeroingParser` 及客户端本地占位符可参考。该 API 同样只传入 `ItemStack`，但解析器实现可以像上游 PAPI 那样读取 `Minecraft.getInstance().player` / 客户端缓存，因此签名本身不阻塞多数占位符。
- 差异：GunsmithLib 使用 `%gunsmithlib:key%`（TaCZ `PapiManager` 命名空间格式），CGC 是 `%key%` 且键名自由注册（仅禁 `%`）；需确认 CGC 解析器 token 是否允许冒号或注册别名（例如 `gunsmithlib:rangefinder_result` / `rangefinder_result`），以及是否需要兼容 Textshow 本体的解析入口（CGC 目前只有模型文字调用 `PlaceholderManager`，Tooltip / Textshow 未接入）。若 Textshow 通过自己的 API 查 TaCZ `PapiManager`，CGC 没有 TaCZ `PapiManager`，需要单独适配层或放弃 Textshow 原生入口。
- 实现各占位符需要把 TaCZ 状态映射到 CGC：`ammo_stock` 可用 CGC `DefaultGunHud` / ammo 缓存或库存扫描（CGC `IGunAmmoDataAccess` / `IGunInventoryRuntime`）；`heat_percent` 用 `IGunStateAccess.hasHeat/getHeatCount` 与 `GunData` 热量上限；`charge_progress` 用 CGC 充能进度（`ShooterProperty` / `IGunStateAccess.getChargeType` 相关字段，需确认客户端可见）；`rangefinder_result` / `target_*` 见 F14 与客户端射线工具；`player_pos` / 光照用客户端 / 世界 API；配置通过 CGC `IModConfigSpecBuilder` 或本仓库客户端配置。
- 目标缓存建议挂在 CGC 客户端 tick 事件 `IClientPlayerTickEvent` / `IClientTickEvent` 上，射线检测可用 CGC `RayTraceUtils` / `EntityTrace` 或原版 `ClipContext` + 实体检测（最大距离 `papi_rangefinding_distance`），并缓存 1 tick 以控制性能（7.3.0 也优化了 target searcher 性能）。
- 不确定项：CGC `PlaceholderManager` 的键解析细节（是否按 `%...%` 整体匹配、是否支持带参数 / 冒号键）需读 `_PlaceholderParser` 确认；`TextRender` 之外 CGC 是否还有占位符调用点（HUD / Tooltip）需确认；TaCZ `GunHudOverlayAccessor.getCacheInventoryAmmoCount()` 在 CGC 无直接等价物，需用 CGC 的弹药计数来源。
