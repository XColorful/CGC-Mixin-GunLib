# fix/mixin-config-audit

- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/17（已合并）

- 范围：GunLib Mixin 放置与 Mixin 配置审计修复；`TODO.md` 只读核对
- 基线：`core1.20.1`（提交 `2c78f5bb254399027310abd51ec5c6570f32b1de`）
- CGC 参照：`Custom-Gun-Continued` `core1.20.1`（提交 `f0991ebbb`）与 Mesh 修复分支 `fix/mixin-config-audit`（提交 `8f5e76c`）
- 运行时验证：**未执行**（仅执行离线编译与 reobf jar 内容校验）；`TESTING.md` 手动测试项仍未执行
- 新增 AI 标记：0（仅迁移既有 Mixin 的 package 声明与配置，原 `@PureAiGenerated` / `@NeedHumanReview` 全部保留）

## 对照的 CGC / Mesh 结构

- CGC 通用 Mixin：`core/src/main/java/.../core/mixin`、`.../client/mixin`，配置 `core/src/main/resources/customgun.mixins.json`、`customgunclient.mixins.json`。
- CGC Forge Mixin：`forge-compat/src/main/java/.../forge/mixin`、`.../forgeclient/mixin`，配置 `forge-compat/src/main/resources/customgunforge.mixins.json`、`customgunforgeclient.mixins.json`。
- `gradle.properties` 用 `mixin_config_file` 与 `mixin_config_file_forge` 区分两组配置；`forge-compat/build.gradle` 的 jar manifest `MixinConfigs` 拼接两组配置；refmap 由 forge-compat 的 Mixin AP 统一生成。
- Mesh 修复分支将 9 个 Forge 无关的客户端 Mixin 移入 core 包，并把 core 侧客户端配置指向 core 包（`cgcmmeshclient.mixins.json`），同时在 `forge-compat/src/main/resources` 补齐空/有效 forge、forgeclient 配置。

## TODO.md 只读核对

- `TODO.md` 中 F01–F29、F31 均为完成状态（部分含已记录的限制/延后项），F30 为「阻塞」，F32 为「不适用」；未发现遗漏的可立即实施项，本次未扩展功能范围。
- 发现的小陈旧（仅记录，未改写历史功能说明）：
  - `docs/todo/Fxx-*.md` 多份「当前状态」仍保留上游基线句式「CGC Mixin GunLib 尚未实现」（仅 F28 / F15 等个别文档补充了本仓库实现说明），与 `TODO.md` 完成状态不一致。
  - `TODO.md` F24 简述仍写「`RicochetEvent` 依赖 F15 未实现」；F15 已完成，`RicochetEvent` 已实现并由 `RicochetSystem` 发布，但脚本桥 `ScriptEventBridge` 未接入该事件，措辞已过时。
  - `TESTING.md` 顶部「分支记录见」链接未覆盖 6 份已有分支记录（`ammo-attachment-and-client-scripting`、`client-display-and-ammo-hud`、`damage-sources-and-hit-effects`、`energy-weapon-battery`、`gun-ammo-variants`、`scripting-v1-v2`）。
  - `docs/todo/F28-content-registration.md` 与 `docs/branches/feat/content-and-compat.md` 描述 `NoteBlockMixin` 位于 `forge-compat`；`docs/branches/feat/damage-sources-and-hit-effects.md` 仍引用旧配置路径 `core/src/main/resources/cgcmgunlib.forge.mixins.json`（历史分支记录，本次未改写）。

## Mixin 审计结论与发现的问题

审计前共 76 个 `@Mixin` 类：

- `dev.xcolorful.cgcmixin.gunlib.core.mixin`：49 个（通用）
- `dev.xcolorful.cgcmixin.gunlib.client.mixin`：25 个（客户端）
- `dev.xcolorful.cgcmixin.gunlib.forge.mixin`：2 个（`LivingEntityForceEffectMixin`、`NoteBlockMixin`）

正常项：

