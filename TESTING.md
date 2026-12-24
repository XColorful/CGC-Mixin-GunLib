# 测试清单（TESTING）

> 仅保留尚未在游戏中验证的项目；已通过项请勾选 `[x]` 或标记 `[!]` 并补充现象，回填后由维护者归档到分支记录。
> 运行时验证前请使用 `:forge-compat:reobfJar` 产物（`forge-compat/build/libs/*.jar`）并复制到测试目录 `mods/`。
> 尚未进行运行时验证；多数功能需含 `gunsmithlib_extension` 的枪包数据，待找到合适枪包后测试；分支记录见 [docs/branches/feat/attributes-and-crossfire.md](docs/branches/feat/attributes-and-crossfire.md)、[docs/branches/feat/client-tooltip-and-placeholders.md](docs/branches/feat/client-tooltip-and-placeholders.md)、[docs/branches/feat/screen-shake.md](docs/branches/feat/screen-shake.md)、[docs/branches/feat/data-extension-and-gameplay.md](docs/branches/feat/data-extension-and-gameplay.md)、[docs/branches/feat/content-and-compat.md](docs/branches/feat/content-and-compat.md)。

## 当前测试

### F22 客户端 Tooltip 扩展

- [ ] 给一把枪配置超过 3 行的本地化描述：未按住 Shift 时枪械 Tooltip 只显示前 3 行并在末尾显示“按住左 Shift 查看详情”提示（`gunsmithlib.message.press_sheft_to_expand_tooltip`），Tooltip 宽度 / 高度足够、不裁切；按住 Shift 时显示全部描述行且不显示提示；描述不超过 3 行时不显示提示
- [ ] 弹药 Tooltip 换行修复：将某弹药本地化描述改为含 `\n` 的文本（例如 `"第一行\n第二行"`），物品 Tooltip 中渲染为两行独立文本并保留样式；不对其他物品 Tooltip 或枪械描述产生多余拆分
- [ ] 枪械显示 `assets/<namespace>/display/guns/*.json` 的 `gunsmithlib_extension` 中添加 `descriptional_affixes`：分别测试 `before` / `after` / `replace` 字符串数组，基础信息后按 `before` → `replace`（或内置词缀）→ `after` 顺序渲染；默认带 `| ` 前缀，文本翻译以 `§|` 开头时不加前缀；无 `descriptional_affixes` 时仅渲染内置词缀；写入非法类型（如 `"before": "x"` 或数组内非字符串）时资源加载报错并定位到该显示扩展
- [ ] 内置词缀检测：分别为含 CGC 爆炸数据、近距离引信 / 空爆距离（可编程）、`fragments`（破片 / 集群）、`potion_effects` 有害效果、`fire_control.angular_range`（<12 辅助瞄准，≥12 导弹 / 火控）、`battery` / `battery_v2` 或当前开火模式蓄力数据、热量数据、`shield.block_*_damage_angle`、`arcana_extras.ammo_types` 的枪械验证对应词缀出现与消失；`hint_arcana_installation=false` 时不显示 Arcana 提示，安装 `taczexpands` 后也不显示提示
- [ ] Tooltip 事件 API：通过 CGC 事件注册器监听 `GunTooltipEvent.ComputeWidth` / `ComputeHeight` 并通过 `pumpWidth` / `pumpHeight` 追加尺寸，验证 Tooltip 宽高随内容扩展；监听 `RenderGunTooltipTextEvent` 各阶段（`BeforeDescription`、`AfterDescription`、`AfterAmmoInfo`、`AfterBaseInfo`、`AfterExtraDamageInfo`、`AfterUpgradeTip`、`AfterPackInfo`），验证触发顺序与 CGC `GunTooltipMask` 部件顺序一致、`enqueue` 渲染器与 `pumpHeight` 偏移正确；取消某个阶段事件后对应 CGC 部件文本、图片与高度均被跳过且不崩溃；注意监听器需注册到具体事件子类
- [ ] 注册 `GunTooltipEvent` / `RenderGunTooltipTextEvent` 的监听器后打开 / 关闭 / 切换 Tooltip 无异常，且移除自定义监听器时其余 Tooltip 表现与未安装本模组时一致

### F23 PAPI / Textshow 占位符

