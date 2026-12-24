# 分支处理记录：fix/review-infrastructure

- 分支：`fix/review-infrastructure`（基于 `core1.20.1`，基线 `b20fbe7`）
- PR：https://github.com/XColorful/CGC-Mixin-GunLib/pull/18（待审查）
- 参考：`D:\Github\CGC-Mixin-Addon` `fix/review-infrastructure`（`9525afe`，只读）、`D:\Github\CGC-Tactical-Addon`、`D:\Github\Custom-Gun-Continued`（`core1.20.1`，只读）、`.claude/skills/ai-generation-convention/SKILL.md`、CGC `resource-location-usage-convention`
- 范围：GunLib 14 项基础设施 review 核对、同类跨版本/命名问题清理、公开文档同步
- 构建验证：`JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`，退出码 `0`，输出 `BUILD SUCCESSFUL in 45s`；仅有既有 `FMLJavaModLoadingContext.get()` 弃用警告
- 运行时验证：**未执行**（仅离线编译、reobfJar 与静态检查）；`TESTING.md` 手动测试项仍未执行

## 14 项核对与处理结果

| # | 核对项 | 结论与处理 |
| --- | --- | --- |
| 1 | 模组主类 | 已修：`CgcmGunLib` 新增 `MOD_ID_OLD1 = "gunsmithlib"`；类级补充 `@NeedHumanReview` / `@PureAiGenerated`；`init(McSide)` 对齐 CGC / Tactical 由平台侧传入 `McSide`，不再在模组构造期直接注册功能（`RicochetSyncKey.register()` 迁至 `CommonSetup`）。`CgcmGunLibForge` 改用 `CustomGunForge.getDist()` 判定侧别。 |
| 2 | 事件注册 | 核对通过，无需修改 core 事件架构：core 无 Forge 注解 / import；各特性处理器已实现 CGC `ICustomEventHandler` / `IEventHandler`，通过 `FMLCommonSetupEvent` / `FMLClientSetupEvent` 的 `enqueueWork` 注册；平台事件接线位于 `forge` / `forgeclient`。新增 `forge/init/ForgeCommonSetup` 承接 core `init/CommonSetup`。 |
| 3 | 配置 | 核对通过：`GunLibConfig` / `GunLibClientConfig` 使用 CGC `IModConfigSpecBuilder` + `ModConfigType`；平台侧 `ForgeConfigRegistration` / `ForgeClientConfigRegistration` 使用 `ForgeModConfigSpecBuilder`，core 无 `ForgeConfigSpec`。 |
| 4 | 按键 | 已修：新增 `CustomInputKeyTag`、`CustomInputKey`、`ClientKeyMappingRegistry`、`forgeclient/init/ForgeClientKeyMappingRegistry`；`BallisticComputerKey` / `SwitchPartOrAmmoTypeKey` 改为继承 CGC `InputKey`；删除旧 `GunLibInputKeys` 与 `ForgeClientKeyRegistration`；语言键保持 `key.gunsmithlib.*`、分类复用 `ClientInputCategory.SHOOTER`。 |
| 5 | 网络 | 已修：核对接入 CGC `INetworkAdapter` / `IMessage` / `NetworkUtils`（`ForgeNetworkRegistry` 复用 `CustomGunForge.networkAdapter`，显式 ID 1100–1114），无 `SimpleChannel` / `NetworkRegistry` / `inventory.selected`；网络包从根包迁至 `core.network.message.{rangefinder,explosive,screenshake,firecontrol,shield,variant}` 与对应客户端子包；`C2SMessageQueryVariantAmmo`、`S2CMessageRefreshGunCache`、`S2CMessageSyncVariantSets`、`S2CMessageVariantSwitched`、`S2CMessageGunAnimation` 的 ResourceLocation / UTF 读写改用 CGC `NetworkUtils`。 |
| 6 | SendUtils | 核对通过：客户端与 core 直接使用 CGC `dev.xcolorful.customgun.core.util.SendUtils`，无需自建 SendUtils。 |
| 7 | 指令 | 不适用：GunLib 无自定义指令（无 `CommandDispatcher` / `RegisterCommandsEvent` / `LiteralArgumentBuilder`）。 |
| 8 | 标签 | 已修：新增 `core/api/entity/SpecialHurtTag`（`gunsmithlib:use_special_hurt`）与 `core/api/block/BlockTag`（`forge:storage_blocks/gold`、`tacz:bullet_ignore`），`SpecialHurtable`、`BuiltinMaterialBounciness`、`RaytraceControlData` 改为引用常量，消除裸字符串。 |
| 9 | 日志 | 核对通过：`LogUtils.getLogger()` 仅存在于 `CgcmGunLib.LOGGER`，全仓日志统一走 `CgcmGunLib.LOGGER`。 |
| 10 | 命名与可空 | 已修：`GunInfo` / `AmmoInfo` / `AttachmentInfo` 组件改为 `gunItem` / `iGun` / `gunLocation`（弹药 / 配件对应 `ammoItem` / `iAmmo` / `ammoLocation`、`attachmentItem` / `iAttachment` / `attachmentLocation`）；全局 `gunStack` / `ammoStack` / `attachmentStack` 清零，`gunId` / `ammoId` / `attachmentId` / `masterId` 等统一为 `*Location`（保留 Lua 脚本 API `gunsmith_getGunId` / `gun_id`）；`ChangeGunIdOption` 改名 `ChangeGunLocationOption`，`AmmoVariantSystem.setGunId` 改名 `setGunLocation`；`Variant.getGunLocation` / `getGunLocationOrFallback`、`GunVariantRegistry.getByGunLocation`、`ClientGunScriptingState.getPreviousGunLocation` 等不再使用 Optional；`GunContentType.getId` 改返回 `@Nullable`；`GunAmmoVariantSet.Variant` / `FireModeVariantVariant` 改 `@Nullable ResourceLocation`；`AirburstSystem`、`FireControlData`、`GunExplosiveData`、`GunBarCache` 的 `OptionalDouble` 改 `@Nullable Double`；所有 `IGunGetter` / `IAmmoGetter` / `IAttachmentGetter` / `IPojoItemGetter.fromItemStack` 赋值结果补 `@Nullable`；局部 `ResourceLocation` 临时变量与循环变量统一用 `var` 并以 `location` 后缀命名，私有字段与参数同步命名。 |
| 11 | 背包能力 | 核对通过：core 使用 CGC `IInventoryCapability`（`Gunsmith#extractAmmo`），无 Forge `IItemHandler` / `Capability` import。 |
| 12 | 平台隔离 | 核对通过：core 无 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import（仅 `SuspiciousBehaviorFirewall` 字符串前缀与注释提及 Forge）；本次未新增平台依赖。 |
| 13 | 注册时机 | 已修：`RicochetSyncKey.register()` 从 `CgcmGunLib.init()` 移至 `core/init/CommonSetup`，由 `forge/init/ForgeCommonSetup` 在 `FMLCommonSetupEvent` 中 `enqueueWork` 调用；其余内容 / 事件注册沿用既有 `FMLCommonSetupEvent` / mod event bus 接线。 |
| 14 | 包归类与清理 | 已完成：网络消息按功能子包归类；删除旧 `GunLibInputKeys`、`ForgeClientKeyRegistration`；`ChangeGunIdOption` 文件随类名迁移；迁移后无旧包引用。 |

