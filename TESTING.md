# 测试清单（TESTING）

> 仅保留尚未在游戏中验证的项目；已通过项请勾选 `[x]` 或标记 `[!]` 并补充现象，回填后由维护者归档到分支记录。
> 运行时验证前请使用 `:forge-compat:reobfJar` 产物（`forge-compat/build/libs/*.jar`）并复制到测试目录 `mods/`。
> 尚未进行运行时验证；分支记录见 [docs/branches/feat/data-extension-and-gameplay.md](docs/branches/feat/data-extension-and-gameplay.md)。

## F01 数据扩展与 Gunsmith API

- [ ] 在测试枪包的枪械 data JSON 中添加 `gunsmithlib_extension`（例如 `{"hidden": true, "raytrace_control": {"obstructs": ["minecraft:stone"]}}`），加载世界后日志无解析异常，且 CGC 数据同步后客户端仍能通过 `GunsmithLibExtensions.get(pojo)` 读到原始扩展 JSON 与已建模字段（需测试扩展模组或调试代码读取）
- [ ] 枪械 data 的 `gunsmithlib_extension` 写入非法类型（如 `"raytrace_control": []`）时，加载阶段日志明确报出该资源与 `gunsmithlib_extension` 字段错误，而不是静默忽略
- [ ] 弹药 index、配件 data、客户端 gun display JSON 中添加 `gunsmithlib_extension` 时同样被识别并保留，且不影响无扩展数据枪包的加载与使用
- [ ] 使用 `Gunsmith.createGunItemFromId` / `createAmmoItemFromId` / `createAttachmentItemFromId` 构造的物品可被 `IGunGetter` / `IAmmoGetter` / `IAttachmentGetter` 识别，且 `Gunsmith.getGunInfo` / `getAmmoInfo` / `getAttachmentInfo` 返回对应索引实例
- [ ] `Gunsmith.hasScope` 在装配/未装配瞄具时分别返回 `true` / `false`；`getProximityMuzzlePos` 随瞄准进度变化且位置位于视线附近
- [ ] `Gunsmith.magicReload`：弹匣供弹枪械可从背包/虚拟备弹装填并返回实际装填数；非弹匣供弹、主手换弹/切枪/拉栓中、满弹匣（未传 `ALLOW_OVERFLOW`）时不装填；传入 `ALLOW_OVERFLOW` 可溢出；闭膛枪械优先补 1 发枪管子弹

## F16 射线检测控制

- [ ] 在枪械 data 的 `gunsmithlib_extension.raytrace_control` 配置 `{"ignores": ["minecraft:glass"]}` 后，子弹可穿透玻璃方块；未配置 `raytrace_control` 的枪械行为与 CGC 原版一致
- [ ] 配置 `{"obstructs": ["minecraft:glass"]}` 时，即使玻璃在 `ignores` 或 CGC 默认穿透标签中，子弹仍被玻璃阻挡（`obstructs` 优先于 `ignores`）
- [ ] 配置标签形式（如 `"#minecraft:leaves"`）与默认 `#tacz:bullet_ignore`（映射为 CGC 穿透标签）均生效；弹药索引中的 `raytrace_control` 可对使用该弹药的枪械生效，且枪械配置优先于弹药配置
- [ ] 使用未注册或非法条目（如非法资源位置、非数组 `ignores`）时，非法条目被忽略或日志明确报错，不导致崩溃