- [ ] 在枪械显示模型文字 / 文本渲染中使用 `%gunsmithlib:<name>%` 与 `%<name>%` 两种写法（14 个键：`rangefinder_result`、`airburst_distance`、`ammo_stock`、`player_pos`、`target_pos`、`heat_percent`、`block_light`、`sky_light`、`realtime_light`、`theoretical_light`、`realtime_sky_light`、`target_name`、`target_size`、`charge_progress`），均能被 CGC `PlaceholderManager` 替换；未注册键与 `%%` 行为保持 CGC 原逻辑
- [ ] 客户端配置 `config/cgcmgunlib-client.toml` 生成 `hint_arcana_installation` 与 `papi_rangefinding_distance`（默认 `128.0`，范围 `0`–`1024`）；修改 `papi_rangefinding_distance` 后目标缓存有效距离随之变化，设为 `0` 时无目标（`target_*` 返回 `-`）
- [ ] `player_pos` / `target_pos` 输出 `x, y, z` 精确到 1 位小数；`target_pos` / `target_name` / `target_size` 在主手持有枪械且瞄准方块 / 实体时更新，`target_name` 去除格式字符、`target_size` 为实体包围盒参考大小 `%.1f`、未瞄准 / 未持枪时返回 `-`；`target_name` / `target_pos` / `target_size` 在最大瞄准距离边缘截断符合配置
- [ ] `rangefinder_result` 输出 `%.2f` 预估射程，随配件子弹速度修饰与 `projectileSpeedMultiplier` 变化，射程内命中方块 / 实体返回命中距离，未命中返回估算最大射程；同一 tick / partialTick 内结果缓存，切换枪械或视角后下一 tick 更新
- [ ] `airburst_distance` 输出 `%.1f`：配置 `airburst_rangefinder_max_distance > 0` 且 NBT 有 `gunsmithlib:airburst_rangefinder_stored_distance > 0` 时优先读取；否则按 `gunsmithlib:airburst_index` 从扩展 `gun_explosive.airburst_distances` 取挡位；无数据时返回 `0.0`
- [ ] `ammo_stock` 输出主手枪械备用弹药整数，虚拟备弹枪械读取 dummy ammo 数量、库存供弹枪械读取背包弹药数，每 tick 更新，未持枪时归零
- [ ] `heat_percent`：枪械 NBT 含热量值时输出 `0`–`100` 整数（不再如上游只输出 `0`–`1`），无热量数据 / 无 NBT 热量时返回 `-`；`charge_progress`：蓄力枪械输出 `0`–`100` 整数，无蓄力数据 / 无玩家时返回 `-`，不同开火模式分别读取各自 `charging` 数据
- [ ] 光照占位符（`block_light` / `sky_light` / `realtime_light` / `theoretical_light` / `realtime_sky_light`）输出 `0`–`15` 整数，取身体与头部探测位置较大值；在洞穴 / 露天 / 雷雨 / 夜晚切换时数值与 F3 光照一致，天空变暗在 tick 开始时刷新；未进入世界 / 无玩家时返回 `-`；`-` 占位符不影响其他文字

### F02 枪械属性系统与属性修饰器

