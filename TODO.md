# TODO

CGC Mixin GunLib（上游基线：GunsmithLib 7.3.0，上游仓库 [ChloePrime/GunsmithLib](https://github.com/ChloePrime/GunsmithLib)，`master` 分支提交 `42a8a5e`，Minecraft 1.20.1 / Forge 47.3.19，依赖 TaCZ 1.2.0 hotfix 系列）功能统计与 CGC 接入评估。

状态说明：

- **⚠️ 待办**：尚未在 CGC Mixin GunLib 实现；CGC 侧具备对应结构，可通过 CGC 公开 API/事件或 Mixin CGC 内部实现接入。简述末尾标注“部分可接入”者，表示仅部分环节可直接接入，其余需按 CGC 自身结构另做处理。
- **✅ 已完成**：已在本仓库实现。
- **✅ CGC 已内置**：CGC 本体已提供等价功能，无需迁移。
- **❌ 阻塞**：不能直接接到 CGC，已在文档中留下说明，暂不研究适配方式。
- **❌ 不适用**：不属于 CGC 迁移范围（仅服务于 TaCZ 原版实现、依赖其内部类/网络协议，或上游已弃用/移除）。

每个功能的详细说明、源码位置与接入判断见 `docs/todo/` 下对应文档。

## 基础与数据扩展

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F01 | [数据扩展与 Gunsmith API](docs/todo/F01-data-extension-api.md) | ✅ 已完成 | `gunsmithlib_extension` 数据挂载与同步、统一扩展容器、`Gunsmith` 物品信息查询 / 物品构造 / 即时装填 / 枪口近似位置 API |
| F02 | [枪械属性系统与属性修饰器](docs/todo/F02-attributes.md) | ✅ 已完成（部分延后） | 注册 11 个 `gunsmithlib:*` 属性（含火控）、`attribute_modifiers` 解析与枪械 + 配件合并、伤害 / 爆头 / 穿甲 / 子弹速度 / 射速 / 弹容量 / 换弹 / 后坐力联动、`use_attack_damage` 与配件属性 Tooltip；枪械 Tooltip 数值修正与配件 NBT 覆盖延后，详见 [分支记录](docs/branches/feat/attributes-and-crossfire.md) |
| F03 | [从创造标签页隐藏](docs/todo/F03-hide-from-creative-tab.md) | ✅ CGC 已内置 | 枪械数据配置 `hidden` 后不出现在创造标签页；CGC 以 index `hide_in_game` 实现 |

## 玩法系统

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F04 | [耐久度系统](docs/todo/F04-durability-system.md) | ✅ 已完成（部分延后） | 解析 `durability` 配置，枪械 / 配件接入原版耐久体系（可损坏、自定义耐久条颜色、修理材料、附魔 / 铁砧），射击 / 开火按 `damage_cases` 扣减枪械与已安装配件耐久，耗尽时保持 / 破坏 / 变换；`max_durability_modifiable` 脚本修改（F27）与 JEI 铁砧配方（F30）未实现，详见 [分支记录](docs/branches/feat/durability-and-gun-shield.md) |
| F05 | [伤害来源控制](docs/todo/F05-damage-source-control.md) | ✅ 已完成 | 解析 `damage_source_control`，命中 / 爆炸替换伤害类型并注入 / 屏蔽伤害类型标签，创造目标跳过无敌贯穿注入，接入 `remove_explosion_iframe`（默认 `true`），详见 [分支记录](docs/branches/feat/damage-sources-and-hit-effects.md) |
| F06 | [药水效果与 3D 药水云](docs/todo/F06-potion-effects-area-cloud.md) | ✅ 已完成 | 解析并汇总枪械 / 配件 / 弹药 `potion_effects`，命中按概率 / 等级施加（`force` 绕过抗性 / 免疫），爆炸生成可配置持续时间 / 收缩比例的 `gunsmithlib:area_effect_cloud_3d` 球形药水云，详见 [分支记录](docs/branches/feat/damage-sources-and-hit-effects.md) |
| F07 | [Crossfire 状态效果](docs/todo/F07-effect-crossfire.md) | ✅ 已完成 | 注册 `gunsmithlib:crossfire` 状态效果与 `crossfire_buff_power` 配置，按等级乘算 `gunsmithlib:bullet_damage`，详见 [分支记录](docs/branches/feat/attributes-and-crossfire.md) |
| F08 | [多弹种 / 枪械变体系统](docs/todo/F08-gun-ammo-variants.md) | ✅ 已完成（部分延后） | 解析 `gun_ammo_variant_sets` 数据包并复刻优先级排序 / 合并 / `GunVariantSetPriorityConflictException`；NBT 保存 `gunsmithlib:selected_part` 与 `gunsmithlib:ammo_variant_storage`，实现部位 / 变体 / 开火模式切换、换弹打断、卸弹、修饰器缓存刷新；服务端重载与数据包同步（消息 `1107`–`1114`）、F20 `variant_name` / `variant_icon` 与显示 redirection、切换渲染连续性、默认 `X` 按键与长按轮盘、脚本切换输入与 `previous_*`；JEI 变体查询（F30 阻塞）未实现，F22 无专用变体 Tooltip 接口；未运行时验证，详见 [分支记录](docs/branches/feat/gun-ammo-variants.md) |
| F09 | [能量武器 V1（旧版 battery）](docs/todo/F09-energy-weapon-v1.md) | ✅ 已完成（部分延后） | 解析枪械 `battery`，能量按弹药数 + `gunsmithlib:energy_stored` 换算并通过 forge-compat 挂接 Forge Energy 能力；`charge_power` 限制单次充能，过热锁保持 / 换弹取消与过热转移备弹 / 备弹回填弹匣；电池 HUD 与过热视听反馈已由 F20 / F21 接入，充能触发脚本未接入，详见 [分支记录](docs/branches/feat/energy-weapon-battery.md) |
| F10 | [能量武器 V2（battery_v2）](docs/todo/F10-energy-weapon-v2.md) | ✅ 已完成（部分延后） | 解析枪械 `battery_v2`，long 能量存于 `gunsmithlib:energy_v2_stored`，提供 `GunEnergyStorage` / Forge Energy 能力包装（int 饱和）、动态容量 / 速率属性钩子、`gunsmithlib:magic_laser` 实体与线段渲染、`LaserManager` / `EnergyWeaponVisuals` 接口；存在 `battery_v2` 时禁用 V1，电池 HUD 已由 F20 / F21 接入（action bar 百分比文本），开火扣能量与脚本（F25）未实现，激光渲染为无贴图线段且不自动触发，详见 [分支记录](docs/branches/feat/energy-weapon-battery.md) |
| F11 | [枪盾](docs/todo/F11-gun-shield.md) | ✅ 已完成（部分延后） | 解析 `shield` 配置，按枪械与已安装配件最大角度与状态格挡原版 / 子弹伤害，触发格挡音效与枪械动画，兼容 `isBlocking` / `isDamageSourceBlocked`、击退与斧头破盾（`undisableable_by_axes`）；`custom` 脚本条件（F24/F25）未实现，详见 [分支记录](docs/branches/feat/durability-and-gun-shield.md) |
| F12 | [火控与制导](docs/todo/F12-fire-control-homing.md) | ✅ 已完成（部分延后） | 解析枪械 `fire_control`（锁定角 / 距离覆盖 / 制导扭矩）并兼容旧 TaCZ 键；`TargetSearcher` 目标搜索结合有效射程与 F02 `aim_lock_*` 属性；无 `torque` 高速弹直射并持续修正、有 `torque` 低速弹每 tick 限角追踪并把 `GUN_PROJECTILE` 更新间隔缩短到 2 tick；S2C 锁定目标包 `1106`、HUD v1/v2（敌我着色 / 程序化准星，无贴图资产）与方块落点预测（客户端配置 `official_fire_control_on_blocks` / `..._calibration_passes`）；F25 脚本目标搜索 API 留待后续，Mixin 注入与表现未运行时验证，详见 [分支记录](docs/branches/feat/fire-control-homing.md) |
| F13 | [爆炸弹药扩展](docs/todo/F13-explosive-extensions.md) | ✅ 已完成（部分延后） | 解析枪械 `gun_explosive`，实现空爆挡位 / 随机误差、近炸引信、破片、保护掉落物、安全距离、空爆 HUD 与 Shift 切换挡位、弹道计算机装表；脚本属性修改（F25）仅留 `GunExplosiveProperties` 接口，破片不携带射手修饰缓存且不触发脚本，详见 [分支记录](docs/branches/feat/explosive-and-rangefinder.md) |
| F14 | [测距仪与弹道计算机](docs/todo/F14-rangefinder-ballistic-computer.md) | ✅ 已完成（部分延后） | `Rangefinder.clip` / `RangefinderAPI` / `RangefinderSupport`、`gunsmithlib:rangefinder_marker` 同步与线段渲染、弹道计算机中键测距与反馈音效、F23 占位符贯通；无 TaCZ 火控 HUD（`MixinRangefinderManager` 以 `RangefinderClientState` 缓存替代），曳光起点修正已由 F31 接入，详见 [分支记录](docs/branches/feat/explosive-and-rangefinder.md) |
| F15 | [跳弹系统](docs/todo/F15-ricochet.md) | ✅ 已完成 | 按入射角与方块弹性反弹子弹并控制反弹次数 / 重力，提供 `RicochetEvent` 与 CGC 同步 |
| F16 | [射线检测控制](docs/todo/F16-raytrace-control.md) | ✅ 已完成 | 按枪械 / 弹药扩展数据配置忽略 / 阻挡方块（标签或方块 ID），未匹配时回退 CGC 全局穿透规则 |
| F17 | [命中 / 开火粒子与 AAA Particles 兼容](docs/todo/F17-hit-shoot-particles.md) | ✅ 已完成（部分限制） | 解析枪械 / 弹药 `hit_particles` / `shoot_particles`，命中方块 / 实体与自爆生成原版 / AAA 粒子（含自适应方块粒子、爆炸替换缩放与 F13 安全距离跳过），替换原版爆炸包隐藏爆炸粒子，客户端开火生成第一 / 第三人称 AAA 粒子；AAA Particles 为反射可选兼容，未安装时原版逻辑独立工作，详见 [分支记录](docs/branches/feat/particles-and-bullet-trails.md) |
| F18 | [弹道轨迹（AAA 粒子）](docs/todo/F18-bullet-trails.md) | ✅ 已完成（部分限制） | 解析 `bullet_trails` 与 `hide_vanilla_bullet_trails`（默认 `true`），客户端枪射物加入世界时缓存配置并在下一客户端 tick 绑定 AAA 粒子，安装 AAA 且配置轨迹时跳过 CGC 原版曳光；AAA 未安装时保留原版曳光，详见 [分支记录](docs/branches/feat/particles-and-bullet-trails.md) |
| F19 | [屏幕震动](docs/todo/F19-screen-shake.md) | ✅ 已完成 | 开火 / 命中 / 命中环境 / 爆炸触发的弹簧阻尼镜头震动参数与网络同步 |

## 客户端界面与显示

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F20 | [客户端显示扩展](docs/todo/F20-client-display-extension.md) | ✅ 已完成（部分延后） | 解析并暴露 `hide_heat_bar_overlay` / `current_ammo_display_type` / `variant_name` / `variant_icon` / `unlock_transparency` / `fire_control_hud_version`；电池 HUD 降级为 action bar 百分比文本，`unlock_transparency` 映射 CGC `enable_transparency`，提供显示 redirection 覆盖 API；`hide_heat_bar_overlay` 仅解析保存（CGC 无热量条），`fire_control_hud_version` 已由 F12 HUD 读取，`variant_name` / `variant_icon` 已由 F08 变体轮盘读取，详见 [分支记录](docs/branches/feat/client-display-and-ammo-hud.md) |
| F21 | [弹药类型 HUD 与过热视听反馈](docs/todo/F21-ammo-type-hud-overheat-feedback.md) | ✅ 已完成（部分降级） | 客户端配置 `hud_ammo_type_name_option` / `hud_ammo_type_icon_option`（`DISABLE` / `ENABLE` / `STYLED`，默认 `STYLED`）；枪械 HUD 追加弹药类型名称并在 action bar 左侧绘制 `×` + 槽位图标（`STYLED` 图标降级为颜色 tint，未新增着色器）；`enable_overheat_feedback` 开启后过热锁定期间客户端每 2 tick `POOF` 烟雾、服务端锁定瞬间播放 `FIRE_EXTINGUISH`，详见 [分支记录](docs/branches/feat/client-display-and-ammo-hud.md) |
| F22 | [客户端 Tooltip 扩展](docs/todo/F22-client-tooltip-extension.md) | ✅ 已完成 | Shift 展开枪械 Tooltip、Tooltip 事件 API、弹药 Tooltip 换行修复与描述性词缀（内置词缀按 CGC 数据判断）；属性数值修正待 F02 / 脚本显示属性，详见 [分支记录](docs/branches/feat/client-tooltip-and-placeholders.md) |
| F23 | [PAPI / Textshow 占位符](docs/todo/F23-papi-placeholders.md) | ✅ 已完成 | 14 个占位符（`gunsmithlib:<name>` 与裸键）与客户端瞄准目标缓存、`papi_rangefinding_distance` 配置；`airburst_distance` 为只读实现，无 Textshow 原生入口，详见 [分支记录](docs/branches/feat/client-tooltip-and-placeholders.md) |

## 脚本系统

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F24 | [逻辑脚本扩展 API（v1）](docs/todo/F24-scripting-v1.md) | ✅ 已完成（部分限制） | 向 CGC 非严格 Lua 沙箱注入 `GUNSMITHLIB_*` 常量与回调入口；`GunScriptApi` / `GunAnimStateContext` 混入 v1 共享与逻辑机扩展（冷却、测距、异步、音效 / 动画、药水、粒子、能量只读）；新增 `BulletCreateEvent`、`AmmoHitEntityEvent`、`AmmoHitAnythingEvent`、`AmmoSelfExplodeEvent`、`GunReloadFeedEvent` 与 `gunsmithlib_on_draw` / `on_put_away` 钩子；`RicochetEvent` 依赖 F15 未实现，详见 [分支记录](docs/branches/feat/scripting-v1-v2.md) |
| F25 | [脚本 API v2 与 gunsmithlib 标准库](docs/todo/F25-scripting-v2-stdlib.md) | ✅ 已完成（部分限制） | 注入 `gunsmithlib` 标准库；`gunsmithlib_extension()` 提供状态 / 实体 / 目标搜索 / 同步数据 / 光照 / 电池 / 子弹 `control_panel()` / 冷却 / 异步 / 测距 API、能量读写、`translate` 与客户端 `logic_script_params`；爆炸与能量属性脚本修改回调；补充弹药 / 配件基础容器（F26 补齐），客户端 `previous_*` 与 `damage_weapon` 等受限项见 [分支记录](docs/branches/feat/scripting-v1-v2.md) |
| F26 | [弹药与配件逻辑脚本](docs/todo/F26-ammo-attachment-scripting.md) | ✅ 已完成（未运行时验证） | 解析枪械 / 弹药 / 配件 `script` 与 `script_param` 并烘焙；弹药属性修改与命中前 / 后 / 击杀脚本；配件按固定顺序链式修改枪械属性与配件自身属性；接入 CGC 修饰器缓存、`evalByScript` 与 F04 耐久（部分复杂修饰器未接入，详见 [分支记录](docs/branches/feat/ammo-attachment-and-client-scripting.md)） |
| F27 | [客户端动画脚本与 HUD 绘制 API](docs/todo/F27-client-scripting-hud.md) | ✅ 已完成（未运行时验证，细节见分支记录） | 动画脚本扩展（`previous_*`、`gui_graphics`、`gui_graphics_in_world`、世界投影、FOV 查询、`translate`）；HUD 前后两个绘制钩子；`GuiGraphicsAPI` / `InWorldGuiGraphics` / `TextStyleBuilder` / `InanimatableContext`；显示属性修改接入 HUD / Tooltip / F04 耐久条（F08 变体切换已接入，`max_durability_modifiable` 未接入，详见 [分支记录](docs/branches/feat/ammo-attachment-and-client-scripting.md)） |

## 内容与兼容

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F28 | [内容注册（存储方块 / 音符盒 / 粒子回退）](docs/todo/F28-content-registration.md) | ✅ 已完成 | 枪钢块 / 巨型弹药块、音符盒乐器与粒子纹理回退物品 |
| F29 | [数据驱动配方与战利品函数](docs/todo/F29-recipes-loot-functions.md) | ✅ 已完成 | `smithing_transform_tacz_content_id` 配方与枪械 / 配件 / 弹药战利品函数（部分可接入） |
| F30 | [JEI 兼容](docs/todo/F30-jei-compat.md) | ❌ 阻塞 | 耐久修理铁砧配方与弹种组查询界面；CGC 尚未提供 JEI 兼容 |

## 修复与可选配置

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F31 | [行为修复与可选配置](docs/todo/F31-behavior-fixes-config.md) | ✅ 已完成（部分限制） | `alt_ap_formula` 单次护甲削减伤害（`armorIgnorePercent == 1` 兼容）、`enable_special_hurt` 标签 `gunsmithlib:use_special_hurt` 的 Mob `super` 受伤（覆盖子弹 / 近战 / 爆炸）、`enable_remove_interception` 可疑行为栈拦截删除、`interact_key_inferencing` 交互键推断、`improve_tracer_rotation_stability` 丢弃枪射物位置修正包、`improve_tracer_start_position_when_aiming`（F14 测距缓存 + 开镜起点下移）、`CantAimWhenGunItemIsInCooldown` 冷却禁瞄；`remove_explosion_iframe` / `use_attack_damage` 沿用 F05 / F02；详见 [分支记录](docs/branches/feat/behavior-fixes-config.md) |
| F32 | [1.20.1 弹丸生成事件 / 归属修复](docs/todo/F32-fix-projectile-join-world-owner.md) | ❌ 不适用 | TaCZ 1.20.1 生成包与子弹创建事件 / owner 修复；CGC 弹丸同步与事件体系不同 |
