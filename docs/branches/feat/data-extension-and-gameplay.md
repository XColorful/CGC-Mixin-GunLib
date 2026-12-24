# feat/data-extension-and-gameplay

- 范围：TODO「基础与数据扩展 / 玩法系统」类别
- 基线：CGC `core1.20.1`（提交 `f0991ebbb`），上游 GunsmithLib 7.3.0（提交 `42a8a5e`）
- 运行时测试状态：**尚未进行运行时/游戏内验证**；多数功能需含 `gunsmithlib_extension` 的枪包数据，待找到合适枪包后测试；待测项见 [TESTING.md](../../TESTING.md)
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/1（待审查）

## 功能提交

| 功能 | 状态 | 提交 | 说明 |
| --- | --- | --- | --- |
| F01 数据扩展与 Gunsmith API | ✅ 已完成 | `feat: implement F01 data extension and Gunsmith API` | 见下方“F01 实现说明” |
| F16 射线检测控制 | ✅ 已完成 | `feat: implement F16 raytrace control` | 见下方“F16 实现说明” |
| F15 跳弹系统 | ✅ 已完成 | `feat: implement F15 ricochet` | 见下方“F15 实现说明” |

## F01 实现说明

- 通过 `ResourcePojoMixin` 在所有 CGC `ResourcePojo`（枪械 / 弹药 / 配件 data 与索引、客户端 GunDisplay）上识别 `gunsmithlib_extension`，解析并保留原始 JSON，`writeCustomValue` 写回以便随 CGC 数据同步链路下发。
- 已建模字段：`raytrace_control`、`ricochet`、`hidden`；其余字段通过 `GunsmithLibSharedDataExtension#getRawJson()` / `#getProperty(String)` 原样保留给后续功能读取。
- 提供 `Gunsmith` / `GunInfo` / `AmmoInfo` / `AttachmentInfo` / `MagicReloadOptions` 查询与即时装填 API。
- CGC 适配差异：统一使用 `GunsmithLibSharedDataExtension` 承载扩展数据，不拆分 TaCZ 专用 `Enhanced*` 包装接口；`getProximityMuzzlePos` 暂未包含上游客户端 bob 补偿（core 侧无等价接口，已标注 `NeedHumanReview`）。

## F16 实现说明

- 扩展 `RaytraceControlData` 与 `RaytraceControlSystem`；通过 `ProjectilePhysicsManagerMixin` 在 `ProjectilePhysicsManager.physicTick` 的 `rayTraceBlocksWithFilter` 调用点合并过滤谓词。
- `obstructs` 优先于 `ignores`，未匹配时回退 CGC 全局 `PROJECTILE_TARGET_BLOCK_FILTER`；`#tacz:bullet_ignore` 映射为 CGC 穿透标签。
- 已知限制：仅覆盖弹丸方块射线；`@Redirect` 与其他模组同点 `@Redirect` 存在冲突风险；未做运行时验证。

## F15 实现说明

- 扩展 `RicochetData`、`RicochetSystem`、`BuiltinMaterialBounciness`、`RicochetEvent`、`RicochetSyncKey`；通过 `ProjectileImpactManagerMixin` 在 `ProjectileHitBlockEvent` 之后、默认方块命中处理之前执行跳弹。
- 服务端通过 CGC `SyncedEntityData` 同步跳弹位置 / 速度 / 重力；客户端 `GunProjectileClientMixin` 应用更高版本号数据；`CgcmGunLib.init()` 增加同步键注册（已有入口方法补丁）。
- 已知限制：合并上游 `RicochetBounciness` 到 `RicochetEvent`；同步仅针对 `GunProjectile`；客户端同步依赖 CGC 服务器 tick 发送，可能延迟约 1 tick；未做运行时验证。

## 测试状态

- 尚未进行运行时验证；未创建测试服务器。多数功能需含 `gunsmithlib_extension` 的枪包数据，待找到合适枪包后按 `TESTING.md` 验证。