- [ ] 启动后确认 `gunsmithlib:*` 属性已注册且无加载异常：`/attribute @s gunsmithlib:bullet_damage get`（及其他挂接属性）可读取默认值；`ammo_capacity` 不挂接到实体、仅在物品属性上生效
- [ ] 在枪械 / 配件 data 的 `gunsmithlib_extension.attribute_modifiers` 中分别测试数字与数字字符串 `amount`、`operation` 的 `ADDITION` / `MULTIPLY_BASE` / `MULTIPLY_TOTAL`（含大小写形式）、缺省 `operation` / `name`，并验证非法类型、非法 UUID、非法运算模式、非对象条目在加载阶段报错并定位到资源与字段；未知属性 ID 在烘焙时跳过且不阻止加载
- [ ] 给枪械与多个已安装 / 内置配件配置相同 `(attribute, operation)` 的修饰器：主手物品属性中 `ADDITION` / `MULTIPLY_BASE` 数值为各项相加、`MULTIPLY_TOTAL` 按 `(1 + a) × (1 + b) - 1` 合并；枪械物品 NBT 写入 `AttributeModifiers` 列表时跳过枪械自身修饰器但仍叠加配件修饰器；检查主手属性与 `/attribute` 数值符合合并结果
- [ ] 伤害 / 穿甲 / 爆头 / 子弹速度实际生效：配置正负 `bullet_damage`、`armor_piercing_ratio`、`headshot_multiplier` 修饰器后射击目标，验证普通命中、爆头与穿甲伤害按属性变化；`bullet_speed` 按米/刻（格/刻）配置（例如 +0.1 格/刻）后弹丸实际速度与运动表现相应变化，且默认无修饰器时与未安装本模组一致
- [ ] `use_attack_damage`（`config/cgcmgunlib-common.toml`，默认 `true`）切换为 `false` 后，给射手增加 / 减少 `minecraft:generic.attack_damage` 属性不再改变枪械基础伤害；为 `true` 时枪械基础伤害先经过 `attack_damage` 再经过 `gunsmithlib:bullet_damage`，近战伤害路径不受射击属性影响
- [ ] 射速 / 弹容量 / 换弹 / 后坐力联动：`rpm` 修饰器改变开火间隔并受 `[1, 1200]` 限制；`ammo_capacity` 改变弹匣上限（背包直读供弹枪械忽略该属性）；`reload_speed` 加速 / 减速换弹进度（设为 0 时换弹停留在起始阶段，移除后恢复正常）；`horz_recoil` / `vert_recoil` 按倍率缩放客户端镜头横向 / 纵向后坐力
- [ ] 配件 Tooltip 在末尾显示空行、`作为配件安装时：` / `When Installed:` 及蓝 / 红色属性修饰器文本；`MULTIPLY_*` 数值按 ×100 显示百分号、击退抗性 ×10、数值为 0 时不显示；无属性修饰器的配件不追加该段文本
- [ ] 属性修饰器与 CGC 负重移速清理共存：持有 / 切换 / 卸下带 `attribute_modifiers` 的枪械与配件时，`LivingShooterAttribute` 的移动速度修饰器清理正常、无属性残留或报错；确认本模组未改写实体属性 base 值

### F07 Crossfire 状态效果

- [ ] 启动后 `/effect give @s gunsmithlib:crossfire 10 0` 可施加效果，名称显示“交叉火力” / “Crossfire”，类别为增益、图标颜色为浅灰；`config/cgcmgunlib-common.toml` 生成 `crossfire_buff_power`（默认 `0.3`，范围 `Double.MIN_NORMAL` ~ `Double.MAX_VALUE`），非法配置值被拒绝
- [ ] 伤害倍率：I 级（amplifier 0，默认配置）射击伤害约为无效果时的 `1 + 0.3 = 1.3` 倍，II 级（amplifier 1）约为 `1.6` 倍；与 `bullet_damage` 修饰器同时存在时按 `MULTIPLY_TOTAL` 乘法叠加；修改 `crossfire_buff_power` 后效果数值随配置变化
- [ ] 效果生命周期与同步：通过 `/effect`、`forceAddEffect`（其他模组 / 指令路径）、效果升级 / 降级、到期、手动移除与清除（如饮用牛奶）验证 `bullet_damage` 修饰器随效果正确添加与移除，无重复或残留；客户端效果图标 / 名称正常同步，服务端伤害结算正确

## 堆积测试

### F19 屏幕震动

- [ ] 在测试枪械 data 的 `gunsmithlib_extension` 中添加 `screen_shake`（含 `on_shoot` / `on_hit` / `on_impact` / `on_explosion`，可只配置部分字段以验证默认值：`base_power=20`、`range=32`、`magnitude_yaw=0.5`、`magnitude_pitch=1`、`magnitude_roll=0.5`、`intensity=1.3`、`restitution=0.08`、`drag=0.3`、`translation_magnitude_*=0`），加载世界日志无解析异常；写入非法类型（如 `"screen_shake": []` 或 `"base_power": "x"`）时加载阶段日志明确报错并定位到该资源 / 字段
- [ ] 配置 `on_shoot` 后开火，射手与 `range` 内其他玩家出现镜头 yaw / pitch / roll 震动并随时间衰减，`range` 外玩家无震动；靠近震源与接近 `range` 边缘的玩家震动幅度不同（距离平方衰减）；服务端 `debug.log` 出现 `[cgcmgunlib-debug] screen shake trigger=SHOOT ... targets=N`，客户端出现 `[cgcmgunlib-debug] screen shake received trigger=SHOOT ...`
- [ ] 配置 `on_hit` 与 `on_impact` 后，非爆炸子弹命中方块时周围玩家触发 `IMPACT` 震动；命中玩家实体时命中目标玩家自身触发 `HIT` 震动（非玩家目标不触发 `HIT`）且附近玩家触发 `IMPACT`；`on_hit` 的震源位于目标视线反方向附近，震动方向与子弹来袭方向相关
- [ ] 爆炸弹药配置 `on_explosion` 后，命中方块 / 实体或引信延迟爆炸时在爆炸位置触发 `EXPLOSION` 震动且不再重复触发 `IMPACT`；`on_explosion` 留空时爆炸回退使用 `on_impact` 参数；普通子弹不触发爆炸震动
- [ ] 配置 `translation_magnitude_x/y/z` 时相机位置随震动偏移（对应左右 / 上下 / 前后方向）并衰减；`intensity` 改变旋转 / 平移振幅上限（旋转上限 `45 × intensity` 度、平移上限 `1.8 × intensity` 格）；连续快速触发超过 32 次时旧处理器按轮转被复用，不崩溃
- [ ] 存档未配置 `screen_shake` 的枪械 / 子弹行为与未安装本模组时一致，无额外震动与报错

