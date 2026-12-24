# 测试清单（TESTING）

> 仅保留尚未在游戏中验证的项目；已通过项请勾选 `[x]` 或标记 `[!]` 并补充现象，回填后由维护者归档到分支记录。
> 运行时验证前请使用 `:forge-compat:reobfJar` 产物（`forge-compat/build/libs/*.jar`）并复制到测试目录 `mods/`。
> 尚未进行运行时验证；多数功能需含 `gunsmithlib_extension` 的枪包数据，待找到合适枪包后测试；分支记录见 [docs/branches/feat/attributes-and-crossfire.md](docs/branches/feat/attributes-and-crossfire.md)、[docs/branches/feat/client-tooltip-and-placeholders.md](docs/branches/feat/client-tooltip-and-placeholders.md)、[docs/branches/feat/screen-shake.md](docs/branches/feat/screen-shake.md)、[docs/branches/feat/data-extension-and-gameplay.md](docs/branches/feat/data-extension-and-gameplay.md)、[docs/branches/feat/content-and-compat.md](docs/branches/feat/content-and-compat.md)、[docs/branches/feat/durability-and-gun-shield.md](docs/branches/feat/durability-and-gun-shield.md)、[docs/branches/feat/explosive-and-rangefinder.md](docs/branches/feat/explosive-and-rangefinder.md)、[docs/branches/feat/behavior-fixes-config.md](docs/branches/feat/behavior-fixes-config.md)、[docs/branches/feat/particles-and-bullet-trails.md](docs/branches/feat/particles-and-bullet-trails.md)、[docs/branches/feat/fire-control-homing.md](docs/branches/feat/fire-control-homing.md)。

## 当前测试

### F05 伤害来源控制

#### 当前可测（资源加载 / 配置 / 日志）

- [ ] 配置校验与日志：在测试枪 data 的 `gunsmithlib_extension.damage_source_control` 写入非法类型（如 `"master_type": 123`、`"inject_is": "x"`）时资源加载阶段报错并定位；`inject_is` / `inject_is_not` 写入非 `#tag` 条目（如 `"minecraft:on_fire"`）时资源加载阶段日志出现 error “only #tags are supported … Ignoring 'minecraft:on_fire'”，该条目被忽略且不崩溃；非法 tag（如 `"#bad id"`）或非法 `master_type` 资源位置同样记录 error 并忽略。
- [ ] 配置生成：启动后 `config/cgcmgunlib-common.toml` 生成 `remove_explosion_iframe = true`（默认 true）；改为 `false` 后重启（或按配置热重载方式）观察爆炸无敌帧行为随之变化。

#### 需要测试枪包数据（枪械 / 弹药 `gunsmithlib_extension.damage_source_control`）

- [ ] `master_type`：枪械配置 `master_type: "minecraft:on_fire"` 后射击普通生物，击杀提示 / 死亡消息显示火焰类型（或通过监听伤害事件确认 `DamageSource.type()` 为目标类型、直接实体为子弹、造成实体为射手）；配置格式合法但未注册的类型（如 `"minecraft:not_a_damage_type"`）时命中日志报 “Unknown damage type …” 并仍按原 `customgun:bullet` 结算。
- [ ] 弹药索引中的 `damage_source_control` 在枪械未配置时生效；枪械与弹药同时配置时枪械优先。
- [ ] `master_type_ap`（弃用项保留）：枪械配置穿甲率（`gunsmithlib:armor_piercing_ratio` 属性或对应修饰器）> 0，并设 `master_type: "minecraft:arrow"`、`master_type_ap: "minecraft:on_fire"`；命中带护甲目标时普通段与穿甲段分别使用对应伤害类型（可结合抗火目标 / 伤害事件验证两段类型不同）。
- [ ] `inject_is` / `inject_is_not`：配置 `inject_is: ["#minecraft:is_fire"]` 后对带抗火效果（`/effect give @s minecraft:fire_resistance 30`）的目标射击应被抗火拦截不受伤；同时配置 `inject_is_not: ["#minecraft:is_fire"]` 后抗火不再拦截，且 `inject_is_not` 优先于 `inject_is`。
- [ ] 配置 `inject_is: ["#minecraft:bypasses_armor"]` 时对铁甲 / 下界合金甲目标伤害明显提高（护甲不减伤）；配置 `inject_is: ["#minecraft:bypasses_cooldown"]` 时在 10 tick 内连续命中同一目标，第二次伤害不被受击无敌帧忽略（与未配置时对比）。
- [ ] 创造目标跳过无敌贯穿：配置 `inject_is: ["#minecraft:bypasses_invulnerability"]`，非创造目标持不死图腾 / 处于无敌（如 `Invulnerable:1b`）时攻击应无视无敌并跳过图腾触发；创造模式玩家作为目标时不掉血 / 不死亡且无异常。
- [ ] 爆炸伤害源：爆炸弹药配置 `master_type_explosion: "minecraft:on_fire"`、`inject_is: ["#minecraft:bypasses_armor"]`，爆炸命中生物时伤害类型为火焰且无视护甲；配置 `inject_is_not: ["#minecraft:is_explosion"]` 可屏蔽原爆炸标签（验证原版爆炸免疫 / 减免失效）；未知 `master_type_explosion` 日志报错并保留原爆炸伤害源。
- [ ] `remove_explosion_iframe`：默认 `true` 时用爆炸弹药在 10 tick 内连续命中同一目标，每次爆炸均造成伤害；配置改为 `false` 后同样条件下后续爆炸伤害被受击无敌帧忽略或仅按 `lastHurt` 增量结算。
- [ ] 未配置 `damage_source_control` 的枪械 / 弹药命中与爆炸行为与未安装本模组一致；`master_type` 替换后若需保留 `customgun:bullet_damage` 等 CGC 标签，应通过 `inject_is` 显式注入并验证生效。

### F06 药水效果与 3D 药水云

#### 当前可测（实体注册 / 指令 / 配置 / 粒子）

- [ ] 启动后 `/summon gunsmithlib:area_effect_cloud_3d ~ ~ ~` 可生成实体且客户端无缺失实体 / 渲染器警告（复用 `NoopRenderer`）；等待期结束后客户端粒子呈球形分布而非 2D 地面圆盘。
- [ ] 通过 `/data merge entity @e[type=gunsmithlib:area_effect_cloud_3d,limit=1] {Duration: 100, WaitTime: 0, Radius: 3, RadiusPerTick: -0.01f}`（按需附加 `Effects`）后，同一水平位置、与云中心垂直距离在半径内的生物获得效果，垂直距离超出半径但水平距离在半径内的生物不获得效果（验证球体距离判定）；半径随 `RadiusPerTick` 收缩并更新碰撞箱。
- [ ] 资源加载校验：`potion_effects` 非数组 / 条目非对象 / 缺少 `effect_id` / `effect_id` 非法资源位置 / 数值字段类型错误时资源加载阶段报错并定位到 `gunsmithlib_extension.potion_effects[i]` 字段；`area_effect_cloud_duration` / `area_effect_cloud_min_size_rate` 类型错误同样加载报错。

#### 需要测试枪包数据（枪械 / 配件 / 弹药 `potion_effects` 与药水云参数）

- [ ] 命中基础字段：配置 `potion_effects: [{"effect_id": "minecraft:slowness", "duration": 100, "level": 2, "is_ambient": true, "visible": true, "show_icon": true, "chance": 1}]` 后射击生物，目标获得缓慢 II 约 5 秒、粒子变淡且客户端显示图标；分别将 `is_ambient` / `visible` / `show_icon` 设为 false 验证对应视觉 / 图标变化（`visible:false` 隐藏粒子，`show_icon:false` 隐藏 HUD 图标）。
- [ ] 概率与叠加：`chance: 0.25` 多次射击统计施加比例约 25%；`max_stack_level: 6` 时连续命中同一目标等级按已有等级叠加并夹取到 6 级上限；`max_stack_level: 0` 时每次命中直接覆盖为配置等级。
- [ ] 汇总枪械 / 配件 / 弹药：分别在枪械数据、已安装 / 内置配件数据、弹药索引配置不同效果，发射一发命中后三者同时施加；仅配件或仅弹药配置时各自生效；直接创建 / 无射手的枪射物只汇总枪械与弹药扩展（不含配件）；发射后立即卸下配件不影响该发子弹已缓存效果。
- [ ] `force`：配置 `{"effect_id": "minecraft:poison", "force": true}` 射击僵尸（亡灵免疫中毒）应成功施加并可见；`force: false` 同配置射击僵尸不施加；对普通生物两种路径均可施加并可升级；再生效果对亡灵同理。
- [ ] 爆炸药水云生成：爆炸弹药配置 `potion_effects`（如缓慢）与 `area_effect_cloud_duration: 100`，命中方块 / 生物 / 引信延迟爆炸后在爆炸位置生成 `gunsmithlib:area_effect_cloud_3d`，初始半径等于爆炸数据 `explodeScale`（碰撞箱 `2r×2r` 立方体中心在爆炸点），100 tick 后消失；范围内生物获得效果；客户端球形粒子正常且无 2D 圆盘粒子。
- [ ] 药水云收缩与边界值：`area_effect_cloud_min_size_rate` 默认 0 时云线性收缩至 0；设为 `0.5` 时结束半径约为初始一半；`area_effect_cloud_duration: 0` / 负数或无 `potion_effects` 时不生成药水云。
- [ ] 药水云专用覆盖：`chance: 0` + `area_cloud_chance: 1` 时命中不施加但爆炸仍生成药水云并施加；`level: 1` + `area_cloud_level: 4` 时云施加 4 级效果（amplifier 3）；`area_cloud_chance: 0` 时该条目不写入云，全部效果检定失败时不生成药水云。
- [ ] 多扩展药水云参数合并：枪械 / 配件 / 弹药分别配置 `potion_effects` 与不同 `area_effect_cloud_duration` / `area_effect_cloud_min_size_rate` 时分别取最大值（未配置该字段的扩展默认 600 / 0 仍参与比较）。
- [ ] 药水云内 `force` 行为：云内效果由原版云逻辑施加，`force` 不绕过目标免疫（如僵尸对中毒免疫）；确认与记录一致。
- [ ] 子弹 NBT 缓存：通过调试 / 其他模组触发枪射物 `addAdditionalSaveData` / `readAdditionalSaveData` 后，`cgcmgunlib_potion_*` 中的效果列表与药水云参数保持一致，非法条目读取时跳过不崩溃。

### F04 耐久度系统

#### 当前可测（资源加载 / 未配置兼容）

- [ ] 资源加载校验：在枪械 / 配件 data 的 `gunsmithlib_extension.durability` 写入非法值（非对象、`max_durability: 0` 或 `-1`、`max_durability` 类型错误、`bar_color_at_min` 非数组 / 元素非数字 / 长度不是 1、3、4、`damage_cases` 非对象 / 非整数值、`repair_material` 为自定义 Forge ingredient 类型）时资源加载阶段报错并定位到 `gunsmithlib_extension.durability.*`；`transform_to_on_durability_exhausted` 写入非法资源位置时记录 error 日志并忽略该字段，物品仍可正常加载
- [ ] 未配置 `durability` 的存量枪械 / 配件：不能通过 `/item ... hurt` 或事件扣耐久，不显示耐久条，行为与未安装本模组一致；启动无 Mixin 注入失败日志（检查 `ItemDurabilityMixin` / `ItemStackDurabilityMixin` 已应用）
- [ ] 配置 `durability` 但 `damage_cases` 省略时默认 `{"gunsmithlib:fire": 1}`；`damage_cases` 显式配置为 `{}` 或数值 ≤ 0 的 case 不扣耐久
- [ ] 日志：服务端 debug 日志开启时，未配置耐久 / 配置耐久的枪械开火无异常报错；观察服务端日志无 `ClassCastException` / `NoSuchMethodError`

#### 需要测试枪包数据（枪械 / 配件 `gunsmithlib_extension.durability`）

- [ ] 基础耐久：枪械配置 `{"max_durability": 100}`，执行 `/item entity @s weapon.mainhand hurt 30` 或开火数次后，物品栏出现耐久条且剩余耐久为 `70 / 100`；`/give` 新枪耐久为满值；配置 `max_durability: 1` 时耐久条几乎为 0
- [ ] 扣耐久触发点：配置 `{"damage_cases": {"gunsmithlib:fire": 1, "gunsmithlib:shoot": 2}}`，每次开火按 `gunsmithlib:fire` 扣 1，每次射击（`ShooterFireEvent`）按 `gunsmithlib:shoot` 扣 2；仅配置 `shoot` 时开火不扣、射击扣；仅配置 `fire` 时每次开火扣对应值；单人 / 多人服务端下其他客户端均能看到枪械耐久变化
- [ ] 配件耐久：主手枪械安装带 `durability` 的配件，配置 `damage_cases`，开火后配件耐久随枪械 NBT 中配件数据扣减；重进世界 / 从枪械卸下再检查配件耐久保持；未配置 `durability` 的配件不扣耐久
- [ ] 消耗行为：`breaks_on_durability_exhausted: false`（默认）时耐久归零后物品保留、伤害值夹在上限（`/item ... hurt 999` 后仍存在且不会破坏）；`true` 时耐久归零后枪械按原版破坏消失（创造模式不破坏）；配件归零且 `breaks_on_durability_exhausted: true` 时配件从枪械卸下 / 移除，枪械修饰器缓存刷新且 Tooltip 不再显示该配件；`false` 时配件保留并停在 0 耐久
- [ ] 变换：`transform_to_on_durability_exhausted` 指向另一枪械 ID 时，耐久耗尽后枪械变为目标枪械（物品 NBT 内容 ID / 开火模式符合目标枪械）且不消失；配件指向另一配件 ID 时变为目标配件并保留在槽位，属性修饰器随之刷新；枪械指向配件 ID 或配件指向枪械 ID 时不执行变换（按破坏 / 保留规则处理）；目标未安装 / 非法时加载阶段记录错误并忽略，耗尽时按破坏规则处理
- [ ] 耐久条颜色：同时配置 `bar_color_at_min` / `bar_color_at_max`（分别测试 1 / 3 / 4 元素格式，如 `[255, 0, 0]` 与 `[0, 255, 0]`、`[255, 0, 0, 128]`），耐久从满到零颜色按剩余百分比线性过渡；只配置一端时使用原版耐久条颜色；超过 0–255 的数值被夹取且不崩溃
- [ ] 修理材料：`repair_material` 分别配置 `{"item": "minecraft:iron_ingot"}`、`{"tag": "forge:ingots/iron"}`、`["minecraft:iron_ingot", "#forge:ingots/iron"]` 或裸字符串 `"minecraft:iron_ingot"`；铁砧中放入受损枪械 / 配件与材料出现修理结果并恢复耐久，非材料不出现结果；每次修复消耗 1 个材料且不把物品修满溢出
- [ ] 原版附魔与铁砧：带 `durability` 的枪械 / 配件可在附魔台 / 铁砧 / 命令获得 `minecraft:unbreaking` 与 `minecraft:mending`；经验修补在经验球拾取时恢复枪械 / 配件耐久；耐久附魔按原版概率避免扣耐久；铁砧改名消耗经验并保留耐久；物品上无耐久附魔时行为与普通枪械一致
- [ ] 配件变换 / 写回：带变换的配件在开火后检查枪械 NBT，配件内容 ID 已更新且自定义数据保留；变换后继续开火仍正常扣耐久；多人下枪械持有者与旁观者物品栏同步正常

