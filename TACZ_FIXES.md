# TaCZ 问题修复与开关补齐清单

> 用途：供 CGC 统一集中修复/查看上游 TaCZ 缺陷与缺失开关。仅收录「修复 TaCZ 问题」与「为 TaCZ 无法禁用/缺少开关的行为添加开关」两类功能；全新功能不在本清单内。
>
> Mixin 路径均相对 `core/src/main/java/dev/xcolorful/cgcmixin/gunlib/`。未实现 / 阻塞项（如 F30、F32）不计入。

## 一、修复 TaCZ 问题 / Bug

### 1. 备用穿甲公式（`alt_ap_formula`）
- **配置项**：COMMON `alt_ap_formula`（默认 `true`，`config/cgcmgunlib-common.toml`）。
- **TaCZ 问题**：TaCZ `EntityKineticBullet#tacAttackEntity` 将穿甲拆成普通段 + 穿甲段两次受伤；阿波西斯等模组的魔法护甲 / 动态减伤会对穿甲段额外生效。本项改为临时降低目标护甲与韧性后只造成一次全额伤害，`armorIgnorePercent == 1` 时也保证一次伤害。
- **实现方式**：Mixin 1 个（`core/mixin/ProjectileHitAltArmorPierceMixin.java`，重定向 CGC `_ProjectileHit#_executeProjectileHitEntity` 两次 `EntityUtils.hurt`）；CGC API：无事件 / 公开 API 接入（Mixin 内读取 CGC `ProjectileHitEntityEvent.Context` 与调用 `EntityUtils.hurt`）。

### 2. 特殊受伤 `enable_special_hurt`
- **配置项**：COMMON `enable_special_hurt`（默认 `true`）；实体类型标签 `gunsmithlib:use_special_hurt`（数据包提供）。
- **TaCZ 问题**：部分 `Mob` 重写 `hurt` / `actuallyHurt` / `setHealth` 后会把枪械伤害挡掉或处理异常；本项对标签内实体改用 `super.hurt` / `super.actuallyHurt` / `super.setHealth` 绕过其重写（CGC 实现覆盖子弹、近战与爆炸）。
- **实现方式**：Mixin 3 个（`core/mixin/LivingEntitySpecialHurtMixin.java`、`core/mixin/MobSpecialHurtMixin.java`、`core/mixin/EntityUtilsSpecialHurtMixin.java`）；CGC API：无（通过 Mixin 挂接 CGC `EntityUtils.hurt` 入口）。

### 3. 拦截可疑删除子弹（`enable_remove_interception`）
- **配置项**：COMMON `enable_remove_interception`（默认 `true`）。
- **TaCZ 问题**：其他模组中实现 `Enemy` / `Goal` / `Behavior` 的 AI / 行为代码会意外 `remove` / `discard` 飞行中的子弹；TaCZ 无防护。本项在服务端拦截来自可疑调用栈的 `KILLED` / `DISCARDED` 移除请求。
- **实现方式**：Mixin 1 个（`core/mixin/EntityRemoveInterceptionMixin.java`）；CGC API：无事件（Mixin 内使用 CGC `IGunProjectile` 判定目标）。

### 4. 交互键自动推断（`interact_key_inferencing`）
- **配置项**：COMMON `interact_key_inferencing`（默认 `true`）。
- **TaCZ 问题**：TaCZ `InteractKeyConfigRead#canInteractBlock` / `#canInteractEntity` 只检查显式白名单 / 黑名单配置与标签，缺少按方块 `use`、实体 `interact`、`Mob#mobInteract` 是否被重写自动推断可交互目标的能力；本项将其作为 CGC 交互键过滤的默认 `false` 回退（显式黑白名单优先）。
- **实现方式**：Mixin 2 个（`client/mixin/InteractFilterDataInferenceMixin.java`、`core/mixin/StairBlockAccessor.java`）；CGC API：无事件（Mixin 挂接 CGC `InteractFilterData.canInteract`，推断逻辑基于原版方法签名反射）。

### 5. 提高曳光旋转稳定性（`improve_tracer_rotation_stability`）
- **配置项**：COMMON `improve_tracer_rotation_stability`（默认 `true`）。
- **TaCZ 问题**：服务端 `ServerEntity#sendChanges` 会向客户端发送非 `trackDelta` 子弹的位置修正包，导致曳光弹发射后随机倾斜，以及榴弹弹道粒子下坠快于实际轨迹；本项丢弃这些传送 / 移动包（未安装 `taczexpands` 时同时丢弃移动包）。
- **实现方式**：Mixin 1 个（`core/mixin/ServerEntityTracerTrackingMixin.java`）；CGC API：无事件（Mixin 内使用 CGC `IGunProjectile` 与 `CustomGun.getMcRegistry().isModLoaded("taczexpands")`）。注：F12 的 `core/mixin/ChunkMapHomingTrackDeltaMixin.java` 会使制导弹丸 `trackDelta=true` 以免被本项丢弃，属 F12，不计入本项。

### 6. 开镜时改善曳光起点（`improve_tracer_start_position_when_aiming`）
- **配置项**：CLIENT `improve_tracer_start_position_when_aiming`（默认 `true`，`config/cgcmgunlib-client.toml`）。
- **TaCZ 问题**：第一人称曳光近距离按固定 50 格计算偏移，且装瞄具瞄准开火时曳光从瞄准镜中心而不是瞄具下方发出；本项按子弹创建时测距结果修正近距离起点，并在开镜瞄准时把起点下移到瞄具下方。
- **实现方式**：Mixin 1 个（`client/mixin/GunProjectileRendererTracerMixin.java`）；CGC API：通过客户端 `EventType.ENTITY_JOIN_LEVEL_EVENT` 注册 `TracerStartPositionFixClient` 监听（缓存射程），并使用 `Rangefinder.clip`（F14 公开 API）、`IGunProjectile`、`ILocalShooterGetter.fromLocalPlayer(...).cgc$getRenderAimingProgress`、`AttachmentCategory.SCOPE`。