### F01 数据扩展与 Gunsmith API

- [ ] 在测试枪包的枪械 data JSON 中添加 `gunsmithlib_extension`（例如 `{"hidden": true, "raytrace_control": {"obstructs": ["minecraft:stone"]}}`），加载世界后日志无解析异常，且 CGC 数据同步后客户端仍能通过 `GunsmithLibExtensions.get(pojo)` 读到原始扩展 JSON 与已建模字段（需测试扩展模组或调试代码读取）
- [ ] 枪械 data 的 `gunsmithlib_extension` 写入非法类型（如 `"raytrace_control": []`）时，加载阶段日志明确报出该资源与 `gunsmithlib_extension` 字段错误，而不是静默忽略
- [ ] 弹药 index、配件 data、客户端 gun display JSON 中添加 `gunsmithlib_extension` 时同样被识别并保留，且不影响无扩展数据枪包的加载与使用
- [ ] 使用 `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId` 构造的物品可被 `IGunGetter` / `IAmmoGetter` / `IAttachmentGetter` 识别，且 `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo` 返回对应索引实例
- [ ] `Gunsmith.hasScope` 在装配/未装配瞄具时分别返回 `true` / `false`；`getProximityMuzzlePos` 随瞄准进度变化且位置位于视线附近
- [ ] `Gunsmith.magicReload`：弹匣供弹枪械可从背包/虚拟备弹装填并返回实际装填数；非弹匣供弹、主手换弹/切枪/拉栓中、满弹匣（未传 `ALLOW_OVERFLOW`）时不装填；传入 `ALLOW_OVERFLOW` 可溢出；闭膛枪械优先补 1 发枪管子弹

### F16 射线检测控制

- [ ] 在枪械 data 的 `gunsmithlib_extension.raytrace_control` 配置 `{"ignores": ["minecraft:glass"]}` 后，子弹可穿透玻璃方块；未配置 `raytrace_control` 的枪械行为与 CGC 原版一致
- [ ] 配置 `{"obstructs": ["minecraft:glass"]}` 时，即使玻璃在 `ignores` 或 CGC 默认穿透标签中，子弹仍被玻璃阻挡（`obstructs` 优先于 `ignores`）
- [ ] 配置标签形式（如 `"#minecraft:leaves"`）与默认 `#tacz:bullet_ignore`（映射为 CGC 穿透标签）均生效；弹药索引中的 `raytrace_control` 可对使用该弹药的枪械生效，且枪械配置优先于弹药配置
- [ ] 使用未注册或非法条目（如非法资源位置、非数组 `ignores`）时，非法条目被忽略或日志明确报错，不导致崩溃

### F15 跳弹系统