### F11 枪盾

#### 当前可测（资源加载 / 音效 / 未配置兼容）

- [ ] 资源加载校验：在枪械 / 配件 data 的 `gunsmithlib_extension.shield` 写入非对象（如数组 / 字符串）、`condition` 写入未知值或 `custom`、角度字段类型错误时资源加载阶段报错并定位到 `gunsmithlib_extension.shield.*`；省略所有字段时默认 `block_vanilla_damage_angle = 0`、`block_bullet_damage_angle = 0`、`condition = when_aiming`、`disable_shield_when_reloading = true`、`undisableable_by_axes = false`
- [ ] 音效注册：`/playsound gunsmithlib:shield_blocks_bullet master @s` 可播放原版盾牌格挡音效并显示字幕“Bullet blocked by shield”/“子弹被枪盾格挡”，客户端日志无缺失音效 / 资源包错误（`sounds.json` 仅引用原版 event，无新增音频文件）
- [ ] 未配置 `shield` 的存量枪械 / 配件：持枪时格挡行为与未安装本模组一致；`/damage @s 1 minecraft:generic` 不触发枪盾动画 / 音效；手持普通盾牌仍可正常原版举盾格挡
- [ ] 启动无 Mixin 注入失败日志（检查 `LivingEntityShieldMixin` / `PlayerShieldMixin` 与网络消息 1101 注册生效，多人客户端连接无 `Unknown message id` / 解码错误）

#### 需要测试枪包数据（枪械 / 配件 `gunsmithlib_extension.shield`）

- [ ] 枪械配置 `{"block_vanilla_damage_angle": 90, "condition": "always"}`：正面生物近战 / `/damage @s 1 minecraft:mob_attack`（或僵尸近战、骷髅箭矢）被格挡不掉血；从背后 / 侧面超出角度攻击掉血；角度边界附近（约 45°）符合预期（允许 1–2° 误差）
- [ ] 子弹格挡：枪械配置 `{"block_bullet_damage_angle": 90, "condition": "always"}`，正面被其他玩家射击不掉血且子弹命中效果（药水效果 / 火控等）不触发、无命中音效 / 命中粒子；从背后射击正常受伤；`block_bullet_damage_angle: 0` 时不格挡
- [ ] 条件切换：`condition: "when_aiming"` 仅右键瞄准期间格挡、松开瞄准立即失效；`when_not_aiming` 反之；`always` 始终生效；切换瞄准状态后下一发伤害 / 子弹立即按新状态判定
- [ ] 换弹停用：`disable_shield_when_reloading: true`（默认）时按 R 换弹期间不格挡任何伤害（即使 `condition: "always"`），换弹结束自动恢复；设为 `false` 时换弹期间仍按 `condition` 正常格挡
- [ ] 枪械 + 配件叠加：枪械配 `block_vanilla_damage_angle: 90`、配件配 `block_bullet_damage_angle: 120` 时两类角度各自取最大并分别生效；枪械 `condition: "always"`、配件 `condition: "when_aiming"` 时仅瞄准时配件角度生效、未瞄准仍按枪械角度；枪械与多个配件配置不同角度时取最大；内置配件同样计入
- [ ] 冷却与近距：主手枪械处于使用冷却（如斧头破盾后或 `/item ... hurt` 触发冷却）时不能格挡；伤害源位于玩家眼睛 0.001 格以内不格挡；`#minecraft:bypasses_shield` 伤害类型（如 `/damage @s 1 minecraft:out_of_world` 或虚空 / 同类标签伤害）不被格挡
- [ ] 原版格挡兼容：持枪盾正面受僵尸攻击时僵尸被击退（与原版举盾一致）；持枪盾被持斧玩家正面攻击时主手枪盾进入冷却且攻击者触发斧头破盾判定；配置 `undisableable_by_axes: true` 时被斧头攻击仍格挡且枪械不进入破盾冷却；`isBlocking` / `isDamageSourceBlocked` 等价举盾（可由其他模组 / 调试指令读取）
- [ ] 动画与音效：格挡子弹时播放 `gunsmithlib:shield_blocks_bullet` 音效并触发客户端动画状态机动画 `gunsmithlib:shield_blocks_bullet`；格挡原版伤害时播放音效并触发 `gunsmithlib:shield_blocks_damage`；仅 `ServerPlayer` 持有者收到 S2C 动画包；未配置对应动画的枪械无报错（触发为 no-op）
- [ ] 调试日志：服务端 debug 日志开启时格挡成功日志出现 `[cgcmgunlib-debug] gun shield blocked kind=BULLET entity=...` 或 `kind=VANILLA entity=...`；未格挡时不输出
- [ ] 多人同步：服务端取消伤害 / 命中后，攻击者与受击者客户端表现正常（无假伤害、无生命值不同步）；格挡子弹时弹丸表现（消失 / 命中位置）正常且不产生额外伤害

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

### F13 爆炸弹药扩展

#### 当前可测（资源加载 / 按键 / 音效 / 未配置兼容）

- [ ] 资源加载校验：在枪械 data 的 `gunsmithlib_extension.gun_explosive` 写入非法类型（`gun_explosive` 非对象、`airburst_distances` 非数字数组、`fragments` 非对象、`fragments.distribution` 非 `random`/`uniform`、`fragments.config_id` 非法资源位置、`safety_distance_flags` 非字符串数组）时资源加载阶段报错并定位到字段；`fragments.config_id` 缺省或 `fragments` 缺失时正常加载且不生成破片
- [ ] 启动与注册检查：启动日志无 Mixin 注入失败 / 实体或音效注册异常；`gunsmithlib:ballistic_computer` 音效可由 `sounds.json` 的 `block.note_block.bit` event 别名播放；控制设置中出现「弹道计算机」按键（`key.gunsmithlib.ballistic_computer`，分类为 CGC 射手，默认鼠标中键），可重绑
- [ ] 未配置 `gun_explosive` 的枪械：不显示空爆 HUD，Shift + 切换开火模式键仍执行原开火模式切换，瞄准时按弹道计算机键无 NBT 变化、无音效、无报错；普通射击 / 爆炸行为与 F13 之前一致
- [ ] `airburst_distance` 占位符仍复用 F13 查询：未配置 `gun_explosive` 返回 `0.0`；配置挡位 / 存入测距值后返回值与 HUD 显示一致（需在枪械显示文本中放入占位符）

#### 需要测试枪包数据（枪械 `gunsmithlib_extension.gun_explosive`）

- [ ] 空爆预设与 HUD：枪械配置 `airburst_distances: [50, 100, 150]` 与 CGC 爆炸数据（`enable_explode=true`），瞄准 / 不开镜开火分别验证子弹在约 `50 / 100 / 150` 格处爆炸；右下角显示 `💥50m` 等 HUD，Shift 切换开火模式键循环挡位并播放切换音效（配置了 `airburst_rangefinder_max_distance > 0` 时播放弹道计算机音效），其他玩家 / 重进后服务端 NBT `gunsmithlib:airburst_index` 同步正确；切换中不触发 CGC 原开火模式切换 / 音效 / C2S 包
- [ ] `airburst_distances_distribution`：分别配置 `0` 与 `0.5` / `1` 射击多次，验证 `0` 时固定距离爆炸，非零时爆炸距离在 `1 ± d` 比例范围内随机偏移且不会出现负距离；`airburst_rangefinder_max_distance > 0` 时存入的自定义测距距离优先于预设挡位
- [ ] 空爆与其他爆炸扩展联动：同时配置 F05 伤害源控制、F06 `potion_effects`、F19 `on_explosion` 震屏与破片，验证空爆点只爆炸一次（无重复爆炸 / 重复粒子 / 重复伤害），药水云在空爆点生成、爆炸伤害类型按 F05 替换、震屏按 F19 触发；未配置爆炸数据的枪械不会因有空爆挡位而爆炸
- [ ] 近炸引信：配置 `proximity_fuse_distance: 2` 与爆炸数据，向距离射线一定侧偏的生物 / 靶子射击，验证子弹经过其 2 格内即爆炸（而非穿透或等命中方块）；高速子弹（提高 `bullet_speed`）不穿模；不攻击射手自身、乘坐的载具 / 同车乘客、旁观者、不可拾取或已死亡目标；无目标时正常飞行
- [ ] 破片（`fragments`）：配置 `config_id` 指向一把破片枪、`count: 16`、`min_frag_velocity: 1`、`max_frag_velocity: 3`、`distribution: random`，爆炸后验证在爆炸点生成 16 个破片子弹并向球面随机方向飞出，速度在范围内变化，伤害归属到原射手；改为 `distribution: uniform` 后破片方向均匀覆盖球面；`fragments.config_id` 未安装 / 未加载时不生成破片且无崩溃
- [ ] `prevent_destroying_loot_items`：在地面放置掉落物并分别用 `true` / `false` 枪械在掉落物旁爆炸，验证 `true` 时掉落物不受爆炸伤害（也不被击退飞出），`false` 时按原版 / CGC 爆炸伤害掉落物
- [ ] 安全距离：配置 `safety_distance: 10` 与不同 `safety_distance_flags` 组合：
  - 默认（仅 `prevents_proximity_fuse`）：目标在 10 格内时近炸不触发，飞出 10 格后恢复；普通命中 / 空爆仍可爆炸
  - `prevents_proximity_fuse`：移除该标记后 10 格内近炸也会触发
  - `prevents_explosion`：10 格内命中方块 / 实体不爆炸、不生成破片、不触发震屏，空爆子弹在到达设定距离但仍在安全距离内时继续飞行并在飞出 10 格后爆炸；普通延迟引信同理
  - `prevents_airburst_rangefindinng`（上游拼写）：弹道计算机对 10 格内目标测距时显示 `gunsmithlib.message.airburst_rangefinder.too_close` 且不写入自定义距离
- [ ] 安全距离与 `prevent_destroying_loot_items` 同时配置、`fragments` 与药水云同时配置时无 NPE / 重复爆炸，`/data get entity` 查看子弹 NBT 含 `cgcmgunlib_explosive_*` 存档字段且重载后按原状态继续
- [ ] 脚本属性接口占位：`GunExplosiveProperties` 默认恒等（空爆 / 近炸 / 安全距离 / 破片数量均按数据文件值），`GunExplosiveProperties.setModifier` 回调可替换（F25 脚本尚未实现，本项仅确认无脚本依赖时行为不变）

### F14 测距仪与弹道计算机

#### 当前可测（注册 / 按键 / 占位符兼容）

- [ ] 启动与注册检查：启动日志无 `gunsmithlib:rangefinder_marker` 注册 / 渲染器注册 / Mixin 相关错误；`gunsmithlib:rangefinder_marker` 已注册（`/summon` 因 `noSummon` 被拒绝属预期）；日志无 `key.gunsmithlib.ballistic_computer` 键位冲突或缺失翻译告警
- [ ] 客户端按键：主手非枪械或枪械未配置 `airburst_rangefinder_max_distance > 0` 时按鼠标中键（或重绑后的键）不发包、无音效、无报错；打开 GUI / 未聚焦游戏窗口时按键不触发；旁观模式不触发
- [ ] 占位符与缓存：`rangefinder_result` 在主手持有枪械时输出 `%.2f` 命中距离 / 未命中返回估算最大射程，同 tick + partialTick 内缓存，下一 tick 切换视角后更新；非枪械 / 无玩家返回 `0`；`airburst_distance` 与 HUD / 弹道计算机写值一致（需要枪械显示文本中放入占位符，可使用 F23 已有测试枪包）

#### 需要测试枪包数据（测距 / 标记实体 / 弹道计算机）