### 7. 物品冷却中禁止瞄准（`CantAimWhenGunItemIsInCooldown`）
- **配置项**：无（客户端常开，对应上游同名行为）。
- **TaCZ 问题**：主手枪械物品处于原版物品冷却时仍可进入 / 保持瞄准；本项在冷却中取消瞄准并阻止进入瞄准。
- **实现方式**：Mixin 0 个；CGC API：监听 `EventType.CLIENT_PLAYER_TICK_EVENT` 与 `ShooterSwitchAimEvent`（客户端侧取消），通过 `ILocalShooterGetter.fromLocalPlayer` / `ILocalShooter#cgc$isAim` / `#cgc$aim(false)` 完成瞄准状态切换与同步，不直接修改服务端状态。注：CGC 本体不设置枪械原版物品冷却，仅在其它模组 / 加载器施加冷却时实际触发。

### 8. 内容物品粒子贴图回退
- **配置项**：无（自动生效）。
- **TaCZ 问题**：TaCZ 枪械 / 配件 / 弹药内容物品使用 `builtin/entity` 物品模型，`getParticleIcon` 回退缺失贴图，物品破坏粒子显示黑紫方块；本项让枪械 / 配件取 `gunsmithlib:gun_steel_block`、弹药取 `gunsmithlib:giga_ammo_block` 的粒子模型（F28 的粒子回退部分，CGC 内容物品同样存在该问题）。
- **实现方式**：Mixin 1 个（`client/mixin/ItemOverridesMixin.java`，包装 `ItemOverrides.resolve` 返回的 `BakedModel` 粒子图标）；CGC API：通过 `Gunsmith.getGunInfo` / `getAttachmentInfo` / `getAmmoInfo` 公开 API 识别内容物品，无事件。

### 9. 弹药 Tooltip 换行修复
- **配置项**：无（自动生效）。
- **TaCZ 问题**：弹药物品的本地化文本含 `\n` 时作为单个 Translatable 组件渲染，换行不生效；本项按行拆分为独立组件并保留原样式（F22 的弹药 Tooltip 修复）。
- **实现方式**：Mixin 0 个；CGC API：监听 `EventType.ITEM_TOOLTIP_EVENT`（`IItemTooltipEvent`），使用 `IAmmoGetter.fromItemStack` / `IAmmo` 识别弹药物品并处理 `getToolTip()`。

## 二、为 TaCZ 无法禁用 / 缺少开关的行为添加开关

### 1. 爆炸伤害无视受击无敌帧（`remove_explosion_iframe`）
- **配置项**：COMMON `remove_explosion_iframe`（默认 `true`）。
- **TaCZ 缺失开关**：TaCZ `ExplodeUtil` / `ProjectileExplosion` 的枪械爆炸伤害仍受目标原版受击无敌帧（`invulnerableTime`）限制，仅直接命中实体前会清零，方块命中 / 空爆等爆炸路径不清零，且没有配置开关；本项向 CGC 枪械爆炸伤害源注入 `DamageTypeTags.BYPASSES_COOLDOWN` 以绕过无敌帧。
- **实现方式**：Mixin 2 个（`core/mixin/TempExplodeProjectileExplosionMixin.java`、`core/mixin/DamageSourceMixin.java`）；与 F05 `damage_source_control` 共用同一爆炸伤害源 Mixin 链（F05 另用 `core/mixin/ExplosionDamageSourceAccessor.java` 替换伤害类型，本项不依赖）；CGC API：无。

### 2. 隐藏原版弹道拖尾开关（`hide_vanilla_bullet_trails`）
- **配置项**：枪械 / 弹药 data 的 `gunsmithlib_extension.hide_vanilla_bullet_trails`（默认 `true`；仅在安装 AAA Particles 且配置了 `bullet_trails` 时生效）。
- **TaCZ 缺失开关**：TaCZ `AmmoParticleSpawner#addParticle` 在枪械 / 弹药 display 配置了 `particle` 时总会生成原版弹道拖尾粒子，没有单独关闭开关；本项在替换为 AAA 轨迹时隐藏原版拖尾以避免重叠（CGC 适配为取消 `GunProjectileRenderer#_renderTracer`）。AAA 轨迹配置本身属全新功能，不计入本清单。
- **实现方式**：Mixin 1 个（`client/mixin/GunProjectileRendererBulletTrailMixin.java`）；CGC API：客户端 `EventType.ENTITY_JOIN_LEVEL_EVENT` / `CLIENT_TICK_EVENT`（`BulletTrailClientSystem` 绑定 AAA 轨迹）与 `GunsmithLibExtensions` 扩展读取。

### 3. 爆炸不伤害掉落物（`prevent_destroying_loot_items`）
- **配置项**：枪械 data 的 `gunsmithlib_extension.gun_explosive.prevent_destroying_loot_items`（默认 `false`，属 `gun_explosive` 爆炸扩展下的单个开关）。
- **TaCZ 缺失开关**：TaCZ `ProjectileExplosion#explode` 会对范围内未被忽略的全部实体（含 `ItemEntity` 掉落物）造成爆炸伤害，TaCZ 没有保护掉落物 / 跳过 `ItemEntity` 的开关；本项开启时跳过爆炸对掉落物实体的伤害。
- **实现方式**：Mixin 1 个（`core/mixin/TempExplodeMercyLootMixin.java`）；CGC API：无事件（Mixin 内通过 `GunsmithLibExtensions.getGunExplosive` 读取扩展，仅作用于 CGC `_TempExplode$ProjectileExplosion`）。
