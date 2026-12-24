[English](#English)

# GunsmithLib 数据扩展
> wiki 版本：`0.0.0`.19

## 数据位置

以下 CGC 资源 JSON 可通过 `gunsmithlib_extension` 对象添加扩展数据：

- 枪械数据 `cgc_data/guns/*.json`
- 弹药索引 `cgc_index/ammo/*.json`
- 配件数据 `cgc_data/attachments/*.json`
- 客户端枪械显示 `assets/*/display/guns/*.json`

未建模的字段会完整保留并随 CGC 数据同步下发，供后续功能或脚本读取。

## 字段

| 字段 | 类型 | 适用位置 | 说明 |
| --- | --- | --- | --- |
| `hidden` | boolean | 枪械数据 | 兼容 GunsmithLib 枪械隐藏标记；CGC 原生仍以索引 `hide_in_game` 控制创造标签页显示 |
| `attribute_modifiers` | array | 枪械数据 / 配件数据 | 枪械与配件的属性修饰器，见下文 |
| `raytrace_control` | object | 枪械数据 / 弹药索引 | 控制子弹忽略 / 阻挡的方块，见下文 |
| `ricochet` | object | 枪械数据 / 弹药索引 | 控制子弹跳弹，见下文 |
| `screen_shake` | object | 枪械数据 | 开火 / 命中 / 命中环境 / 爆炸触发的镜头震动，见下文 |
| `damage_source_control` | object | 枪械数据 / 弹药索引 | 替换子弹与爆炸伤害类型、注入伤害类型标签，见下文 |
| `potion_effects` | array | 枪械数据 / 配件数据 / 弹药索引 | 命中施加与爆炸药水云使用的药水效果列表，见下文 |
| `area_effect_cloud_duration` | integer | 枪械数据 / 配件数据 / 弹药索引 | 爆炸药水云持续时间（刻），默认 `600`，见下文 |
| `area_effect_cloud_min_size_rate` | number | 枪械数据 / 配件数据 / 弹药索引 | 爆炸药水云结束时保留的最小半径比例，默认 `0`，见下文 |
| `durability` | object | 枪械数据 / 配件数据 | 枪械与配件的耐久度配置，见下文 |
| `shield` | object | 枪械数据 / 配件数据 | 枪盾格挡角度与条件，见下文 |
| `gun_explosive` | object | 枪械数据 | 空爆 / 近炸 / 破片 / 安全距离，见下文 |
| `fire_control` | object | 枪械数据 | 火控锁定角 / 距离、制导扭矩，见下文 |
| `battery` | object | 枪械数据 | 旧版能量武器配置（与 `battery_v2` 互斥），见下文 |
| `battery_v2` | object | 枪械数据 | 新版能量武器容量、充放电速率与动态属性开关，见下文 |
| `script` | string | 枪械数据 / 弹药索引 / 配件数据 | 逻辑脚本资源位置（`data/<ns>/scripts/*.lua`），用于弹药 / 配件属性与命中脚本，见下文「脚本 API」 |
| `script_param` | object | 枪械数据 / 弹药索引 / 配件数据 | 逻辑脚本参数表，烘焙为 `LuaTable` 供脚本读取，见下文「脚本 API」 |
| `descriptional_affixes` | object | 客户端枪械显示 | Tooltip 描述性词缀文本行，见下文 |
| `hide_heat_bar_overlay` | boolean | 客户端枪械显示 | 隐藏热量条 HUD（CGC 无热量条 overlay，仅解析保存），见下文 |
| `current_ammo_display_type` | string | 客户端枪械显示 | 弹药显示模式 `default` / `battery` / `counter`，默认 `default`，见下文 |
| `variant_name` | string | 客户端枪械显示 | 弹种轮盘菜单显示名称（支持本地化键；由变体轮盘读取，见下文「枪械变体系统」） |
| `variant_icon` | string | 客户端枪械显示 | 弹种轮盘菜单显示图标（含 `textures/` 与 `.png`；由变体轮盘读取，见下文「枪械变体系统」） |
| `unlock_transparency` | boolean | 客户端枪械显示 | 解锁第一人称半透明渲染，默认 `false`，见下文 |
| `fire_control_hud_version` | integer | 客户端枪械显示 | 火控 HUD 版本，默认 `2`（`0` 关闭、`1` `[+]`、`2` 默认），见下文 |
| `enable_overheat_feedback` | boolean | 枪械数据 | 过热视听反馈（烟雾 + 音效），默认 `false`，见下文 |
| `hit_particles` | array | 枪械数据 / 弹药索引 | 命中方块 / 实体的粒子列表（枪械优先，未配置回退弹药），见下文 |
| `shoot_particles` | array | 枪械数据 / 弹药索引 | 客户端开火 AAA 粒子列表，见下文 |
| `bullet_trails` | array | 枪械数据 / 弹药索引 | AAA Particles 弹道轨迹列表，见下文 |
| `hide_vanilla_bullet_trails` | boolean | 枪械数据 / 弹药索引 | 配置 `bullet_trails` 时隐藏 CGC 原版曳光，默认 `true`，仅安装 AAA Particles 时生效，见下文 |

扩展 JSON 类型错误会在资源加载阶段报错并在日志中定位到对应资源。

## 枪械属性（`attribute_modifiers`）

```json5
"gunsmithlib_extension": {
  "attribute_modifiers": [
    {
      "attribute": "gunsmithlib:headshot_multiplier",
      "id": "928c3d3d-b850-4604-824b-b31a4dc01b38",
      "name": "Scope",
      "amount": 0.5,
      "operation": "ADDITION"
    }
  ]
}
```

- 适用位置：枪械数据 / 配件数据；`attribute` 支持原版与 `gunsmithlib:*` 属性，`id` 为 UUID 字符串，`name` 可选（默认 `Gun / Attachment`），`amount` 可为数字或数字字符串，`operation` 可选（`ADDITION` / `MULTIPLY_BASE` / `MULTIPLY_TOTAL`，默认 `ADDITION`，大小写不敏感）
- 合并规则：枪械与已安装配件（含内置配件）的修饰器按 `(属性, 运算模式)` 合并后作为主手物品属性；`ADDITION` / `MULTIPLY_BASE` 数值相加，`MULTIPLY_TOTAL` 按 `(1 + a) × (1 + b) - 1` 合并；枪械物品 NBT 含 `AttributeModifiers` 列表时跳过枪械自身修饰器，仅叠加配件；未知属性在加载后跳过，非法条目在资源加载阶段报错
- 属性（默认值 / 范围）：
  - `gunsmithlib:bullet_damage`：0 / 任意实数，单个弹片射击伤害
  - `gunsmithlib:armor_piercing_ratio`：0 / [0, 1]，穿甲率
  - `gunsmithlib:headshot_multiplier`：1 / 任意实数，爆头倍率
  - `gunsmithlib:bullet_speed`：0 / 任意实数，子弹速度（格/刻）
  - `gunsmithlib:horz_recoil` / `gunsmithlib:vert_recoil`：1 / 任意实数，横向 / 纵向后坐力倍率
  - `gunsmithlib:rpm`：300 / [1, 1200]，射速（发/分钟）
  - `gunsmithlib:ammo_capacity`：30 / [0, 2147483647]，弹匣容量（仅物品属性生效，背包供弹时忽略）
  - `gunsmithlib:reload_speed`：1 / [0, +∞)，换弹速度倍率
  - `gunsmithlib:aim_lock_range`：0 / [0, 1024]；`gunsmithlib:aim_lock_angle`：0 / [0, 360]，火控锁定距离与角度属性（以枪械配置值为基础求值，见下文「火控与制导」）
- 联动：`bullet_damage`、`headshot_multiplier`、`armor_piercing_ratio`、`bullet_speed`、`rpm`、`horz_recoil`、`vert_recoil`、`reload_speed` 与 `ammo_capacity` 分别接入 CGC 修饰器缓存、换弹进度与弹匣容量；COMMON 配置 `use_attack_damage`（默认 `true`，`config/cgcmgunlib-common.toml`）开启时，枪械基础伤害先按 `minecraft:generic.attack_damage` 求值，再作为 `gunsmithlib:bullet_damage` 基础值
- 配件 Tooltip 追加 `作为配件安装时：` 及属性修饰器文本；枪械 Tooltip 的伤害 / 穿甲 / 爆头数值修正待 CGC 提供基础信息部件后实现（当前可能由原版属性行显示合并属性）

## Crossfire 状态效果

- 注册状态效果 `gunsmithlib:crossfire`（“交叉火力”，BENEFICIAL，浅灰）
- 每级按 `crossfire_buff_power × (amplifier + 1)` 提升 `gunsmithlib:bullet_damage`（`MULTIPLY_TOTAL`），默认 `crossfire_buff_power = 0.3`，即 I 级 +30%、II 级 +60%
- `crossfire_buff_power` 为 COMMON 配置（默认 `0.3`，范围 `Double.MIN_NORMAL` ~ `Double.MAX_VALUE`）；配置在属性修饰值计算时实时读取
- 复用原版状态效果属性修饰器生命周期（施加、`forceAddEffect`、更新、到期 / 移除 / 清除）；效果图标与名称按原版同步，伤害在服务端按射手属性结算（`bullet_damage` 与上游一致不同步）

## 描述性词缀（`descriptional_affixes`）

```json
"gunsmithlib_extension": {
  "descriptional_affixes": {
    "before": ["gunsmithlib.affix.before_example"],
    "replace": ["gunsmithlib.affix.custom_only"],
    "after": ["gunsmithlib.affix.after_example"]
  }
}
```

- `before` / `after` / `replace`：字符串数组，元素为本地化键；缺失字段不渲染
- 渲染顺序：`before` → `replace`（未配置 `replace` 时改用内置词缀）→ `after`
- 默认在文本前加 `gunsmithlib.affix.prefix` 前缀；对应本地化文本以 `§|` 开头时视为自带前缀，不再重复添加
- 内置词缀：提前安装 TaCZ Arcana 提示、爆炸、可编程爆炸、破片 / 集群炸弹、异常状态、辅助瞄准 / 导弹、可充电、高温、盾牌（按 CGC 扩展原始数据与枪械数据自动判断；对应玩法系统尚未实现时仅反映数据）
- 详细占位符与配置见 [客户端 Tooltip 与占位符](Client-tooltip-and-placeholders)

## 射线检测控制（`raytrace_control`）

```json
"gunsmithlib_extension": {
  "raytrace_control": {
    "ignores": ["#tacz:bullet_ignore", "minecraft:glass"],
    "obstructs": ["minecraft:iron_bars"]
  }
}
```

- `ignores`：子弹射线忽略的方块列表，默认为 `["#tacz:bullet_ignore"]`（映射为 CGC 方块穿透标签）
- `obstructs`：必定阻挡子弹的方块列表，默认为空
- 列表项支持方块 ID 或 `#namespace:tag` 方块标签
- 优先级：`obstructs` > `ignores` > CGC 全局方块穿透规则；枪械数据优先于弹药索引

## 跳弹（`ricochet`）

```json
"gunsmithlib_extension": {
  "ricochet": {
    "min_angle_of_incidence": 10,
    "max_ricochet_times": 1,
    "gravity_scale": 1,
    "min_bounciness": 0.25,
    "max_bounciness": 1
  }
}
```

- `min_angle_of_incidence`：最小入射角（度），入射角更小时不反弹，默认 `0`
- `max_ricochet_times`：最大反弹次数，默认 `1`
- `gravity_scale`：首次反弹后的重力缩放，默认 `1`
- `min_bounciness` / `max_bounciness`：按入射角插值的子弹弹力范围，默认 `0.25` ~ `1`
- 方块材质弹力按方块标签 / 声音类型估算（金块 0.6，黏液 / 蜂蜜 / 细雪 0，沙子 0.05，羊毛 0.1，泥土 / 草 0.125，木头 0.25，铜 0.75，金属 / 铁砧 0.8，远古残骸 0.9，下界合金块 0.95，默认 0.5）；反弹后速度不超过 0.1 时视作嵌入
- 优先级：枪械数据优先于弹药索引；可被 `ProjectileHitBlockEvent` 取消或 `RicochetEvent` 取消 / 调整弹力

## 屏幕震动（`screen_shake`）

```json
"gunsmithlib_extension": {
  "screen_shake": {
    "on_shoot": { "base_power": 20, "range": 32, "magnitude_yaw": 0.5, "magnitude_pitch": 1, "magnitude_roll": 0.5 },
    "on_hit": { "magnitude_yaw": 0.3, "magnitude_pitch": 0.6, "magnitude_roll": 0.3 },
    "on_impact": { "range": 24 },
    "on_explosion": { "base_power": 30, "translation_magnitude_x": 0.05, "translation_magnitude_y": 0.05, "translation_magnitude_z": 0.05 }
  }
}
```

- `on_shoot`：开火时对射手与范围内玩家触发
- `on_hit`：子弹命中玩家时仅对该命中玩家触发
- `on_impact`：子弹命中方块 / 实体时对范围内玩家触发
- `on_explosion`：子弹爆炸时对范围内玩家触发，为空时回退 `on_impact`
- 条目参数（括号内为默认值）：`base_power`（20）、`range`（32 格）、`magnitude_yaw`（0.5）、`magnitude_pitch`（1）、`magnitude_roll`（0.5）、`intensity`（1.3）、`restitution`（0.08）、`drag`（0.3）、`translation_magnitude_x` / `translation_magnitude_y` / `translation_magnitude_z`（0）
- 震动强度按目标到震源距离平方衰减并受 `range` 截断，单次强度上限 45；`intensity` 同时缩放有效振幅与上限（旋转上限 `45 × intensity` 度，相机位移上限 `1.8 × intensity` 格）
- 客户端最多同时维护 32 个震动处理器，以弹簧-阻尼模拟衰减并随时间抖动；`translation_magnitude_*` 对应相机左右 / 上下 / 前后方向位移
- 本模组内置弹簧-阻尼模拟，不需要安装 Ritchie's Projectile Library

## 伤害来源控制（`damage_source_control`）

```json
"gunsmithlib_extension": {
  "damage_source_control": {
    "master_type": "minecraft:on_fire",
    "master_type_ap": "minecraft:on_fire",
    "master_type_explosion": "minecraft:explosion",
    "inject_is": ["#minecraft:bypasses_armor"],
    "inject_is_not": ["#minecraft:is_fire"]
  }
}
```

- `master_type`：替换子弹普通伤害的伤害类型；`master_type_ap`：替换穿甲段伤害的伤害类型（保留兼容，上游已标记弃用）；`master_type_explosion`：替换爆炸伤害的伤害类型。值为伤害类型资源位置，未注册或非法类型记录日志并保留原伤害类型
- `inject_is` / `inject_is_not`：向最终伤害源注入 / 屏蔽伤害类型标签的数组；**仅支持 `#namespace:tag`**，条目以 `#` 开头写入标签，非 `#` 条目在资源加载阶段记录错误日志并忽略；`inject_is_not` 优先于 `inject_is`，覆盖判定不传递到未显式注入的标签
- 命中玩家目标为创造模式时跳过 `#minecraft:bypasses_invulnerability` 注入
- 子弹命中与爆炸均可注入；枪械数据优先于弹药索引
- COMMON 配置 `remove_explosion_iframe`（`config/cgcmgunlib-common.toml`，默认 `true`）：为 `true` 时 CGC 枪械爆炸伤害源自动注入 `#minecraft:bypasses_cooldown`，使爆炸无视受击无敌帧
- 替换为其他伤害类型后，原 CGC 伤害类型自带的 `customgun:*` 标签不再自动具备，需要时通过 `inject_is` 显式注入

## 药水效果与 3D 药水云（`potion_effects`）

```json
"gunsmithlib_extension": {
  "potion_effects": [
    {
      "effect_id": "minecraft:slowness",
      "duration": 100,
      "level": 2,
      "is_ambient": false,
      "visible": true,
      "show_icon": true,
      "chance": 0.5,
      "max_stack_level": 4,
      "force": false,
      "area_cloud_chance": 1,
      "area_cloud_level": 1
    }
  ],
  "area_effect_cloud_duration": 200,
  "area_effect_cloud_min_size_rate": 0.25
}
```

- `potion_effects`：药水效果对象数组；必填 `effect_id`（状态效果资源位置），`duration` 默认 `20` 刻，`level` 默认 `1`，`is_ambient` 默认 `false`，`visible` 默认 `true`，`show_icon` 默认 `true`，`chance` 默认 `1`，`max_stack_level` 默认 `0`（不叠加，直接覆盖为配置等级），`force` 默认 `false`；可选 `area_cloud_chance` / `area_cloud_level`（爆炸药水云检定用，缺省回退 `chance` / `level`）
- 汇总与缓存：子弹发射时汇总枪械数据、已安装 / 内置配件与弹药索引中的效果并缓存到子弹（随子弹 NBT 保存 / 读取）；`area_effect_cloud_duration`（默认 `600` 刻）与 `area_effect_cloud_min_size_rate`（默认 `0`）在各扩展间取最大值
- 命中施加：子弹命中生物时按 `chance` 判定后施加效果；`max_stack_level > 0` 时按已有等级叠加等级并夹取到上限；`force: true` 绕过生物的效果免疫（如亡灵对中毒 / 再生）强制施加
- 爆炸药水云：子弹爆炸时，若配置了效果且 `area_effect_cloud_duration > 0`，在爆炸位置生成 `gunsmithlib:area_effect_cloud_3d`，初始半径等于爆炸范围，持续指定刻数并线性收缩到初始半径的 `min_size_rate` 比例；范围判定为 3D 球体，客户端显示球形粒子且不显示原版 2D 圆盘粒子
- 药水云生成时按 `area_cloud_chance` / `area_cloud_level` 逐条检定效果；全部检定失败时不生成药水云；云内效果由原版药水云逻辑施加，`force` 在云内不生效

## 耐久度（`durability`）

```json
"gunsmithlib_extension": {
  "durability": {
    "max_durability": 1500,
    "max_durability_modifiable": false,
    "breaks_on_durability_exhausted": false,
    "transform_to_on_durability_exhausted": "gunsmithlib:example_gun",
    "bar_color_at_min": [1, 0.25, 0.25],
    "bar_color_at_max": [0.25, 1, 0.25],
    "damage_cases": {
      "gunsmithlib:fire": 1,
      "gunsmithlib:shoot": 1
    },
    "repair_material": {
      "tag": "forge:ingots/iron"
    }
  }
}
```

- 适用位置：枪械数据 / 配件数据；未配置 `durability` 的枪械与配件不进入耐久体系，行为与未安装本模组一致
- `max_durability`：最大耐久，默认 `1500`，必须 ≥ `1`
- `max_durability_modifiable`：默认 `false`；字段已解析保留，当前仍未接入脚本修改最大耐久（F27 仅接入耐久条显示属性脚本）
- `breaks_on_durability_exhausted`：耐久耗尽时是否按原版破坏物品，默认 `false`（耐久停在 `0` 保留物品）
- `transform_to_on_durability_exhausted`：耐久耗尽时变换为另一 CGC 内容物品的策略；枪械只能变换为枪械，配件只能变换为配件；非法资源位置记录错误日志并忽略，变换优先于破坏 / 保留
- `bar_color_at_min` / `bar_color_at_max`：耐久条最低 / 最高颜色，各为 1（灰度）/ 3（RGB）/ 4（RGBA）个 `0`–`255` 数值，按剩余耐久百分比线性插值；只配置一端时使用默认耐久条颜色
- `damage_cases`：扣除耐久的触发条件与数值，默认 `{"gunsmithlib:fire": 1}`；内置 case 为 `gunsmithlib:shoot`（射击）与 `gunsmithlib:fire`（开火），数值 ≤ 0 时不扣除
- `repair_material`：铁砧修理材料，支持 `{"item": "minecraft:iron_ingot"}`、`{"tag": "#namespace:tag"}`、物品 / 标签数组或字符串；不支持 Forge 自定义 ingredient 类型，遇到时资源加载阶段报错
- 佩戴 / 安装的配件与主手枪械分别按各自扩展的 `damage_cases` 扣除耐久；配件耐久保存在枪械 NBT 的配件数据中，配件破损时自动卸载并刷新枪械修饰器，配件变换为目标附件时保留并刷新
- 带 `durability` 配置的枪械 / 配件可作为原版可损坏物品参与附魔（经验修补 / 耐久）与铁砧修理，并使用自定义耐久条颜色

## 枪盾（`shield`）

```json
"gunsmithlib_extension": {
  "shield": {
    "block_vanilla_damage_angle": 90,
    "block_bullet_damage_angle": 60,
    "condition": "when_aiming",
    "disable_shield_when_reloading": true,
    "undisableable_by_axes": false
  }
}
```

- 适用位置：枪械数据 / 配件数据；未配置或两个角度均为 `0` 时不格挡
- `block_vanilla_damage_angle`：格挡原版伤害的角范围（度），默认 `0`；伤害来源方向与玩家视线夹角在该范围内时格挡
- `block_bullet_damage_angle`：格挡子弹伤害的角范围（度），默认 `0`；以子弹命中位置与玩家视线夹角判定，格挡时取消本次命中伤害与命中效果
- `condition`：生效条件，`when_aiming`（默认，瞄准时）/ `when_not_aiming`（未瞄准时）/ `always`；其他值（包括上游脚本条件 `custom`）在资源加载阶段报错
- `disable_shield_when_reloading`：换弹时停用枪盾，默认 `true`；优先级高于 `condition`
- `undisableable_by_axes`：是否不可被斧头破盾，默认 `false`
- 枪械与所有已安装配件各自校验 `condition` 与换弹 / 瞄准状态后，取可用配置中的最大角度
- 物品冷却中（`Player#getCooldowns`）或玩家距离伤害来源过近时不能格挡；`#minecraft:bypasses_shield` 伤害类型不受格挡
- 格挡成功时播放 `gunsmithlib:shield_blocks_bullet` 音效、触发客户端枪械动画（`gunsmithlib:shield_blocks_bullet` / `gunsmithlib:shield_blocks_damage`），原版伤害格挡还会复刻举盾击退与斧头破盾（`undisableable_by_axes` 为 `true` 时不破盾）
- 持有枪盾时 `isBlocking` / `isDamageSourceBlocked` 等价于举盾；未满足条件时原版持盾行为不再生效（主手为枪械时不举其他盾）

## 爆炸弹药（`gun_explosive`）

```json
"gunsmithlib_extension": {
  "gun_explosive": {
    "airburst_distances": [50, 100, 150],
    "airburst_distances_distribution": 0.1,
    "airburst_rangefinder_max_distance": 500,
    "proximity_fuse_distance": 2,
    "prevent_destroying_loot_items": false,
    "fragments": {
      "config_id": "example:frag_gun",
      "count": 64,
      "min_frag_velocity": 1,
      "max_frag_velocity": 2,
      "distribution": "random"
    },
    "safety_distance": 10,
    "safety_distance_flags": ["prevents_proximity_fuse"]
  }
}
```

- 适用位置：仅枪械数据（配件 / 弹药中的 `gun_explosive` 不解析）
- `airburst_distances`：空爆距离挡位数组（格），默认空；开火时按枪械 NBT `gunsmithlib:airburst_index` 选取挡位（默认 `0`，越界夹取）；按住 Shift 使用切换开火模式键在挡位间循环，右下角显示 `💥<距离>m` 空爆 HUD
- `airburst_distances_distribution`：空爆距离随机误差比例，默认 `0`；实际距离 = 选定距离 × 在 `1 - d` 与 `1 + d` 之间按高斯映射的随机系数（`d = 1` 时约 `0~2×`）
- `airburst_rangefinder_max_distance`：弹道计算机测距装表最大距离，未配置或 ≤ `0` 时不支持装表；瞄准时按鼠标中键（可在按键设置修改 `key.gunsmithlib.ballistic_computer`）测距并写入 NBT `gunsmithlib:airburst_rangefinder_stored_distance`，优先于预设挡位；未瞄准时按该键清除已存距离
- `proximity_fuse_distance`：近炸引信探测距离（格），默认 `0`（关闭）；子弹每 tick 沿位移切片对敌对 / 可攻击目标做球形检测，命中时在该点爆炸；高速子弹按切片检测以减少穿模
- `prevent_destroying_loot_items`：为 `true` 时爆炸不伤害掉落物实体，默认 `false`
- `fragments`：破片配置；`config_id` 为破片使用的完整枪械 ID，`count` 默认 `64`，`min_frag_velocity` / `max_frag_velocity` 默认 `1`，`distribution` 支持 `random`（默认）与 `uniform`；爆炸成功后按配置在爆炸位置以该枪械发射破片子弹（以射手为 owner；不使用原射手枪械修饰缓存，不触发开火脚本 / 动画；当前按完整球形分布）
- `safety_distance`：安全距离（格），默认 `0`；`safety_distance_flags` 默认 `["prevents_proximity_fuse"]`，可选：
  - `prevents_airburst_rangefindinng`（上游拼写）：阻止低于安全距离的空爆测距结果（弹道计算机过近提示）
  - `prevents_proximity_fuse`：子弹飞行距离低于安全距离时阻止近炸引信
  - `prevents_explosion`：子弹飞行距离低于安全距离时阻止子弹爆炸与生成破片（空爆会在飞出安全距离后触发）
- 空爆 / 近炸触发的爆炸继续复用 CGC 爆炸链路，因此伤害源控制、药水云、屏幕震动与破片会同时生效；安全距离阻止爆炸时不会触发屏幕震动
- 扩展字段类型错误会在资源加载阶段报错并定位

## 测距与弹道计算机

- `Rangefinder.clip(shooter, start, direction, pierce, maxRange)`：测距射线检测，返回 `Result`（`getLength` / `getLengthOrDefault(fallback)` / `asHitResult()`，具体类型为 `BlockResult` / `EntityResult` / `MissResult`）；方块使用 CGC 射线工具与 `raytrace_control` / 全局穿透规则，实体过滤射手、载具、同载具乘客、非存活 / 不可拾取 / 旁观者与穿透标签实体，按穿透数量取最近 `pierce + 1` 个实体
- `RangefinderAPI`（`gunsmith_getEstimatedRange()` / `gunsmith_getEstimatedRange(int pierce)`）与 `RangefinderSupport`（临时射线检测标记缓存、预估最大射程与预估射程计算）为公共编程接口；预估射程按子弹速度（含配件修饰与同步倍率）× 子弹生命周期计算
- `gunsmithlib:rangefinder_marker`：弹道计算机测距成功后在命中点生成的同步标记实体，客户端使用线段绘制红色十字准星（无贴图资产），约 `100` 刻（5 秒）后自动消失；该实体也用于 `Rangefinder.clip` 的临时实体射线检测（不加入世界）
- 弹道计算机：瞄准时按鼠标中键测距，命中且不短于安全距离时写入自定义空爆距离并显示标记，播放 `gunsmithlib:ballistic_computer` 音效（原版 `block.note_block.bit` 事件别名，无新增音频资产）；未瞄准时清除已存距离；超出射程 / 过近分别显示 `gunsmithlib.message.airburst_rangefinder.too_far` / `too_close` 提示
- 占位符 `rangefinder_result` 与 `airburst_distance` 复用上述测距与空爆查询结果，详见 [客户端 Tooltip 与占位符](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/Client-tooltip-and-placeholders)

## 火控与制导（`fire_control`）

```json
"gunsmithlib_extension": {
  "fire_control": {
    "angular_range": 15,
    "range_override": 100,
    "torque": 5,
    "torque_lerp_rate": 1
  }
}
```

- 适用位置：仅枪械数据；字段缺省时 `angular_range = 0`、`range_override = -1`（使用武器有效射程）、`torque` 留空、`torque_lerp_rate = 0`；字段类型错误在资源加载阶段报错并定位到字段
- `angular_range`：目标锁定锥形半角对应的总角度（度），实际搜索使用 `angular_range / 2` 的半角；小于 `0.5` 度时不锁定
- `range_override`：覆盖最大锁定距离（格）；留空或 `< 0` 时使用 CGC `ShooterGunModifierCache` 的有效射程（`AttachmentModifierType.EFFECTIVE_RANGE`）；最大不超过 `1024` 格
- `torque`：制导每 tick 最大转向角度（度）；留空（或不存在）表示高速动能弹，发射时将速度矢量直接指向锁定目标，并在飞行中每 tick 朝目标实时命中点持续修正；配置数值表示低速制导弹，由 `HomingProjectileBehavior` 每 tick 按最大转向角追踪目标
- `torque_lerp_rate`：按当前运动方向与目标方向的角度差提供额外扭矩的比率，实际每 tick 最大转角为 `radians(torque) + angle × torque_lerp_rate`
- 属性联动：`gunsmithlib:aim_lock_range` 与 `gunsmithlib:aim_lock_angle` 以枪械配置值（有效射程 / `range_override` 与 `angular_range`）为 base，按射手上的属性修饰器动态求值，等价于属性最大值 / 叠加
- 目标搜索：`TargetSearcher` 公共 API 提供 `search(LivingEntity, GunInfo, float)`、`search(LivingEntity, double range, double maxAngle, float)` 与 `SearchResult`（`entity` / `pos` / `relativePos` / `realtimeHitPosition(shooter)`）；候选为射手 `canAttack` 的存活生物，使用视线锥形过滤、LOS 射线检测（`COLLIDER` 方块）与离准星直线距离优先级，按实体 body yaw 保存目标局部偏移，命中时通过 CGC 延迟补偿碰撞箱还原实时命中点；结果按服务端 / 客户端 tick 缓存（`TargetSearcherCache`），供后续 F25 脚本接入
- 弹丸同步与网络：制导弹丸创建时服务端向射手附近玩家发送 `S2CMessageSyncLockedTarget`（S2C ID `1106`，携带 `bulletId` / `targetId` / `torque` / `torqueLerpRate`）；客户端在子弹生成前暂存待处理目标，生成后本地执行相同转向预测，服务端以 2 tick 频率修正位置 / 速度（`ModEntities.GUN_PROJECTILE` 的 `updateInterval` 缩短为 `min(原值, 2)`，火控激活弹丸在 `ChunkMap` 中按 `trackDeltas = true` 同步，避让 F31 曳光稳定对移动包的丢弃）
- 旧版数据兼容：读取 CGC `GunData` 顶层键 `tacz_fire_control_extension:fire_control_system` 的 `aim_cone_angle`（作为旧版锁定角）；未配置新版 `fire_control` 时回退到旧版锁定角；不检测 TaCZ 模组冲突，CGC 侧等价配置为 `gunsmithlib_extension.fire_control`
- 火控 HUD：客户端读取主手枪械显示的 `fire_control_hud_version`，搜索并锁定准星附近目标后投影到屏幕绘制：
  - `0`：关闭
  - `1`：目标位置绘制红色 `[+]`
  - `2`（默认）：程序化准星 + 选中目标时由 `3×` 过渡到 `1×` 的外环（无贴图资产，使用 `GuiGraphics.fill` 绘制），按敌我关系着色（敌对红、中立黄、友好 / 其他青），距离超过 16 格时在准星上方显示目标名
  - 敌我判定递归追踪 `TraceableEntity` / `OwnableEntity` 的 owner 后判断 `isAlliedTo` / `Enemy` / `NeutralMob`
- 方块目标：客户端配置 `official_fire_control_on_blocks`（默认 `true`）开启后，持带火控配置的枪械且开镜瞄准进度 ≥ 0.9 并瞄准方块时，按子弹速度（附件 `BULLET_SPEED` 修饰或基础速度 × `ProjectileSpeedMultiplier` / 20）、重力与摩擦模拟落点，并按 `official_fire_control_on_block_calibration_passes`（默认 `4`，范围 `0`–`2147483647`）次迭代用射线校准落点，以橙色十字标记显示；命中实体或未命中方块时不显示方块落点标记
- 调试日志：`[cgcmgunlib-debug] fire control high-speed lock ...` / `fire control homing bullet created ...`（服务端开火锁定）、`fire control hud locked / lost ...` 与 `fire control block prediction ...`（客户端 HUD 与方块落点，约每 10 tick 一次）
- 与 CGC 瞄具归零 / 视角 / 开火模式切换兼容：火控只修正弹丸运动，不改动玩家视角与归零状态；开火模式切换逻辑不变

## 能量武器（`battery` / `battery_v2`）

```json
"gunsmithlib_extension": {
  "battery": {
    "energy_per_shot": 100,
    "charge_power": 50,
    "needs_reload_on_full_heat": true
  },
  "battery_v2": {
    "capacity": 100000,
    "max_input_speed": 500,
    "max_output_speed": 200,
    "dynamic_capacity": false,
    "dynamic_max_input_speed": false,
    "dynamic_max_output_speed": false
  }
}
```

- 适用位置：仅枪械数据；存在 `battery_v2` 时旧版 `battery` 行为与能力全部禁用
- `battery`（旧版兼容）：`energy_per_shot`（必填，整数 ≥ `1`）、`charge_power`（默认 `0`，整数 ≥ `0`）、`needs_reload_on_full_heat`（默认 `false`）
  - 能量 = `energy_per_shot × (弹匣 + 枪管 + 虚拟备弹) + NBT 余数`，上限 = `energy_per_shot × 总弹容量`；余数存于 NBT `gunsmithlib:energy_stored`；备弹归零时移除该键，避免影响背包供弹枪械
  - 挂接 Forge Energy 能力（`gunsmithlib:energy_weapon_cap`）：只接收不抽取（`canExtract = false`），单次接收上限 `charge_power`
  - `needs_reload_on_full_heat: true` 时普通换弹被取消，仅过热锁可换弹；过热锁不会自动降温解除，换弹完成后清除过热锁并重置热量；过热期间弹匣 / 枪管弹药转入虚拟备弹（`dummy_ammo`），解除后可经 `Gunsmith.magicReload` 回填弹匣（仅弹匣供弹）
- `battery_v2`：`capacity`、`max_input_speed`、`max_output_speed` 默认 `0`（整数 ≥ `0`）；`dynamic_*` 开关默认 `false`
  - 能量以 long 存于 NBT `gunsmithlib:energy_v2_stored`；能力键 `gunsmithlib:energy_weapon_v2_cap` 同时实现 core `GunEnergyStorage` 与 Forge `IEnergyStorage`，Forge int 查询在超出范围时饱和截断；long 精度走 `GunBattery` / `GunEnergyStorage`
  - 动态属性：`dynamic_capacity` / `dynamic_max_input_speed` / `dynamic_max_output_speed` 分别查询属性名 `gunsmithlib_energy_capacity` / `gunsmithlib_max_energy_input_speed` / `gunsmithlib_max_energy_output_speed`；当前默认恒等，由 F25 脚本通过 `GunEnergyProperties` 接入
  - 激光：注册实体 `gunsmithlib:magic_laser`（客户端本地渲染载体，线段绘制、约 1.4s 淡出、无贴图）；`LaserManager.spawnPulse` 提供触发入口，与上游一致不自动接入开火；`MagicLaserUtils.clip` 使用 `Rangefinder.clip`
- 未实现 / 延后（见分支记录）：充电进度、开火扣能量与脚本 API（F25）、旧版充能触发脚本回调；旧版 `charge_power` 无额外每 tick 自动充电。电池 HUD 与过热视听反馈已实现，见下文

## 客户端显示扩展与弹药类型 HUD

以下字段位于客户端枪械显示 JSON 的 `gunsmithlib_extension`（与 `descriptional_affixes` 同处）：

- `hide_heat_bar_overlay`（boolean，默认 `false`）：隐藏热量条 HUD；CGC 1.20.1 无热量条 overlay，当前仅解析保存
- `current_ammo_display_type`（`default` / `battery` / `counter`，默认 `default`）：`default` 能量武器显示电池 HUD，其余显示弹药计数；`battery` 强制所有枪械显示电池 HUD；`counter` 强制不显示电池 HUD；非法值在资源加载阶段报错
  - CGC 未引入上游电池 HUD 贴图，电池 HUD 以原版 action bar 文本呈现：`百分比%`（`0%` 红色、`100%` 青色、其余白色）+ 备弹（能量武器为 `getBackupAmmoDisplay`，暗青色）+ 原开火模式括号；普通枪械强制 `battery` 时百分比按（弹匣 + 枪管 + 虚拟备弹）/ 总弹容量计算
- `variant_name`（string，可选，支持本地化键）/ `variant_icon`（资源位置，需包含 `textures/` 与 `.png`）：弹种轮盘菜单显示名称 / 图标，由 F08 变体轮盘读取，见下文「枪械变体系统」
- `unlock_transparency`（boolean，默认 `false`）：解锁第一人称半透明渲染，映射 CGC `enable_transparency`（`entityTranslucent`）；开启后渲染开销增加
- `fire_control_hud_version`（integer，默认 `2`）：火控 HUD 版本（`0` 关闭、`1` `[+]`、`2` 默认）；实际绘制由火控 HUD 视觉读取，见下文「火控与制导」

弹药类型 HUD 在枪械 HUD 末尾追加当前弹药类型 `name_lang` 本地化名称，并在 action bar 文本左侧绘制 `×` + 弹药 `slot_texture_location` 图标；客户端配置 `hud_ammo_type_name_option` / `hud_ammo_type_icon_option`（`DISABLE` / `ENABLE` / `STYLED`，默认 `STYLED`）分别控制名称与图标，配置项见 [客户端 Tooltip 与占位符](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/Client-tooltip-and-placeholders#配置)：

- 名称：`DISABLE` 保持 CGC 原样；`ENABLE` 保留 `§` 原色；`STYLED` 去除格式并使用统一 `#D0D0D0`
- 图标：`DISABLE` 不显示；`ENABLE` 原样显示；`STYLED` 统一乘 `#D0D0D0` 着色（降级为颜色 tint，未使用上游 `gunsmithlib:ammo_type` 着色器）；图标仅在枪械 HUD 文本显示期间同步淡出，无槽位贴图或 `NULL_LOCATION` 时不绘制
- 显示 redirection：`GunDisplayRedirection.setRedirectionData(map)` 指定主枪械 ID → 变体枪械 ID 列表，让变体复用主枪械的模型与动画状态机；F08 变体系统按集合 `master`（缺省取首部位首个变体枪械 ID）自动写入并随数据包同步，资源重载后自动重新应用

## 枪械变体系统（`gun_ammo_variant_sets`）

```json
{
  "master": "example:rifle_base",
  "priority": "example:standard",
  "parts": [
    {
      "name": "ammo_type",
      "priority": "example:master",
      "variants": [
        "example:rifle_762",
        {"auto": "example:rifle_762_auto", "semi": "example:rifle_762_semi", "burst": "example:rifle_762_burst"}
      ]
    }
  ]
}
```

- 数据包路径：`data/<namespace>/gunsmithlib/gun_ammo_variant_sets/<name>.json`；`parts` 为部位数组，每个部位含 `name`（必填）、`priority`（默认空）、`variants`（单项或数组）；`variants` 每项为枪械 ID 字符串（与开火模式无关）或 `auto` / `semi` / `burst` → 枪械 ID 映射（同一变体内枪械 ID 不得重复）；`master` 决定模型与动画状态机（缺省取首个变体的首个枪械 ID）
- 合并与排序：同一枪械参与多个集合时按集合 `priority` 排序，同名部位按部位 `priority` 排序并合并去重；`priority` 为合法资源位置时按 `tacz` < `std` < 其他（namespace）与 `master` < `main` < 其他（path）排序，否则按 `master` < `main` < `tacz` < `std` < 其他排序；同一武器 / 部位出现重复优先级时抛出 `GunVariantSetPriorityConflictException`（日志报告对应武器），单文件解析失败会记录错误并跳过该文件
- 运行时 NBT：当前部位存于 `gunsmithlib:selected_part`；各部位上次的变体序号、保存弹药量与开火模式存于 `gunsmithlib:ammo_variant_storage`；切换部位时保存当前状态并在返回时恢复弹药与所选变体；切换变体 / 开火模式变体按需要打断换弹、卸下弹匣与枪膛子弹并刷新修饰器缓存；切换通过 CGC 枪械位置接口改变枪械数据 ID，保留物品上的其他 NBT
- 操作：控制设置「切换部位 / 弹种」（`key.gunsmithlib.switch_part_or_ammo_type`，默认 `X`，可重绑）短按切换到下一部位，长按 0.5 秒打开轮盘选择当前部位变体；换弹期间忽略；轮盘优先显示 F20 的 `variant_name`（本地化键）与 `variant_icon`，缺省回退为弹药名称 / 物品图标并向服务端查询背包可用弹药数（`0` 显示红色，无限显示 `∞`）；打开轮盘时隐藏准心
- 同步与渲染：服务端重载后通过数据包同步（登录 / `/reload`）下发原始 JSON 与显示 redirection；同一集合的枪械复用 `master` 的模型与动画状态机，切换时不会触发 CGC 收枪 / 拔枪重置；不同弹药类型的变体切换会在客户端清零弹药并自动触发换弹；附近玩家客户端通过服务端消息刷新射手的枪械 ID 与修饰器缓存
- 脚本：切换动画输入常量 `GUNSMITHLIB_INPUT_VARIANT_SWITCHED`（`gunsmithlib:variant_switched`）与 `GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED`（`gunsmithlib:current_part_switched`）在对应切换时触发；触发期间客户端动画脚本可读取切换前的 `previous_*`（`get_previous_gun_id` / `get_previous_ammo_amount` / `get_previous_total_ammo_amount` / `get_previous_has_bullet_in_barrel`），其余情况仍按同一物品栈枪械 ID 变化兜底
- 公共 API：`AmmoVariantSystem` 提供切换部位 / 变体 / 开火模式变体与 `setGunLocation`（`ChangeGunLocationOption` 支持 `INTERRUPTS_RELOADING`、`UNLOAD_BULLETS`、`PRESERVE_DISPLAY_LOCATION` 保留切换前显示位置）；`GunVariantRegistry` 提供按枪械位置查询生效集合（`getByGunLocation`）与 redirection 映射
- 未实现：JEI 变体组查询（F30 阻塞，CGC 尚未提供 JEI 兼容）；F22 Tooltip 无专门的变体显示接口，当前不在 Tooltip 中额外显示 `variant_name`

## 过热视听反馈（`enable_overheat_feedback`）

```json
"gunsmithlib_extension": {
  "enable_overheat_feedback": true
}
```

- 适用位置：仅枪械数据；boolean，默认 `false`
- `true` 时，武器过热锁定期：
  - 客户端每 2 tick 在近似枪口位置生成 `minecraft:poof` 烟雾
  - 服务端在过热锁由未锁定变为锁定的瞬间播放 `minecraft:entity.generic.extinguish_fire`（音量 `1`、音调 `0.8`）
- 仅接入 CGC 开火过热路径；脚本 / 直接设置过热锁不会触发音效（F24 未实现）

## 行为修复与可选配置

以下配置控制从 GunsmithLib 迁移的行为修复；除特别说明外默认开启。`use_attack_damage` 见「枪械属性」小节，`remove_explosion_iframe` 见「伤害来源控制」小节。

COMMON 配置位于 `config/cgcmgunlib-common.toml`：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `alt_ap_formula` | `true` | 枪械穿甲改为单次伤害：结算前临时按穿甲率降低目标护甲与韧性（`MULTIPLY_TOTAL = -穿甲率`），只造成一次全额伤害，不再执行两段式普通 / 穿甲伤害；开启时命中只使用 `damage_source_control` 的 `master_type` 伤害源，`master_type_ap` 不参与，关闭后恢复 CGC 原两段结算 |
| `enable_special_hurt` | `true` | 实体类型标签 `gunsmithlib:use_special_hurt` 中的 Mob 受到 CGC 子弹 / 近战 / 爆炸伤害时通过 `super.hurt` / `actuallyHurt` / `setHealth` 绕过生物类自身重写；调用异常时记录 warn 并回退普通受伤调用，该实体类型后续自动禁用此机制。标签由数据包 `data/gunsmithlib/tags/entity_types/use_special_hurt.json` 提供 |
| `enable_remove_interception` | `true` | 服务端拦截可疑 `Enemy` / `Goal` / `Behavior` 调用栈对飞行中 CGC 枪射物的 `KILLED` / `DISCARDED` 移除请求；原版 / Forge / CGC 及安全前缀内模组与 CGC 自身清理不受影响 |
| `interact_key_inferencing` | `true` | CGC 交互键在未命中显式黑白名单 / 标签且默认不可交互时，按方块 `use`、实体 `interact`、`Mob.mobInteract` 是否重写自动推断可交互（楼梯按模型方块判断）；显式黑名单与黑名单标签优先于推断 |
| `improve_tracer_rotation_stability` | `true` | 对客户端本地模拟的 CGC 枪射物丢弃服务端位置修正包（传送包；未安装 `taczexpands` / TaCZ Arcana 时也丢弃移动包），避免曳光随机倾斜与榴弹粒子轨迹下坠过快；若其它模组在飞行中由服务端修改弹丸位置，客户端可能不同步 |

CLIENT 配置位于 `config/cgcmgunlib-client.toml`：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `improve_tracer_start_position_when_aiming` | `true` | 第一人称近距离曳光按枪射物创建时的测距结果修正起点；装瞄具且瞄准开火时曳光从瞄具下方发出，而不是瞄准镜中心；关闭后恢复 CGC 原始表现 |

客户端常开行为：

- 瞄准时若主手物品处于原版物品冷却中，自动取消瞄准并阻止冷却期间进入瞄准（无配置项）

## 粒子与弹道轨迹（`hit_particles` / `shoot_particles` / `bullet_trails`）

```json5
"gunsmithlib_extension": {
  "hit_particles": [
    {
      "particle_id": "minecraft:crit",
      "dx": 0.1, "dy": 0.1, "dz": 0.1, "speed": 0.1, "count": 8,
      "explosive_particle_alternate": false,
      "is_adaptive_block_particle": false,
      "is_aaa_particle": false
    }
  ],
  "shoot_particles": [
    {
      "particle_id": "gunsmithlib:shoot_smoke",
      "is_aaa_particle": true,
      "aaa_particle_data": { "scale": 1.0, "parameters": [0, 0, 0, 0], "triggers": [] }
    }
  ],
  "bullet_trails": [
    {
      "particle_id": "gunsmithlib:tracer",
      "is_aaa_particle": true,
      "aaa_particle_data": { "scale": 1.5 }
    }
  ],
  "hide_vanilla_bullet_trails": true
}
```

- 通用条目字段：`particle_id`（默认 `minecraft:explosion`；原版粒子支持带元数据写法，如 `minecraft:item minecraft:apple`；AAA 粒子为资源位置）、`dx` / `dy` / `dz` / `speed`（默认 `0`）、`count`（默认 `0`）、`explosive_particle_alternate`（爆炸替换粒子 / 远渲染距离）、`is_adaptive_block_particle`（三态）、`is_aaa_particle`（三态）、`aaa_particle_data`（`scale` 默认 `1`，`parameters` 为 Effekseer 动态输入数组，通常 4 个，`triggers` 为整数触发器数组）
- `hit_particles`：枪械 data 优先，未配置时回退弹药索引；在服务端按命中位置与法线偏移生成（方块命中偏移 `0.25`，AAA 粒子沿速度反方向偏移 `0.125`）。`explosive_particle_alternate: true` 仅在爆炸命中时生效，AAA 粒子按实际 / 基础爆炸半径比例缩放，并隐藏原版爆炸粒子（保留音效、击退与方块结算）；F13 安全距离阻止爆炸时跳过。`is_adaptive_block_particle` 为 `true` 时命中方块改用方块粒子（命中实体跳过），`false` 时命中方块跳过，缺省按 `particle_id` 原粒子播放
- `shoot_particles`：仅处理 `is_aaa_particle: true` 的条目（必须显式设置）；客户端在开火事件中按第一人称枪口偏移或第三人称固定偏移、朝向与 `aaa_particle_data` 生成
- `is_aaa_particle`：`true` 仅在安装 AAA Particles 时生成，未安装时忽略该条；`false` 为原版备选条目，安装 AAA Particles 时跳过；缺省按原版粒子且不受 AAA 安装状态影响
- `bullet_trails`：仅支持 AAA 粒子，条目必须 `is_aaa_particle: true` 否则忽略；客户端在枪射物加入客户端世界时读取配置并缓存，下一客户端 tick 通过 AAA `bindParticleZP` 绑定到实体随其移动；未安装 AAA Particles 时忽略该配置并保留 CGC 原版曳光
- `hide_vanilla_bullet_trails`：默认 `true`，仅在该枪械 / 弹药扩展配置了 `bullet_trails` 且安装 AAA Particles 时生效，隐藏 CGC `GunProjectileRenderer` 自带曳光；设为 `false` 时 AAA 轨迹与原版曳光重叠显示
- AAA Particles 为可选模组：通过 `aaa_particles` mod id 检测与反射调用 `AAALevel` / `ParticleEmitterInfo`（依据 AAA Particles 2.2.3 API）；未安装或 API 不匹配时静默跳过 AAA 条目，原版粒子与隐藏逻辑仍独立工作；`aaa_particle_data` 字段类型错误在资源加载阶段报错并定位到路径

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`：通过物品查询 CGC 索引实例
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`：构造仅用于查询数据的物品
- `Gunsmith.magicReload`：按 CGC 供弹语义即时装填（仅弹匣供弹，支持 `MagicReloadOptions.ALLOW_OVERFLOW`）
- `Gunsmith.getProximityMuzzlePos` / `hasScope`：枪口近似位置与瞄具检测
- 通过 `GunsmithLibExtensions.get` 可从 CGC 数据对象读取扩展数据

## 脚本 API

- 沙箱：CGC 非严格 Lua 沙箱（逻辑脚本与客户端动画脚本）中注入 `GUNSMITHLIB_INSTALLED`、`GUNSMITHLIB_MAJOR_VERSION` / `MINOR` / `PATCH`、`GUNSMITHLIB_INPUT_*` 常量，以及 `gunsmithlib_register_callback(name, fn)` / `gunsmithlib_unregister_callback(name)` / `gunsmithlib_get_callback(name)`
- 标准库 `gunsmithlib`：`new_identifier` / `new_resource_location`、`new_color`、`int_color_from_rgb`、`uuid_from_string` / `uuid_to_string`、`new_vector3` / `new_vector3d`、`new_style_builder`
- v1 扩展（`api` 为 CGC `GunScriptApi` 或客户端动画上下文）：`gunsmith_getGunId` / `gunsmith_getCooldownPercent` / `gunsmith_getCooldownSeconds` / `gunsmith_getEstimatedRange([pierce])` / `gunsmith_asyncRunDelayed(fn, ticks, ...)` / `gunsmith_asyncRunCycled(fn, period, count, ...)`；逻辑脚本另有 `gunsmith_playOverheatSound` / `gunsmith_triggerAnimationStateTransition` / `gunsmith_addEffect` / `gunsmith_addEffectTo` / `gunsmith_spawnParticle` 与能量 V2 只读方法
- v2 扩展：`api:gunsmithlib_extension()`。公共方法 `ternary_op`、`get_gun_id`、`get_cooldown_seconds` / `get_cooldown_percent`、`get_estimated_range`、`async_run_delayed` / `async_run_cycled`、`shooter_states()` / `entity_states([entity])`、`server_shoot_states()` / `client_shoot_states()`、`get_entity_by_uid` / `get_entity_by_uuid` / `get_entity_state_by_*`、`target_searcher()` / `search([range, angle])`、`synced_data()`、`bullet_entity([entity])` / `control_panel()`、`ammo_hit_entity_event([event])`、`potion_effect_instance`、`light_getter()`、`battery()`、`rangefinder()`、`vanilla_cooldown()`、`better_async()`；逻辑脚本提供 `get_root_gun_id` / `get_root_gun_api`、`unload_all_ammo` / `unload_all_attachments` / `discard_weapon`、`get_shooter_position` / `get_muzzle_position` / `get_front_vector`、`play_overheat_sound` / `trigger_animation_state_transition` / `add_potion_effect[_to]` / `spawn_particle`、能量读写与 `privileged_*` 版本；客户端动画提供 `translate(langKey, ...)`、`logic_script_params()`、`client_shoot_states()`
- 状态对象：`EntityStates`（位置 / 朝向 / 碰撞箱 / 速度 / 姿态 / 环境与 5 类光照）、`ShooterStates`（头身旋转、属性 / 药水 / 生命护甲 / 移动输入、CGC 同步拉栓 / 换弹 / 瞄准 / 冷却）、`ServerShootStates`（`shoot_needs_ammo` / `shoot_consumes_ammo`）、`ClientShootStates`（`get_scope_type`：`SCOPE_TYPE_IRON_ZOOM` / `SIGHT` / `SCOPE`）、`BulletEntityAPI`（`control_panel()` 的 `create_fragments` / `explode` / `discard` 与 `get_context_position()`）、`SyncedData`（物品 NBT `gunsmithlib:synced_ints` / `synced_doubles` / `synced_strings`，服务端可写、客户端只读）、`AABB`、`AmmoHitEntityEventLua`、`PotionEffectInstanceView`、`TargetSearcherExtension.Result`
- 事件：`BulletCreateEvent`、`AmmoHitEntityEvent`（可写 `baseDamage` / `headshotMultiplier` / `isHeadshot`，写回 CGC 命中上下文）、`AmmoHitAnythingEvent`（Pre 可取消 / Post）、`AmmoSelfExplodeEvent`（Pre 可取消 / Post）、`GunReloadFeedEvent`（Pre 可取消 / Post）；脚本回调名 `gunsmithlib_on_bullet_create`、`gunsmithlib_on_ammo_hit_anything_pre` / `_post`、`gunsmithlib_on_ammo_hit_entity_pre` / `_post`、`gunsmithlib_on_ammo_self_explode_pre` / `_post`、`gunsmithlib_on_gun_reload_feed_pre` / `_post`，以及枪械脚本表钩子 `gunsmithlib_on_draw(api)` / `gunsmithlib_on_put_away(api)`
- 属性修改：爆炸与能量 V2 动态属性经枪械脚本 `update_modifier_cache(api, property, value)`（回退 `modify_property`）回调，失败 / 返回 `nil` 时回退原值；爆炸属性 id 带 `gunsmithlib_` 前缀
- 弹药 / 配件脚本：枪械 / 弹药 / 配件数据的 `gunsmithlib_extension` 可配置 `script` 与 `script_param`，脚本位于 `data/<ns>/scripts/*.lua` 并通过 `ScriptBakery` 延迟烘焙；弹药属性修改调用弹药脚本 `gunsmithlib_ammo_modify_property`（通用名 `gunsmithlib_ammo_<method>`），命中前 / 命中完成 / 击杀分别调用 `gunsmithlib_ammo_pre_hit_entity` / `gunsmithlib_ammo_post_hit_entity`，传入 `AmmoScriptingAPI`（`ammo_id()` / `ammo_index()` / `script_params()` / `get_ammo_info()` / 射手状态等）与可写 `AmmoHitEntityEventLua`；配件按 MAGAZINE（EXTENDED_MAG）→ MUZZLE → LASER → GRIP → SCOPE → STOCK → 模组槽位顺序调用 `gunsmithlib_attachment_modify_property`（兼容回退 `gunsmithlib_modify_attachment_property`）链式修改枪械属性，`AttachmentScriptingAPI` 提供 `attachment_type()` / `attachment_id()` / `attachment_index()` / `attachment_stack()` / `script_params()` / `get_attachment_info()` / `synced_data()`（服务端可写、客户端只读）/ `damage_attachment(amount)`（F04 耐久）；配件自身属性通过 `gunsmithlib_modify_attachment_property` 调用；弹药 / 配件属性接入 CGC 修饰器缓存与运行时标量，部分复杂修饰器（伤害结算、爆炸、后坐力、近战、枪口、弹匣分类）未接入
- 客户端动画 / HUD：客户端动画脚本除 v1 / v2 扩展外，`context:gunsmithlib_extension()` 提供 `has_previous_gun_id()` / `get_previous_gun_id()` / `get_previous_ammo_amount()` / `get_previous_has_bullet_in_barrel()` / `get_previous_total_ammo_amount()`（F08 变体 / 部位切换动画触发期间由切换流程写入；其余情况仍按同一枪械物品栈的 gun id 变化兜底）、`logic_script_params()`、`translate(langKey, ...)`、`get_camera_fov()` / `get_camera_v_fov()` / `get_camera_h_fov()`、`gui_graphics()`、`gui_graphics_in_world(world_pos[, scale[, distance_scaled]])`、`world_pos_to_screen_pos(world_pos)`；`GuiGraphicsAPI` 提供 pose / 文本样式栈、变换、裁剪、形状、渐变、文本、物品渲染与贴图 blit / 九宫格 / 平铺，`InWorldGuiGraphics` 将 HUD 锚定世界坐标并按距离 / FOV 缩放，`TextStyleBuilder` 构造 `Style`，不可动画上下文通过 `InanimatableContext` / `AnimStateContextInanimatableMixin` 禁止动画方法；动画脚本可实现 `gunsmithlib_render_hud(context, gui)`（原版 HUD 后绘制）与 `gunsmithlib_render_hud_before_hand(context, gui)`（世界渲染结束后、手部前绘制，期间关闭深度测试并在结束后恢复投影 / 模型视图 / 深度状态），仅主手持有带脚本枪械时触发；动画脚本可通过 `gunsmithlib_modify_display_property(context, id, original)` 覆写 `gunsmithlib_displayed_ammo_amount`（CGC HUD / Tooltip 显示弹药量）、`gunsmithlib_durability_bar_length`（0–1）与 `gunsmithlib_durability_bar_color`（`java.awt.Color`，接入 F04 耐久条），显示脚本仅客户端执行
- 限制（1.20.1 / 当前 CGC 结构）：`RicochetEvent` 未实现（依赖 F15）；`GUNSMITHLIB_INPUT_*` 常量已导出，枪盾输入由 F11 发送路径按需触发，变体 / 部位切换由 F08 触发（`gunsmithlib:variant_switched` / `gunsmithlib:current_part_switched` 与 `previous_*`），旧版充能触发仍依赖旧版蓄力系统；`gunsmithlib_on_draw` / `on_put_away` 仅调用枪械脚本表函数；自爆事件覆盖 CGC 全部 `_TempExplode#explode` 路径，`GunReloadFeedEvent.Pre` 取消整个 `_defaultReloadFeed`；`get_root_gun_*` 回退当前枪械；`damage_weapon` / `damage_attachment` 仅服务端且需射手，F04 耐久消耗在无上下文时返回 `0`；客户端 `previous_*` 在 F08 切换动画触发期间由切换流程写入，其余情况仍按主手同一物品栈 gun id 变化兜底；F26 复杂修饰器与配件自身最大耐久脚本（`max_durability_modifiable`）未接入；F27 HUD 前后绘制时序、世界投影、FOV 捕获与显示属性耐久条缓存未做运行时验证

# English
> wiki version: `0.0.0`.19

## Data locations

The following CGC resource JSON files accept a `gunsmithlib_extension` object:

- Gun data: `cgc_data/guns/*.json`
- Ammo index: `cgc_index/ammo/*.json`
- Attachment data: `cgc_data/attachments/*.json`
- Client gun display: `assets/*/display/guns/*.json`

Fields without dedicated handling are preserved verbatim and synced through CGC's existing data synchronization.

## Fields

| Field | Type | Location | Description |
| --- | --- | --- | --- |
| `hidden` | boolean | Gun data | Compatible with GunsmithLib's gun hidden flag; CGC still uses index `hide_in_game` for creative tab visibility |
| `attribute_modifiers` | array | Gun data / Attachment data | Attribute modifiers on guns and attachments, see below |
| `raytrace_control` | object | Gun data / ammo index | Controls blocks ignored / obstructed by bullets, see below |
| `ricochet` | object | Gun data / ammo index | Controls bullet ricochet, see below |
| `screen_shake` | object | Gun data | Camera shake on shoot / hit / impact / explosion, see below |
| `damage_source_control` | object | Gun data / ammo index | Replaces bullet and explosion damage types and injects damage type tags, see below |
| `potion_effects` | array | Gun data / Attachment data / ammo index | Potion effect list for hit application and explosion area effect clouds, see below |
| `area_effect_cloud_duration` | integer | Gun data / Attachment data / ammo index | Explosion area effect cloud duration in ticks, default `600`, see below |
| `area_effect_cloud_min_size_rate` | number | Gun data / Attachment data / ammo index | Minimum radius ratio remaining when the explosion cloud expires, default `0`, see below |
| `durability` | object | Gun data / Attachment data | Durability configuration for guns and attachments, see below |
| `shield` | object | Gun data / Attachment data | Gun shield blocking angles and conditions, see below |
| `gun_explosive` | object | Gun data | Airburst / proximity fuse / fragments / safety distance, see below |
| `fire_control` | object | Gun data | Fire control lock angle / range and homing torque, see below |
| `battery` | object | Gun data | Legacy energy weapon configuration (mutually exclusive with `battery_v2`), see below |
| `battery_v2` | object | Gun data | New energy weapon capacity, charge / discharge speeds and dynamic flags, see below |
| `script` | string | Gun data / Ammo index / Attachment data | Logic script resource location (`data/<ns>/scripts/*.lua`) for ammo / attachment property and hit scripts, see "Scripting API" below |
| `script_param` | object | Gun data / Ammo index / Attachment data | Logic script parameter table baked into a `LuaTable`, see "Scripting API" below |
| `descriptional_affixes` | object | Client gun display | Tooltip descriptive affix text lines, see below |
| `hide_heat_bar_overlay` | boolean | Client gun display | Hides the heat bar HUD (CGC has no heat bar overlay, parsed and stored only), see below |
| `current_ammo_display_type` | string | Client gun display | Ammo display mode `default` / `battery` / `counter`, default `default`, see below |
| `variant_name` | string | Client gun display | Display name in the ammo type wheel menu (supports localization keys; read by the variant wheel, see "Gun variant system" below) |
| `variant_icon` | string | Client gun display | Display icon in the ammo type wheel menu (include `textures/` and `.png`; read by the variant wheel, see "Gun variant system" below) |
| `unlock_transparency` | boolean | Client gun display | Unlocks first-person translucent rendering, default `false`, see below |
| `fire_control_hud_version` | integer | Client gun display | Fire control HUD version, default `2` (`0` off, `1` `[+]`, `2` default), see below |
| `enable_overheat_feedback` | boolean | Gun data | Overheat audio-visual feedback (smoke + sound), default `false`, see below |
| `hit_particles` | array | Gun data / ammo index | Particles spawned when hitting blocks / entities (gun overrides ammo), see below |
| `shoot_particles` | array | Gun data / ammo index | Client-side AAA particles spawned on firing, see below |
| `bullet_trails` | array | Gun data / ammo index | AAA Particles bullet trail list, see below |
| `hide_vanilla_bullet_trails` | boolean | Gun data / ammo index | Hides CGC's own tracer when `bullet_trails` is configured, default `true`, effective only with AAA Particles installed, see below |

Invalid extension JSON types fail resource loading with the offending resource and field reported in the log.

## Gun attributes (`attribute_modifiers`)

```json5
"gunsmithlib_extension": {
  "attribute_modifiers": [
    {
      "attribute": "gunsmithlib:headshot_multiplier",
      "id": "928c3d3d-b850-4604-824b-b31a4dc01b38",
      "name": "Scope",
      "amount": 0.5,
      "operation": "ADDITION"
    }
  ]
}
```

- Locations: gun data / attachment data; `attribute` accepts vanilla and `gunsmithlib:*` attributes, `id` is a UUID string, `name` is optional (default `Gun / Attachment`), `amount` accepts a number or numeric string, `operation` is optional (`ADDITION` / `MULTIPLY_BASE` / `MULTIPLY_TOTAL`, default `ADDITION`, case-insensitive)
- Merge rules: gun and installed attachment (including built-in) modifiers are merged by `(attribute, operation)` into mainhand item attributes; `ADDITION` / `MULTIPLY_BASE` amounts are summed, `MULTIPLY_TOTAL` uses `(1 + a) × (1 + b) - 1`; if gun item NBT already has an `AttributeModifiers` list, gun modifiers are skipped and only attachments are added; unknown attributes are skipped after loading, invalid entries fail resource loading
- Attributes (default / range):
  - `gunsmithlib:bullet_damage`: 0 / any real number, gunshot damage per shrapnel
  - `gunsmithlib:armor_piercing_ratio`: 0 / [0, 1], armor piercing ratio
  - `gunsmithlib:headshot_multiplier`: 1 / any real number, headshot multiplier
  - `gunsmithlib:bullet_speed`: 0 / any real number, bullet speed in blocks/tick
  - `gunsmithlib:horz_recoil` / `gunsmithlib:vert_recoil`: 1 / any real number, horizontal / vertical recoil multiplier
  - `gunsmithlib:rpm`: 300 / [1, 1200], rounds per minute
  - `gunsmithlib:ammo_capacity`: 30 / [0, 2147483647], magazine capacity (item attribute only; ignored for inventory-fed guns)
  - `gunsmithlib:reload_speed`: 1 / [0, +∞), reload speed multiplier
  - `gunsmithlib:aim_lock_range`: 0 / [0, 1024]; `gunsmithlib:aim_lock_angle`: 0 / [0, 360], fire-control lock range / angle attributes (evaluated on top of the gun's configured values, see "Fire control and homing" below)
- Integration: `bullet_damage`, `headshot_multiplier`, `armor_piercing_ratio`, `bullet_speed`, `rpm`, `horz_recoil`, `vert_recoil`, `reload_speed` and `ammo_capacity` feed the CGC modifier cache, reload progress and magazine capacity respectively; when the COMMON config `use_attack_damage` (default `true`, `config/cgcmgunlib-common.toml`) is enabled, base gun damage is evaluated through `minecraft:generic.attack_damage` before being used as the base for `gunsmithlib:bullet_damage`
- Attachment tooltips append `When Installed:` and the attribute modifier lines; gun tooltip damage / armor piercing / headshot number adjustments are deferred until CGC provides a base info part (merged attributes may currently appear as vanilla attribute lines)

## Crossfire effect

- Registers status effect `gunsmithlib:crossfire` ("Crossfire", BENEFICIAL, light gray)
- Each level scales `gunsmithlib:bullet_damage` by `crossfire_buff_power × (amplifier + 1)` (`MULTIPLY_TOTAL`); default `crossfire_buff_power = 0.3`, i.e. +30% at level I and +60% at level II
- `crossfire_buff_power` is a COMMON config (default `0.3`, range `Double.MIN_NORMAL` ~ `Double.MAX_VALUE`); the value is read live when attribute modifier values are computed
- Uses the vanilla effect attribute modifier lifecycle (apply, `forceAddEffect`, update, expiration / removal / clearing); effect icon and name sync via vanilla, damage is calculated server-side from shooter attributes (`bullet_damage` is not synced, matching upstream)

## Descriptive affixes (`descriptional_affixes`)

```json
"gunsmithlib_extension": {
  "descriptional_affixes": {
    "before": ["gunsmithlib.affix.before_example"],
    "replace": ["gunsmithlib.affix.custom_only"],
    "after": ["gunsmithlib.affix.after_example"]
  }
}
```

- `before` / `after` / `replace`: string arrays of localization keys; missing fields are not rendered
- Render order: `before` → `replace` (or built-in affixes when `replace` is absent) → `after`
- The `gunsmithlib.affix.prefix` prefix is added by default; localized text starting with `§|` is treated as already prefixed
- Built-in affixes: TaCZ Arcana install hint, explosive, programmable ammo, fragments / cluster bomb, debuff, aim assist / missile, chargeable, heat, shield (inferred from raw CGC extension JSON and gun data; data-only while the corresponding gameplay systems are not implemented)
- See [Client tooltip and placeholders](Client-tooltip-and-placeholders#English) for placeholders and configuration

## Raytrace control (`raytrace_control`)

```json
"gunsmithlib_extension": {
  "raytrace_control": {
    "ignores": ["#tacz:bullet_ignore", "minecraft:glass"],
    "obstructs": ["minecraft:iron_bars"]
  }
}
```

- `ignores`: blocks ignored by bullet ray tracing; defaults to `["#tacz:bullet_ignore"]` (mapped to CGC's block passthrough tag)
- `obstructs`: blocks that always obstruct bullets; empty by default
- Entries accept block IDs or `#namespace:tag` block tags
- Priority: `obstructs` > `ignores` > CGC global block passthrough rules; gun data takes priority over ammo index

## Ricochet (`ricochet`)

```json
"gunsmithlib_extension": {
  "ricochet": {
    "min_angle_of_incidence": 10,
    "max_ricochet_times": 1,
    "gravity_scale": 1,
    "min_bounciness": 0.25,
    "max_bounciness": 1
  }
}
```

- `min_angle_of_incidence`: minimum angle of incidence in degrees; smaller angles do not ricochet, default `0`
- `max_ricochet_times`: maximum number of ricochets, default `1`
- `gravity_scale`: gravity multiplier after the first ricochet, default `1`
- `min_bounciness` / `max_bounciness`: bullet bounciness range interpolated by incidence angle, default `0.25` ~ `1`
- Material bounciness is estimated from block tags / sound type (gold block 0.6, slime / honey / powder snow 0, sand 0.05, wool 0.1, dirt / grass 0.125, wood 0.25, copper 0.75, metal / anvil 0.8, ancient debris 0.9, netherite block 0.95, default 0.5); post-ricochet speed <= 0.1 embeds the bullet
- Priority: gun data over ammo index; a `ProjectileHitBlockEvent` or `RicochetEvent` handler can cancel or adjust bounciness

## Screen shake (`screen_shake`)

```json
"gunsmithlib_extension": {
  "screen_shake": {
    "on_shoot": { "base_power": 20, "range": 32, "magnitude_yaw": 0.5, "magnitude_pitch": 1, "magnitude_roll": 0.5 },
    "on_hit": { "magnitude_yaw": 0.3, "magnitude_pitch": 0.6, "magnitude_roll": 0.3 },
    "on_impact": { "range": 24 },
    "on_explosion": { "base_power": 30, "translation_magnitude_x": 0.05, "translation_magnitude_y": 0.05, "translation_magnitude_z": 0.05 }
  }
}
```

- `on_shoot`: triggered for the shooter and nearby players when firing
- `on_hit`: triggered only for the hit player when a bullet hits a player
- `on_impact`: triggered for nearby players when a bullet hits a block / entity
- `on_explosion`: triggered for nearby players when a bullet explodes; falls back to `on_impact` when empty
- Entry parameters (defaults in parentheses): `base_power` (20), `range` (32 blocks), `magnitude_yaw` (0.5), `magnitude_pitch` (1), `magnitude_roll` (0.5), `intensity` (1.3), `restitution` (0.08), `drag` (0.3), `translation_magnitude_x` / `translation_magnitude_y` / `translation_magnitude_z` (0)
- Strength falls off with squared distance from the source and is cut off by `range`, capped at 45; `intensity` scales both effective amplitude and caps (rotation cap `45 × intensity` degrees, camera translation cap `1.8 × intensity` blocks)
- The client keeps up to 32 concurrent shake handlers simulated with a spring-damper; `translation_magnitude_*` correspond to camera left-right / up-down / forward-backward offsets
- The spring-damper simulation is built into this mod; Ritchie's Projectile Library is not required

## Damage source control (`damage_source_control`)

```json
"gunsmithlib_extension": {
  "damage_source_control": {
    "master_type": "minecraft:on_fire",
    "master_type_ap": "minecraft:on_fire",
    "master_type_explosion": "minecraft:explosion",
    "inject_is": ["#minecraft:bypasses_armor"],
    "inject_is_not": ["#minecraft:is_fire"]
  }
}
```

- `master_type`: damage type replacing the normal bullet damage; `master_type_ap`: damage type replacing armor-piercing damage (kept for compatibility, deprecated upstream); `master_type_explosion`: damage type replacing explosion damage. Values are damage type resource locations; unregistered or invalid types log an error and keep the original damage type
- `inject_is` / `inject_is_not`: tag arrays injected into / excluded from the final damage source; **only `#namespace:tag` entries are supported**, entries starting with `#` are written as tags, non-`#` entries log an error during resource loading and are ignored; `inject_is_not` takes priority over `inject_is`, and overrides are not transitive beyond explicitly injected tags
- When the hit target is a creative-mode player, `#minecraft:bypasses_invulnerability` injection is skipped
- Applies to both bullet hits and explosions; gun data takes priority over the ammo index
- COMMON config `remove_explosion_iframe` (`config/cgcmgunlib-common.toml`, default `true`): when `true`, CGC gun explosion damage sources automatically receive `#minecraft:bypasses_cooldown` so explosions ignore hurt invulnerability ticks
- Replacing the damage type removes the original CGC `customgun:*` tags; inject them explicitly through `inject_is` when needed

## Potion effects and 3D area effect clouds (`potion_effects`)

```json
"gunsmithlib_extension": {
  "potion_effects": [
    {
      "effect_id": "minecraft:slowness",
      "duration": 100,
      "level": 2,
      "is_ambient": false,
      "visible": true,
      "show_icon": true,
      "chance": 0.5,
      "max_stack_level": 4,
      "force": false,
      "area_cloud_chance": 1,
      "area_cloud_level": 1
    }
  ],
  "area_effect_cloud_duration": 200,
  "area_effect_cloud_min_size_rate": 0.25
}
```

- `potion_effects`: array of potion effect objects; `effect_id` (status effect resource location) is required; `duration` defaults to `20` ticks, `level` to `1`, `is_ambient` to `false`, `visible` to `true`, `show_icon` to `true`, `chance` to `1`, `max_stack_level` to `0` (no stacking, overwritten with the configured level), `force` to `false`; optional `area_cloud_chance` / `area_cloud_level` (used for explosion cloud rolls, fall back to `chance` / `level`)
- Aggregation and caching: effects from gun data, installed / built-in attachments and the ammo index are aggregated when the bullet is launched and cached on the bullet (saved / loaded with bullet NBT); `area_effect_cloud_duration` (default `600` ticks) and `area_effect_cloud_min_size_rate` (default `0`) take the maximum across extensions
- Hit application: when a bullet hits a living entity, each effect is rolled against `chance` and applied; when `max_stack_level > 0`, levels stack with the existing level and clamp to the cap; `force: true` bypasses effect immunity (e.g. undead immunity to poison / regeneration)
- Explosion area effect cloud: when the bullet explodes with configured effects and `area_effect_cloud_duration > 0`, `gunsmithlib:area_effect_cloud_3d` spawns at the explosion position with initial radius equal to the explosion range, lasts the configured ticks and shrinks linearly to `min_size_rate` of the initial radius; range checks use a 3D sphere and the client renders spherical particles instead of the vanilla 2D disc particles
- On cloud spawn, effects are rolled individually with `area_cloud_chance` / `area_cloud_level`; no cloud is spawned if all rolls fail; effects inside the cloud are applied by vanilla area effect cloud logic, where `force` does not apply

## Durability (`durability`)

```json
"gunsmithlib_extension": {
  "durability": {
    "max_durability": 1500,
    "max_durability_modifiable": false,
    "breaks_on_durability_exhausted": false,
    "transform_to_on_durability_exhausted": "gunsmithlib:example_gun",
    "bar_color_at_min": [1, 0.25, 0.25],
    "bar_color_at_max": [0.25, 1, 0.25],
    "damage_cases": {
      "gunsmithlib:fire": 1,
      "gunsmithlib:shoot": 1
    },
    "repair_material": {
      "tag": "forge:ingots/iron"
    }
  }
}
```

- Locations: gun data / attachment data; guns and attachments without `durability` do not use the durability system and behave as if this mod were not installed
- `max_durability`: maximum durability, default `1500`, must be >= `1`
- `max_durability_modifiable`: default `false`; parsed and preserved, scripted modification of max durability is still not wired (F27 only wires durability bar display property scripts)
- `breaks_on_durability_exhausted`: whether the item breaks like vanilla when durability is exhausted, default `false` (durability is clamped to `0` and the item is kept)
- `transform_to_on_durability_exhausted`: content ID to transform into on exhaustion; guns only transform into guns and attachments only into attachments; invalid resource locations log an error and are ignored; transform takes priority over break / keep
- `bar_color_at_min` / `bar_color_at_max`: durability bar color at minimum / maximum durability, each 1 (gray) / 3 (RGB) / 4 (RGBA) numbers in `0`–`255`, linearly interpolated by remaining durability percentage; the default bar color is used when only one end is configured
- `damage_cases`: trigger names and durability loss, default `{"gunsmithlib:fire": 1}`; built-in cases are `gunsmithlib:shoot` (shooting) and `gunsmithlib:fire` (firing); values <= 0 do not damage
- `repair_material`: anvil repair material, supports `{"item": "minecraft:iron_ingot"}`, `{"tag": "#namespace:tag"}`, arrays of items / tags, or bare strings; custom Forge ingredient types are unsupported and fail resource loading
- Installed attachments and the main-hand gun each lose durability according to their own extension's `damage_cases`; attachment durability is stored in the attachment data of the gun's NBT, broken attachments are removed automatically and gun modifiers refresh, and attachments transformed into another attachment are kept and refreshed
- Guns / attachments with `durability` act as vanilla damageable items for enchanting (Mending / Unbreaking) and anvil repair, and use the custom bar colors

## Gun shield (`shield`)

```json
"gunsmithlib_extension": {
  "shield": {
    "block_vanilla_damage_angle": 90,
    "block_bullet_damage_angle": 60,
    "condition": "when_aiming",
    "disable_shield_when_reloading": true,
    "undisableable_by_axes": false
  }
}
```

- Locations: gun data / attachment data; no blocking when absent or both angles are `0`
- `block_vanilla_damage_angle`: angle range in degrees for blocking vanilla damage, default `0`; blocks when the angle between the damage source direction and the player's look vector is within the range
- `block_bullet_damage_angle`: angle range in degrees for blocking bullet damage, default `0`; tested against the bullet hit position and the player's look vector; blocking cancels this hit's damage and hit effects
- `condition`: activation condition, `when_aiming` (default) / `when_not_aiming` / `always`; other values (including the upstream scripted `custom` condition) fail resource loading
- `disable_shield_when_reloading`: disables the shield while reloading, default `true`; takes priority over `condition`
- `undisableable_by_axes`: whether axes cannot disable the shield, default `false`
- The gun and each installed attachment validate their own `condition` and aiming / reloading state, and the largest angle among eligible entries is used
- No blocking while the item is on cooldown (`Player#getCooldowns`) or when the player is too close to the source; `#minecraft:bypasses_shield` damage types are never blocked
- A successful block plays `gunsmithlib:shield_blocks_bullet`, triggers a client gun animation (`gunsmithlib:shield_blocks_bullet` / `gunsmithlib:shield_blocks_damage`), and for vanilla damage also replicates vanilla shield knockback and axe disabling (`undisableable_by_axes: true` prevents disabling)
- Holding a gun shield makes `isBlocking` / `isDamageSourceBlocked` behave as if raising a shield; when conditions are not met, vanilla shield blocking no longer applies (holding a gun prevents blocking with another shield)

## Explosive ammo (`gun_explosive`)

```json
"gunsmithlib_extension": {
  "gun_explosive": {
    "airburst_distances": [50, 100, 150],
    "airburst_distances_distribution": 0.1,
    "airburst_rangefinder_max_distance": 500,
    "proximity_fuse_distance": 2,
    "prevent_destroying_loot_items": false,
    "fragments": {
      "config_id": "example:frag_gun",
      "count": 64,
      "min_frag_velocity": 1,
      "max_frag_velocity": 2,
      "distribution": "random"
    },
    "safety_distance": 10,
    "safety_distance_flags": ["prevents_proximity_fuse"]
  }
}
```

- Locations: gun data only (`gun_explosive` in attachment / ammo data is ignored)
- `airburst_distances`: airburst distance presets in blocks, empty by default; on firing the preset is selected via gun NBT `gunsmithlib:airburst_index` (default `0`, clamped); hold Shift with the switch-fire-mode key to cycle presets; an airburst HUD shows `💥<distance>m` at the bottom-right
- `airburst_distances_distribution`: random airburst distance error ratio, default `0`; actual distance = selected distance × a Gaussian-mapped random factor between `1 - d` and `1 + d` (`d = 1` gives about `0~2×`)
- `airburst_rangefinder_max_distance`: max range for ballistic computer ranging, unsupported when absent or <= `0`; while aiming, middle-click (rebindable via `key.gunsmithlib.ballistic_computer`) ranges the target and stores the result in NBT `gunsmithlib:airburst_rangefinder_stored_distance`, taking priority over presets; pressing the key while not aiming clears the stored distance
- `proximity_fuse_distance`: proximity fuse detection radius in blocks, default `0` (disabled); each tick the bullet slices its movement and performs spherical checks against hostile / attackable targets, exploding at the matching point; slicing reduces high-speed tunneling
- `prevent_destroying_loot_items`: when `true`, explosions do not damage item entities, default `false`
- `fragments`: fragment configuration; `config_id` is the full gun ID used for fragments, `count` defaults to `64`, `min_frag_velocity` / `max_frag_velocity` default to `1`, `distribution` supports `random` (default) and `uniform`; after a successful explosion the configured gun launches fragment bullets at the explosion position (the shooter is set as owner; the shooter's gun modifier cache is not used and firing scripts / animations are not triggered; fragments currently use a full-sphere distribution)
- `safety_distance`: safety distance in blocks, default `0`; `safety_distance_flags` defaults to `["prevents_proximity_fuse"]`, supported values:
  - `prevents_airburst_rangefindinng` (upstream spelling): rejects airburst ranging results shorter than the safety distance (ballistic computer too-close prompt)
  - `prevents_proximity_fuse`: blocks the proximity fuse while the bullet has traveled less than the safety distance
  - `prevents_explosion`: blocks explosion and fragment generation while the bullet has traveled less than the safety distance (airburst triggers after leaving the safe distance)
- Airburst / proximity explosions go through the CGC explosion pipeline, so damage source control, potion clouds, screen shake and fragments apply together; screen shake is skipped when the explosion is blocked by safety distance
- Invalid field types fail resource loading with an error pointing to the field

## Rangefinder and ballistic computer

- `Rangefinder.clip(shooter, start, direction, pierce, maxRange)`: ranging ray trace returning a `Result` (`getLength` / `getLengthOrDefault(fallback)` / `asHitResult()`, concrete types `BlockResult` / `EntityResult` / `MissResult`); blocks use CGC ray utilities with `raytrace_control` and global pass-through rules; entities exclude the shooter, vehicle, same-vehicle passengers, non-alive / unpickable / spectator entities and pass-through-tagged entities, returning the nearest `pierce + 1` entities
- `RangefinderAPI` (`gunsmith_getEstimatedRange()` / `gunsmith_getEstimatedRange(int pierce)`) and `RangefinderSupport` (temporary ray-trace marker cache, estimated max range and estimated range helpers) are the public programming interfaces; estimated max range = bullet speed (with attachment modifiers and sync multiplier) × bullet lifetime
- `gunsmithlib:rangefinder_marker`: a synced marker spawned at the hit position after a successful ballistic computer measurement; the client draws a red crosshair with lines (no texture assets) and the marker disappears after about `100` ticks (5 seconds); the same entity type is also used off-world as the temporary ray-trace marker for `Rangefinder.clip`
- Ballistic computer: while aiming, press middle mouse to range; a valid hit beyond the safety distance stores the custom airburst distance, spawns the marker and plays `gunsmithlib:ballistic_computer` (an event alias of vanilla `block.note_block.bit`, no new audio assets); pressing while not aiming clears the stored distance; out-of-range / too-close targets show `gunsmithlib.message.airburst_rangefinder.too_far` / `too_close`
- The `rangefinder_result` and `airburst_distance` placeholders reuse these ranging and airburst queries; see [Client tooltip and placeholders](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/Client-tooltip-and-placeholders#English)

## Fire control and homing (`fire_control`)

```json
"gunsmithlib_extension": {
  "fire_control": {
    "angular_range": 15,
    "range_override": 100,
    "torque": 5,
    "torque_lerp_rate": 1
  }
}
```

- Location: gun data only; defaults when omitted: `angular_range = 0`, `range_override = -1` (use the gun's effective range), `torque` empty, `torque_lerp_rate = 0`; invalid field types fail resource loading with the offending field reported
- `angular_range`: total lock cone angle in degrees; target search uses `angular_range / 2` as the half angle; values below `0.5` degrees never lock
- `range_override`: overrides the maximum lock range in blocks; when omitted or `< 0`, the effective range from CGC `ShooterGunModifierCache` (`AttachmentModifierType.EFFECTIVE_RANGE`) is used; capped at `1024` blocks
- `torque`: maximum homing turn angle per tick in degrees; when omitted (or absent), the gun is treated as high-speed kinetic ammo: the velocity vector is aimed directly at the locked target on firing and keeps correcting toward the target's real-time hit position every tick during flight; when set, the gun is treated as a slow homing projectile steered by `HomingProjectileBehavior` every tick
- `torque_lerp_rate`: extra torque ratio proportional to the angle difference between the current velocity and the target direction; effective max turn per tick is `radians(torque) + angle × torque_lerp_rate`
- Attribute integration: `gunsmithlib:aim_lock_range` and `gunsmithlib:aim_lock_angle` are evaluated on the shooter using the gun's configured values (effective range / `range_override` and `angular_range`) as base, equivalent to taking the attribute maximum / stacking
- Target search: the public `TargetSearcher` API provides `search(LivingEntity, GunInfo, float)`, `search(LivingEntity, double range, double maxAngle, float)` and `SearchResult` (`entity` / `pos` / `relativePos` / `realtimeHitPosition(shooter)`); candidates are alive living entities the shooter `canAttack`, filtered by a visual cone, line-of-sight rays (`COLLIDER` blocks) and distance-to-aim-line priority, with the target-local offset rotated by the entity body yaw and the real-time hit position restored through CGC's lag-compensated hitbox; results are cached per server / client tick (`TargetSearcherCache`) for future F25 script integration
- Projectile sync and networking: when a homing projectile is created, the server sends `S2CMessageSyncLockedTarget` (S2C ID `1106`, carrying `bulletId` / `targetId` / `torque` / `torqueLerpRate`) to players near the shooter; the client stores the pending target if the bullet entity does not exist yet, simulates the same steering locally once it spawns, and the server corrects position / velocity at a 2-tick interval (`ModEntities.GUN_PROJECTILE`'s `updateInterval` is shortened to `min(original, 2)`, and fire-control projectiles are synced with `trackDeltas = true` in `ChunkMap` so F31 tracer stabilization does not drop movement packets)
- Legacy data compatibility: reads the top-level CGC `GunData` key `tacz_fire_control_extension:fire_control_system` field `aim_cone_angle` as the legacy lock angle; when the new `fire_control` is absent this legacy lock angle is used; no TaCZ mod conflict check is performed and the CGC-side equivalent configuration is `gunsmithlib_extension.fire_control`
- Fire control HUD: the client reads `fire_control_hud_version` from the main-hand gun display, searches and locks the target near the crosshair, projects it to the screen and draws:
  - `0`: off
  - `1`: red `[+]` at the target position
  - `2` (default): procedural crosshair + outer ring easing from `3×` to `1×` when a target is selected (no texture assets; drawn with `GuiGraphics.fill`), colored by faction (hostile red, neutral yellow, friendly / other cyan), with the target name above the crosshair beyond 16 blocks
  - Faction check recursively resolves `TraceableEntity` / `OwnableEntity` owners, then checks `isAlliedTo` / `Enemy` / `NeutralMob`
- Block targeting: with client option `official_fire_control_on_blocks` (default `true`) enabled, holding a gun with fire-control data while aiming (aim progress ≥ 0.9) at a block simulates the drop from bullet speed (attachment `BULLET_SPEED` modifier or base speed × `ProjectileSpeedMultiplier` / 20), gravity and friction, then recalibrates the impact point with `official_fire_control_on_block_calibration_passes` (default `4`, range `0`–`2147483647`) ray-trace iterations and shows an orange crosshair marker; hitting an entity or not hitting a block shows no block marker
- Debug logs: `[cgcmgunlib-debug] fire control high-speed lock ...` / `fire control homing bullet created ...` (server-side lock on fire), `fire control hud locked / lost ...` and `fire control block prediction ...` (client HUD and block prediction, about once every 10 ticks)
- Compatibility with CGC scope zeroing / view / fire-mode switching: fire control only adjusts projectile motion and does not change player view or zeroing state; fire-mode switching is unchanged

## Energy weapons (`battery` / `battery_v2`)

```json
"gunsmithlib_extension": {
  "battery": {
    "energy_per_shot": 100,
    "charge_power": 50,
    "needs_reload_on_full_heat": true
  },
  "battery_v2": {
    "capacity": 100000,
    "max_input_speed": 500,
    "max_output_speed": 200,
    "dynamic_capacity": false,
    "dynamic_max_input_speed": false,
    "dynamic_max_output_speed": false
  }
}
```

- Locations: gun data only; when `battery_v2` is present, legacy `battery` behavior and capability are fully disabled
- `battery` (legacy compatibility): `energy_per_shot` (required integer >= `1`), `charge_power` (default `0`, integer >= `0`), `needs_reload_on_full_heat` (default `false`)
  - Energy = `energy_per_shot × (magazine + barrel + virtual reserve) + NBT remainder`, max = `energy_per_shot × total magazine size`; the remainder is stored in NBT `gunsmithlib:energy_stored`; the reserve key is removed when empty to avoid affecting inventory-fed guns
  - Exposes a Forge Energy capability (`gunsmithlib:energy_weapon_cap`): receive-only (`canExtract = false`), per-call receive capped by `charge_power`
  - With `needs_reload_on_full_heat: true`, normal reloads are cancelled and only overheat-locked reloads are allowed; the overheat lock does not auto-clear by cooling, and reload completion clears the lock and resets heat; while overheated, magazine / barrel ammo moves into the virtual reserve (`dummy_ammo`) and is refilled through `Gunsmith.magicReload` after unlocking (magazine feed only)
- `battery_v2`: `capacity`, `max_input_speed`, `max_output_speed` default `0` (integers >= `0`); `dynamic_*` flags default `false`
  - Energy is stored as a long in NBT `gunsmithlib:energy_v2_stored`; the capability key `gunsmithlib:energy_weapon_v2_cap` implements both core `GunEnergyStorage` and Forge `IEnergyStorage`; Forge int queries saturate on overflow, while long precision is available via `GunBattery` / `GunEnergyStorage`
  - Dynamic properties: `dynamic_capacity` / `dynamic_max_input_speed` / `dynamic_max_output_speed` query the property names `gunsmithlib_energy_capacity` / `gunsmithlib_max_energy_input_speed` / `gunsmithlib_max_energy_output_speed`; the default modifier is identity and is wired by F25 scripts through `GunEnergyProperties`
  - Laser: registers entity `gunsmithlib:magic_laser` (client-local render carrier, line rendering, fades out in about 1.4s, no texture); `LaserManager.spawnPulse` is the trigger entry and, matching upstream, is not attached to firing automatically; `MagicLaserUtils.clip` uses `Rangefinder.clip`
- Deferred / not implemented (see branch record): charge progress, firing energy deduction and script API (F25), legacy charge-trigger script callback; legacy `charge_power` has no per-tick auto-charging. The battery HUD and overheat audio-visual feedback are implemented, see below

## Client display extension and ammo type HUD

The following fields live in `gunsmithlib_extension` of the client gun display JSON (alongside `descriptional_affixes`):

- `hide_heat_bar_overlay` (boolean, default `false`): hides the heat bar HUD; CGC 1.20.1 has no heat bar overlay, currently parsed and stored only
- `current_ammo_display_type` (`default` / `battery` / `counter`, default `default`): `default` shows the battery HUD for energy weapons and ammo count otherwise; `battery` forces the battery HUD for all guns; `counter` forces ammo count; invalid values fail resource loading
  - Upstream battery HUD textures are not bundled; the battery HUD is rendered as vanilla action bar text: `percent%` (red at `0%`, aqua at `100%`, white otherwise) + reserve ammo (`getBackupAmmoDisplay` for energy weapons, dark aqua) + the original fire mode brackets; for non-energy guns forced to `battery`, the percentage is (magazine + barrel + virtual reserve) / total magazine size
- `variant_name` (string, optional, supports localization keys) / `variant_icon` (resource location, must include `textures/` and `.png`): display name / icon in the ammo type wheel menu, read by the F08 variant wheel; see "Gun variant system" below
- `unlock_transparency` (boolean, default `false`): unlocks first-person translucent rendering, mapped to CGC `enable_transparency` (`entityTranslucent`); increases rendering cost
- `fire_control_hud_version` (integer, default `2`): fire control HUD version (`0` off, `1` `[+]`, `2` default); the fire control HUD visuals read this value, see "Fire control and homing" below

The ammo type HUD appends the current ammo type's localized `name_lang` to the gun HUD and draws a `×` + ammo `slot_texture_location` icon to the left of the action bar text; client options `hud_ammo_type_name_option` / `hud_ammo_type_icon_option` (`DISABLE` / `ENABLE` / `STYLED`, default `STYLED`) control the name and icon respectively, see [Client tooltip and placeholders](https://github.com/XColorful/CGC-Mixin-GunLib/wiki/Client-tooltip-and-placeholders#configuration):

- Name: `DISABLE` keeps CGC's original HUD; `ENABLE` keeps original `§` colors; `STYLED` strips formatting and uses unified `#D0D0D0`
- Icon: `DISABLE` hides it; `ENABLE` shows the texture as-is; `STYLED` multiplies it by `#D0D0D0` (degraded to a color tint; the upstream `gunsmithlib:ammo_type` shader is not used); the icon fades out together with the gun HUD text and is not drawn when there is no slot texture or it is `NULL_LOCATION`
- Display redirection: `GunDisplayRedirection.setRedirectionData(map)` maps a master gun ID to a list of variant gun IDs so variants reuse the master gun's model and animation state machine; the F08 variant system fills it from each set's `master` (default: first gun ID of the first variant in the first part) and syncs it with datapacks, and it is reapplied automatically after resource reload

## Gun variant system (`gun_ammo_variant_sets`)

```json
{
  "master": "example:rifle_base",
  "priority": "example:standard",
  "parts": [
    {
      "name": "ammo_type",
      "priority": "example:master",
      "variants": [
        "example:rifle_762",
        {"auto": "example:rifle_762_auto", "semi": "example:rifle_762_semi", "burst": "example:rifle_762_burst"}
      ]
    }
  ]
}
```

- Datapack path: `data/<namespace>/gunsmithlib/gun_ammo_variant_sets/<name>.json`; `parts` is an array of parts, each with `name` (required), `priority` (default empty) and `variants` (single entry or array); each variant is either a gun ID string (fire-mode invariant) or an `auto` / `semi` / `burst` → gun ID map (gun IDs must not repeat within one fire-mode variant); `master` selects the model and animation state machine (default: first gun ID of the first variant)
- Merging and sorting: when one gun appears in multiple sets, sets are ordered by set `priority`; same-named parts are ordered by part `priority`, merged and deduplicated; a resource-location-shaped `priority` sorts `tacz` < `std` < other (namespace) and `master` < `main` < other (path), otherwise `master` < `main` < `tacz` < `std` < other; duplicate priorities on the same weapon / part throw `GunVariantSetPriorityConflictException` (reported with the weapon in the log), and a malformed file logs an error and is skipped
- Runtime NBT: the current part is stored in `gunsmithlib:selected_part`; each part's saved variant index, stored ammo and fire mode live in `gunsmithlib:ammo_variant_storage`; switching parts saves the current state and restores ammo / selected variant when returning; switching variants / fire-mode variants interrupts reloading, unloads magazine and barrel ammo and refreshes modifier caches as needed; switching changes the gun data ID through CGC's gun location API while preserving other item NBT
- Controls: the "Switch Part / Ammo Type" key (`key.gunsmithlib.switch_part_or_ammo_type`, default `X`, rebindable) cycles to the next part on a short press and opens the variant wheel on a 0.5 s long press; ignored while reloading; the wheel prefers F20's `variant_name` (localization key) and `variant_icon`, falling back to the ammo name / item icon and querying available backpack ammo from the server (`0` shown in red, infinite shown as `∞`); the crosshair is hidden while the wheel is open
- Sync and rendering: after server reload, raw JSON and display redirection are synced on login / `/reload`; guns in the same set reuse the `master` model and animation state machine, and switching does not trigger CGC's put-away / draw reset; switching to a different ammo type clears client ammo and triggers a reload; nearby clients refresh the shooter's gun ID and modifier cache through server messages
- Scripting: the switch animation inputs `GUNSMITHLIB_INPUT_VARIANT_SWITCHED` (`gunsmithlib:variant_switched`) and `GUNSMITHLIB_INPUT_CURRENT_PART_SWITCHED` (`gunsmithlib:current_part_switched`) are triggered on the corresponding switches; while triggered, client animation scripts can read the previous state (`get_previous_gun_id` / `get_previous_ammo_amount` / `get_previous_total_ammo_amount` / `get_previous_has_bullet_in_barrel`); other cases still fall back to tracking gun ID changes on the same item stack
- Public API: `AmmoVariantSystem` exposes part / variant / fire-mode variant switching and `setGunLocation` (`ChangeGunLocationOption` supports `INTERRUPTS_RELOADING`, `UNLOAD_BULLETS` and `PRESERVE_DISPLAY_LOCATION` to keep the previous display location); `GunVariantRegistry` exposes the effective set by gun location (`getByGunLocation`) and the redirection map
- Not implemented: JEI variant group query (blocked by F30; CGC has no JEI compatibility yet); F22 tooltips have no dedicated variant interface, so `variant_name` is not additionally shown in tooltips

## Overheat audio-visual feedback (`enable_overheat_feedback`)

```json
"gunsmithlib_extension": {
  "enable_overheat_feedback": true
}
```

- Location: gun data only; boolean, default `false`
- When `true`, while the weapon is overheat-locked:
  - the client spawns `minecraft:poof` smoke near the muzzle every 2 ticks
  - the server plays `minecraft:entity.generic.extinguish_fire` at the moment the overheat lock changes from unlocked to locked (volume `1`, pitch `0.8`)
- Only hooked into CGC's firing overheat path; scripts / direct overheat lock changes do not play the sound (F24 not implemented)

## Behavior fixes and optional configs

The following options control behavior fixes migrated from GunsmithLib; all are enabled by default unless noted. See the Gun attributes section for `use_attack_damage` and the Damage source control section for `remove_explosion_iframe`.

COMMON options in `config/cgcmgunlib-common.toml`:

| Option | Default | Description |
| --- | --- | --- |
| `alt_ap_formula` | `true` | Gun armor piercing deals a single hit: before damage, the target's armor and toughness are temporarily reduced by the armor-piercing ratio (`MULTIPLY_TOTAL = -ratio`) and full damage is applied once instead of the two normal / armor-piercing hits. When enabled, hits use the `master_type` damage source from `damage_source_control` and ignore `master_type_ap`; disable to restore CGC's two-hit behavior |
| `enable_special_hurt` | `true` | Mobs in the entity type tag `gunsmithlib:use_special_hurt` take CGC bullet / melee / explosion damage through `super.hurt` / `actuallyHurt` / `setHealth`, bypassing overrides on the mob class. On exception a warning is logged and the normal hurt call is used as fallback, and the entity type is excluded afterwards. Provide the tag via datapack `data/gunsmithlib/tags/entity_types/use_special_hurt.json` |
| `enable_remove_interception` | `true` | On the server, cancels `KILLED` / `DISCARDED` removal requests for flying CGC gun projectiles when the call stack contains suspicious `Enemy` / `Goal` / `Behavior` classes; vanilla, Forge, CGC, allowlisted mod classes and CGC's own cleanup are unaffected |
| `interact_key_inferencing` | `true` | When CGC's interact key falls through explicit lists / tags to the default false result, infers interactability from whether block `use`, entity `interact` or `Mob.mobInteract` is overridden (stairs delegate to their model block). Explicit blacklists and blacklist tags still take priority |
| `improve_tracer_rotation_stability` | `true` | Drops server position correction packets for locally simulated CGC gun projectiles (teleport packets; also movement packets unless `taczexpands` / TaCZ Arcana is installed), preventing randomly tilted tracers and grenade particles falling faster than the actual trajectory. If another mod moves projectiles server-side mid-flight, clients may not receive that correction |

CLIENT options in `config/cgcmgunlib-client.toml`:

| Option | Default | Description |
| --- | --- | --- |
| `improve_tracer_start_position_when_aiming` | `true` | Corrects the first-person tracer start using the rangefinder result cached when the projectile is created; when aiming with a scope, the tracer starts below the scope instead of at the scope center. Disable to restore the original CGC behavior |

Always-on client behavior:

- While aiming, if the main-hand item is on vanilla item cooldown, aiming is cancelled and prevented until the cooldown ends (no config option)

## Particles and bullet trails (`hit_particles` / `shoot_particles` / `bullet_trails`)

```json5
"gunsmithlib_extension": {
  "hit_particles": [
    {
      "particle_id": "minecraft:crit",
      "dx": 0.1, "dy": 0.1, "dz": 0.1, "speed": 0.1, "count": 8,
      "explosive_particle_alternate": false,
      "is_adaptive_block_particle": false,
      "is_aaa_particle": false
    }
  ],
  "shoot_particles": [
    {
      "particle_id": "gunsmithlib:shoot_smoke",
      "is_aaa_particle": true,
      "aaa_particle_data": { "scale": 1.0, "parameters": [0, 0, 0, 0], "triggers": [] }
    }
  ],
  "bullet_trails": [
    {
      "particle_id": "gunsmithlib:tracer",
      "is_aaa_particle": true,
      "aaa_particle_data": { "scale": 1.5 }
    }
  ],
  "hide_vanilla_bullet_trails": true
}
```

- Shared entry fields: `particle_id` (default `minecraft:explosion`; vanilla particles accept metadata syntax such as `minecraft:item minecraft:apple`; AAA particles use a resource location), `dx` / `dy` / `dz` / `speed` (default `0`), `count` (default `0`), `explosive_particle_alternate` (explosion replacement / long render distance), `is_adaptive_block_particle` (tri-state), `is_aaa_particle` (tri-state), `aaa_particle_data` (`scale` default `1`, `parameters` Effekseer dynamic input array, usually 4 values, `triggers` integer trigger array)
- `hit_particles`: gun data takes priority and falls back to the ammo index; spawned server-side offset along the hit normal (vanilla particles offset by `0.25`; AAA particles offset by `0.125` opposite to velocity). `explosive_particle_alternate: true` applies only to explosion hits, scales AAA particles by the runtime / base explosion radius ratio and hides the vanilla explosion particle while keeping sound, knockback and block updates; skipped when F13 safety distance blocks the explosion. `is_adaptive_block_particle`: `true` uses the hit block's particle on block hits (skipped on entity hits), `false` skips block hits, omitted plays the configured `particle_id`
- `shoot_particles`: only entries with `is_aaa_particle: true` are used (must be explicit); on the client they are spawned on the gun fire event at the first-person muzzle offset or the fixed third-person offset using the view direction and `aaa_particle_data`
- `is_aaa_particle`: `true` entries run only when AAA Particles is installed and are ignored otherwise; `false` entries are vanilla fallbacks skipped when AAA Particles is installed; omitted entries play as vanilla particles regardless of AAA installation
- `bullet_trails`: AAA-only; entries must set `is_aaa_particle: true` or are ignored. The client reads and caches the config when a projectile joins the client level, then binds AAA particles to the entity on the next client tick via `bindParticleZP`. When AAA Particles is absent the config is ignored and CGC's vanilla tracer is kept
- `hide_vanilla_bullet_trails`: default `true`; effective only when the gun / ammo extension configures `bullet_trails` and AAA Particles is installed, hiding CGC's built-in `GunProjectileRenderer` tracer. Set `false` to show AAA trails and the vanilla tracer together
- AAA Particles is optional: detection uses the `aaa_particles` mod id and calls `AAALevel` / `ParticleEmitterInfo` reflectively (based on the AAA Particles 2.2.3 API). When absent or the API does not match, AAA entries are silently skipped while vanilla particles and hide logic keep working independently. Invalid `aaa_particle_data` types fail resource loading with the offending path reported

## Gunsmith API

- `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo`: query CGC index instances from item stacks
- `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId`: create item stacks for data lookup only
- `Gunsmith.magicReload`: instant reload following CGC ammo feed semantics (magazine feed only, supports `MagicReloadOptions.ALLOW_OVERFLOW`)
- `Gunsmith.getProximityMuzzlePos` / `hasScope`: approximate muzzle position and scope detection
- `GunsmithLibExtensions.get` reads extension data from CGC data objects

## Scripting API

- Sandbox: CGC non-strict Lua sandboxes (logic scripts and client animation scripts) receive `GUNSMITHLIB_INSTALLED`, `GUNSMITHLIB_MAJOR_VERSION` / `MINOR` / `PATCH`, `GUNSMITHLIB_INPUT_*` constants, and `gunsmithlib_register_callback(name, fn)` / `gunsmithlib_unregister_callback(name)` / `gunsmithlib_get_callback(name)`
- Standard library `gunsmithlib`: `new_identifier` / `new_resource_location`, `new_color`, `int_color_from_rgb`, `uuid_from_string` / `uuid_to_string`, `new_vector3` / `new_vector3d`, `new_style_builder`
- v1 extension (`api` is CGC `GunScriptApi` or the client animation context): `gunsmith_getGunId` / `gunsmith_getCooldownPercent` / `gunsmith_getCooldownSeconds` / `gunsmith_getEstimatedRange([pierce])` / `gunsmith_asyncRunDelayed(fn, ticks, ...)` / `gunsmith_asyncRunCycled(fn, period, count, ...)`; logic scripts also expose `gunsmith_playOverheatSound` / `gunsmith_triggerAnimationStateTransition` / `gunsmith_addEffect` / `gunsmith_addEffectTo` / `gunsmith_spawnParticle` and read-only energy V2 methods
- v2 extension: `api:gunsmithlib_extension()`. Shared methods: `ternary_op`, `get_gun_id`, `get_cooldown_seconds` / `get_cooldown_percent`, `get_estimated_range`, `async_run_delayed` / `async_run_cycled`, `shooter_states()` / `entity_states([entity])`, `server_shoot_states()` / `client_shoot_states()`, `get_entity_by_uid` / `get_entity_by_uuid` / `get_entity_state_by_*`, `target_searcher()` / `search([range, angle])`, `synced_data()`, `bullet_entity([entity])` / `control_panel()`, `ammo_hit_entity_event([event])`, `potion_effect_instance`, `light_getter()`, `battery()`, `rangefinder()`, `vanilla_cooldown()`, `better_async()`; logic scripts add `get_root_gun_id` / `get_root_gun_api`, `unload_all_ammo` / `unload_all_attachments` / `discard_weapon`, `get_shooter_position` / `get_muzzle_position` / `get_front_vector`, `play_overheat_sound` / `trigger_animation_state_transition` / `add_potion_effect[_to]` / `spawn_particle`, energy read/write plus `privileged_*` variants; client animation adds `translate(langKey, ...)`, `logic_script_params()`, `client_shoot_states()`
- State objects: `EntityStates` (position / rotation / bounding box / velocity / pose / environment and 5 light kinds), `ShooterStates` (head / body rotation, attributes / potions / health and armor / movement input, CGC synced bolting / reload / aiming / cooldowns), `ServerShootStates` (`shoot_needs_ammo` / `shoot_consumes_ammo`), `ClientShootStates` (`get_scope_type`: `SCOPE_TYPE_IRON_ZOOM` / `SIGHT` / `SCOPE`), `BulletEntityAPI` (`control_panel()` with `create_fragments` / `explode` / `discard`, and `get_context_position()`), `SyncedData` (item NBT `gunsmithlib:synced_ints` / `synced_doubles` / `synced_strings`, writable server-side and read-only client-side), `AABB`, `AmmoHitEntityEventLua`, `PotionEffectInstanceView`, `TargetSearcherExtension.Result`
- Events: `BulletCreateEvent`, `AmmoHitEntityEvent` (writable `baseDamage` / `headshotMultiplier` / `isHeadshot`, written back to the CGC hit context), `AmmoHitAnythingEvent` (cancelable Pre / Post), `AmmoSelfExplodeEvent` (cancelable Pre / Post), `GunReloadFeedEvent` (cancelable Pre / Post); Lua callback names: `gunsmithlib_on_bullet_create`, `gunsmithlib_on_ammo_hit_anything_pre` / `_post`, `gunsmithlib_on_ammo_hit_entity_pre` / `_post`, `gunsmithlib_on_ammo_self_explode_pre` / `_post`, `gunsmithlib_on_gun_reload_feed_pre` / `_post`, plus gun script table hooks `gunsmithlib_on_draw(api)` / `gunsmithlib_on_put_away(api)`
- Property modification: explosive and dynamic energy V2 properties call the gun script `update_modifier_cache(api, property, value)` (fallback `modify_property`); failures / `nil` fall back to the original value; explosive property ids carry the `gunsmithlib_` prefix
- Ammo / attachment scripts: gun / ammo / attachment data can configure `script` and `script_param` in `gunsmithlib_extension`; scripts live under `data/<ns>/scripts/*.lua` and are lazily baked through `ScriptBakery`; ammo property modification calls `gunsmithlib_ammo_modify_property` (generic `gunsmithlib_ammo_<method>`), and pre-hit / finish / kill call `gunsmithlib_ammo_pre_hit_entity` / `gunsmithlib_ammo_post_hit_entity` with `AmmoScriptingAPI` (`ammo_id()` / `ammo_index()` / `script_params()` / `get_ammo_info()` / shooter states, etc.) and a writable `AmmoHitEntityEventLua`; attachments run in fixed order MAGAZINE (EXTENDED_MAG) → MUZZLE → LASER → GRIP → SCOPE → STOCK → modded slots, calling `gunsmithlib_attachment_modify_property` (fallback `gunsmithlib_modify_attachment_property`) to chain-modify gun properties; `AttachmentScriptingAPI` provides `attachment_type()` / `attachment_id()` / `attachment_index()` / `attachment_stack()` / `script_params()` / `get_attachment_info()` / `synced_data()` (writable server-side, read-only client-side) / `damage_attachment(amount)` (F04 durability); attachment own properties are modified via `gunsmithlib_modify_attachment_property`; ammo / attachment properties are wired into CGC modifier cache and runtime scalars, while complex modifiers (damage calculation, explosion, recoil, melee, muzzle, magazine category) are not wired
- Client animation / HUD: besides v1 / v2 extensions, `context:gunsmithlib_extension()` exposes `has_previous_gun_id()` / `get_previous_gun_id()` / `get_previous_ammo_amount()` / `get_previous_has_bullet_in_barrel()` / `get_previous_total_ammo_amount()` (written by the F08 variant / part switch before triggering the switch animation; other cases still fall back to tracking same-ItemStack gun id changes), `logic_script_params()`, `translate(langKey, ...)`, `get_camera_fov()` / `get_camera_v_fov()` / `get_camera_h_fov()`, `gui_graphics()`, `gui_graphics_in_world(world_pos[, scale[, distance_scaled]])`, `world_pos_to_screen_pos(world_pos)`; `GuiGraphicsAPI` provides pose / text style stacks, transforms, scissor, shapes, gradients, text, item rendering and texture blit / nine-slice / repeating, `InWorldGuiGraphics` anchors HUD to world coordinates with distance / FOV scaling, `TextStyleBuilder` builds `Style`, and non-animatable contexts reject animation methods through `InanimatableContext` / `AnimStateContextInanimatableMixin`; animation scripts may implement `gunsmithlib_render_hud(context, gui)` (after vanilla HUD) and `gunsmithlib_render_hud_before_hand(context, gui)` (after world render, before hand render, with depth test disabled during and projection / model-view / depth state restored afterwards), triggering only when the main hand holds a scripted gun; animation scripts can override `gunsmithlib_displayed_ammo_amount` (HUD / Tooltip displayed ammo), `gunsmithlib_durability_bar_length` (0–1) and `gunsmithlib_durability_bar_color` (`java.awt.Color`, wired into F04 durability bar) via `gunsmithlib_modify_display_property(context, id, original)`, and display scripts run client-side only
- Limits (1.20.1 / current CGC structure): `RicochetEvent` is not implemented (depends on F15); `GUNSMITHLIB_INPUT_*` constants are exported, shield inputs are sent by the F11 path as needed, variant / part switching is triggered by F08 (`gunsmithlib:variant_switched` / `gunsmithlib:current_part_switched` and `previous_*`), while legacy charging triggers still depend on the legacy charging system; `gunsmithlib_on_draw` / `on_put_away` only call gun script table functions; self-explode events cover every CGC `_TempExplode#explode` path, and canceling `GunReloadFeedEvent.Pre` cancels the whole `_defaultReloadFeed`; `get_root_gun_*` falls back to the current gun; `damage_weapon` / `damage_attachment` are server-side and require a shooter, returning `0` without a durability context; client `previous_*` is written by the F08 switch flow while the switch animation is triggered, and otherwise still falls back to same-ItemStack gun id change tracking; F26 complex modifiers and attachment max-durability scripting (`max_durability_modifiable`) are not wired; F27 HUD hook timing, world projection, FOV capture and display-property durability bar caching are not runtime-verified