- [ ] 测距规则与穿透：配置 `airburst_rangefinder_max_distance: 200` 的枪械，在 200 格内瞄准方块 / 实体按弹道计算机键，验证写入 NBT `gunsmithlib:airburst_rangefinder_stored_distance` 的距离等于实际命中距离（与 `/tp` / 方块坐标估算一致）；朝天空或无方块方向按该键显示 `gunsmithlib.message.airburst_rangefinder.too_far` 且不写入；退出瞄准状态再按该键清除已存距离并播放一次提示音，清除后 `airburst_distance` 回退到预设挡位 / `0.0`
- [ ] 射线检测过滤：给测距枪配置 `raytrace_control`（如忽略 `minecraft:glass`）或 CGC 穿透配置，验证 `rangefinder_result` 与弹道计算机可穿过忽略方块命中后方方块；配置 `obstructs` 后必定被阻挡；实体命中优先于方块（同距离内），命中玩家自身 / 载具 / 同车乘客 / 旁观者 / 已死亡 / 不可拾取实体被忽略；带 `#tacz:bullet_ignore` 对应 CGC 穿透标签的实体被忽略
- [ ] 标记实体同步与渲染：弹道计算机测距成功后命中点出现红色线段十字准星（无贴图 / 无缺失材质告警），约 5 秒（100 刻）后自动消失；附近其他玩家同样能看到标记；退出重进 / 切换维度后标记不残留（`noSave`）；命中实体移动时标记停在测距时的命中位置；同一玩家连续测距生成多个标记时各自独立到期
- [ ] 反馈音效与提示：测距成功与清除成功各播放一次 `gunsmithlib:ballistic_computer`；`too_close` / `too_far` 以 actionbar 显示且不播放成功音效；多人服务器中仅触发玩家本人收到反馈音效，不影响其他玩家
- [ ] 测试模组 / 插件调用公共 API（可选）：通过自定义测试模组调用 `Rangefinder.clip(shooter, start, direction, pierce, maxRange)`，验证 `BlockResult` / `EntityResult` / `MissResult` 类型、`getLength` / `getLengthOrDefault` / `asHitResult` 语义，`pierce = 0` 与 `pierce = 1` 时命中实体数量及返回目标符合「命中实体数小于 `pierce + 1` 且方块命中时返回方块，否则返回第 `pierce + 1` 个实体」；调用 `RangefinderSupport.getEstimatedMaxRange` / `getEstimatedRange` 与 `RangefinderAPI` 返回值一致
- [ ] F23 `rangefinder_result` 与 F14 联动回归：命中玻璃 / 可穿透方块、命中实体、未命中三种情况输出与 F14 测距一致；切换枪械 / 配件 `bullet_speed` 修饰与 `projectileSpeedMultiplier` 后估算最大射程按公式变化；无 TaCZ 火控 HUD 时客户端不报错（CGC 无 `RangefinderManager`，以 `RangefinderClientState` 缓存替代）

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

### F09 能量武器 V1（旧版 battery）

#### 当前可测（无枪包数据 / 基础加载）

- [ ] 启动与注册检查：启动日志无 `gunsmithlib:energy_weapon_cap` 能力挂接、`DefaultGunStateMixin` 注入或 `EnergyWeaponSystem` / `ChargeableTriggerSystem` 事件注册相关错误 / 崩溃；未配置 `battery` 的枪械开火、换弹、过热表现与未安装本模组时一致
- [ ] 数据校验（可使用最小测试枪包逐一验证）：`gunsmithlib_extension.battery` 中 `energy_per_shot` 缺失 / `0` / 负数 / 非整数或 `charge_power` 负数 / 非整数时，资源加载阶段日志明确报错并定位到对应资源与字段；`needs_reload_on_full_heat` 非布尔时同样报错；配置合法时无异常

#### 需要测试枪包数据（枪械 `gunsmithlib_extension.battery` + CGC 热量 / 弹药配置）

- [ ] 充放电能力：配置 `battery: {"energy_per_shot": 100, "charge_power": 50, "needs_reload_on_full_heat": true}` 的枪械，用外部 FE 充电源（如测试管道 / 电容）查询并充电，验证每次 `receiveEnergy` 最多接收 `charge_power`（50 FE），总能量上限 = `energy_per_shot × 总弹容量`（`/data get entity @s SelectedItem` 查看 NBT 含 `gunsmithlib:energy_stored` 余数键）；超上限后不再接收且无报错；`canExtract = false` 时外部设备无法从枪械抽取能量
- [ ] 能量与弹药换算：充电至不同档位（不足以装 1 发、恰好整数发、弹药满 / 半满、含枪管弹药的闭膛枪械 / 开膛枪械）后检查弹匣 / 枪管 / 备弹数与 `gunsmithlib:energy_stored` 余数符合 `能量 = energy_per_shot × 弹药数 + 余数`；备弹归零时 `dummy_ammo` 键被移除，普通背包供弹枪械不被误判为虚拟备弹
- [ ] 过热与换弹（`needs_reload_on_full_heat: true`）：射击直至过热锁出现后等待超过 `overheatLocktime`，验证过热锁不会像普通枪械那样自动解除（`DefaultGunStateMixin` 保持锁定）；过热期间尝试普通换弹（按换弹键）验证换弹被取消且无进度；换弹完成（换弹上弹事件 / 完成后）清除过热锁并将热量重置为 `0`，可再次射击；未过热时尝试换弹同样被取消（与上游 `EnergyWeaponBehavior` 一致）
- [ ] 过热转移与备弹回填：过热锁期间弹匣内剩余弹药转移为 `dummy_ammo` 备弹（弹匣 / 枪管清零）；换弹解除过热后点击换弹 / 等待自动回填，验证 `Gunsmith.magicReload` 将 `dummy_ammo` 备弹逐步装回弹匣且客户端物品栏同步；背包供弹（INVENTORY / MANUAL / FUEL）枪械因 `magicReload` 仅支持 `MAGAZINE`，记录其实际行为（已知限制）；未锁定时总弹药超过当前弹容量（如 `ammo_capacity` 属性下调）被钳制到上限并清除多余备弹
- [ ] 创建 / 无限供弹：创造模式玩家（`cgc$hasInfiniteAmmoFeed()`）换弹不被取消、过热锁按换弹事件正常清除，备弹不会无限堆积；服务端 `debug.log` 无异常
- [ ] `battery_v2` 优先：同一枪械同时配置 `battery` 与 `battery_v2` 时，`battery` 的换弹取消 / 过热锁保持 / 能量换算 / Forge Energy V1 能力均不生效，仅 V2 能力（`gunsmithlib:energy_weapon_v2_cap`）存在
- [ ] `ChargeableTriggerSystem` 兼容：若旧枪包带 `gunsmithlib:charging` / `gunsmithlib:charge_begin_time` NBT，查询 / 设置方法可读写，开火事件与玩家 tick 正常清理状态且不调用任何未实现脚本、不报错（F24 / F25 未实现，仅保留 NBT 状态兼容）
- [ ] 客户端接口：`EnergyWeaponVisuals.HUD` 的 `isEnabledFor` / `getBatteryPercent` / `getBackupAmmoDisplay` / `isOverheated` / `getStoredEnergy` / `getMaxEnergyStored` 对 V1 枪械返回数值与 NBT 一致（F20 / F21 接入前无 HUD 绘制与过热视听反馈属预期）

### F10 能量武器 V2（battery_v2）

#### 当前可测（无枪包数据 / 基础加载）

- [ ] 启动与注册检查：启动日志无 `gunsmithlib:energy_weapon_v2_cap` 能力挂接、`gunsmithlib:magic_laser` 实体注册或 `MagicLaserRenderer` 渲染器注册错误；`/summon gunsmithlib:magic_laser` 被拒绝（`noSummon` 属预期）；客户端无缺失材质 / 缺失模型告警；服务端独立启动不加载客户端渲染类
- [ ] 数据校验（最小测试枪包）：`battery_v2` 字段类型错误、`capacity` / `max_input_speed` / `max_output_speed` 负数或非整数、动态开关非布尔时资源加载阶段报错并定位字段；缺省值按 `0` / `false`；同一枪械同时配置 `battery` 与 `battery_v2` 时日志无异常
- [ ] 激光基础设施 API（需测试模组 / 调试代码）：调用 `LaserManager.spawnPulse(shooter, startPos, direction, range)` 验证客户端生成近似 1.4s 寿命的淡出线段激光（无贴图、无报错）；`MagicLaserUtils.clip` 返回与 `Rangefinder.clip` 一致的命中点 / 长度；`MagicLaser` 实体服务端 tick 自动移除、`noSave` 重进不残留；`EnergyWeaponVisuals.HUD` 对 V2 枪械返回电量百分比（0–100）及 long 能量值

#### 需要测试枪包数据（枪械 `gunsmithlib_extension.battery_v2`）

- [ ] 能力与 NBT：配置 `battery_v2: {"capacity": 100000, "max_input_speed": 500, "max_output_speed": 200}` 的枪械，外部 FE 设备经 `IEnergyStorage` 充电 / 放电，验证每次充放电不超过速率上限、容量上限正确、NBT `gunsmithlib:energy_v2_stored` 随充放电更新；卸下 / 切换枪械后能力随物品堆栈正常失效重建，不残留错误数据
- [ ] 长整型精度与 Forge int 饱和：配置 `capacity` / 能量超过 `Integer.MAX_VALUE`（如 `3000000000`）的枪械，通过 `GunBattery` 或 `GunEnergyStorage#getEnergyStoredL` 读写 long 精度正确；Forge `IEnergyStorage#getEnergyStored` / `getMaxEnergyStored` 返回 `Integer.MAX_VALUE`（饱和），`receiveEnergy` / `extractEnergy` 的 int 返回不超过 int 上限、不出现负数溢出；`GunBattery#getConfigured*` 与数据文件一致
- [ ] 动态属性钩子：配置 `dynamic_capacity: true` / `dynamic_max_input_speed: true` / `dynamic_max_output_speed: true` 后，未通过 `GunEnergyProperties.setModifier` 注册修改器时数值按数据文件基础值生效（恒等默认）；注册修改器（测试模组）后验证容量 / 输入 / 输出速率按回调结果变化；非动态字段修改器不参与计算
- [ ] V2 优先与不重复扣能量：同时配置 `battery` 与 `battery_v2` 时 `battery` 旧版行为与 V1 能力全部不生效；V2 枪械开火不自动扣除能量（未实现 F25 脚本时能量保持充放电后的值），不触发 F09 换弹取消 / 过热锁保持 / 弹药换算
- [ ] 激光视觉：通过测试代码 / 后续脚本调用 `LaserManager.spawnPulse` 验证第一人称与第三人称线段激光从近似枪口位置射出，命中方块 / 实体 / 未命中时端点与 `Rangefinder.clip` 结果一致，约 0.9s + 淡出后消失；多客户端同时触发各自独立渲染且不互相影响；与 Iris 光影、其它渲染 mod 同开时无崩溃（渲染矩阵 / 队列刷新兼容性未验证）
- [ ] 已知未实现项复核（预期行为，非缺陷）：电池 HUD 绘制（F20）、充电进度 / 过热视听反馈（F21）、开火扣能量与脚本 API（F25）均未接入；`enable_overheat_feedback` 无效果；`battery_v2` 枪械无自动激光开火

### F31 行为修复与可选配置

#### 当前可测（启动 / 配置 / 指令）

- [ ] 启动与配置生成：使用 `:forge-compat:reobfJar` 产物分别启动专用服务端与客户端，日志无 Mixin 注入失败、`NoSuchFieldError`、`IllegalStateException` 等异常（专用服务端不加载客户端 tracer / 交互推断类也不报缺失类）；`config/cgcmgunlib-common.toml` 生成 `alt_ap_formula = true`、`enable_special_hurt = true`、`enable_remove_interception = true`、`interact_key_inferencing = true`、`improve_tracer_rotation_stability = true`；`config/cgcmgunlib-client.toml` 生成 `improve_tracer_start_position_when_aiming = true`。逐项改为 `false` 重启，确认启动 / 运行无异常且对应行为切换（具体条目见下）；`remove_explosion_iframe` 与 `use_attack_damage` 为既有配置，按 F05 / F02 小节验证即可。
- [ ] 既有实现沿用检查：确认 F05 `remove_explosion_iframe` 与 F02 `use_attack_damage` 行为不变，无重复 Mixin 注入 / 重复事件监听导致的二次伤害或日志冲突。
- [ ] 交互键推断（无需枪包）：在 CGC 交互键名单为空且默认结果为 `false` 时开启 `interact_key_inferencing`，使用交互键对准箱子 / 门（方块 `use` 重写）、村民（`Mob.mobInteract` 重写）应可交互；对准石头、掉落物等未重写目标不应因推断变为可交互；将 `minecraft:chest` 加入 CGC 交互键黑名单方块后箱子仍不可交互（显式黑名单不被推断覆盖）；将 `minecraft:cow` 加入白名单后始终可交互；将 `interact_key_inferencing` 设为 `false` 后箱子 / 村民恢复不可交互（显式白名单除外）。楼梯（如 `minecraft:oak_stairs`）不报错且交互性跟随模型方块（自定义楼梯模型方块为可交互方块时需测试包验证）；通过数据包把方块 / 实体加入 CGC `InteractKeyType` 黑名单标签后推断不应覆盖黑名单。
- [ ] 冷却禁瞄（客户端常开，需测试代码 / 可设置原版物品冷却的枪械）：CGC 本体不设置原版物品冷却，需通过测试模组或调试代码在瞄准时执行 `player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), 100)`；下一客户端 tick 应取消瞄准（`ILocalShooter#cgc$isAim()` 变为 `false`，服务端同步退出瞄准），冷却期间再次按瞄准键不应进入瞄准；冷却结束后可正常瞄准；旁观模式不触发；控制台 / 服务端日志无异常，客户端只通过 CGC 瞄准状态包同步。

#### 需要测试枪包 / 数据包 / 测试模组