- 所有 Mixin 的 package 声明与实际源码目录、模块一致；配置条目与实际类一一对应，无遗漏、无未登记、无重复。
- `cgcmgunlib.mixins.json`（`mixins` 49 条）与 `cgcmgunlibclient.mixins.json`（`client` 25 条）的 `minVersion: 0.8`、`compatibilityLevel: JAVA_17`、`refmap: cgcmgunlib.refmap.json`、`injectors.defaultRequire: 1` 齐全；core 通用 Mixin 未 import 客户端类，通用 / 客户端分类正确。
- `LivingEntityForceEffectMixin` 明确 import `net.minecraftforge.common.MinecraftForge` 与 `net.minecraftforge.event.entity.living.MobEffectEvent`，发布 Forge 事件，位于 forge 侧并登记在 `cgcmgunlib.forge.mixins.json`，放置正确。
- `core/build.gradle` 未配置 Mixin AP；`forge-compat/build.gradle` 已配置 `mixin { add sourceSets.main, "cgcmgunlib.refmap.json" }`、`annotationProcessor` 0.8.5、合并 core 源码与资源、`ProcessResources` 汇总 core 资源、`jar` 汇总 core 输出并设 `duplicatesStrategy = EXCLUDE`。

发现的问题：

1. **`NoteBlockMixin` 放在 forge 侧但不依赖 Forge。**
   - 文件：`forge-compat/src/main/java/dev/xcolorful/cgcmixin/gunlib/forge/mixin/NoteBlockMixin.java`。
   - 仅 import Minecraft 原版类、CGC core `CustomInstrumentBlock`、注解与 Mixin API；未引用 `net.minecraftforge.*`、Forge 事件或扩展接口，也未引用 forge 侧 CGC 类。仅 javadoc 说明提到「Forge 1.20.1 的音符盒只从 NoteBlockInstrument 取声音」。按放置规则属于 core 通用 Mixin。
2. **Forge Mixin 配置放在 core 资源，且命名/工具链拆分与 CGC 不一致。**
   - 文件：`core/src/main/resources/cgcmgunlib.forge.mixins.json`，`package` 指向 `dev.xcolorful.cgcmixin.gunlib.forge.mixin`（forge-compat 中的类），位于 core 资源中。
   - `forge-compat/src/main/resources` 目录缺失，没有 forge 侧 mixin json；`gradle.properties` 的 `mixin_config_file` 把 `cgcmgunlib.forge.mixins.json` 混入 core 配置列表，缺少 `mixin_config_file_forge`；`forge-compat/build.gradle` 的 manifest `MixinConfigs` 只写入 `mixin_config_file`。
   - 命名未对齐 CGC / Mesh 的 `*forge.mixins.json` / `*forgeclient.mixins.json` 约定，且缺少 `cgcmgunlibforgeclient.mixins.json` 入口。
3. **`ItemDurabilityMixin`（需人工确认的模糊项）。**
   - 文件：`core/src/main/java/dev/xcolorful/cgcmixin/gunlib/core/mixin/ItemDurabilityMixin.java`。
   - 无 `net.minecraftforge` import / 类型引用，但注释说明其通过方法名覆写 Forge `IForgeItem#getMaxDamage(ItemStack)` / `isDamageable(ItemStack)` 默认实现，并明确写明「避免 core 引入 net.minecraftforge 类型」。本次按「代码不引用 Forge 类型、保持跨平台 core」的既有设计保留在 core；若采用「注释提到 Forge 扩展接口即视为依赖」的更严格口径，需要人工确认是否迁往 forge。

## 修改内容

