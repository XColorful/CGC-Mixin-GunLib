# F16 射线检测控制

## 功能

- 枪械 / 弹药数据 `gunsmithlib_extension.raytrace_control` 支持 `ignores`（忽略的方块列表，默认 `["#tacz:bullet_ignore"]`）与 `obstructs`（即使默认会被忽略也要阻挡的方块列表，默认为空）。
- 列表项支持 `#namespace:tag` 方块标签或方块 ID；判定优先级为：先检查 `obstructs`（命中返回不忽略），再检查 `ignores`（命中返回忽略），否则沿用默认射线过滤。
- 仅控制方块射线检测（不含实体）；通过 Mixin TaCZ `BlockRayTrace` 在每次子弹射线检测时注入 `RaytraceControlSystem.makePredicate(context)`。

## GunsmithLib 源码

- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/raytrace_control/RaytraceControlData.java`：`ignores`、`obstructs`、`TagKeyOr` 解析。
- `src/main/java/mod/chloeprime/gunsmithlib/common/gunpack_extension/shared/raytrace_control/RaytraceControlSystem.java`：基于 `ClipContext` 弱引用表保存配置并生成方块状态谓词。
- `src/main/java/mod/chloeprime/gunsmithlib/mixin/common/tacz/MixinBlockRaytrace.java`、`common/tacz/MixinBullet.java`（`setupRaytraceControlInfo`）。
- 文档：`src/main/resources/docs/gunpack_extensions.md` “射线检测控制”。

## 当前状态

- ✅ 已在本仓库实现（2026-12-24，分支 `feat/data-extension-and-gameplay`）：
  - `RaytraceControlData` 解析 `gunsmithlib_extension.raytrace_control` 的 `ignores`（默认 `["#tacz:bullet_ignore"]`）与 `obstructs`（默认空），支持 `#namespace:tag` 标签与普通方块 ID，非法类型在加载阶段报错。
  - 判定顺序为 `obstructs`（不忽略）> `ignores`（忽略）> 回退 CGC `ProjectilePhysicsManager.PROJECTILE_TARGET_BLOCK_FILTER`；`#tacz:bullet_ignore` 映射到 CGC `RaytraceType.BLOCK.getProjectilePassthrough()` 标签。
  - `GunsmithLibExtensions` 按枪械数据优先、弹药索引次之的顺序读取扩展；`ProjectilePhysicsManagerMixin` 通过 `@Redirect` 合并每发弹丸的方块射线过滤谓词。
  - 已知限制：仅覆盖 `ProjectilePhysicsManager.physicTick` 的弹丸方块射线检测，不含测距 / 火控等其他射线；`@Redirect` 若与其他模组对同一调用点的 `@Redirect` 冲突会导致 Mixin 加载失败（尚未游戏内验证）。

## 能否接到 CGC

**结论：可接入 CGC（待办，CGC 已有全局方块穿透规则需兼容合并）。**

依据（实现方式：Mixin CGC 弹丸方块射线过滤，把全局穿透规则与枪械级 ignores / obstructs 合并）：

- CGC 弹丸物理在 `core/projectile/physics/ProjectilePhysicsManager.java` 使用 `RayTraceUtils.BlockTrace.rayTraceBlocksWithFilter` 与 `PROJECTILE_TARGET_BLOCK_FILTER`；默认方块过滤基于 `AmmoConfig.PASS_THROUGH_BLOCKS` 与 `core/api/resource/data/tag/RaytraceType.java` 的 `BLOCK.getProjectilePassthrough()` 标签（`core/util/RayTraceUtils.java`、`BlockRayTrace.java`）。当前过滤是静态 predicate，不读取单发子弹的枪械配置。
- 可在 Mixin `ProjectilePhysicsManager` 构造方块过滤时按当前 `GunProjectile` 的枪械 / 弹药扩展数据生成 `RaytraceControlData` 谓词，或在 `BlockRayTrace` / `RayTraceUtils` 过滤入口注入；判定顺序保持 `obstructs` 优先于 `ignores`，未配置时回退 CGC 现有全局过滤。
- 默认忽略标签需要适配：GunsmithLib 默认 `#tacz:bullet_ignore` 在 CGC 中不存在或不生效，迁移时应默认使用 CGC 自身穿透标签（`RaytraceType.BLOCK.getProjectilePassthrough()`），或同时把 GunsmithLib 数据中的 `#tacz:bullet_ignore` 视为 CGC 默认穿透标签以兼容枪包。
- `ClipContext` 弱引用表方案可直接借用，但需确认 CGC 射线调用是否统一经过同一 `ClipContext` 构造路径（`GunProjectile` 物理 tick 与测距、火控目标搜索可能各自发起射线）；F14 测距与 F12 火控如需遵守枪械射线控制，也应共用同一谓词构造逻辑。
- 不确定项：CGC 对“忽略方块”可能还维护 `RaytraceType` 的其他维度（如实体穿透）；若目标方块命中时 CGC 物理管理器有其他后处理（如 passthrough 标签计数），需要一并确认。