- [ ] `alt_ap_formula`：配置带 `armor_piercing_ratio` 属性（如 50%）的枪械分别射击无甲与铁甲 / 下界合金甲生物，对比 `alt_ap_formula = true` 与 `false`：开启时只结算一次全额伤害（不再出现普通段 + 穿甲段两次受伤提示 / 事件），护甲与韧性在结算时按 `-armorIgnore` 临时削减且结算后目标属性恢复原值；穿甲率 100% 时目标仍受到一次全额伤害（不是 0 伤害）；穿甲率 0% 时与普通单次伤害一致。用数据包 / 伤害事件验证 `damage_source_control`：配置 `master_type: "minecraft:on_fire"`、`master_type_ap: "minecraft:arrow"`，开启替代公式时单次命中伤害类型为 `minecraft:on_fire`（`master_type_ap` 不参与），关闭后恢复两段伤害类型。
- [ ] `enable_special_hurt`（子弹 / 近战 / 爆炸，需数据包标签与测试实体）：在数据包 `data/gunsmithlib/tags/entity_types/use_special_hurt.json` 中加入目标实体类型（如 `minecraft:zombie` 或测试模组 Mob），用对应枪械子弹、近战攻击与爆炸弹药分别命中，确认伤害正常且日志无异常；使用重写了 `hurt` / `actuallyHurt` / `setHealth` 并会抛异常的测试实体，验证 `super` 调用绕过其重写、异常时日志出现 `Tag gunsmithlib:use_special_hurt is unsupported on entity type ...` 且加入不支持集合后自动回退普通受伤调用（后续命中不再反复抛错）；`enable_special_hurt = false` 时不走特殊路径；未加标签的 Mob 行为与原版 / CGC 一致。
- [ ] `enable_remove_interception`（需测试模组）：由位于游戏层、类名不在安全前缀（不在 `com.mojang.` / `net.minecraft.` / `net.minecraftforge.` / `net.neoforged.` / `net.fabricmc.` / `com.tacz.` / `mod.chloeprime.` / `cn.chloeprime.` / `dev.xcolorful.`）且实现 `Goal` / `Behavior` 或 `Enemy` 的类，在飞行中的 CGC 枪射物上调用 `discard()` / `remove(KILLED)`：`enable_remove_interception = true` 时服务端取消移除，射物继续飞行；改为 `false` 后立即被移除；CGC 自身命中、超时、方块碰撞与正常清理仍能移除射物（`dev.xcolorful.` 前缀不被拦截，无残留实体）；普通实体与其他模组弹丸不受影响。
- [ ] `improve_tracer_rotation_stability`（需枪包与曳光 / 爆炸弹药）：`true` 时远距离连续射击曳光弹，观察客户端曳光不再出现随机倾斜 / 抖动；关闭后对比可复现原问题。未安装 `taczexpands` 时榴弹弹道粒子轨迹与子弹实际轨迹一致、不再下坠更快；安装 `taczexpands` 时确认 `ClientboundMoveEntityPacket` 不丢弃而 `ClientboundTeleportEntityPacket` 仍丢弃。多人 / 集成服务端下确认客户端弹丸位置、命中判定与服务端无显著偏差，无残留枪射物或命中丢失。
- [ ] `improve_tracer_start_position_when_aiming`（需枪包与瞄具 / 曳光弹）：第一人称对近距离方块 / 目标（50 格内，如 5–10 格）射击曳光弹，曳光起点随缓存射程缩短而靠近枪口，不出现原版起点过低 / 颤动；为枪械安装瞄具并开镜瞄准射击时，曳光起点从瞄具下方（约 `-0.75` 偏移随瞄准进度插值）而非瞄准镜中心发出；未装瞄具时仅应用近距离修正；超过 50 格或未命中 / 未触发客户端缓存时退回默认 50 行为；将 `improve_tracer_start_position_when_aiming = false` 后恢复 CGC 原始起点表现；高射速 / 多弹丸下观察客户端无明显卡顿。
- [ ] 交互推断（可选枪包 / 测试实体）：`gun_interact` 等使用 CGC 交互键的枪械包中，确认箱子 / 门 / 村民可按交互键交互且与显式黑白名单一致；可结合 F22 / 武器示例包回归。

### F17 命中 / 开火粒子与 AAA Particles 兼容

#### 当前可测（启动 / 资源加载 / 未安装 AAA 兼容）

- [ ] 资源加载校验：在枪械 / 弹药 data 的 `gunsmithlib_extension.hit_particles` / `shoot_particles` 写入非法类型（非数组、条目非对象、`aaa_particle_data` 非对象、`parameters` 含非数字、`triggers` 含非整数 / 超出 int 范围）时资源加载阶段报错并定位到 `gunsmithlib_extension.<field>[i]...`；未配置或置 `null` 时正常加载；显式空数组 `[]` 覆盖弹药配置（枪械配置优先）。
- [ ] 未配置粒子扩展的枪械 / 弹药：命中方块 / 实体 / 爆炸行为与原版 CGC 一致，不隐藏原版爆炸粒子，无额外粒子和报错；启动日志无 Mixin 注入失败（`TempExplodeHitParticleMixin` / `TempExplodeExplosionParticleMixin` 已应用），专用服务端无客户端类加载错误。
- [ ] 未安装 AAA Particles 环境（不含 `aaa_particles` mod）：`hit_particles` 中 `is_aaa_particle: true` 条目被忽略且不报错；`is_aaa_particle: false` 条目作为原版粒子正常生成；`shoot_particles` 全部忽略；`explosive_particle_alternate` 的原版粒子仍生成且隐藏原版爆炸粒子仍生效；日志不出现 AAA API 解析 warn。
- [ ] 非爆炸子弹配置 `explosive_particle_alternate: true` 的条目：普通命中（`getExplosionData` 未启用爆炸）不生成该替换条目，只在含爆炸数据的子弹爆炸 / 空爆 / 引信事件时生成。

#### 需要测试枪包数据（枪械 / 弹药 `gunsmithlib_extension.hit_particles`，原版粒子）

- [ ] 命中方块：配置原版粒子（如 `minecraft:crit`、带元数据 `minecraft:item minecraft:apple`，`count: 10`、`dx/dy/dz: 0.1`、`speed: 0.1`），射击方块时在命中点沿方块面法线外偏移约 `0.25` 格生成对应粒子，`item` 粒子显示苹果物品纹理；非法 `particle_id` 首次使用日志 warn 并跳过该条，不崩溃。
- [ ] 命中实体：射击生物 / 玩家时粒子在命中点沿子弹飞行反方向偏移约 `0.25` 格生成；命中自身 / 无速度退化时法线向上不出 NaN。
- [ ] 自适应方块粒子：`is_adaptive_block_particle: true` 时命中方块喷出命中方块的破坏粒子（`BlockParticleOption(BLOCK, state)`），命中实体不生成；`false` 时命中方块不生成但命中实体按配置粒子生成；缺省时命中方块和实体均按 `particle_id` 原粒子生成。
- [ ] 枪械覆盖弹药：枪械与弹药索引分别配置不同 `hit_particles` 时使用枪械配置；枪械显式配置 `[]` 时命中不生成粒子（不回退弹药）；枪械未配置时使用弹药索引配置。
- [ ] `explosive_particle_alternate`：爆炸弹药配置替换粒子（如 `minecraft:explosion` 或 `minecraft:large_smoke`，`count` 便于观察），直接命中方块 / 实体、空爆、延迟引信爆炸时在命中 / 爆炸点生成替换粒子；原版爆炸烟雾 / 爆炸粒子不出现，但爆炸音效、实体伤害 / 击退与方块破坏（`toBlow` 列表）仍正常；多人下其他玩家同样看不到原版爆炸粒子但仍被击退 / 看到方块破坏。配置 `false` 时不替换、不隐藏原版爆炸粒子。
- [ ] 隐藏原版爆炸包隔离：配置替换粒子后连续交替使用「配置替换粒子」与「未配置替换粒子」的枪械爆炸，未配置枪械原版爆炸粒子 / 音效 / 击退正常，`TempExplodeExplosionParticleMixin` 的 `ThreadLocal` 不残留；如方便用网络调试 / 测试模组确认监听原版爆炸包的第三方模组不再收到被替换的 `ClientboundExplodePacket`（自定义包替代）。
- [ ] F13 安全距离联动：爆炸弹药同时配置 `explosive_particle_alternate: true`、`safety_distance` 与 `prevents_explosion`，安全距离内命中 / 触发不爆炸、不生成替换粒子、不隐藏爆炸包；飞出安全距离后正常爆炸并生成替换粒子；`explosive_particle_alternate: false` 且安全距离阻止时行为与 F13 一致。
- [ ] 自爆去重：直接命中的爆炸弹只生成一次命中 / 爆炸粒子（`HIT_HANDLED` 生效），不出现两份；被安全距离阻止后飞出再爆炸能正常生成一次。

#### 需要 AAA Particles（安装 `aaa_particles`，配置 `aaa_particle_data` 与 AAA 粒子 id）

- [ ] AAA 命中粒子：`hit_particles` 配置 `is_aaa_particle: true`、`particle_id` 为已注册 Effekseer 粒子 id、`aaa_particle_data.scale` 与 `parameters` / `triggers`，命中方块 / 实体时在 AAA 约定位置与法线朝向生成粒子；`is_aaa_particle: false` 的原版备选条目在安装 AAA 后被跳过（不会同时出现原版粒子）。
- [ ] AAA 粒子参数：不同 `aaa_particle_data.scale` 粒子大小不同，`parameters` 传入动态输入影响粒子外观，`triggers` 触发对应触发器；`aaa_particle_data` 缺省时按 scale 1 且无参数 / 触发器生成。
- [ ] AAA 爆炸替换缩放：爆炸弹药配置 `is_aaa_particle: true` + `explosive_particle_alternate: true`，对比默认爆炸数据与通过配件修饰器 / CGC 爆炸缩放修改改变爆炸半径后的 AAA 粒子大小，应按「运行时爆炸半径 / 数据基础爆炸半径」比例缩放（默认比值 1）；同时原版爆炸粒子隐藏、安全距离内跳过。
- [ ] AAA 开火粒子（`shoot_particles`）：枪械 / 弹药配置 `shoot_particles` 且 `is_aaa_particle: true`（枪械优先回退弹药），第一人称开火粒子从枪口 / 准星偏移位置朝视线方向生成；第三人称、其他玩家视角或旁观实体时从固定局部偏移 `(0.06, -0.08, 0.8)` 按偏航 / 视线方向生成；`is_aaa_particle` 缺省 / `false` 的条目不生成；装瞄具 / 瞄准开火时第一人称偏移随 `muzzleRenderOffset` 变化；联机下本地开火与 S2C 同步开火各生成一次不重复。
- [ ] AAA 异常回退：`shoot_particles` / `hit_particles` 非法 AAA 粒子 id 被跳过且不崩溃；AAA Particles 已加载但 API 反射失败时日志出现一次 warn，所有 AAA 条目静默跳过，原版粒子与隐藏逻辑不受影响；仅客户端安装 AAA 时服务端命中 AAA 被跳过（服务端出现一次 warn），原版命中粒子仍正常。

### F18 弹道轨迹（AAA 粒子）

#### 当前可测（启动 / 资源加载 / 未安装 AAA）

- [ ] 资源加载校验：`gunsmithlib_extension.bullet_trails` 非法类型 / 条目非对象 / `aaa_particle_data` 非法以及 `hide_vanilla_bullet_trails` 非 boolean 时资源加载阶段报错并定位字段；未配置时正常加载。
- [ ] 未配置 `bullet_trails` 或未安装 AAA Particles 时，`hide_vanilla_bullet_trails: true` 不生效，CGC 原版曳光保持正常显示；启动日志无 Mixin 注入失败（`GunProjectileRendererBulletTrailMixin` / F31 `GunProjectileRendererTracerMixin` 均应用），客户端开火 / 移动 / 渲染无异常。
- [ ] 安装 AAA 但 `bullet_trails` 中所有条目未设置 `is_aaa_particle: true`（缺省 / `false`）时，不绑定 AAA 轨迹粒子；扩展 `hide_vanilla_bullet_trails` 默认 `true` 时原版曳光隐藏（当前实现不要求至少一条有效轨迹），显式 `false` 时原版曳光保留。
- [ ] F31 共存回归：未配置 `bullet_trails` 时 F31 的 `improve_tracer_start_position_when_aiming` 第一人称曳光起点仍正常（`GunProjectileRendererTracerMixin` 重定向未受影响）。

#### 需要测试枪包数据与 AAA Particles（`gunsmithlib_extension.bullet_trails`）

- [ ] 基础 AAA 轨迹：枪械 data 配置 `bullet_trails: [{"particle_id": "<已注册 AAA 粒子 id>", "is_aaa_particle": true, "aaa_particle_data": {"scale": 1.0}}]`，安装 AAA Particles 后客户端开枪，每颗枪射物生成随子弹飞行的 AAA 弹道拖尾；`aaa_particle_data.scale` 改变轨迹大小；不同枪械 / 弹药配置不同粒子 id 各自生效。
- [ ] 枪械优先回退弹药：枪械与弹药索引同时配置 `bullet_trails` 时使用枪械配置；枪械显式 `[]` 时不生成轨迹（不回退）；枪械未配置时回退弹药索引配置；其他玩家发射的枪射物在本地客户端同样绑定轨迹。
- [ ] `hide_vanilla_bullet_trails` 默认与开关：不写该字段时默认 `true`，配置有效 AAA 轨迹后 CGC 原版曳光线不再显示，仅见 AAA 轨迹；显式 `false` 时 AAA 轨迹与 CGC 原版曳光同时显示；隐藏后 F31 第一人称起点修正不再可见（曳光整体取消），但爆炸粒子 / 音效等不受影响。
- [ ] `is_aaa_particle` 强制：`bullet_trails` 条目省略 `is_aaa_particle` 或设为 `false` 时被忽略不生成 AAA 轨迹。
- [ ] 高速子弹与生命周期：提高 `bullet_speed` / 高射速连续射击下 AAA 轨迹紧随子弹、不抖动 / 不滞后 / 不残留；命中方块 / 实体立即移除的子弹不抛异常；子弹超时 / 销毁后 AAA 绑定粒子随实体结束。
- [ ] AAA 未安装 / API 不兼容回退：移除 AAA Particles 模组或使用不兼容版本启动，`bullet_trails` 被忽略，CGC 原版曳光正常显示；日志出现一次 AAA API 解析 warn 且不刷屏、不崩溃。
- [ ] 多人 / 专用服务端回归：专用服务端未安装 AAA 时客户端轨迹仍按客户端配置生成（客户端侧 AAA），服务端无缺失类异常；多人下每个客户端只绑定自身可见枪射物一次，无重复轨迹或明显卡顿。