- [ ] 在枪械 data 的 `gunsmithlib_extension.ricochet` 配置 `{"max_ricochet_times": 2, "min_angle_of_incidence": 10, "gravity_scale": 0.5, "min_bounciness": 0.25, "max_bounciness": 1}` 后，子弹以较大入射角击中石墙会反弹，服务端与附近客户端弹道位置基本一致；低于最小入射角的近似垂直命中不反弹
- [ ] 按最多 `max_ricochet_times` 次反弹，超过次数后子弹不再反弹并进入默认方块命中流程；反弹计数正确
- [ ] 命中不同材质（金块 0.6、金属 / 铁砧 0.8、木头 0.25、泥土 / 草 0.125、羊毛 0.1、沙子 0.05、黏液 / 蜂蜜 / 细雪 0、其他 0.5）时反弹速度差异符合预期；极软材质或低子弹弹力导致反弹后速度 <= 0.1 时子弹停在命中点附近且不再下坠
- [ ] 首次反弹后重力按 `gravity_scale` 缩放（后续反弹不再重复缩放）且客户端表现一致；弹药索引中的 `ricochet` 可在未配置枪械扩展时生效
- [ ] 通过 CGC 事件注册监听 `RicochetEvent` 可读取命中方块结果 / 法线并修改材质弹力或取消事件；取消后不反弹、按默认方块命中处理
- [ ] 未配置 `ricochet` 的枪械 / 弹药行为与 CGC 原版一致；开启 F16 `raytrace_control` 时可穿透的方块不会触发跳弹

### F28 内容注册（存储方块 / 音符盒 / 粒子回退）

- [ ] 启动后 `/give @s gunsmithlib:gun_steel_block` 与 `/give @s gunsmithlib:giga_ammo_block` 可获得物品（使用 `:forge-compat:reobfJar` 产物）；两物品出现在创造模式“建筑方块”标签页，且 `forge:storage_blocks` 方块 / 物品标签、`minecraft:mineable/pickaxe`、`minecraft:needs_stone_tool` 标签包含两者
- [ ] `gunsmithlib:giga_ammo_block` 放置时默认朝上，按放置朝向显示对应朝向模型，旋转 / 镜像结构时朝向正确；两个方块破坏时掉落自身
- [ ] 两个方块物品在高级 Tooltip（F3+H 开启）且无自定义 Lore 时显示“为 CGC 枪械内容物品提供回退粒子材质的技术性方块”提示；带自定义 Lore 时不显示
- [ ] 将 `gun_steel_block` 或 `giga_ammo_block` 放在音符盒下方（上方为空气）并敲击 / 红石触发音符盒时播放对应 `note_block_instrument.gun_steel_block` / `note_block_instrument.giga_ammo_block` 声音（需自备贴图与音频资源包；无资源时日志仅提示缺失资源，不应导致崩溃）
- [ ] 使用 CGC 枪械 / 配件 / 弹药物品破坏物品实体时，物品粒子图标取自 `gun_steel_block` / `giga_ammo_block` 的粒子模型（配合资源包贴图后不再显示黑紫缺失贴图）；普通物品粒子行为不变
- [ ] 合成配方：8 铁块 + 煤炭合成 24 个 `gun_steel_block`、8 铜块 + 火药合成 24 个 `giga_ammo_block`，且反向无序合成分别返回 3 个铁锭 / 铜锭

### F29 数据驱动配方与战利品函数

- [ ] 在数据包 `data/<namespace>/recipes/` 添加 `type: "gunsmithlib:smithing_transform_tacz_content_id"` 的配方（`template` / `base` / `addition` / `tacz_content_type` / `result_id`），`tacz_content_type` 分别测试 `gun` / `ammo` / `attachment`（含大写形式）；配方加载无报错，锻造台中用对应类型物品可产出改写内容 ID 的产物，枪械同时把开火模式设为目标枪械默认模式
- [ ] 转换空枪或弹尽的枪械始终允许；枪内有弹时，弹药种类一致且总弹药量不超过目标枪械总容量才允许，弹尽不匹配或超容量时锻造台匹配失败；转换前后弹药种类不同且枪内有弹时不允许
- [ ] 非法 `tacz_content_type` 或非法 `result_id` 的配方 JSON 导致明确的配方解析错误日志（不静默忽略、不崩溃）
- [ ] 数据包战利品表使用 `gunsmithlib:init_gun_info`（带 / 不带 `ammo`）、`gunsmithlib:init_ammo_info`、`gunsmithlib:init_attachment_info` 后，掉落的枪械带正确内容 ID、开火模式与总弹药量（有热量数据的枪械热量为 0），弹药 / 配件带正确内容 ID
- [ ] 战利品表条件 `gunsmithlib:is_gun_installed`、`gunsmithlib:is_ammo_installed`、`gunsmithlib:is_gun_installed_in_database`（字段 `attachment_id`）分别对已安装 / 未安装内容 ID 返回 true / false，并可用于条件掉落