## 规则与其他整理

- 按用户补充规则更新 `.claude/skills/ai-generation-convention/SKILL.md`：类上已有 `@PureAiGenerated` 时类内方法不再重复添加 `@PureAiGenerated` / `@NeedHumanReview`；仅当类上无 `@PureAiGenerated` 时方法才单独标注。
- 本次新增类（`CommonSetup`、`ForgeCommonSetup`、`SpecialHurtTag`、`BlockTag`、`CustomInputKeyTag`、`CustomInputKey`、`ClientKeyMappingRegistry`、`ForgeClientKeyMappingRegistry`）及 `CgcmGunLib` 使用类级 AI 标记，未在类内重复标注；键位类新增的 `createKeyMapping` 方法由类级 `@PureAiGenerated` 覆盖。
- 公开 API 变更已同步 `docs/wiki/GunsmithLib-extension.md`（中英）、`docs/wiki/Home.md`（wiki 版本 `0.0.0`.8 → `.9`）与 `TESTING.md` 对应测试条目；本地 `D:\Github\CGC-Mixin-GunLib.wiki` 同步修改（按 wiki skill 不主动提交）。
- 记录时注意事项：`@NeedHumanReview(todo = ...)` 全局检查为 `0` 处。

## 构建与静态检查

- Gradle 构建：`:forge-compat:compileJava :forge-compat:reobfJar --offline` 退出码 `0`，`BUILD SUCCESSFUL`。
- core 平台 import：无 `net.minecraftforge` / `net.neoforged` / Bukkit import。
- 依赖 / 资源：未修改 Gradle 依赖配置，未新增第三方依赖或 `implementation` / `runtimeOnly`，未新增美术 / 音频资源。
- Mixin：本次未新增或移动 Mixin，既有 Mixin 配置文件未改动。
- 命名 / Optional 检查：`gunStack`、`ammoStack`、`attachmentStack`、`gunId`（除 Lua API / 上游注释）、`ammoId`、`attachmentId`、`masterId` 均为 0 处；`Optional<ResourceLocation>` 与 `OptionalDouble` 均为 0 处；`inventory.selected` 0 处；`LogUtils.getLogger` 仅 `CgcmGunLib` 1 处。
- 新增 AI 标记统计：新增 `@PureAiGenerated` 18 处、`@NeedHumanReview` 18 处（9 个类级标记，含迁移到类级的 `CgcmGunLib`；键位类新增方法由类级覆盖）。

## 未验证项

- 未启动客户端 / 专用服务端实机验证：键位注册与重绑（`CustomInputKey` / `InputKey` / `ClientKeyMappingRegistry`）、`RicochetSyncKey` 在 `CommonSetup` 注册后的跳弹同步、网络消息子包迁移与 `NetworkUtils` 编解码、标签常量提取后的实体 / 方块行为、`GunAmmoVariantSet` 变体解析与切换、`AirburstSystem` / 火控 nullable 改动的运行时行为。
- `D:\Github\CGC-Mixin-GunLib.wiki` 仅完成本地同步，未提交、未推送。
- 公开 Java API 的命名与签名变更（`GunInfo` / `AmmoInfo` / `AttachmentInfo`、`AmmoVariantSystem.setGunLocation`、`ChangeGunLocationOption` 等）可能影响外部 addon，需要下游同步更新后再回归。