### F20 客户端显示扩展

#### 当前可测（启动 / 配置 / 资源加载校验）

- [ ] 启动与 Mixin：使用 `:forge-compat:reobfJar` 产物启动专用服务端与客户端，日志无 Mixin 注入失败、`NoSuchMethodError`、`NoClassDefFoundError`、`ClassCastException`；专用服务端不加载客户端类，客户端 `GunDisplayMixin` / `GunDisplayInstanceMixin` / `AssetsInstanceManagerMixin` / `GunHudBuilderMixin` 均应用；`config/cgcmgunlib-client.toml` 生成 `hud_ammo_type_name_option = "STYLED"`、`hud_ammo_type_icon_option = "STYLED"`（F21 配置同次验证），修改为 `ENABLE` / `DISABLE` 并重启无配置回写循环或反复重载日志。
- [ ] 未配置显示扩展的枪械：HUD、第一人称渲染、模型与动画与原版 CGC 一致；`enable_overheat_feedback` 缺省不产生烟雾或音效；无额外日志 / 性能异常。
- [ ] 配置校验：在客户端枪械显示 JSON 的 `gunsmithlib_extension` 写入 `current_ammo_display_type: "battery"` / `"counter"` / `"default"` 正常加载；写入非法值（如 `"foo"`）时资源加载阶段明确报错 `must be one of default, battery, counter`；`variant_icon` 非法资源位置报错；字段类型错误（如 `"unlock_transparency": "yes"`、`"fire_control_hud_version": "x"`、`"hide_heat_bar_overlay": 1`）按 `gunsmithlib_extension.<field>` 定位报错。
- [ ] 资源重载：客户端 F3+T 重载资源 / 数据包后无异常，显示 redirection 覆盖状态（若有 F08 或调试代码调用 `GunDisplayRedirection.setRedirectionData`）在重载后仍保持，不会丢失或被重复挂载。
- [ ] 客户端 API（需测试模组 / 调试代码）：通过 `GunDisplayExtensionApi` 读取显示扩展字段与 `EnhancedGunDisplay` / `EnhancedGunDisplayInstance` 接口不抛异常；`getVariantName` / `getVariantIcon` / `getFireControlHudVersion` / `hideHeatBarOverlay` 返回值与 JSON 一致；`GunDisplayRedirection.setRedirectionData(map)` 后主显示实例覆盖到变体并可通过 `cgcm$acceptOverride(null)` 清除。

#### 需要测试枪包数据（客户端枪械显示 `gunsmithlib_extension` + 枪械 data）

- [ ] `unlock_transparency: true`：第一人称持枪渲染变为半透明（`entityTranslucent`），与 CGC 原生 `enable_transparency` 表现一致；设为 `false` 且原 `enable_transparency` 为 `false` 时保持不透明；第三人称不受影响。
- [ ] `current_ammo_display_type`：普通枪械分别配置 `default`（原弹药计数样式）与 `battery`（HUD 显示 `百分比%` + 备弹 + 开火模式括号）；`counter` 时强制不显示电池 HUD；能量武器（`battery` / `battery_v2`）`default` 显示百分比、满电 `100%` 青色 / `0%` 红色 / 其余白色，备弹（`getBackupAmmoDisplay`）大于 0 时以暗青色显示；普通枪械强制 `battery` 时百分比按（弹匣 + 枪管 + 虚拟备弹）/ 总弹容量计算；`battery` 模式下 F21 弹药类型名称仍追加显示。
- [ ] `hide_heat_bar_overlay`：CGC 无热量条 overlay，配置后无视觉效果也不报错（仅验证解析与 `hideHeatBarOverlay` 返回 `true`）。
- [ ] `variant_name` / `variant_icon` / `fire_control_hud_version`：仅验证解析与 API 读取（F08 / F12 未实现，无界面效果）；`fire_control_hud_version` 缺省返回 `2`。
- [ ] 显示 redirection（F08 / 测试模组）：调用 `GunDisplayRedirection.setRedirectionData` 将主枪械 ID 指向变体枪械 ID 列表后，变体枪械的 `getGunModel()` / `getAnimStateMachine()` 返回主枪械显示实例的模型 / 状态机；重载资源后覆盖仍生效；`cgcm$acceptOverride(null)` 后恢复自身模型；变体不存在或主变体相同不报错。

### F21 弹药类型 HUD 与过热视听反馈

#### 当前可测（配置生成 / 未配置兼容 / 启动 Mixin）

- [ ] 配置生成：`config/cgcmgunlib-client.toml` 生成 `hud_ammo_type_name_option = "STYLED"` 与 `hud_ammo_type_icon_option = "STYLED"`（枚举值 `DISABLE` / `ENABLE` / `STYLED`）；分别改为 `ENABLE` / `DISABLE` 重启确认配置值保持且无 Forge 配置回写循环 / 反复重载日志。
- [ ] 启动与 Mixin：客户端启动无 `GuiOverlayMessageAccessor` / `DefaultGunFireOverheatMixin` 注入失败、`NoSuchFieldError`（`overlayMessageTime` 映射 `f_92991_`）或 `IllegalArgumentException`；专用服务端仅加载 core Mixin 且无客户端类加载错误；`GunLibClientFeatures.init` 注册 `AmmoTypeHudClient` / `OverheatFeedbackClient` 无 `IllegalArgumentException`。
- [ ] 未配置 `enable_overheat_feedback` 的枪械：过热锁定后无 `POOF` 烟雾、锁定瞬间无 `FIRE_EXTINGUISH` 音效；未持枪 / 主手非枪械 / 弹药索引无 `name_lang` 时 HUD 文本保持 CGC 原样、不绘制图标。
- [ ] 配置校验：`enable_overheat_feedback` 非 boolean 类型在枪械 data 资源加载阶段报错并定位字段；弹药索引中该字段不生效（不回退弹药扩展）；缺省为 `false`。
- [ ] 图标 / 消息判定（无需特殊枪包）：普通 action bar 消息（如 `/title @s actionbar ...`）或聊天提示不触发弹药类型图标绘制；持枪时 action bar 枪械 HUD 持续刷新期间图标与文字同步淡出，HUD 关闭 / 切枪后图标立即消失。

#### 需要测试枪包数据（枪械显示 / 枪械 data / 弹药索引 + 客户端配置）

- [ ] 名称模式：分别将 `hud_ammo_type_name_option` 设为 `ENABLE` / `STYLED` / `DISABLE`，持枪显示枪械 HUD：`DISABLE` 保持 CGC 原样；`ENABLE` 在 HUD 末尾追加弹药类型 `name_lang` 本地化文本并保留 `§` 原色；`STYLED` 去除格式并显示统一 `#D0D0D0` 颜色；无 `name_lang` 或空文本时不追加；名称与电池 HUD（F20）文本同时生效；长名称观察是否超出 action bar 可用区域（当前未截断）。
- [ ] 图标模式：分别设置 `hud_ammo_type_icon_option` 为 `ENABLE` / `STYLED` / `DISABLE`：`DISABLE` 不显示图标；`ENABLE` 在 HUD 文本左侧显示 `×` + 弹药 `slot_texture_location` 16×16 贴图；`STYLED` 贴图统一乘 `#D0D0D0` 着色（无 `gunsmithlib:ammo_type` shader）；无槽位贴图或 `NULL_LOCATION` 时不绘制；图标与 action bar 文本同步淡出（剩余 20 tick 内透明度递减），且不因其他 action bar 消息覆盖而残留；验证 GUI 缩放 / 不同分辨率下位置对齐。
- [ ] 过热反馈烟雾：枪械 data 配置 `"enable_overheat_feedback": true` 且带热量数据（`heat_data`）的枪械持续射击至过热锁定，锁定期间约每 2 tick 在枪口近似位置生成 `POOF` 烟雾（速度向上 `0.25`），视野内其他玩家可见相同烟雾；未过热 / 解锁降温后烟雾停止；第三人称 / 其他玩家过热时本地客户端同样能看到烟雾；多个实体同时过热时各自独立节奏。
- [ ] 过热反馈音效：过热锁定瞬间服务端播放 `minecraft:entity.generic.extinguish_fire` 音效（音量 `1`、音调 `0.8`），锁定保持期间不重复播放，解锁降温后不播放；关闭 `enable_overheat_feedback` 或枪械未过热时不播放；多人下附近玩家均能听到；对比 `needs_reload_on_full_heat` 枪械换弹解锁后再次过热仍播放一次；脚本 / 调试直接 `setOverheatLock` 不播放（F24 未实现）。
- [ ] 既有实现回归：F09 / F10 能量武器 HUD（F20）与电池行为、F13 空爆 HUD、F22 描述性词缀、F31 曳光起点修正无回归；HUD 消息链 `GunHudBuilderMixin` 不导致原版 action bar 消息重复或异常。

### F12 火控与制导

#### 当前可测（启动 / 配置 / 资源加载校验 / 缓存与日志）

- [ ] 启动与 Mixin：使用 `:forge-compat:reobfJar` 产物启动专用服务端与客户端，日志无 Mixin 注入失败、`NoSuchMethodError`、`NoClassDefFoundError`、`ClassCastException`，也无 refmap 缺失导致的目标未找到警告；确认 `GunDataParsingMixin` / `GunDisplayParsingMixin`、`DefaultGunFireFireControlMixin`、`GunProjectileFireControlMixin`、`ModEntitiesUpdateIntervalMixin`、`ChunkMapHomingTrackDeltaMixin` 均应用；专用服务端不加载客户端类，客户端 `GunDisplayParsingMixin` 已应用。
- [ ] 配置生成：启动后 `config/cgcmgunlib-client.toml` 生成 `official_fire_control_on_blocks = true` 与 `official_fire_control_on_block_calibration_passes = 4`；分别改为 `false` / `0` 并重启确认值保持且无 Forge 配置回写循环 / 反复重载日志；写入越界值（如 `-1` 或超过 `2147483647`）按配置范围处理。
- [ ] 资源加载校验：在测试枪 data 的 `gunsmithlib_extension.fire_control` 写入非法类型（如 `"fire_control": []`、`"angular_range": "x"`、`"torque": true`、`"torque_lerp_rate": {}`）时资源加载阶段报错并定位到 `gunsmithlib_extension.fire_control.*`；写入旧格式顶层键 `tacz_fire_control_extension:fire_control_system` 的 `aim_cone_angle` 非数字时同样报错并定位。
- [ ] 未配置 `fire_control` 与旧键的存量枪械：射击行为、HUD 与未安装本模组时一致，无额外准星 / 方框标记 / 锁定日志；普通 `GunProjectile` 仍保持 F31 曳光稳定（位置 / 传送包被过滤）行为。
- [ ] 火控 HUD 版本读取：客户端枪械显示 JSON 配置 `fire_control_hud_version` 为 `0` / `1` / `2`（缺省 `2`）；无需特定枪包时可通过带扩展数据的最小枪械观察主手切换时版本值变化（需数据修复生效：`GunDisplayParsingMixin` 正常加载 `gunsmithlib_extension`），客户端无异常；`0` 时不绘制任何火控准星。
- [ ] 目标搜索缓存与回归：客户端 / 服务端 tick 后 `TargetSearcherCache` 清空，无跨 tick 残留锁定；打开背包 / 切换维度 / 重载资源包后无 NPE 或持续绘制旧目标。
- [ ] 调试日志：开启 debug 日志后，无锁定目标时不刷屏；有锁定目标时日志出现 `[cgcmgunlib-debug] fire control high-speed lock ...` / `fire control homing bullet created ...` / `fire control hud locked ...` / `fire control hud lost ...` / `fire control block prediction ...` 之一，字段可读且不抛异常。

#### 需要测试枪包数据（枪械 data `gunsmithlib_extension.fire_control` 或旧 TaCZ 顶层键 + 客户端枪械显示）