- `NoteBlockMixin`：从 `forge-compat/src/main/java/dev/xcolorful/cgcmixin/gunlib/forge/mixin/NoteBlockMixin.java` 迁移到 `core/src/main/java/dev/xcolorful/cgcmixin/gunlib/core/mixin/NoteBlockMixin.java`，仅将 package 改为 `dev.xcolorful.cgcmixin.gunlib.core.mixin`；实现与 `@PureAiGenerated` / `@NeedHumanReview` 标记未改动。
- `core/src/main/resources/cgcmgunlib.mixins.json`：`mixins` 数组追加 `"NoteBlockMixin"`（50 条）。
- 删除 `core/src/main/resources/cgcmgunlib.forge.mixins.json`。
- 新增 `forge-compat/src/main/resources/cgcmgunlibforge.mixins.json`：`package: dev.xcolorful.cgcmixin.gunlib.forge.mixin`，`mixins: ["LivingEntityForceEffectMixin"]`，其余字段与 CGC 对齐。
- 新增 `forge-compat/src/main/resources/cgcmgunlibforgeclient.mixins.json`：`package: dev.xcolorful.cgcmixin.gunlib.forgeclient.mixin`，`client: []`，作为后续 Forge 客户端 Mixin 的配置入口。
- `gradle.properties`：`mixin_config_file=cgcmgunlib.mixins.json,cgcmgunlibclient.mixins.json`，新增 `mixin_config_file_forge=cgcmgunlibforge.mixins.json,cgcmgunlibforgeclient.mixins.json`。
- `forge-compat/build.gradle`：jar manifest `MixinConfigs` 改为 `mixin_config_file + "," + mixin_config_file_forge`。

## 验证结果

- 清理命令：`JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :core:clean :forge-compat:clean --offline` → `BUILD SUCCESSFUL`，退出码 0。
- 构建命令：`JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline` → 退出码 0，`BUILD SUCCESSFUL in 1m 36s`（12 actionable tasks: 12 executed）；仅有 2 条既有 `FMLJavaModLoadingContext.get()` 弃用警告。
- 检查 `forge-compat/build/libs/cgcmgunlib-0.0.0-forge-1.20.1.jar`：
  - `META-INF/MANIFEST.MF` 的 `MixinConfigs` 包含 4 个配置：`cgcmgunlib.mixins.json,cgcmgunlibclient.mixins.json,cgcmgunlibforge.mixins.json,cgcmgunlibforgeclient.mixins.json`（manifest 折行显示）；
  - 根目录存在 4 份 mixin json 与 `cgcmgunlib.refmap.json`；
  - 76 个 Mixin 类位于预期包：`client/mixin` 25 个、`core/mixin` 50 个（含 `NoteBlockMixin`）、`forge/mixin` 1 个（仅 `LivingEntityForceEffectMixin`）、`forgeclient/mixin` 0 个；无旧包 `forge/mixin/NoteBlockMixin.class` 残留，无重复条目；
  - 4 份配置中每条条目均能对应到 jar 内 class，各配置 package 下无未登记 class；
  - refmap `mappings` / `data.searge` 共 30 个类条目，包含 `core/mixin/NoteBlockMixin` 的 `triggerEvent` → `m_8133_` 与 `Level;playSeededSound(...)` → `m_262808_` 映射；`LivingEntityForceEffectMixin` 的 `@Shadow` 方法在 reobf 后直接为 SRG 名。
- 检查 `core/build/libs/cgcmgunlib-0.0.0-core.jar`：仅含 `cgcmgunlib.mixins.json`（含 `NoteBlockMixin`）与 `cgcmgunlibclient.mixins.json`，`NoteBlockMixin.class` 位于 `core/mixin`，不再包含 forge 配置。

## 未验证项与后续注意

- 未启动客户端 / 专用服务端验证 Forge 运行时 Mixin 实际应用与 `NoteBlockMixin` 在 core 包下的音符盒发声行为；需结合 `TESTING.md` 的 F28 测试项实测。
- `cgcmgunlibforgeclient.mixins.json` 当前为 `client: []` 占位；后续新增引用 Forge 的通用/客户端 Mixin 必须放入 `forge-compat/.../forge` 或 `forgeclient` 并登记到对应 forge 配置，不要放回 core。
- 历史文档中仍存在上文「小陈旧」列出的旧路径/旧状态说明，本次未改写。
