# StoneAdventure 0.6.7-Beta 移植说明

本工程由 StoneCraft-JE 的脚手架复制而来，已按 `stoneadventure-0.6.3-Beta.jar` 反编译结果整体移植。

## 目录结构

| 路径 | 内容 |
| --- | --- |
| `src/main/java/ctn/stoneadventure` | 反编译全部 240 个类 + 本次新增的石化/不石图腾内容 |
| `src/main/resources` | `assets/stoneadventure`、`data/{stoneadventure,minecraft,neoforge,c}`、`pack.mcmeta`、`pack.png`、`META-INF/accesstransformer.cfg`、`stoneadventure.mixins.json`、贴图、shader |
| `src/generated/resources` | datagen 输出（模型、配方、语言） |
| `src/stonecraft` | StoneCraft 的源码/资源/生成物，**仅作为编译期依赖的 source set**，不参与打包 |
| `src/main/templates/META-INF/neoforge.mods.toml` | 由 `generateModMetadata` 展开 |

## 构建要点

- `build.gradle`：`net.neoforged.moddev 2.0.96`、JDK 21、`runData` 输出到 `src/generated/resources`、`--existing src/main/resources`。
- StoneCraft 前置：`sourceSets.stonecraft`（`src/stonecraft/java`），主源集 `implementation sourceSets.stonecraft.output`；`mods.toml` 里声明 `stonecraft [1.0.5,) AFTER BOTH`。
- 已去掉 SC 工程里的 Jade 依赖，保留 JEI（`compileOnly` + `localRuntime`）。
- `accessTransformers.from 'src/main/resources/META-INF/accesstransformer.cfg'`：反编译源码直接读了 `Entity.random`、`Vindicator.isJohnny`、`SpawnEggItem.BY_ID`。
- 如果想用本机 JDK：把 `gradle.properties` 里 `#org.gradle.java.home=...` 的注释去掉，路径为
  `D:\\Program Files\\Java\\jdk-21.0.12.1_windows-x64_bin\\jdk-21.0.12.1`。

## 本次新增内容（相对 0.6.3）

**石化系统（百分比制）**

- `event/SaPetrificationEvents`：石化值 0-100 存在隐藏效果 `petrify_percent` 的 amplifier 中，同步到客户端。
  - 石油接触累积：每 20 tick +1，浸没 +2；不石护盾/不石珠完全免疫并可清除。
  - 阶段修正（`ADD_MULTIPLIED_TOTAL`）：25% 起移动 -20%，50% 起攻击 -50%/挖掘 -35%，75% 起移动 -60%/挖掘 -60%/跳跃 -50%，100% 定身（移动、攻击、挖掘、跳跃全 -100%）。
  - 100% 石化：不能右键方块/物品/实体、不能开容器、受击伤害 +15%、自身攻击 -50%。
- `common/petrification/SaPetrificationProtection`：`totem_ward` 效果或护甲上的 `unpetrified` 等级判定保护。
- `common/effect/SaTotemWardEffect`、`SaPetrifyPercentEffect` → 注册为 `totem_ward` / `petrify_percent`。

**不石图腾**

- 物品 `totem_of_petrification_ward`：1 组、900 耐久、`RARE`、双行 lore。
- `event/SaTotemWardEvents`：右键消耗 100 耐久，获得 `totem_ward` 12000 tick（可叠加），同时清空石化。
- HUD：左上角显示护盾剩余时间条 + 图腾耐久（`client/SaPetrificationClient`）。

**镶髓石珠**

- `inlaid_essence_bead_unpetrified`（仅护甲）：装备后完全免疫石化，按等级 60/100/200 tick 扣 1 耐久（`event/SaPetrifyBeadEvents`）。
- `inlaid_essence_bead_petrification`（仅剑）：命中附加石化值，等级 1/2/3 → 5/20/50。

**指令与表现**

- `/sa petrify set <targets> <0-100>`（权限 2，`event/SaPetrifyCommands`）。
- 石化时灰色暗角 + 石油橙色滤镜（`shaders/post/petrification.json` + `stoneadventure_petrification.fsh`，反射调用 `GameRenderer.loadEffect`）。
- 100% 石化锁输入：`mixin/SaKeyboardHandlerMixin`（仅放行 F1-F12 / T / ESC）、`SaMouseHandlerMixin`（按键、滚轮、视角）、`SaMinecraftMixin`（每 tick 清移动输入）。
- `mixin/SaOilBlockMixin`：石油方块接触时保护则清除并 cancel，未保护则走百分比累积。

## datagen

- `datagen/SaItemModel`：新增三件物品模型（两珠沿用 `item/inlaid_essence_bead` 贴图）。
- `datagen/SaI18ZhCn`：新增 10 条翻译。
- `datagen/recipe/RecipeProvider`：三条配方（两珠用镶髓石珠 + 方解石/凋灵石，图腾用石髓水晶 + 凋零玫瑰 + 石图腾人偶 + 石髓）。
- `init/SaItems`、`init/SaMobEffects`、`init/SaCreativeModeTabs` 已注册新物品/效果/创造栏。

## 注意

- 语言文件目前只有 `src/generated/resources/assets/stoneadventure/lang/zh_cn.json` 一份（252 键），由 `SaI18ZhCn` 生成；`runData` 后请以生成结果为准。
- 未编译、未跑 `runData`（按你的要求本轮只做源码移植），首次构建请先 `gradlew runData` 再 `gradlew build`。