- [ ] 高速动能弹（无 `torque`）：枪械 data 配置 `{"angular_range": 15, "range_override": 100}`（另配普通高速子弹），准星对准射程内可攻击生物后开火，子弹发射后直接朝目标命中点修正并在飞行中继续追踪移动目标；日志出现 `fire control high-speed lock`；多人下附近客户端观感与服务端命中一致（依赖 `trackDeltas` 放行，F31 不应丢弃该子弹移动包）；未瞄准目标 / 目标在锥角外或 LOS 被方块阻挡时不锁定。
- [ ] 低速制导弹（有 `torque`）：枪械 data 配置 `{"angular_range": 15, "torque": 5, "torque_lerp_rate": 1}`（低速子弹），开火后子弹每 tick 限角转向追踪目标，`torque_lerp_rate` 增大时前段转向更快；服务端与客户端日志出现 `fire control homing bullet created`；客户端收到 S2C ID 1106 后本地预测转向与服务端 2 tick 位置修正无明显抖动 / 瞬移（验证 `updateInterval` 缩短到 2 且速度包正常）。
- [ ] 属性联动：在枪械 / 配件 `attribute_modifiers` 中添加 `gunsmithlib:aim_lock_range`（如 `amount: 50`）与 `gunsmithlib:aim_lock_angle`（如 `amount: 30`，`operation: ADDITION`），锁定距离 / 角度按配置 base 与属性修饰器动态扩大；卸下配件后恢复原值；仅配置属性无 `fire_control` 数据时不锁定（枪械无扩展数据时搜索返回空）。
- [ ] `range_override` 与有效射程：`range_override` 留空 / `-1` 时按武器有效射程锁定（安装增加有效射程的配件后锁定距离随之增加）；设为正数（如 `30`）时覆盖有效射程为 30 格；超过 `1024` 按 `1024` 处理；`angular_range < 0.5` 时始终不锁定。
- [ ] 旧版 TaCZ 火控数据兼容：在枪械 data 顶层写入 `"tacz_fire_control_extension:fire_control_system": {"aim_cone_angle": 20}`，无新版 `fire_control` 时锁定角按 20 度生效且不报错；同时配置新版 `fire_control` 时新版优先；不检测 TaCZ 模组，日志无相关冲突提示。
- [ ] 火控 HUD v1：`fire_control_hud_version: 1`，持枪瞄准锁定生物时在目标投影位置显示红色 `[+]`，移动视角 / 目标出屏后准星跟随并离屏消失；变焦 / 高 GUI 缩放下位置对齐。
- [ ] 火控 HUD v2：`fire_control_hud_version: 2`，锁定敌对生物（僵尸 / 骷髅等）显示红色准星，中立生物（实现 `NeutralMob` 的生物，如末影人 / 狼）显示黄色，友好 / 玩家 / 其他显示青色；锁定瞬间外环从大约 `3×` 在 10 tick 内过渡到 `1×` 并持续慢速旋转；目标超过 16 格时准星上方显示目标名称，≤ 16 格时不显示；切换 `fire_control_hud_version` 为 `0` 时不绘制。
- [ ] 敌我判定：锁定狼 / 猫 / 马 / 被驯服的宠物（`OwnableEntity` / `TraceableEntity`）按主人敌我关系着色；射向被玩家所属实体 owner 的同伴显示青色；敌对生物与友方生物在同一视野内切换目标时颜色与选中动画正确刷新，日志出现 `fire control hud locked` / `lost`。
- [ ] 方块落点预测：持带 `fire_control` 的枪械、开镜瞄准进度 ≥ 0.9 并瞄准远处方块，`official_fire_control_on_blocks = true` 时出现橙色十字落点标记并约每 10 tick 输出 `fire control block prediction gun=... distance=... drop=... pos=...`；`official_fire_control_on_blocks = false` 时不出现标记；`official_fire_control_on_block_calibration_passes` 改为 `0` 时不校准（仅初始落点），改为 `8` 时标记更接近实际弹着点；瞄准实体或天空时不显示方块标记。
- [ ] 与 CGC 瞄具 / 视角 / 开火模式兼容：装配瞄具开镜（含归零角度调整）、切换开火模式（半自动 / 全自动）时射击与火控准星 / 方块预测位置不漂移，火控不改动玩家视角与归零值；潜行 / 非枪械 / 换弹中不触发火控搜索。
- [ ] 多人 / 专用服务端：专用服务端仅启用服务端逻辑；两名玩家附近时均收到 1106 包且客户端日志无 `Unknown message id` / 解码错误；远端制导弹丸本地预测飞行，服务端命中判定与客户端视觉一致；射手离线 / 切换维度后制导弹丸不 NPE 并继续或自然结束。
- [ ] 回归：F13 空爆 / 近炸、F14 测距与弹道计算机、F15 跳弹、F16 `raytrace_control`、F31 曳光稳定与起点修正、F17 粒子 / 弹道轨迹在带火控枪械与普通枪械上均无回归；`ModEntities.GUN_PROJECTILE` 更新间隔改为 2 后对非火控弹丸带宽 / 位置同步无异常。

### F24 逻辑脚本扩展 API（v1）

#### 当前可测（启动 / 沙箱常量 / 基础 API / 事件与日志）

- [ ] 启动与 Mixin：使用 `:forge-compat:reobfJar` 产物启动专用服务端与客户端，日志无 Mixin 注入失败、`NoSuchMethodError`、`NoClassDefFoundError`、`ClassCastException` 与 refmap 缺失警告；确认 `ScriptManagerScriptingMixin`、`GunScriptApiScriptingMixin`、`TempExplodeScriptingMixin`、`ReloadFeedScriptingMixin`、`ItemCooldownsAccessor`、`CooldownInstanceAccessor` 在服务端应用，客户端额外应用 `GunAnimStateContextScriptingMixin` 且专用服务端不加载客户端类。
- [ ] 沙箱常量与回调入口：在任一带 Lua 逻辑脚本的枪械中打印 `GUNSMITHLIB_INSTALLED`、`GUNSMITHLIB_MAJOR_VERSION` / `MINOR` / `PATCH`（应为 `true`、`7`、`3`、`0`）与 `GUNSMITHLIB_INPUT_*` 常量；`gunsmithlib_register_callback("test_cb", fn)` 后 `gunsmithlib_get_callback("test_cb")` 返回同一函数，`gunsmithlib_unregister_callback("test_cb")` 后返回 `nil`；严格表达式脚本中不出现这些全局（不污染表达式沙箱）。
- [ ] v1 共享 API：逻辑脚本与客户端动画脚本中调用 `api:gunsmith_getGunId()`（返回当前枪械 id）、`api:gunsmith_getCooldownPercent()` / `api:gunsmith_getCooldownSeconds()`（开火后进入冷却时 > 0，冷却结束为 0）、`api:gunsmith_getEstimatedRange()`（与 F14 测距值一致，安装增加有效射程 / 穿透配件后随之增加）；v2 别名 `get_gun_id` / `get_cooldown_percent` / `get_estimated_range` 返回相同结果。
- [ ] 异步调度：脚本中调用 `api:gunsmith_asyncRunDelayed(function() ... end, 40)`，约 2 秒后在服务端 tick 中执行一次；`api:gunsmith_asyncRunCycled(function() ... end, 20, 3)` 每约 1 秒执行一次共 3 次后停止；延迟期间射手退出 / 枪械失效不抛异常且回调不再执行；客户端动画脚本中的异步任务按客户端 tick 调度。
- [ ] 逻辑机 v1 API：脚本调用 `gunsmith_playOverheatSound()`（仅服务端触发过热音效）、`gunsmith_triggerAnimationStateTransition("gunsmithlib:cooldown_start")`（客户端收到动画输入，当前状态机是否响应见限制）、`gunsmith_addEffect({...})` / `gunsmith_addEffectTo(target, {...})`（按 F06 药水表格式施加效果）、`gunsmith_spawnParticle(vec, {...})`（按 F17 粒子表格式生成粒子）；能量 V2 枪械只读 API 返回当前存储与配置容量 / 输入 / 输出速度；非法药水 / 粒子表仅输出告警日志，不中断脚本。
- [ ] 事件 API：注册 CGC `ICustomEventHandler` 或 Lua 回调，分别触发 `BulletCreateEvent`（子弹加入世界）、`ProjectileHitEntityEvent`（`AmmoHitAnythingEvent.Pre` / `AmmoHitEntityEvent` 可写 `baseDamage` / `headshotMultiplier` / `isHeadshot`）、`ProjectileHitEntityFinishEvent`（Post）、`ProjectileHitBlockEvent`（命中方块 Pre / Post）、`_TempExplode#explode`（`AmmoSelfExplodeEvent` / `AmmoHitAnythingEvent` Pre 可取消、Post 仅在爆炸成功时发布）、`_DefaultGunAction#_defaultReloadFeed`（`GunReloadFeedEvent` Pre 可取消 / Post）；`ScriptExecutionContext` 在 Lua 回调内调用 `api:gunsmithlib_extension():bullet_entity()` / `ammo_hit_entity_event()` / `control_panel()` 返回当前上下文对象，回调外返回 `nil`。
- [ ] 回归：未安装脚本 / 无 `gunsmithlib` 调用的存量枪械与未安装本模组时行为一致；脚本异常时服务端日志带枪械 id 且不导致后续开火崩溃；专用服务端无客户端类加载异常。

#### 需要测试枪包数据（枪械脚本表 `script` / `data/<ns>/scripts/*.lua` 与客户端动画脚本）

- [ ] `gunsmithlib_on_draw(api)` / `gunsmithlib_on_put_away(api)`：在枪械脚本表定义两个函数，主手切换至该枪 / 切离该枪时分别调用一次，参数 `api` 可调用 v1 API；空手或切换非枪械物品不调用。
- [ ] `GunReloadFeedEvent` 语义：在枪械 `gunsmithlib_extension` / `script` 中配置供弹事件回调，Pre 中调用 `setCanceled(true)`（或 Lua 回调返回取消）时本次供弹被取消、枪械保持原弹药且 CGC `ShooterReloadFeedEvent` / 客户端同步不执行；`isTactical`（战术换弹）时 `willLoadBarrel()` 为 `false`，普通换弹为 `true`；`INVENTORY` 供弹枪械不发布事件。
- [ ] 命中写回：命中前事件中把 `baseDamage` 改为 `0` 或 `headshotMultiplier` / `isHeadshot` 改写后，实际伤害正确变化（验证写回 CGC context 生效）；取消事件后子弹不造成伤害且不触发死亡 / 药水等后续效果；命中方块 Pre 取消后方块不被破坏 / 爆炸不触发。
- [ ] `RicochetEvent`：确认当前版本未实现（F15 跳弹未接入）；使用 F15 跳弹枪械不会收到该事件，无异常日志。
- [ ] 游戏内运行稳定性：同一枪械频繁开火 / 连续命中 / 换弹 / 切枪时无 `ConcurrentModificationException`、回调泄漏或异步任务在实体卸载后持续执行。

### F25 脚本 API v2 与 gunsmithlib 标准库

#### 当前可测（标准库 / 扩展入口 / 状态查询 / 同步数据 / 属性修改）

- [ ] `gunsmithlib` 标准库：逻辑脚本与客户端动画脚本中调用 `gunsmithlib.new_resource_location("minecraft", "stone")`（返回 `minecraft:stone`）、`new_identifier("foo")`（返回 `minecraft:foo`）、`new_color(255, 0, 0)` / `new_color("#ff0000")` / `new_color(0xff0000)`、`int_color_from_rgb(1, 2, 3)`、`uuid_from_string` / `uuid_to_string` 往返、`new_vector3(1)` / `new_vector3d(1, 2, 3)`、`new_style_builder`（链式 `bold` / `color` / `font` / `italic` / `obfuscated` / `strikethrough` / `underline`）；非法资源位置抛 Lua 错误且不崩溃；`package.loaded.gunsmithlib` 与全局表一致。
- [ ] `gunsmithlib_extension()` 入口：逻辑脚本返回 `GunsmithLibLogicScriptExtension`，客户端动画脚本返回 `GunsmithLibAnimationScriptExtension`；`get_gun_id()`、`ternary_op(cond, a, b)`、`shooter_states()` / `entity_states()` / `entity_states(entity)`、`get_entity_by_uid` / `get_entity_by_uuid`、`synced_data()`、`target_searcher()` / `search([range, angle])`、`light_getter()`、`battery()`、`rangefinder()`、`vanilla_cooldown()`、`better_async()` 均返回非空或合理默认值（无射手 / 非能量枪械返回 `nil` / `0`，不抛异常）。
- [ ] 状态包装只读：`shooter_states()` 查询 `position` / `eye_position` / `bounding_box` / `get_head_rotation` / `get_body_rotation` / `get_attribute_value` / `get_potion_effect` / `get_health` / `is_crouching` / `is_on_climbable` / `get_scale` / `is_bolting` / `reload_state` / `is_aiming` / `aiming_progress` / `sprint_time` / 同步冷却；服务端 `server_shoot_states()` 返回 `shoot_needs_ammo` / `shoot_consumes_ammo`（创造 / 无限供弹为 `false`）；客户端 `client_shoot_states()` 返回 `get_scope_type`（无瞄具 / 铁瞄 / 瞄具分别对应 `IRON_ZOOM` / `SIGHT` / `SCOPE`）；`potion_effect_instance(effect)` 返回 `duration_ticks` / `duration_seconds` / `amplifier` / `level` / `is_ambient` / `is_visible` / `shows_icon`。
- [ ] `entity_states(entity)` 与世界查询：对生物 / 玩家 / 子弹 / 掉落物验证 `position` / `rotation` / `velocity_per_tick` / `get_look_direction` / `is_alive` / `exists` / `is_in_water` / `is_on_fire` / `light_level_*` / `block_light_level_*` / `sky_light_level_*` / `theoretical_light_level_*`；服务端 `get_entity_by_uid` 对离线实体返回 `nil`；客户端 `get_entity_by_uuid` 能查到附近已渲染实体；`light_getter()` 的 `get_block_light_i` / `get_sky_light_i` / `get_level_light_i` / `get_realtime_sky_light_i` / `get_theoretical_light_i` 与 F3 光照或客户端实际光照一致（整数 / 浮点坐标重载一致）。
- [ ] `synced_data()`：服务端对枪械 `synced_data().set_int("k", 1)` / `set_number("d", 1.5)` / `set_string("s", "x")` 后 `get_int` / `get_number` / `get_string` 立即读回；写入 NBT 键 `gunsmithlib:synced_ints` / `synced_doubles` / `synced_strings` 落盘；客户端读只读视图能读到服务端写入值，调用 setter 抛只读异常；缺省键调用 `get_int` / `get_number` / `get_string` 抛错、`optional_get_*` 返回 `nil`；配件视图 setter 写回 `setAttachmentCustomDataTag`。
- [ ] `control_panel()` 基础：服务端 `bullet_entity()` 返回当前子弹（回调外由参数传入子弹实体），`get_context_position()` 在命中前 / 命中后返回对应命中点或子弹当前位置；`control_panel().discard()` 立即移除子弹且不报错；客户端调用 `control_panel()` 抛 `UnsupportedOperationException`（不崩溃、可由脚本捕获）。
- [ ] 属性修改回调：启动日志确认 `ScriptPropertyModification.register` 在 `FMLCommonSetupEvent` 后无异常；枪械脚本实现 `update_modifier_cache(api, property, value)`（或旧名 `modify_property`）时，读取爆炸属性（`gunsmithlib_programmed_airburst_distance` / 爆炸伤害 / 半径 / 击退 / 破坏方块等）与能量动态属性（容量 / 输入 / 输出速度）触发脚本修改；返回 `nil` / 抛异常 / 递归调用时回退原值且不无限递归，日志有告警。
- [ ] 客户端 `translate` 与兼容 API：客户端动画脚本调用 `context:translate("gui.ok")` 与带参数键返回本地化文本；`logic_script_params()` 返回逻辑脚本参数表；`previous_*` 系列当前恒为 `false` / `-1` / 抛错（限制预期）；`gunsmithlib_on_draw` / `on_put_away` 在 v2 扩展中仍可用；`unload_all_ammo()` / `unload_all_attachments()` / `discard_weapon()`（创造模式跳过）与 `get_shooter_position` / `get_muzzle_position` / `get_front_vector` 返回合理值。
- [ ] 回归：未启用脚本 / 未实现扩展方法的存量枪械与未安装本模组时一致；客户端 / 专用服务端无 `java.awt.Color` 初始化失败、LuaJ 类缺失或平台类加载错误。

#### 需要测试枪包数据（v2 脚本、目标搜索 / 电池 / 子弹控制面板 / 同步数据 / 属性修改脚本）

- [ ] `target_searcher()` / `search()`：配置带 `fire_control` 或指定范围 / 角度的枪械，持枪时 `search()` 返回最近可攻击目标的 `target()` / `pos()` / `relative_pos()`，无目标返回 `nil`；`search(range, angularRadius)` 覆盖默认有效射程与锁定角；目标在视线 / 角度外不返回；与 F12 火控锁定结果一致（若同时启用）。
- [ ] 电池 v2 API：对 `battery_v2` 枪械调用 `battery().energy_stored()` / `energy_stored`、`get_configured_battery_capacity` / `max_energy_input_speed` / `max_energy_output_speed`；服务端 `set_energy_stored`、`extract_energy` / `receive_energy`（含 `simulate=true`）按容量与速率限制返回实际变化量；`privileged_extract_energy` / `privileged_receive_energy` 忽略速率上限但仍受容量限制；Forge Energy 能力读写与脚本 API 结果一致。
- [ ] `control_panel().create_fragments` / `explode`：在脚本中调用无参 / 位置参数 / `(pos, config, true)` 生成破片，破片数量与配置（含 `gunsmithlib_` 前缀与 CGC 键 / TaCZ 别名 `damage` / `radius` / `knockback` / `destroy_block`）生效；`explode` 在指定位置生成爆炸且不提前 `discard` 子弹（与默认命中爆炸对比），`triggers_script_modification=true` 时经枪械脚本修改爆炸伤害 / 半径 / 击退 / 破坏方块，`false` 时保持配置值；无射手 / 无枪械配置的子弹不崩溃。
- [ ] `AmmoHitEntityEventLua` 写回：在 Lua 命中前回调中调用 `ammo_hit_entity_event():set_base_damage(...)` / `set_headshot_multiplier(...)` / `set_is_headshot(true)`，实际命中伤害 / 爆头表现随之改变；只读上下文调用 setter 抛 `UnsupportedOperationException`；`get_total_damage()` 按 `base_damage × (is_headshot ? headshot_multiplier : 1)` 计算。
- [ ] 异步 / 冷却 / 测距 v2 别名：`better_async().async_run_delayed` / `async_run_cycled`、`vanilla_cooldown().get_cooldown_seconds` / `get_cooldown_percent`、`rangefinder().get_estimated_range()` / `get_estimated_range(pierce)` 与 v1 API 行为一致；冷却期间在客户端动画脚本中读取百分比随时间变化。
- [ ] 跨端同步与多玩家：服务端写入 `synced_data()` 后另一客户端 / 重新登录角色读取到最新值；专用服务端仅启用服务端扩展；客户端脚本访问客户端专属对象无 `NoClassDefFoundError`；`java.awt.Color` 在服务端无头环境正常构造与读取 RGB。
- [ ] 已知限制复核（预期行为，非缺陷）：`RicochetEvent` 不触发；`get_root_gun_id` / `get_root_gun_api` 回退当前枪械；`damage_weapon` / `damage_attachment` 告警并返回 `0`；客户端 `previous_*` 占位；弹药 / 配件 `script_params()` 为空表；`GUNSMITHLIB_INPUT_*` 未驱动客户端状态机；客户端 `gui_graphics` 等 HUD API 不存在（F27）。

### F26 弹药与配件逻辑脚本

#### 当前可测（启动 / 资源加载 / 基础兼容 / 日志）

- [ ] 启动与 Mixin：使用 `:forge-compat:reobfJar` 产物分别启动专用服务端与客户端，日志无 Mixin 注入失败、`NoSuchMethodError`、`NoClassDefFoundError`、`ClassCastException` 与 refmap 缺失警告；确认 `GunScriptManagerScriptingMixin` 在服务端应用，`FMLCommonSetupEvent` 后 `AmmoScripting` / `ScriptGunModifierHook` 注册成功（可观察后续脚本调用日志），专用服务端不加载客户端脚本类。
- [ ] 扩展字段校验：在测试枪械 / 弹药索引 / 配件数据的 `gunsmithlib_extension` 中分别写入非法 `script`（如 `"bad id"`）与非法 `script_param`（如 `"script_param": []` 或 `"script_param": 123`），资源加载阶段报错并定位到对应资源；删除非法配置后恢复正常加载。
- [ ] 未配置脚本回归：使用未配置 `script` 的存量枪械与配件进行开火 / 换弹 / 装拆配件 / 命中实体 / 伤害测试，行为与安装前一致，无 `ScriptBakery` 告警洪泛、无 `NullPointerException`、无属性被清零。
- [ ] 缺失数据脚本：配置 `script` 指向不存在的 `data/<ns>/scripts/*.lua` 时，首次读取对应属性 / 命中时日志出现一次 `Script ... not found`（或 `not valid` / `produced no result table`）告警，属性保持原值，游戏不崩溃；重新加载资源后修复脚本可再次生效。

#### 需要测试枪包数据（枪械 / 弹药 / 配件 `gunsmithlib_extension.script` 与 `data/<ns>/scripts/*.lua`）

- [ ] 弹药属性脚本：在弹药索引 `gunsmithlib_extension` 配置 `"script": "<ns>:scripts/ammo_test"`、`"script_param": {"k": 1, "s": "text", "b": true}`，脚本定义 `gunsmithlib_ammo_modify_property(api, id, value)` 打印 `api:ammo_id()` / `api:ammo_index()` / `api:script_params().k`（及 `api:get_gun_api()` / 驼峰别名）并按 `id` 返回修改值（如 `"rpm"` / `"ads"` / `"ammo_speed"` / `"effective_range"` / `"weight_modifier"` 返回 `value + 偏移`）；装备与弹药对应枪械并刷新修饰器（开火 / 换弹 / 安装配件后），HUD / 实际射速 / 开镜 / 弹速 / 有效射程随脚本返回值变化，且不改变枪械实际弹药数；返回 `nil` / 抛异常时回退原值并在日志记录弹药 id 与属性 id。
- [ ] 弹药运行时属性：在弹药脚本分别处理 `"armor_ignore"` / `"head_shot"` / `"pierce"` / `"knockback"`，验证命中护甲目标伤害、爆头倍率、穿透目标数 / 击退随返回值变化；命中同一目标时缓存在同一次修饰器计算内不重复叠加。
- [ ] 弹药命中事件：弹药脚本定义 `gunsmithlib_ammo_pre_hit_entity(api, event)`、`gunsmithlib_ammo_post_hit_entity(api, event)`，命中前打印并在 `event:set_base_damage(...)` / `set_headshot_multiplier(...)` / `set_is_headshot(true)` 修改；验证实际命中伤害 / 爆头按写回值生效，命中完成与击杀时 `post_hit_entity` 均被调用（击杀场景按 `AmmoHitEntityEvent` 语义分别触发 Finish 与 Kill），`api:shooter_states()` / `api:script_params()` 可用，客户端不执行服务端脚本，异常仅告警且不中断后续命中。
- [ ] 配件属性链顺序：在 MAGAZINE（`EXTENDED_MAG`）、MUZZLE、LASER、GRIP、SCOPE、STOCK 各安装带脚本的配件，脚本定义 `gunsmithlib_attachment_modify_property(api, id, value)` 与（测试兼容）`gunsmithlib_modify_attachment_property(api, id, value)`，打印 `api:attachment_type()` / `attachment_id()` / `attachment_index()` / `attachment_stack()` / `script_params()` 并链式修改 `"rpm"` / `"ads"` / `"damage"` 等属性；确认调用顺序固定为 MAGAZINE → MUZZLE → LASER → GRIP → SCOPE → STOCK（随后为模组追加槽位），后一个配件收到前一个配件的返回值，最终属性等于链式结果；仅定义回退方法名的脚本同样生效；某配件抛异常时保留此前链上结果并记录告警。
- [ ] 配件自身属性与耐久：脚本通过 `gunsmithlib_modify_attachment_property` 修改配件自身属性；在配件脚本调用 `api:damage_attachment(n)` 后，枪械 NBT 中该配件耐久按 F04 `durability` 规则减少、跨客户端同步刷新，耐久耗尽按 `breaks_on_durability_exhausted` / `transform_to_on_durability_exhausted` 处理；`api:synced_data()` 服务端可写并可被客户端读取，客户端 setter 抛只读异常；服务端写后广播物品栏刷新。
- [ ] 配件自身属性脚本入口：调用 `AttachmentScripting.modifyAttachmentProperty` 的耐久上限等自身属性修改在测试枪包中生效（当前仅提供 API，未接入 F04 `max_durability_modifiable`；记录预期为「API 可调用，耐久上限暂不随脚本变化」）。
- [ ] `gunsmithlib:shoot` / 逻辑脚本耐久入口：逻辑脚本调用 `api:gunsmithlib_extension():damage_weapon(n)` / `damage_attachment("slot", n)` 分别扣除主手枪械 / 对应配件耐久并返回实际扣除量；客户端 / 无射手 / 非法槽位返回 `0` 且不抛异常；与 F04 `damage_cases` 开火扣耐久回归无冲突。

### F27 客户端动画脚本与 HUD 绘制 API

#### 当前可测（启动 / 客户端 Mixin / 无脚本回归）

- [ ] 启动与 Mixin：使用 `:forge-compat:reobfJar` 产物启动客户端与专用服务端，日志无 Mixin 注入失败、refmap 缺失或 `NoSuchMethodError`；客户端确认应用 `LuaAnimStateMachineMixin`、`LuaAnimStateMachineBuilderMixin`、`AnimStateContextInanimatableMixin`、`GuiGraphicsAccessor`、`GameRendererFovClientMixin`、`ItemStackDisplayPropertyMixin`、`GunHudAmmoDisplayMixin`、`GunTooltipAmmoDisplayMixin`；专用服务端不加载 `ClientGunScriptingState` / `RenderHudHook` / `GuiGraphicsAPIImpl` 等客户端类且无 `NoClassDefFoundError`。
- [ ] 无脚本回归：主手持有未配置动画脚本的存量枪械、普通物品或空手时，HUD action bar、Tooltip、物品栏 / 手持耐久条与 F04 自定义耐久条颜色保持原样；`ItemStack#isBarVisible` / `getBarWidth` / `getBarColor` 无脚本调用异常；`GunHudAmmoDisplayMixin` / `GunTooltipAmmoDisplayMixin` 重定向不改变原有弹药显示。
- [ ] 显示脚本服务端隔离：专用服务端加载带客户端动画脚本的枪包时，服务端日志无 `gunsmithlib_modify_display_property` / `gunsmithlib_render_hud*` 执行记录或 `java.awt.Color` 相关错误；客户端正常进入世界无 `NoClassDefFoundError`。
- [ ] 客户端动画扩展基础：动画脚本调用 `context:gunsmithlib_extension()` 获取客户端扩展，验证 `get_camera_fov()` 与 `get_camera_v_fov()` 相等、`get_camera_h_fov()` 符合宽高比换算且进入世界后随瞄准镜 / 疾跑 / FOV 设置变化；`translate("gui.ok")` 正常返回本地化文本，带参数键走 `String.format` 且无参时不对 `%` 做格式化；`logic_script_params()` 返回枪械脚本参数表；`GUNSMITHLIB_INPUT_*` 常量在客户端动画脚本可见。
- [ ] `previous_*` 限制行为：默认 `has_previous_gun_id()` 为 `false`、`get_previous_ammo_amount()` / `get_previous_total_ammo_amount()` 为 `-1`、`get_previous_has_bullet_in_barrel()` 为 `false`、`get_previous_gun_id()` 抛 `IllegalStateException`；F08 变体系统接入前，若同一枪械物品栈的 gun id 发生变化（客户端 tick 兜底）后再查询应返回旧 gun id / 旧弹药 / 旧枪膛状态 / 总数（主手切换物品栈时清空，不把普通切枪误判为变体切换）。

#### 需要测试枪包数据（客户端动画脚本 `assets/<ns>/scripts/*.lua`、`gunsmithlib_modify_display_property` 与 HUD 钩子）

- [ ] `GuiGraphicsAPI` 基础绘制：动画状态机脚本定义 `gunsmithlib_render_hud(context, gui)`，使用 `metrics = gui:width()` / `height()`、`fill` / `fill_gradient` / `h_line` / `v_line` / `render_outline` / `set_color`、`draw_string`（含 `gunsmithlib.new_color` 与 `gunsmithlib.new_style_builder()` 的 `push_style` / `push_format` / `pop_style`）、`blit` / `blit_nine_sliced` / `blit_repeating`、`render_item` / `render_item_decorations`、`push_pose` / `pop_pose` / `translate` / `scale` / `rotate`、`enable_scissor` / `disable_scissor`；全部调用不崩溃且绘制位置、颜色、文本样式与裁剪区域符合预期；非法贴图 / 样式参数仅脚本错误日志不崩游戏。
- [ ] HUD 绘制钩子时机：同一动画脚本同时实现 `gunsmithlib_render_hud(context, gui)`（在原版 HUD 完成后绘制，盖在手部之上）与 `gunsmithlib_render_hud_before_hand(context, gui)`（在 AFTER_LEVEL 世界渲染结束、手部渲染前绘制，手部 / 手持物盖在其上）；F1 隐藏界面时 `before_hand` 不绘制；主手为空 / 普通物品 / 无脚本枪械时两个钩子均不触发；第一人称与第三人称均按预期触发；`before_hand` 绘制期间深度测试关闭、结束后恢复，GUI / 世界投影与模型视图矩阵、着色器颜色恢复正常，不污染后续帧。
- [ ] 世界锚定 HUD 与世界投影：在 HUD 钩子中调用 `context:gunsmithlib_extension():world_pos_to_screen_pos(world_pos)`，屏幕内坐标返回非 `nil` 且与目标屏幕位置一致，相机背后 / 相机未初始化返回 `nil`；调用 `gui_graphics()` 独立绘制不污染当前 HUD；调用 `gui_graphics_in_world(world_pos[, scale[, distance_scaled]])` 在实体头顶绘制血条 / 锁定准星，锚点在屏外或背后时 `visible()` 为 `false` 且所有绘制为空操作，`distance_scaled=true` 时随距离与开镜 FOV 缩放、`false` 时屏幕尺寸恒定；缩放 / 旋转 / 裁剪与 `GuiGraphicsAPI` 语义一致。
- [ ] 显示属性 `gunsmithlib_displayed_ammo_amount`：动画脚本定义 `gunsmithlib_modify_display_property(context, id, original)`，当 `id == "gunsmithlib_displayed_ammo_amount"` 返回固定值（如 `42`）时，动作条 HUD 与 Tooltip 显示的弹药量均变为该值而枪械实际弹匣 / 枪膛 / 备弹不变；返回 `nil`、非数值或抛异常时恢复原弹药量并记录告警；脚本访问 `context:gunsmithlib_extension()` 可用，调用动画方法（如 `context:trigger(...)`）抛 `UnsupportedOperationException`（可由 `pcall` 捕获）。
- [ ] 显示属性耐久条：枪械或配件配置 F04 `durability` 后在动画脚本返回 `gunsmithlib_durability_bar_length=0.5` 与 `gunsmithlib_durability_bar_color= gunsmithlib.new_color(255, 0, 0)`；物品栏 / 手持耐久条显示（即使原版 `isBarVisible` 为 `false`）、宽度约为 `round(0.5 * 13)=7`、颜色为红色；长度返回 `-1` 或 `nil` 时保持原版 / F04 耐久条颜色与可见性；连续同一帧多次读取仅执行一次脚本（可在脚本内计数验证），F5 切换视角 / 物品栏刷新不残留旧缓存，脚本异常时回退原值并记录告警。
- [ ] 动画脚本错误隔离与多玩家：在主手脚本的 `gunsmithlib_render_hud` / `before_hand` / `gunsmithlib_modify_display_property` 中故意抛 Lua 错误、返回错误类型或递归读取当前属性，客户端日志仅出现一次（或每次钩子一次）warn 且不崩溃、不破坏 HUD / 手部渲染；多人客户端下其他玩家发火 / 换弹不影响本地 HUD 脚本，本地脚本不向服务端发送错误数据。

### F08 多弹种 / 枪械变体系统

#### 当前可测（启动 / 资源加载 / 按键 / 无数据兼容）

- [ ] 启动与 Mixin：使用 `:forge-compat:reobfJar` 产物分别启动专用服务端与客户端，日志无 Mixin 注入失败、`NoSuchMethodError`、`NoClassDefFoundError` 或 refmap 缺失警告；确认 `GunItemVariantMixin` / `GunActionManagerVariantMixin` 在服务端应用、`AnimStateContextVariantMixin` 在客户端应用，专用服务端不加载客户端轮盘 / 按键 / 客户端消息处理类且无 `NoClassDefFoundError`。
- [ ] 按键注册：客户端「控制 → 按键绑定」的分类中出现「切换部位 / 弹药类型」（`key.gunsmithlib.switch_part_or_ammo_type`，默认 `X`），可重绑且不与弹道计算机（默认鼠标中键）或 CGC 自身按键冲突；进入世界按 F3 无按键注册异常 / 重复绑定日志。
- [ ] 无变体数据回归：使用未安装 / 未配置 `data/<namespace>/gunsmithlib/gun_ammo_variant_sets/*.json` 的世界，持枪短按 / 长按默认 `X` 不发送切换包、不打开轮盘、无 NBT 变化、无报错；普通开枪 / 换弹 / 切枪 / 开火模式切换与未安装本模组一致；客户端连接与 `/reload` 无变体同步包解码错误。
- [ ] 数据包解析错误隔离：在数据包放置非法变体集合文件（如缺少 `parts` / 部位缺少 `name` / `master` 非法资源位置 / `variants` 中出现未知开火模式 `"full_auto"` / 动态变体内重复枪械 ID / 非法 JSON），`/reload` 或启动时日志记录 `GunAmmoVariantSetLoader: failed to read/parse variant set <id>` 并仅跳过该文件，其余集合与其他数据包功能正常加载，不崩溃。
- [ ] 优先级冲突：两个变体集合覆盖同一枪械 ID（或合并后同名部位）且 `priority` 相同，`/reload` 或启动时抛出 `GunVariantSetPriorityConflictException` 并在日志出现 `Variant set priority conflict found for weapon ... with ... duplicate entries`，不静默覆盖；修正为不同优先级后重载恢复正常。
- [ ] 语言与本地化：客户端切换语言至简体中文 / English，按键名、轮盘标题（`gunsmithlib.screen.variant_select.title`）与空部位 / 空变体提示分别显示对应翻译，无 raw key 残留；`C2SMessageSwitchNextPart` / `C2SMessageSelectVariant` / `C2SMessageQueryVariantAmmo` 在空手、非枪械、无变体集合时发送均无服务端异常日志。

#### 需要测试枪包数据（`gun_ammo_variant_sets` 数据包与枪械 / 弹药 data）

- [ ] 基础部位切换与 NBT：构造同一集合 `parts` 包含 `part_a`（`variants: ["<ns>:gun_a1", "<ns>:gun_a2"]`，同弹药）与 `part_b`（另一弹药）；用 `:forge-compat:reobfJar` 产物进入世界，主手持 `gun_a1` 短按 `X`，枪械变为 `gun_b1` 且 `gunsmithlib:selected_part` 变为 `part_b`；执行 `/data get entity @s SelectedItem` 确认 `gunsmithlib:ammo_variant_storage` 已写入 `part_a` 的 `selected_variant` / `stored_ammo` / `fire_mode`；再次短按回到 `part_a` 时恢复之前保存的变体与弹药量。
- [ ] 状态保存与切回：在 `part_a` 用 `gun_a1` 射击消耗部分弹药、切换开火模式后切换到 `part_b` 再切回，确认 `gun_a1` 的弹匣 / 枪膛弹药与开火模式按 `ammo_variant_storage` 恢复，而不是被新枪数据重置；切换过程中物品栏 / 手中枪械 NBT 的其他键（配件、脚本 `synced_*`、F04 耐久等）保留。
- [ ] 轮盘基础交互：主手 `gun_a1` 长按 `X` 约 `0.5s` 打开轮盘，扇形显示 2 个槽位，鼠标悬停高亮并显示对应名称；松开 `X` 或鼠标确认后发送选择并关闭界面；鼠标在圆环外松开不选择且关闭；短按 `X` 仍执行切下一部位；空手 / 普通物品长按不打开界面。
- [ ] `variant_name` / `variant_icon` 与弹药数：为变体枪械 display JSON 配置 F20 `variant_name`（本地化键）与 `variant_icon`（`textures/...png`），轮盘显示对应本地化名称与贴图；未配置时回退为对应弹药物品图标 / 名称并显示背包可用弹药数，背包弹药为 0 时数字红色，创造 / 无限供弹或超过上限显示 `∞`；删除对应枪械数据时槽位显示暗红色枪械 ID 与 `?`。
- [ ] 换弹与准心：按 CGC 换弹键进入换弹状态时短按 / 长按 `X` 均被忽略，不切换部位也不打开轮盘；轮盘打开期间准心隐藏，关闭后恢复；F1 隐藏 HUD 后打开轮盘仍正常绘制并可关闭。
- [ ] 同弹药变体切换与渲染连续：在轮盘选择同弹药的另一个变体（或配置动态开火模式变体后切换对应开火模式），枪械 ID 变为目标变体、弹匣与枪膛弹药保持不变；第一人称 / 第三人称模型不出现 CGC 收枪 / 拔枪重置动画，同一集合状态机与模型继续沿用 `master` 的显示 redirection（需客户端动画脚本 / 模型数据配合观察）。
- [ ] 不同弹药变体切换：轮盘选择不同弹药的变体时，切换瞬间取消当前换弹、弹匣与枪膛内剩余子弹按 `unloadAmmo` 规则返还玩家背包，枪械 ID 变为目标变体，弹药清零后客户端自动触发普通换弹；等待换弹完成可正常发射新弹药；若切换时正在换弹，不会残留旧换弹流程或卡住换弹状态。
- [ ] 开火模式变体：配置 `{"auto": "gun_auto", "semi": "gun_semi", "burst": "gun_burst"}` 的变体，按 CGC 开火模式切换键（非空爆挡位占用的路径）切换开火模式后，枪械 ID 自动替换为该模式下对应枪械；固定字符串变体（不区分开火模式）切换开火模式时枪械 ID 不变；开火模式切换被 F13 空爆挡位取消时不触发变体替换；切换后的枪械 ID 与开火模式写入 `ammo_variant_storage`。
- [ ] 多集合合并与排序：同一组枪械放入两个 `priority` 不同的变体集合，验证集合、部位与变体按 TODO / Wiki 规定的优先级顺序排列，同名部位合并去重且出现重复变体时只保留一个；合并后的轮盘槽位顺序与 `getAvailableVariants` 一致；返回某部位时保存的变体序号 / 弹药正确恢复；调整优先级产生冲突时按上条报错。
- [ ] 多人同步与 `/reload`：客户端 A 登录与执行 `/reload` 后能立即看到服务端新增 / 修改的变体集合，`/reload` 后轮盘与切换仍生效且无过期枪械 ID 缓存；客户端 B 观察 A 切换变体时，B 客户端 A 手中枪械模型 / 修饰器缓存随 `S2CMessageRefreshGunCache` 更新；A 切换后断开重连，物品栏中的 `gunsmithlib:selected_part` / `ammo_variant_storage` 与当前枪械 ID 保持；丢弃 / 拾取枪械后 NBT 状态仍保留。
- [ ] 脚本切换输入与 `previous_*`：主手变体枪械的客户端动画脚本监听状态机输入 `GUNSMITHLIB_INPUT_VARIANT_SWITCHED` / `GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED`（常量分别在 Lua 中导出为 `gunsmithlib:variant_switched` / `gunsmithlib:current_part_switched`），切换时记录输入触发与 `get_previous_gun_id()` / `get_previous_ammo_amount()` / `get_previous_has_bullet_in_barrel()` / `get_previous_total_ammo_amount()` 返回值，应与切换前枪械状态一致；切换完成后的下一 tick 及后续普通切枪这些 `previous_*` 不再残留旧值（主手切换物品栈仍按原兜底逻辑清空）。
- [ ] `PRESERVE_DISPLAY_LOCATION` 与扩展 API（需调试代码 / 测试扩展）：通过测试代码调用 `AmmoVariantSystem.setGunLocation(gun, targetId, player, ChangeGunLocationOption.PRESERVE_DISPLAY_LOCATION)`，切换后枪械 ID 改变但 `getGunDisplayLocation` / 实际第一人称显示仍沿用切换前显示位置；不传该选项时按目标枪械自身显示；`AmmoVariantSystem.getAvailableVariants` / `GunVariantRegistry.getByGunLocation` / `buildDisplayRedirectionMap` 返回结果与轮盘 / 客户端 redirection 一致。
- [ ] 无新资源资产检查：确认 jar 内未新增 `.png` / `.ogg` 等美术、音效文件与第三方依赖；`variant_icon` 缺失时轮盘不会出现缺贴图崩溃或资源包错误刷屏；F20 `GunDisplayRedirection` 在 `/reload` 后仍将变体显示覆盖到 `master`。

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
