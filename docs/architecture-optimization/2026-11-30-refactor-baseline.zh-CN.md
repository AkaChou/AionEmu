# B0 基线报告：Java 类/方法简化重构

> **English summary**: This is the B0 baseline for the AionEmu Java simplification program. It records the tested revision, static size metrics, duplicate-method hashes, golden-data assets, Lombok/DI constraints, and the clean test baseline. B0 is read-only with respect to production code: no production file is modified, no refactor is performed, and no generated artifact is committed. The current test baseline is 4,392 tests in 1,089 test classes with 0 failures and 0 errors, so later batches must be compared against this run rather than the older 40–41-failure snapshot.
>
> 状态：B0 已定稿（静态指标、重复 hash、golden、Lombok/DI、测试基线均已并入）
> 依据：`docs/architecture-optimization/2026-11-30-java-simplification-program.zh-CN.md`
> 基线提交：`59e20d886ef2891eeb2f876f97a23263eefb3053`（分支 `dev`）
> 环境：OpenJDK 25.0.5 LTS；采集时间 2026-11-30 20:17–20:30 CST

---

## 目录

- [一、结论摘要](#一结论摘要)
- [二、基线与复现](#二基线与复现)
- [三、静态指标](#三静态指标)
- [四、重复方法基线](#四重复方法基线)
- [五、Golden 资产](#五golden-资产)
- [六、Lombok 与 DI 基线](#六lombok-与-di-基线)
- [七、测试基线](#七测试基线)
- [八、B1 Refactor Card](#八b1-refactor-card)
- [九、待确认与风险](#九待确认与风险)
- [十、B0 结论](#十b0-结论)

---

## 一、结论摘要

B0 确认：当前代码库为 **4,892 个 Java 文件 / 637,689 行**，**103 个 >800 行、66 个 >1000 行、15 个 >1500 行、8 个 >2000 行**；干净测试基线为 **1,089 个测试类、4,392 个测试、0 failure、0 error、9 skipped（198.039s）**。后续批次必须与本次基线比较，不能再引用历史“40–41 个失败类”的快照。

已确认的关键事实：

1. `AggressiveNpcAI2.handleSpawned()` 不是单个巨型 switch，而是 **24 个顺序 `switch (getNpcId())` 块**，共 **7,182 个 case 标签、7,152 个唯一 npcId、24 个唯一 skillId**；其中 10 个 npcId 在四个大块中重复出现，是“同一 NPC 获得四种 buff”的有意设计，不是冲突映射。
2. `SM_INSTANCE_SCORE.writeImpl` 是 **1 个 mapId switch、36 个唯一 mapId、22 个 case 组**，无 `default`；未命中 mapId 只写前置的 `mapId/instanceTime/instanceScoreType` 三个 D 字。
3. `GeneralInstanceHandler` 有 **108 个直接子类、10 个二级子类**；`spawnPartyMember` 全仓库零调用；`sendMsg`/`spawn`/`getNpc` 存在大量同签名本地遮蔽，B1 必须先按方法体 hash 分组再合并。
4. 副本辅助方法重复规模：`sendMsgByRace` 83 个定义（约 80 份同体）、`despawnNpc` 146 个（76 个 `Npc` 同体、63 个 `int` 同体，其余 7 个不同签名）、`sp` 119 个（28 份 6 参 + 28 份 8 参 + 28 份 walker，其余为 9 参变体）、`getNpcs` 21 个（16 份同体）。
5. 所有 123 处 `@Autowired` 中 **0 处字段注入**，119 处是 `required=false` 的可选 setter；因此 B2/B14 只能“强制依赖改构造器、可选依赖保留”，不能机械把所有 setter 改成必需构造器。
6. `Player` 已有类型级 `@Getter/@Setter`；手写 getter 73、setter 66，其中 **81 个是纯直读/直写**（43 getter/38 setter），但 16 个是委派 getter、多个方法名与字段名不匹配，B2 的目标是“删可被 Lombok 完全替代者”，不是把 152 个访问器清零。

## 二、基线与复现

| 项 | 值 |
|---|---|
| 仓库 | `/Users/mc/IdeaProjects/AionEmu` |
| 分支 | `dev` |
| 提交 | `59e20d886ef2891eeb2f876f97a23263eefb3053` |
| JDK | OpenJDK 25.0.5 LTS |
| 测试命令 | `mvn -q test` |
| 测试日志 | `/tmp/aionemu-b0/test/mvn-test.log`（临时，不提交） |
| Surefire 报告 | `target/surefire-reports/*.xml`（构建产物，不提交） |
| 工作树状态 | 仅两个未跟踪 docs：`2026-11-30-java-simplification-program.zh-CN.md` 与 `2026-11-30-refactor-baseline.zh-CN.md`；无生产代码改动 |

复现命令（只读统计）：

```bash
# 测试基线
mvn -q test

# Surefire 汇总
python3 - <<'PY'
import glob, xml.etree.ElementTree as ET
files=glob.glob('target/surefire-reports/*.xml')
tests=failures=errors=skipped=0; time=0.0
for f in files:
    r=ET.parse(f).getroot()
    tests+=int(r.get('tests',0)); failures+=int(r.get('failures',0))
    errors+=int(r.get('errors',0)); skipped+=int(r.get('skipped',0))
    time+=float(r.get('time',0) or 0)
print(len(files), tests, failures, errors, skipped, round(time,3))
PY
```

## 三、静态指标

### 3.1 总量与类型

| 指标 | 值 |
|---|---:|
| `.java` 文件 | 4,892 |
| 物理行数 | 637,689 |
| 含方法体的方法 | 31,056 |
| 声明构造器 | 2,158 |
| 无可解析 body 的文件 | 608（接口 226、类 271、枚举 101、其他 9、record 1） |
| 顶层类型（估算） | 4,249 class / 277 interface / 288 enum / 72 record / 9 `@interface` |

顶层类型数之和大于文件数，是因为少数文件含多个顶层类型；该计数来自列 0 锚定正则，注释/缩进声明可能漏计，只用于量级判断。

### 3.2 按顶层包

| 包 | 文件 | 行数 | 最大文件 |
|---|---:|---:|---|
| `com.aionemu.boot` | 25 | 2,279 | `boot/lifecycle/AionServicePaths.java` 347 |
| `com.aionemu.commons` | 97 | 12,149 | `commons/utils/xml/StreamingXmlBinder.java` 1,224 |
| `com.aionemu.loginserver` | 144 | 10,880 | `loginserver/configs/Config.java` 461 |
| `com.aionemu.chatserver` | 71 | 6,575 | `chatserver/model/channel/ChatChannels.java` 597 |
| `com.aionemu.gameserver` | 4,554 | 605,745 | `gameserver/network/aion/serverpackets/SM_SYSTEM_MESSAGE.java` 24,950 |
| `com.aionemu` 根 | 1 | 61 | `AionBootApplication.java` 61 |

### 3.3 长文件

精确计数（`wc -l`，排除 `total` 行）：**103 个 >800 行、66 个 >1000 行、15 个 >1500 行、8 个 >2000 行**。旧计划中的“67 个 >1000”是估算值，B0 以 66 为准。

前 30 个长文件（方法数不含构造器；FQCN 前缀除注明外均为 `com.aionemu.gameserver.`）：

| LOC | 方法 | FQCN |
|---:|---:|---|
| 24,950 | 2,070 | `network.aion.serverpackets.SM_SYSTEM_MESSAGE`（排除拆分） |
| 7,463 | 33 | `ai.AggressiveNpcAI2` |
| 3,989 | 252 | `ai.RetailPatternAI2` |
| 3,243 | 102 | `questEngine.tablelane.DataDrivenNativeRuntime` |
| 2,850 | 169 | `controllers.movement.NpcMoveController` |
| 2,312 | 63 | `instance.handlers.scripts.crucible.EmpyreanCrucibleInstance` |
| 2,138 | 248 | `model.gameobjects.player.Player` |
| 2,030 | 218 | `configs.main.CustomConfig`（排除） |
| 1,910 | 112 | `world.geo.path.PathData` |
| 1,762 | 107 | `instance.handlers.scripts.BastionOfSoulsInstance` |
| 1,695 | 93 | `questEngine.QuestEngine`（保守） |
| 1,688 | 106 | `instance.handlers.scripts.DrakenspireDepthsInstance` |
| 1,668 | 65 | `questEngine.definition.QuestXmlBlockExpander` |
| 1,649 | 101 | `instance.handlers.scripts.DrakenspireDepthsQInstance` |
| 1,598 | 16 | `network.aion.serverpackets.SM_INSTANCE_SCORE` |
| 1,500 | 114 | `instance.handlers.scripts.illuminaryObelisk.IlluminaryObeliskInstance` |
| 1,500 | 114 | `instance.handlers.scripts.illuminaryObelisk.Infernal_IlluminaryObeliskInstance` |
| 1,461 | 91 | `services.LegionService` |
| 273 | 15 | `instance.handlers.scripts.FissureOfOblivionInstance`（含共享基类 `AbstractFissureOfOblivionInstance` 1,079 行） |
| 1,376 | 56 | `services.events.bg.Battleground` |
| 1,374 | 48 | `services.QuestService` |
| 1,371 | 74 | `dataholders.loadingutils.XmlDataLoader` |
| 1,361 | 54 | `controllers.PlayerController`（保守） |
| 1,349 | 112 | `instance.handlers.scripts.ShugoImperialTombInstance` |
| 1,331 | 64 | `services.teleport.TeleportService2` |
| 116 | 5 | `instance.handlers.scripts.event.Opportunity_FissureOfOblivionInstance`（见上共享基类） |
| 1,321 | 58 | `model.gameobjects.player.Equipment` |
| 1,321 | 95 | `world.geo.path.PathService` |
| 1,309 | 76 | `skillengine.model.Effect` |
| 1,307 | 63 | `questEngine.tablelane.NativeQuestTableLoader` |

其余 >1000 行类包括：`SimpleCollectItemHandler` 1,285、`RateConfig` 1,255（排除）、`Skill` 1,245（保守）、`EvergaleCanyonInstance` 1,241、`MinionService` 1,236、`EngulfedOphidanBridgeInstance` 1,231、`StreamingXmlBinder` 1,224、`EffectController` 1,218、`Item` 1,211、`OphidanWarpathInstance` 1,205、`SimpleTalkHandler` 1,203、`TribeClass` 1,179（排除）、`KamarBattlefieldInstance` 1,175、`SpawnsData2` 1,163、`LadderService` 1,162、`AttackUtil` 1,158、`StonespearReachInstance` 1,149、`StatFunctions` 1,144、`Matrix4f` 1,124、`TrialsOfEternityInstance` 1,118、`BrokerService` 1,104、`AutoGroupType` 1,098、`LegionConfig` 1,096（排除）、`SoloSurvivorBg` 1,095、`QuestDefinitionXmlCompiler` 1,084、`IronWallWarfrontInstance` 1,079、`VisibleObjectSpawner` 1,076、`TheEternalBastionInstance` 1,076、`CrucibleChallengeInstance` 1,067、`Event_ContaminatedUnderpathInstance` 1,067、`IDEvent_Def_HInstance` 1,067、`PandaemoniumInstance` 1,050、`AutoGroupConfig` 1,048（排除）、`SanctumInstance` 1,036、`EnchantService` 1,028、`SimpleUseItemHandler` 1,003。

### 3.4 方法数 Top 15

构造器不计；`SM_SYSTEM_MESSAGE` 为手工维护的静态消息工厂，B0 保留但不拆分类。

| # | 方法 | 构造器 | LOC | FQCN |
|---:|---:|---:|---:|---|
| 1 | 2,070 | 4 | 24,950 | `com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE`（排除） |
| 2 | 252 | 0 | 3,989 | `ai.RetailPatternAI2` |
| 3 | 248 | 1 | 2,138 | `model.gameobjects.player.Player` |
| 4 | 218 | 0 | 2,030 | `configs.main.CustomConfig`（排除） |
| 5 | 173 | 1 | 864 | `questEngine.definition.QuestDsl` |
| 6 | 169 | 1 | 2,850 | `controllers.movement.NpcMoveController` |
| 7 | 160 | 2 | 1,098 | `model.autogroup.AutoGroupType` |
| 8 | 115 | 0 | 1,048 | `configs.main.AutoGroupConfig`（排除） |
| 9 | 114 | 0 | 1,500 | `instance.handlers.scripts.illuminaryObelisk.IlluminaryObeliskInstance` |
| 10 | 114 | 0 | 1,500 | `instance.handlers.scripts.illuminaryObelisk.Infernal_IlluminaryObeliskInstance` |
| 11 | 112 | 0 | 1,349 | `instance.handlers.scripts.ShugoImperialTombInstance` |
| 12 | 112 | 0 | 1,910 | `world.geo.path.PathData` |
| 13 | 107 | 0 | 1,762 | `instance.handlers.scripts.BastionOfSoulsInstance` |
| 14 | 106 | 0 | 1,688 | `instance.handlers.scripts.DrakenspireDepthsInstance` |
| 15 | 104 | 0 | 1,096 | `configs.main.LegionConfig`（排除） |

其后为 `DataDrivenNativeRuntime` 102、`DrakenspireDepthsQInstance` 101、`Item` 97、`PathService` 95、`QuestEngine` 93、`LegionService` 91、`StonespearReachInstance`/`OphidanWarpathInstance`/`PlayerCommonData` 76、`Effect` 76、`QuestDefinitionXmlCompiler` 74。

### 3.5 最长方法 Top 20

`switch/cases` 为该方法内嵌套 switch 的近似统计；`Cov.` 是 switch 跨度占方法跨度的比例，仅用于判断“switch 主导”。

| 跨度 | 位置 | 方法 | switch/cases | Cov. |
|---:|---|---|---:|---:|
| 7,259 | `src/main/java/com/aionemu/gameserver/ai/AggressiveNpcAI2.java:91-7349` | `handleSpawned()` | 24/7,182 | 1.00 |
| 1,384 | `.../instance/handlers/scripts/crucible/EmpyreanCrucibleInstance.java:173-1556` | `onDie(Npc)` | 10/302 | 1.00 |
| 1,201 | `.../network/aion/serverpackets/SM_INSTANCE_SCORE.java:220-1420` | `writeImpl(AionConnection)` | 11/104 | 1.00 |
| 1,155 | `.../instance/handlers/scripts/DrakenspireDepthsInstance.java:145-1299` | `onDie(Npc)` | 13/62 | 1.00 |
| 993 | `.../instance/handlers/scripts/DrakenspireDepthsQInstance.java:184-1176` | `onDie(Npc)` | 13/47 | 1.00 |
| 677 | `.../skillengine/model/SkillCooldownTables.java:28-704` | `StigmaEnchantCoolDown(Skill,int)` | 1/7 | 0.97 |
| 447 | `.../dataholders/SpawnsData2.java:184-630` | `indexTemplates(List<SpawnMap>)` | 0/0 | 0.00 |
| 444 | `.../questEngine/QuestDialogRouter.java:72-515` | `onDialog(QuestEnv)` | 0/0 | 0.00 |
| 443 | `.../instance/handlers/scripts/EvergaleCanyonInstance.java:639-1081` | `handleUseItemFinish(Player,Npc)` | 16/45 | 1.00 |
| 442 | `.../services/player/PlayerEnterWorldService.java:301-742` | `enterWorld(AionConnection,int)` | 1/4 | 0.02 |
| 440 | `.../instance/handlers/scripts/DragonLordRefugeInstance.java:109-548` | `onDie(Npc)` | 4/26 | 1.00 |
| 439 | `.../instance/handlers/scripts/AnguishedDragonLordRefugeInstance.java:117-555` | `onDie(Npc)` | 4/26 | 1.00 |
| 368 | `.../instance/handlers/scripts/dredgionDefense/PandaemoniumInstance.java:79-446` | `onDie(Npc)` | 1/27 | 0.99 |
| 360 | `.../instance/handlers/scripts/dredgionDefense/SanctumInstance.java:79-438` | `onDie(Npc)` | 1/27 | 0.99 |
| 359 | `.../services/DialogService.java:186-544` | `onDialogSelect(int,Player,Npc,int,int,boolean)` | 6/68 | 1.00 |
| 353 | `.../services/teleport/TransformPanelSync.java:189-541` | `syncInstanceEventPanels(Player)` | 0/0 | 0.00 |
| 351 | `.../network/aion/gmhandler/CmdAttrBonus.java:175-525` | `apply(Stat2)` | 1/88 | 1.00 |
| 350 | `.../instance/handlers/scripts/crucible/CrucibleChallengeInstance.java:130-479` | `onDie(Npc)` | 3/92 | 1.00 |
| 349 | `.../instance/handlers/scripts/BastionOfSoulsInstance.java:873-1221` | `startInstanceTask()` | 0/0 | 0.00 |
| 343 | `.../instance/handlers/scripts/EngulfedOphidanBridgeInstance.java:606-948` | `onDie(Npc)` | 1/28 | 0.98 |

其后为 `OphidanWarpathInstance.startInstanceTask()` 314、`SimpleTalkHandler.handleDialog` 313、`CrucibleSpireInstance.spawnNextFloor` 292、`PortalService.port` 291、`DarkPoetaInstance.onDie` 268。四个 BG 构造器 `SoloSurvivorBg:38-770`、`TwoTeamSmallBg:25-757`、`DeathmatchBg:27-758`、`TwoTeamBg:24-755` 各约 732–733 行，若把构造器计入方法长度会进入前列；它们是初始化脚本，B0 只登记、不在 B1 处理。

### 3.6 候选类方法长度分布

| 类 | >60 | >80 | >120 |
|---|---:|---:|---:|
| `AggressiveNpcAI2` | 1 | 1 | 1 |
| `RetailPatternAI2` | 6 | 4 | 4 |
| `NpcMoveController` | 3 | 3 | 2 |
| `BastionOfSoulsInstance` | 5 | 4 | 3 |
| `DrakenspireDepthsInstance` | 1 | 1 | 1 |
| `DrakenspireDepthsQInstance` | 2 | 1 | 1 |
| `FissureOfOblivionInstance` | 3 | 2 | 1 |
| `EmpyreanCrucibleInstance` | 4 | 3 | 3 |
| `IlluminaryObeliskInstance` | 6 | 1 | 1 |
| `Infernal_IlluminaryObeliskInstance` | 6 | 1 | 1 |
| `Player` | 0 | 0 | 0 |
| `SM_INSTANCE_SCORE` | 1 | 1 | 1 |
| `QuestEngine` | 0 | 0 | 0 |
| `QuestXmlBlockExpander` | 5 | 3 | 2 |
| `DataDrivenNativeRuntime` | 8 | 6 | 6 |
| `LegionService` | 0 | 0 | 0 |
| `QuestService` | 3 | 2 | 0 |
| `Battleground` | 1 | 0 | 0 |
| `TeleportService2` | 3 | 2 | 0 |
| `PathService` | 1 | 0 | 0 |

### 3.7 候选类 API 面

字段为列 0 深度字段声明；方法含方法体、不含构造器；public/protected 为声明起始修饰符的粗略计数。

| FQCN | 字段 | 方法 | public/protected | 构造器 |
|---|---:|---:|---:|---:|
| `com.aionemu.gameserver.ai.AggressiveNpcAI2` | 0 | 33 | 9 | 0 |
| `com.aionemu.gameserver.ai.RetailPatternAI2` | 51 | 252 | 39 | 0 |
| `com.aionemu.gameserver.controllers.movement.NpcMoveController` | 124 | 168 | 36 | 1 |
| `com.aionemu.gameserver.instance.handlers.scripts.BastionOfSoulsInstance` | 24 | 107 | 78 | 0 |
| `com.aionemu.gameserver.instance.handlers.scripts.DrakenspireDepthsInstance` | 8 | 106 | 89 | 0 |
| `com.aionemu.gameserver.instance.handlers.scripts.DrakenspireDepthsQInstance` | 9 | 101 | 80 | 0 |
| `com.aionemu.gameserver.instance.handlers.scripts.FissureOfOblivionInstance` | 15 | 56 | 36 | 0 |
| `com.aionemu.gameserver.instance.handlers.scripts.crucible.EmpyreanCrucibleInstance` | 6 | 63 | 36 | 0 |
| `com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk.IlluminaryObeliskInstance` | 27 | 114 | 86 | 0 |
| `com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk.Infernal_IlluminaryObeliskInstance` | 27 | 114 | 86 | 0 |
| `com.aionemu.gameserver.model.gameobjects.player.Player` | 196 | 247 | 240 | 1 |
| `com.aionemu.gameserver.network.aion.serverpackets.SM_INSTANCE_SCORE` | 11 | 8 | 1 | 8 |
| `com.aionemu.gameserver.questEngine.QuestEngine` | 9 | 92 | 76 | 1 |
| `com.aionemu.gameserver.questEngine.definition.QuestXmlBlockExpander` | 0 | 64 | 0 | 1（private） |
| `com.aionemu.gameserver.questEngine.tablelane.DataDrivenNativeRuntime` | 60 | 101 | 46 | 1 |
| `com.aionemu.gameserver.services.LegionService` | 15 | 89 | 54 | 2 |
| `com.aionemu.gameserver.services.QuestService` | 1 | 48 | 29 | 0 |
| `com.aionemu.gameserver.services.events.bg.Battleground` | 30 | 56 | 55 | 0 |
| `com.aionemu.gameserver.services.teleport.TeleportService2` | 26 | 64 | 46 | 0 |
| `com.aionemu.gameserver.world.geo.path.PathService` | 50 | 94 | 34 | 1 |

### 3.8 switch 结构

- `AggressiveNpcAI2` 的 24 个 switch 中，四个大块分别有 1,582 / 1,513 / 1,624 / 1,724 个直接 case；其余 20 个小块 70–281 个。`handleSpawned` 没有 `default`，也没有“一个 case 对应零/多 skill”的分组。
- `RetailPatternAI2.java:2017-2188` 的 `action.type()` switch 有 51 个 case；`EmpyreanCrucibleInstance` 的 `onDie` 内两个大 switch 分别 144/143 个直接 case（第二个总 case 158）。
- 十大文件中其余 7 个（`SM_SYSTEM_MESSAGE`、`DataDrivenNativeRuntime`、`NpcMoveController`、`Player`、`CustomConfig`、`PathData`、`BastionOfSoulsInstance`）没有 >50 个 case 的 switch。

### 3.9 测量口径与限制

- 方法计数只统计带花括号 body 的声明；接口/抽象方法以 `;` 结尾不计，lambda 与注解成员不计。
- 嵌套/匿名类的方法归属最外层 FQCN，`Player`、`RetailPatternAI2`、`QuestXmlBlockExpander` 的计数含此类方法，略偏高。
- 字段计数是列 0 深度行启发式，多行声明、同一行多个声明符、枚举常量会少计；`MovementMask` 已核对为 11 个字段。
- switch coverage 对嵌套 switch 重复计跨距并 cap 1.00，只能作“是否 switch 主导”的粗判。
- 完整数据在 `/tmp/aionemu-b0/metrics/`（临时，不提交）；本报告只保留可复核的汇总与 Top 列表。

## 四、重复方法基线

重复判定以“归一化方法体 hash”为准；同名只用于召回，不能证明同体。完整分组在 `/tmp/aionemu-b0/duplicates/`，本报告保留可执行结论。

### 4.1 副本辅助方法

| 方法 | 定义数 | 同体分组 | 调用面 | B1 判定 |
|---|---:|---|---:|---|
| `sendMsgByRace(int,Race,int)` | 83 | 15 种 body；67 份匿名类同体 `ea586ea7be`、3 份 lambda `941a8285b8`、13 份 `xxxTask.add(...)` 变体 | 1 个限定调用 + 1,367 个裸调用 | GO（需 Future 钩子）；保留 NpcShouts 通道差异 |
| `despawnNpc(Npc)` | 76 | 73 个副本处理器 + 3 个 AI，同体 `aab020775d` | 1,096 次 `despawnNpc(Npc)` 调用 | GO；副本进 `GeneralInstanceHandler`，AI 进 `NpcAI2` |
| `despawnNpc(int)` | 63 | 全部 AI，同体 `51a7aaf9e4`（canonical：`ai/classAi/MageAI2.java:399`） | 与 63 个定义同域 | GO（B1b，进 `NpcAI2`） |
| `sp` | 119 | 55 种 body；28 份 6 参包装器 `cd25c7554e`、28 份 8 参包装器 `a1077c5272`、9 参模板、28 份 walker、63 份任务字段差异变体 | 1,872 次 | GO（B1b，保留任务列表字段名/取消语义） |
| `getNpcs(int)` | 21 | 16 份同体 `0ae31ad781`（`if (!isInstanceDestroyed) return instance.getNpcs(npcId); return null;`） | 16 个副本处理器 | GO（B1a）；`CrucibleSpireInstance` 保留空列表变体 |
| `sendMsg(String)` | 28 | 多为 `PacketSendUtility.sendWhiteMessageOnCenter` 包装 | — | B1d 已完成（基类） |
| `sendMessage(int,long)` | 14 | 同类广播包装 | — | B1d 已完成（基类） |
| `doOnAllPlayers(new Visitor<Player>(){...})` | 302 处 | 匿名类形态；另有 2 处 lambda | — | B15 做局部 lambda 化 |

`sendMsgByRace` 的 canonical body：

```java
ThreadPoolManager.getInstance().schedule(() ->
    instance.doOnAllPlayers(player -> {
        if (player.getRace().equals(race) || race.equals(Race.PC_ALL)) {
            PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(msg));
        }
    }), time);
```

`KamarBattlefieldInstance.java:1110` 把返回的 `Future` 放入 `kamarTask`，`AshunatalDredgionInstance.java:776` 放入 `asyunatarTask`，`BastionOfSoulsInstance` 等 13 处使用 `xxxTask.add(...)`；所以基类方法必须返回/登记 `Future`，不能只提供 `void` 版本。

`sp` 的 9 参 canonical 在 `BastionOfSoulsInstance.java:1584`：

```java
xxxTask.add(schedule(() -> {
    if (!isInstanceDestroyed) {
        spawn(npcId, x, y, z, (byte) heading);
        if (msg > 0) {
            sendMsgByRace(msg, race, 0);
        }
    }
}, time));
```

6 参/8 参版本只是它的包装；walker 重载在 `BastionOfSoulsInstance.java:1602`，spawn 后调用 `setWalkerId` 与 `WalkManager.startWalking((NpcAI2) npc.getAi2())`。

### 4.2 跨模块重复

| 领域 | 规模 | 结论 |
|---|---|---|
| DAO `catch (DataAccessException ...)` | 317 处/74 文件 | 精确重复少；最大一组 9 份在 LS；只做“逐字同体”提取 |
| DAO 空值归一化 | 24 个定义/16 文件 | `intValue(Integer)` 10 份同体 `387c54f034`；`toInt(Object)` 2 份；其余 long/float/byte/boolean 单例不合并 |
| `writeS` | 4 份，3 种 null 契约 | **禁止合并**：`AionServerPacket.java:99` 定长全零；`PacketWriteHelper.java:85`/chatserver `BaseServerPacket.java:85` 单 `\0`；commons `BaseServerPacket.java:105` `\u0000` |
| `PacketWriteHelper` | 3 个 extenders | 与 commons `BaseServerPacket` 平行；B4 不动 |
| `QueryWrapper` / `UpdateChain` | 247 处/69 文件、132 处/46 文件 | 只做与本次类拆分直接相关的局部收敛，不全局改写 |
| XML 属性/子节点读取 | 16 个近重复 helper/3 文件 | `QuestXmlBlockExpander.java:1522-1552`、`QuestDefinitionXmlCompiler.java:952-1003`、`QuestDefinitionCatalogManifest.java:379-398`；异常文本/fail code 参数化 |
| 线程池 | GS 496 行/697 import；LS 364 行/13；commons 202 行/2 | **禁止合并**；B15 只删 LS 副本并保留 `2+4*cores`/无 ForkJoin/150,000ms purge/3 池关闭 |
| 协议帧写入器 | 6 份/3 种形状/2 种 crypto | **禁止合并**；opcode 混淆与加密顺序不同 |
| RNG | `RndArray` 独立 `MTRandom`（23 引用）与 `Rnd`（839 调用） | **禁止合并**；两条随机流会改变掉落序列 |
| 空 catch | 70 个 `catch (... ignored)`、100 个空 body、4 处只记 `e.getMessage()` | B15 只修 5 处明确丢 cause 的 error 日志 |

### 4.3 明确丢 cause 的日志（B15 清单）

| 文件:行 | 现状 | 处理 |
|---|---|---|
| `src/main/java/com/aionemu/gameserver/utils/ShutdownHook.java:110` | `log.error(e.getMessage())` | 保留消息，补 `e` 作为最后参数 |
| `src/main/java/com/aionemu/gameserver/utils/ShutdownHook.java:139` | 同上 | 同上 |
| `src/main/java/com/aionemu/gameserver/dataholders/SpawnsData2.java:943` | 同上 | 同上 |
| `src/main/java/com/aionemu/gameserver/dataholders/SpawnsData2.java:1037` | 同上 | 同上 |
| `src/main/java/com/aionemu/gameserver/network/aion/AionConnection.java:230` | 同上 | 同上 |

`ZoneData.java:172/186`、`WalkerData.java:114/128` 只记录 `e.getCause()`；它们不是“丢掉 cause”，B15 保留现状，除非单独评审。

## 五、Golden 资产

### 5.1 AggressiveNpcAI2 npcId→skillId

- 输入：`src/main/java/com/aionemu/gameserver/ai/AggressiveNpcAI2.java`（`handleSpawned()` 起于 `:91`；24 个 switch 行号 `93, 1678, 3194, 4821, 6548, 6567, 6598, 6671, 6763, 7047, 7071, 7091, 7099, 7119, 7213, 7222, 7229, 7233, 7248, 7296, 7303, 7310, 7317, 7324`；buff 方法位于 `:7351-7422`）。
- CSV：`/tmp/aionemu-b0/golden/aggressive_npc_skills.csv`（7,182 行数据 + 1 行表头，178,973 bytes，SHA-256 `3a56daa59bc1d5d39dcd5c681e93e20f178882b4b2a6b2e47df5829adab4aea5`）。
- 列：`npcId,method,skillId,sourceLine`。
- 每个 buff 方法体均为 `SkillEngine.getInstance().getSkill(getOwner(), <skillId>, 1, getOwner()).useNoAnimationSkill();`。
- 24 个 skill：typeA 22987、typeB 22988、typeC 22989、typeD 22990、iceClawBlessing 16979、mistShadeBlessing 16980、anuhartBravery 18168、survivalInstinct 20656、conquerorPassion 20665、midnightRobe 20700、firmBelief 20962、beritraFavor 21135、malevolence 21181、exultation 21236、orderPerfectObeisance 21844、darkLordBlessing 22664、ereshkigalRage 22682、elementalLordship 22744、brokenMorale 22791、knowledgeOfFlame 22943、knowledgeOfEarth 22944、knowledgeOfWater 22945、knowledgeOfAir 22969、IDEternity03Guard 17753。
- 无 `default`；无“一个 case 零/多 skill”的分组；10 个 npcId 各在四个大块中出现，应获得四 buff：244489、244530、244571、244612、244653、244694、244735、244776、244817、244858。
- 反射契约：`AggressiveNpcAI2`、`GeneralNpcAI2`、`NpcAI2` 均无显式构造器，隐式 public 无参构造链完整；`AI2Engine.load()` 经 `CompiledScriptLoader.load("com.aionemu.gameserver.ai")` 扫描 `AbstractAI` 子类（`AI2Engine.java:76/84`；`AI2HandlerClassListener.java:34-36`）。

### 5.2 SM_INSTANCE_SCORE mapId dispatch

- 输入：`src/main/java/com/aionemu/gameserver/network/aion/serverpackets/SM_INSTANCE_SCORE.java`（`writeImpl` `:220-1420`；helpers `:1422-1598`）。
- CSV：`/tmp/aionemu-b0/golden/sm_instance_score_map.csv`（36 行数据 + 1 行表头，1,559 bytes，SHA-256 `4fc17774e21cdf98ab23d1ca20da5402d81b5222d627897de515f05bc69e7468`）。
- 列：`mapId,caseLine,writerCalls`；`writerCalls` 为有序去重 token（循环内重复写入折叠），helper 记为 `helper:<name>`。
- 36 个唯一 mapId、22 个 case 组；switch `:227-1419` 无 `default`；前置固定写 `writeD(mapId); writeD(instanceTime); writeD(instanceScoreType.getId());`。
- 6 个 `*Table(Race)` helper 结构相同：`kamarBattlefieldTable:1455`、`engulfedOphidanBridgeTable:1479`、`ironWallWarfrontTable:1503`、`idgelDomeTable:1527`、`landMarkTable:1551`、`evergaleCanyonTable:1575`；差异仅在 reward class/getter。`fillTableWithGroup:1422` 是 Dredgion 专用（6 槽/88 字节行/name 54/winner 逻辑），不可与 6 个 table helper 合并。
- 全文件 writer 计数：`writeD 587, writeC 77, writeB 30, writeQ 29, writeH 15, writeS 11`。

### 5.3 GeneralInstanceHandler 重载普查

| 行 | 签名 | 通道/行为 |
|---:|---|---|
| `:132` | `protected VisibleObject spawn(int,float,float,float,byte)` | `SpawnEngine.addNewSingleTimeSpawn` + `spawnObject`，同步 |
| `:137` | `protected VisibleObject spawnPartyMember(String,int,float,float,float,byte)` | 同上 + `setNpcPartyId`；空 partyId 抛 `IllegalArgumentException`；**全仓库零调用** |
| `:157` | `protected VisibleObject spawn(int,float,float,float,byte,int)` | 同上 + `setEntityId` |
| `:169` | `protected Npc getNpc(int)` | `instance.getNpc(npcId)` |
| `:181` | `protected void sendMsg(int,int,boolean,int)` | 委托 5 参，`time=0` |
| `:194` | `protected void sendMsg(int,int,boolean,int,int)` | `NpcShoutsService.sendMsg(instance,...)`，延迟广播 |
| `:203` | `protected void sendMsg(int)` | `sendMsg(msg,0,false,25)` |

- 继承：108 个直接子类 + 10 个二级子类（`HarmonyArenaInstance`、`PvPArenaInstance`、`CrucibleInstance` 三条链），无三级。
- 源级调用普查（108 个直接子类，括号平衡解析）：`sendMsg` 416 次、`getNpc` 241 次、`spawn` 3,668 次；`spawnPartyMember` 0 次。
- 本地遮蔽：30 个 `private void sendMsg(String)`；2 个 `sendMsg(int,Race,int)`（`HallOfTenacityInstance.java:265`、`ArenaOfTenacityInstance.java:246`）；`spawn(int,float,float,float,byte)` 覆写于 `DrakenspireDepthsQInstance.java:1563`、`DrakenspireDepthsInstance.java:1608`；`getNpc(int)` 覆写于 `DrakenspireDepthsQInstance.java:1576`、`DrakenspireDepthsInstance.java:1615`、`DragonLordRefugeInstance.java:766`、`AnguishedDragonLordRefugeInstance.java:773`、`TiamatStrongholdInstance.java:509`。
- 结论：B1 不能按“同名”直接删；必须按方法体 hash 分组，并保留所有本地遮蔽/覆写。

### 5.4 任务 XML golden 输入

- 手写 fixture 8 个：`src/test/resources/quest-definition-fixtures/{one,two,metadata-only,simplecollect-1103,simpleuseitem-1107,simpleitemplay-9623,simpleserialhunt-9622,simpletalk-1115}.xml`。
- 生产语料：`src/main/resources/aion/data/static_data/quest/definitions/quests/` 下 733 个 XML；`.../quest_definition_catalog.xml`；`quest_definition.xsd` / `quest_definition_catalog.xsd`。
- 真端任务表：`.../quest/retail/Quest_CombineTask.xml`、`.../quest/retail/quest.xml`；测试副本 `src/test/resources/aion/data/static_data/quest/retail/challenge_task.xml`（UTF-16）、`quest_random_rewards.xml`。
- 建议输出：`questId,file,nodeCount,transitionCount,eventTypes(sorted),actionTypes(sorted),compiledSha256`，另加失败语料 `file,expectedCode`。
- 已有 harness：`QuestDefinitionCompilerTest`、`QuestXmlDomainBlocksTest`（`compile` helper `:1062`）、`RetailMetadataEquivalenceGateTest`、`CombineTaskFamilyRowInventoryGateTest`；入口 `QuestDefinitionXmlCompiler.compile(InputStream)`、`QuestDefinitionDirectoryLoader.compile(ClassLoader)` `:36`。

## 六、Lombok 与 DI 基线

### 6.1 注解现状

| 注解 | 注解数 | 文件数 | 备注 |
|---|---:|---:|---|
| `@RequiredArgsConstructor` | 120 | 119 | 已大量使用，B2/B14 不重复造构造器 |
| `@AllArgsConstructor` | 216 | 214 | 多为值对象/内部数据类 |
| `@NoArgsConstructor` | 129 | 128 | 含 JAXB/反射/框架类 |
| `@Getter` | 1,386 | 870 | 多数类型级 |
| `@Setter` | 313 | 261 | 多数类型级 |
| `@Data` | 103 | 104 | **不新增**；现有类逐个排查 |
| Lombok `@Value` | 0 | 0 | 8 个 `@ValueSource` 是 JUnit，不是 Lombok |
| `@Builder` | 0 | 0 | 本轮不引入 |

### 6.2 注入现状

- `@Autowired` **123 处 / 33 个文件**；**字段注入 0 处**。
- 119 处是 `required = false` 的 package-private `void setX(...)`，其中 27 个文件在 lifecycle 包；这些是可选/生命周期依赖，不能改成必需构造器。
- 4 处是必需构造器注入：`GameShutdownRequest.java:28`、`GameAdminPanelShutdownRequest.java:34`、`AionTransportBoundary.java:32`、`AionServiceLauncher.java:63`。
- 0 处 `@Inject`/`@Resource`/`@Qualifier`。
- 现有 `@RequiredArgsConstructor` 已覆盖多数服务；本轮的增量目标只是“新增/改动的强制依赖用 `private final` + `@RequiredArgsConstructor`”，不是全库重写。

### 6.3 构造器转换清单

| 类 | 现状 | 判定 |
|---|---|---|
| `LegionService.java:73` | 5 参构造 `:142-149` 委托 6 参；`:150-156 safeWorld()` 可返回 null；`:158-160 getWorld()` 回退；6 参 `:173-190` 逐个 `Objects.requireNonNull`；字段 `world` 在 `:85` 早于 DAO `:126-130` | **保持手写**；Lombok 参数顺序会变成 `(World, 5 DAO)`，破坏 5 参委托、空检查与测试 NPE 文本 |
| `NativeQuestTableLoader.java:61` | 7 个 final 字段，`:215-229` 纯赋值且同序 | 可 `@RequiredArgsConstructor(access = PRIVATE)` 并删手写构造器；工厂 `:411` 不变 |
| `DataDrivenNativeRuntime.java:81` | `:542-596` 36 个纯赋值；但 `collectObjectsByNpcId:518`/`tableQuestIds:527`/`instanceLeaveRollbacks:535` 与构造器尾部顺序不一致 | 先移动字段顺序或改参数对象，再加 `(access = PRIVATE)`；`loadProduction():628`/`create(...)` 工厂不变 |
| `QuestXmlBlockExpander.java:22-23` | 空私有构造器 | 可换 `@NoArgsConstructor(access = PRIVATE)`（非注入转换） |
| `QuestService`/`TeleportService2` | 全静态、0 实例字段 | 不转换 |
| `PathService` | 构造器创建 `Semaphore`/线程池，8 个调用点 | 不转换 |
| `Player` | 构造器有 super/alloc/setup，2 个生产调用点 | 不转换 |
| `QuestEngine` | 构造器 `this` escape，38 个测试构造点 | 不转换 |
| `GeneralInstanceHandler` | 时钟副作用、反射、108 个子类 | 不转换 |
| `Battleground`/`InstanceEngine`/`AI2Engine`/`XmlDataLoader` | 无必需依赖；Lombok 只会生成 no-op 构造器 | 不转换 |

### 6.4 `@Data` 禁止清单

- `Player`：已有类型级 `@Getter/@Setter`，且作为 `Map`/`Set` 的 identity key（`RetailAreaEngine.java:41`、`RetailGroupControlEngine.java:129/275/263`）；加 `@Data` 会生成 `equals/hashCode/toString`，破坏身份语义。
- `Battleground`：可变、被 5 个类继承、手写 `setIsEvent`；`@Data` 会与继承/手写方法冲突。
- `EntityIdentitySemanticsTest.java:185` 有负向 `@Data` 夹具，说明测试已把“不要给实体加 @Data”作为契约。
- 其余 103 个 `@Data` 类：本轮不新增，也不主动移除；B2/B14 只处理 touched 类，且必须先过 `.agents/rules/lombok.md` 的 5 项排查。

### 6.5 `Player` 访问器实测

- `Player.java:133-134` 已有 `@Getter/@Setter`；202 个访问器样方法中，手写 getter 73、setter 66。
- 纯直读/直写 **81 个**（43 getter/38 setter，全部 public），是 B2 的安全候选。
- 命名与字段不匹配：`getCP`/`cp`、`getEquipedStigmaList`/`equipped_stigma`、`getResStatus`/`isResByPlayer`、`getPlayerAllianceGroup2`/`playerAllianceGroup`、`getProtectorInfo`/`protectorList`、`isInEditMode`/`edit_mode`、`getCurrentFlyPath`/`flyLocationId`、`setHurt` 等；这些不能直接删，否则 Lombok 生成名不匹配的方法会丢 API。
- 16 个 delegate getter（`getPlayerClass`/`getName`/`getAccessLevel` 等）保留。
- B2 的目标是“删除方法名与字段名匹配且无逻辑的纯访问器”，不是把 152 个访问器清零。

## 七、测试基线

### 7.1 汇总

| 指标 | 值 |
|---|---:|
| 测试类 | 1,089 |
| 测试数 | 4,392 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 9 |
| Surefire 累计耗时 | 198.039 s |
| Maven 退出码 | 0 |

- 命令：`mvn -q test`；工作树仅有一个未跟踪方案文档，无生产代码改动。
- 日志中有预期的 `ERROR` 诊断（AI2Engine、QuestEngine、AionServiceLauncher、BannedMacDaoImpl、ThreadPoolManager shutdown 等），但 Surefire XML 的 `failures/errors` 均为 0；这些是负路径测试/关闭诊断，不是失败。
- 历史“40–41 个失败类”快照已过时；后续批次以本次为干净基线。

### 7.2 Skipped（9）

| 测试类#方法 |
|---|
| `ItemTemplateShardSchemaTest#customOverrideValidatesAgainstSchemaWhenPopulated` |
| `QuestDialogMigrationEquivalenceTest#migratedDefinitionsPreserveCanonicalIr` |
| `CounterChainBriefingStageContractTest#briefingTalkClearsTheFlagInOneStepAndKillsStayGated` |
| `CounterChainBriefingStageContractTest#legacySavesMigrateOnEnterWorld` |
| `CounterChainBriefingStageContractTest#eachKillAdvancesOnlyItsOwnSlotInOrder` |
| `CounterChainBriefingStageContractTest#completionsGrantTheFullFixedRewardSet` |
| `CounterChainBriefingStageContractTest#everyClientRowOwnsItsCounterSlotAndTheBriefingFlag` |
| `CounterChainBriefingStageContractTest#journalNpcOwnersConvergeAndUnreachableLegacyOwnersAreGone` |
| `RetailSkillTemplateFileTest#generatedRetailTemplatesValidateAndLoadIntoSkillData` |

### 7.3 慢测试 Top 5

| 耗时 | 测试数 | 测试类 |
|---:|---:|---|
| 55.325 s | 3 | `EntityIdentitySemanticsTest` |
| 15.388 s | 5 | `QuestChainAcquireResourceGateTest` |
| 12.088 s | 12 | `AionBootApplicationTest` |
| 11.455 s | 2 | `AdminConsoleWebLayerTest` |
| 8.481 s | 3 | `NettyServerTest` |

## 八、B1 Refactor Card

### 8.1 范围与非目标

**B1 只做“基类已有能力可承载、已证明同体、无消息通道差异”的副本辅助方法。** 不改 `InstanceHandler` 接口，不新增 `@Service`，不改调度时间、取消语义、消息构造方式、覆写关系与可见性对外行为。

B1 拆三段，按顺序提交：

| 段 | 内容 | 预估删除 | 风险 |
|---|---|---:|---|
| **B1a** | `isInstanceDestroyed` 上移；`despawnNpc(Npc)`、`getNpcs(int)` 上移 | 约 420 行 | 低 |
| **B1b** | AI 的 `despawnNpc(int)`、`despawnNpc(Npc)` 上移 `NpcAI2` | 约 750 行 | 中 |
| **B1c** | `sp` 4 个重载与 `sendMsgByRace` 上移；`trackScheduledTask(Future<?>)` 保留任务列表取消 | 约 4,900 行 | 中 |
| **B1d** | `sendMsg(String)`、`sendMessage(int,long)` 上移；302 处 `doOnAllPlayers` 匿名类留到 B15 | 约 550 行 | 低 |

`sendMsg` 走 `NpcShoutsService` 的通道与脚本内 `new SM_SYSTEM_MESSAGE` 的通道不同，B1 只新增基类方法，不替换既有通道。

### 8.2 B1a 精确清单

**上移字段**：`GeneralInstanceHandler` 新增

```java
/** 副本是否已销毁 / whether the instance has been destroyed */
protected boolean isInstanceDestroyed;
```

删除副本处理器中的 **67 个字段声明**；其余 4 个处理器只引用、不声明，继续通过继承解析：

| 只引用不声明 | 继承来源 |
|---|---|
| `CrucibleChallengeInstance` | `CrucibleInstance` |
| `EmpyreanCrucibleInstance` | `CrucibleInstance` |
| `HarmonyTrainingGroundInstance` | `HarmonyArenaInstance` |
| `UnityTrainingGroundInstance` | `HarmonyArenaInstance` |

全库 82 个 `onInstanceDestroy()` 覆写中只有 1 个调用 `super.onInstanceDestroy()`；因此**不在基类 `onInstanceDestroy()` 里写 `isInstanceDestroyed = true`**。子类原有的 `isInstanceDestroyed = true` 赋值在删除字段后解析到继承字段，行为不变；从未赋值的处理器也保持原状。

**上移方法 1**：删除 73 个副本处理器中的

```java
private void despawnNpc(Npc npc) {
    if (npc != null) {
        npc.getController().onDelete();
    }
}
```

在基类新增：

```java
/**
 * 安全删除 NPC；null 时忽略。
 * Safely despawn an NPC; null is ignored.
 *
 * @param npc 目标 NPC / target npc
 */
protected void despawnNpc(Npc npc) {
    if (npc != null) {
        npc.getController().onDelete();
    }
}
```

**上移方法 2**：删除 16 个同体 `getNpcs(int)`，在基类新增：

```java
/**
 * 返回副本内指定模板的 NPC；副本已销毁时返回 null。
 * Return NPCs of the given template; null once the instance is destroyed.
 *
 * @param npcId NPC 模板 ID / npc template id
 * @return NPC 列表或 null / npc list or null
 */
protected List<Npc> getNpcs(int npcId) {
    if (!isInstanceDestroyed) {
        return instance.getNpcs(npcId);
    }
    return null;
}
```

**保留**：`CrucibleSpireInstance` 的覆写（额外判 `instance != null` 并返回空列表）；`despawnNpc(Npc)` 的 3 个 AI 副本（`MagePreceptorAI2`、`PriestAsmodiansPreceptorAI2`、`PriestElyosPreceptorAI2`）与 63 个 `despawnNpc(int)` 全部留到 B1b，进 `NpcAI2`。

### 8.3 B1a 行为不变量

1. `despawnNpc(null)` 仍不抛异常；非 null 仍调用 `onDelete()` 恰好一次。
2. `getNpcs` 在 `isInstanceDestroyed == true` 时仍返回 `null`；未销毁时仍委托 `instance.getNpcs(npcId)`。
3. 字段初始值仍为 `false`；`onInstanceCreate` 不重置；销毁后所有读取点看到 `true`。
4. 71 个文件的 `isInstanceDestroyed` 引用点真值表不变；4 个继承引用点仍解析到同一字段。
5. `CrucibleSpireInstance.getNpcs` 仍返回 `new ArrayList<>()` 而非 null。
6. `GeneralInstanceHandler` 的 public/protected 既有方法签名、`InstanceHandler` 接口、反射构造契约不变；新增成员不改变类初始化顺序（`creationTime` 仍先于字段默认值之后由构造器赋值）。

### 8.4 B1a 验收

| 项 | 期望 |
|---|---|
| `despawnNpc(Npc)` 定义 | 76 → 4（B1a 后：基类 1 + AI 3；B1b 再把 AI 3 收为基类 1） |
| `getNpcs(int)` 定义 | 17 → 2（基类 1 + `CrucibleSpireInstance` 1） |
| `isInstanceDestroyed` 声明 | 67 → 0（基类 1 个字段） |
| 全库 `new GeneralInstanceHandler`/子类反射构造 | 不变 |
| 编译/lint | 无新增 warning；无未使用 import |
| 聚焦测试 | `InstanceHandler*`、`*Instance*Test`、`GeneralInstanceHandler*` 全绿 |
| 全量测试 | 相对 B0 的 4,392/0/0 无新增 failure/error |

### 8.5 B1b/B1c/B1d/B2/B3/B4 执行与 B15 预告

**B1b 已完成并提交（2026-11-30，`744866439`）**：`NpcAI2` 新增 `protected void despawnNpc(int)` 与 `protected void despawnNpc(Npc)`；删除 AI 侧 63 个 `despawnNpc(int)` 与 3 个 `despawnNpc(Npc)`，清理 106 个未使用 import。3 个 `AI2Actions.killSilently(this, npc)` 变体保留并改名为 `despawnNpcSilently`，2 个无参硬编码 ID 方法保留。共 72 个文件、+63/−758 行；IDEA build 通过，`PriestAI2Test` 1/1、`RetailWindstreamEngineTest` 1/1 通过。

**B1c 已完成并提交（2026-11-30，`3b2e47f2e`）**：`GeneralInstanceHandler` 新增 4 个 `sp(...)` 重载（6/8/9 参与 walker）、`sendMsgByRace(int,Race,int)`、`trackScheduledTask(Future<?>)` 钩子；删除 113 个 `sp` 与 82 个占位方法（共 195 个），29 个任务列表类覆写钩子，52 个文件清理未使用 import。`ShugoImperialTombInstance` 保留自定义生命周期但改为 `@Override` 返回 `Future<?>`；`CrucibleChallengeInstance`/`EmpyreanCrucibleInstance` 的 3 个 private `sp` 改名 `scheduleSpawn`（73+281 个调用点同步）。共 86 个文件、+806/−4,984 行；IDEA build 通过，`ArenaOfTenacityInstanceTest` 1/1、`BeshmundirTempleInstanceTest` 1/1、`FissureOfOblivionInstanceTest` 4/4、`TalocsHollowInstanceTest` 3/3、`ShugoImperialTombInstanceTest` 6/6 通过；全量测试 4,392/0 failures/0 errors/9 skipped，与 B0 基线一致。

**B1d 已完成并提交（2026-11-30，`5d6eb47c2`）**：`GeneralInstanceHandler` 新增 `sendMsg(String)` 与 `sendMessage(int,long)`；删除 28 个 `sendMsg(String)` 与 14 个 `sendMessage(int,long)`，共 42 个方法、30 个文件、+70/−556 行。`LinkgateFoundryInstance` 的 lambda 版与匿名 `Visitor` 版语义一致，一并收敛。IDEA build 通过，`TalocsHollowInstanceTest` 3/3 通过；提交共 32 个文件、+86/−568 行（含 2 个 docs）。

**B2 已完成并提交（2026-11-30，`6d51ba7d3`）**：Player 的 202 个访问器样式方法中识别 78 个纯直读/直写；采用“字段改名使 Lombok 生成名与现有公共方法同名”的 API 归一化路线，删除 62 个手写访问器、重命名 26 行字段声明，并同步 `VisibleObjectSpawner.java:957`、`PetSpawnService.java:137` 的 `setToyPet` 调用。为保护反射/测试契约，`playerCommonData`/`regularWarehouse` 及其 `getCommonData()`/`getWarehouse()` 保留；`getAdminTeleportation`、`getResStatus`/`setPlayerResActivate`、`getIsFlyingBeforeDeath`/`setIsFlyingBeforeDeath`、`isInEditMode`/`setEditMode`、`isInResPostState`/`setResPosState`、`setUnWispable`/`setWispable`、`setIsThieves`、`setSprintMode`、`setBonus` 保留为非标准 API。共 3 个文件、+38/−325 行；IDEA build 通过；全量测试 4,392/0 failures/0 errors/9 skipped，与 B0 基线一致。

**B3 已完成并提交（2026-11-30，`f7713e3`）**：B3A 新增 `QuestXmlDom`，把 16 个近重复 helper 中的 11 个收敛为 5 个（`child`/`children`/`requiredAttribute`/`requiredInt`/`fail`），5 个专用 helper 保留；`QuestDefinitionXmlCompiler`/`QuestDefinitionCatalogManifest` 的 parser 与 6 个 SAX override 收敛到 `QuestXmlDom.documentBuilder(Schema)`；`QuestXmlBlockExpander` 仅委托 `child`/`children`。B3B 把 `RetailAiDefinitionLoader` 实际 12 个 open/parse 方法统一为嵌套 `XmlBody<T>` + 两个 `readXml`，保留 factory 在 try 外创建、`reader.close()` 在 body 后而非 finally、12 个失败前缀逐字不变。验证：IDEA build 通过；`RetailAiDefinitionLoaderTest` 6/6、`QuestDefinitionCatalogManifestTest`、`QuestDefinitionCompilerTest`、`QuestXmlDomainBlocksTest` 均通过；`ProductionCatalogWhitelistVerificationTest#verifyProductionCatalogWhitelist` 输出 707/0/0/0。提交 5 个文件、+206/−208。

**B4 已完成并提交（2026-11-30，`bbacbe0`）**：`DaoValues.intValue(Integer)` 替换 10 个 DAO 的私有同体方法（83 个调用点）；`DaoErrors.logDataAccessFailure(Logger,DataAccessException)` 替换登录服 5 个 DAO 的 9 处精确 G1 catch（`BannedIpDaoImpl` 2、`BannedMacDaoImpl` 2、`SvstatDaoImpl` 3、`GameserverDaoImpl` 1、`AccountDataDaoImpl` 1）。`writeS` 4 变体/3 种 null 契约、`toInt(Object)` 单例、事务边界与查询链均未合并。IDEA build 通过；提交 19 个文件、+95/−117。

**B5 已完成并提交（2026-11-30，见 `git log`）**：新建 `AbstractIlluminaryObeliskInstance`（510 行），把原两个各 1,442 行的同构类收敛为 18 行数据子类；嵌套 `SpawnPoint`/`ObeliskVariant`/`ShieldArea`/`Stage` records，四区域按 East/West/South/North，`STAGES` 保持 120/240/360/480s。保留 `onEnterInstance` 再调 `super.onInstanceCreate`、`videoRace` null、1s Future 被 30s 覆盖、`onInstanceDestroy` 不取消 wave Future、`onDie` 用模板 ID、`onExitInstance` 原缺 `@Override` 等 quirk。IDEA build 通过；`IlluminaryObeliskInstanceDataTest` 3/3、`IlluminaryObeliskStagePlanTest` 1/1、`IlluminaryObeliskRegistrationTest` 3/3、`IlluminaryObeliskPairParityTest` 2/2、`ModelCollectionImplementationTest` 类级通过；`ModelCollectionImplementationTest.java:232` 已加入基类路径。

- **B15**：302 处 `doOnAllPlayers(new Visitor<>(){...})` 只做局部 lambda 化，不跨类抽基类；Hall/Arena 两个无调用的 `sendMsg(int,Race,int)` 与其余死代码一起评估删除。

### 8.6 回滚

B1a 单独一个提交；若全量测试出现任何新增 failure/error，`git revert` 该提交即可回到 B0 基线。B1b/B1c/B1d 各自独立提交，不混合字段上移与调度语义改动。B2 单独提交；若全量测试出现新增 failure/error，`git revert` B2 提交即可回到 B1d 的 Player API。

## 九、待确认与风险

1. **B1a 字段上移的前提已核对，但“不写基类 `onInstanceDestroy`”是硬约束**：82 个 `onInstanceDestroy()` 覆写中只有 1 个调用 `super`。若在基类写 `isInstanceDestroyed = true`，其余 81 个覆写不会执行该赋值，反而制造“看似统一、实际不一致”的假象。B1a 只上移字段，不改变销毁钩子的调用链。
2. **B1a 删除的是 67 个声明，不是 67 个文件**：71 个文件引用该字段，其中 4 个只引用、不声明，必须靠继承解析；字段必须是 `protected`，不能是 package-private。已验证没有直接 `getDeclaredField("isInstanceDestroyed")` 反射依赖；`ShugoImperialTombInstanceTest` 的 `setField` 会沿 `getSuperclass()` 查找，字段上移后仍可用。
3. **B1c 的 `Future` 语义已按钩子保留**：29 个任务列表类覆写 `trackScheduledTask(Future<?>)`，基类 `sp`/占位方法调度后立即登记；`KamarBattlefieldInstance`/`AshunatalDredgionInstance` 的 `stopInstanceTask()` 仍按原列表 `cancel(true)`。Shugo 的自定义生命周期通过 `scheduleTask` 返回 `Future<?>` 保留，不能被基类默认钩子替代。
4. **占位方法已按 3 种形态核对**：67 份匿名类同体、3 份 lambda、13 份任务变体均验证为同一消息/延迟语义后删除；`ShugoImperialTombInstance` 因 `currentWaveTasks`/`lifecycleGeneration` 例外保留为 `@Override`，`HallOfTenacityInstance`/`ArenaOfTenacityInstance` 的 `sendMsg(int,Race,int)` 无调用者，留到 B15 与死代码一起评估。
5. **`sp` 的形态已收敛为 4 个基类重载**：28 份 6 参包装器、28 份 8 参包装器、28 份 walker（含 Shugo 1 份非 final 签名）和 28 份 9 参模板；3 个 private Crucible 变体改名 `scheduleSpawn` 保留，不参与基类收敛。
6. **`AggressiveNpcAI2` 的 golden 必须按 24 个 switch 处理**：旧计划写“7,183 个 case、一个 switch”，实测是 24 个顺序 `switch(getNpcId())`、7,182 个 case 标签、7,152 个唯一 npcId、24 个 skillId；四个大块各 1,582/1,513/1,624/1,724 个直接 case，10 个 npcId 重复出现在四个大块并获得四个 buff 的语义必须保留。
7. **XML golden 的覆盖面**：8 个 test fixture + 733 个生产 quest XML + catalog/XSD + UTF-16 `challenge_task.xml`；B3 的等价性不能只抽样 20 个文件，必须全量编译并比较 `questId/file/nodeCount/transitionCount/eventTypes/actionTypes/compiledSha256`。
8. **`SM_INSTANCE_SCORE` 的 36 个 mapId/22 个 case 组**：`fillTableWithGroup` 是 Dredgion 专用，6 个 `*Table(Race)` helper 虽同构但不能与它合并；golden 必须逐 mapId 比较写入字节序列，而不只是“类能编译”。
9. **测试基线为全绿**：后续任何 failure/error 都是新增回归，不再有“历史失败”豁免；9 个 skipped 在涉及对应领域时必须单独核对，不能把 skipped 当通过。
10. **B0 临时产物不提交**：`/tmp/aionemu-b0/`、`target/surefire-reports/`、`target/` 全部忽略；CSV/golden 若要长期保留，转成测试资源并单独评审，不能直接塞进 `docs/` 或 `scripts/`。

## 十、B0 结论

B0 已完成，可作为 B1 的干净起点：

- 静态基线、重复分组、golden 资产、Lombok/DI 清单、测试基线五项均有可复现数据；关键数字已回填方案文档，旧的 67 个 >1000 行、84/73/32/17 重复组、152→0 访问器等估算已按实测修正为 66、83/76/119/21、81 个纯访问器。
- B1a 的范围、字段/方法上移位置、4 个继承引用点、82 个销毁覆写与 1 个 `super` 调用均已核对；B1a 不改 `InstanceHandler` 接口、不改消息通道、不改调度语义。
- 未修改任何生产代码（B0 时）；B1a/B1b/B1c 已随后执行，执行结果见方案文档 B1 状态。

**下一步**：B1a 已完成（`GeneralInstanceHandler` 加字段/两个方法 → 删 67 个字段声明与 73 个 `despawnNpc(Npc)` → 保留 `CrucibleSpireInstance.getNpcs`），B1b 已完成并提交（AI 的 `despawnNpc(int)`/`despawnNpc(Npc)` → `NpcAI2`，3 个 killSilently 变体改名保留），B1c 已完成并提交（`sp` 4 个重载/占位方法 → `GeneralInstanceHandler`，29 个任务钩子，195 个方法删除，build + 5 个聚焦测试 + 全量 4,392/0/0/9 通过，`3b2e47f2e`）；B1d 已完成并提交（`sendMsg(String)`/`sendMessage(int,long)` → 基类，42 个方法删除，build + `TalocsHollowInstanceTest` 3/3 通过，`5d6eb47c2`）；B2 已完成并提交（Player 62 个访问器删除、26 行字段重命名，build + 全量 4,392/0/0/9 通过，`6d51ba7d3`）；B3 已完成并提交（`QuestXmlDom` + 12 个 loader open/parse 收敛，build + 707/0/0/0 + 4 个聚焦测试通过，`f7713e3`），B4 已完成并提交（`DaoValues`/`DaoErrors`，build 通过，`bbacbe0`），B5 已完成并提交（`AbstractIlluminaryObeliskInstance` + 两个 18 行数据子类，build + 9 个聚焦测试 + `ModelCollectionImplementationTest` 通过）；B6 评估后跳过（Fissure 两版不是纯常量差异，Boss 召唤链/warp/表形状不同，保留现状）；B8 已完成并提交（`AggressiveNpcAI2` 7,463 行 → 136 行 + `AggressiveSpawnSkills` 1,082 行区间表，7,182 case → 2,011 区间，build + 4/4 测试通过）；B8b 已完成并提交（职业 AI 生成技能表 `ClassAiSpawnSkills`，Invisible 169/169、Ranger 195/195、Mage/Priest 特例补齐，build + 4/4 + `PriestAI2Test` 1/1 通过）；B7 评估后跳过（Drakenspire Q 版种族入场/任务 NPC/onDie 分支不同构）；B13 已完成并提交（Player 四个 PvP/攻城关系方法委托 `PlayerPvpRules`，build + `PlayerPvpRulesTest` 10/10 + `PlayerAggroLevelTest` 3/3）；B14 第一刀已把 rank/appointment 移入 `LegionMembers`（`LegionService` 1,461→1,132，含 invite/公告/设置/生命周期流，build + `LegionServiceTest` 3/3）；传送入口策略已移入 `TeleportEntryRequirements`（`TeleportService2` 1,331→1,037，6 个传送测试全绿）；任务奖励结算已移入 `QuestRewards`（`QuestService` 1,374→1,099，build + `QuestServiceRetailEventTest` 2/2 + `QuestServiceCanonicalMetadataTest` 2/2 + `QuestServiceManagedTimerTest` 5/5）；任务接取条件已移入 `QuestStartConditions`（`QuestService` 1,099→963，build + `QuestServiceCanonicalMetadataTest` 2/2 + `SimpleCombineTaskNativeFamilyGateTest` 14/14 + `NativeNearbyQuestAxisGateTest` 6/6）；任务启动流程已移入 `QuestStartFlow`（`QuestService` 963→833，build + `EventQuestNativeMaintenanceTest` 6/6 + `QuestServiceRetailEventTest` 2/2 + `NativeQuestStartPortTest` 11/11）；任务放弃流程已移入 `QuestAbandonService`（`QuestService` 833→772，build + `QuestServiceCanonicalMetadataTest` 2/2 + `QuestMutationPlannerTest` 全部通过）；任务掉落装配已移入 `QuestDrops`（`QuestService` 772→597，build + `QuestServiceCanonicalMetadataTest` 2/2 + `Quest18501InteractionObjectTest` 2/2 + `QuestMetadataFieldMappingTest` 1/1 + `DataDrivenNativeRuntimeGateTest` 50/50 + `SimpleUseItemNativeFamilyGateTest` 15/15）。任务道具检查已移入 `QuestItemChecks`（`QuestService` 597→519，build + `Quest1006InventoryGuardTest` 2/2 + `QuestServiceCanonicalMetadataTest` 2/2）；路径形状压缩已移入 `PathShaping`（`PathService` 1,321→1,198，build + `PathServiceCompressionTest`/`PathServiceConcurrencyTest` 通过）。军团仓库域已移入 `LegionWarehouseOperations`（`LegionService` 1,132→1,131，build + `LegionServiceTest` 3/3）；请求分发已移入 `LegionRequests`（1,131→1,077，build + 3/3）；缓存域已移入 `LegionCache`、资料域已移入 `LegionProfile`（1,077→1,031，build + `LegionServiceTest` 3/3）。B14 军团域已收敛到 1,031 行（缓存/资料域已拆）；B15 首个切片已修复 5 处丢失 cause 的错误日志（build 通过）；B15 副本调度匿名类已把 `ShugoImperialTombInstance` 的 41 处 `Runnable` 改为 lambda（1,350→1,064，build + `ShugoImperialTombInstanceTest` 6/6）；并把 7 个小副本的 28 处 `Runnable` 改为 lambda（净 −168 行，build + `ArenaOfTenacityInstanceTest` 1/1）；`BastionOfSoulsInstance` 的 15 处 `Visitor` 已改 lambda 并把参数改名 `member`（1,674→1,554，build 通过）；4 个储藏室副本的 52 处 `Visitor` 同样改为 `member` lambda（净 −416 行，build 通过）；另有 6 个副本的 46 处 `Visitor` 改为 `member` lambda（净 −368 行，build 通过）；巨龙/事件副本 8 文件 32 处同改（净 −234 行，build + Drakenspire 3 个测试 10/10 通过）；试炼/裂隙/帝王宝库 3 文件 12 处同改（净 −111 行，build + Fissure 5/5 通过）；永恒堡垒 4 处同改（净 −39 行，build 通过）；燃烧神殿 5 处同改（净 −53 行，build 通过）；封印银之庄园 5 处同改（净 −53 行，build 通过）；欧菲丹/卡玛尔/铁壁/常青战场 4 文件 16 处同改（净 −148 行，build 通过）；EngulfedOphidanBridge / EmperorTrillirunerkSafe 2 文件 8 处同改（净 −76 行，build 通过）；DarkPoeta 4 处同改（净 −39 行，build 通过）；FireTemple 3 处同改并抽 `announceKromede(int)`（净 −27 行，build 通过）；SulfurTreeNest 3 处 + 1 个调度改 lambda（净 −34 行，build 通过）；KumukiCave 3 处同改（净 −25 行，build 通过）；DrakenseerLair 3 处 + 1 个调度改 lambda（净 −47 行，build 通过）；HallOfTenacity 3 处同改（净 −28 行，build 通过）；ContaminatedUnderpath 3 处同改（净 −14 行，build 通过）；Aturam 3 处同改并合并同构分支（净 −31 行，build 通过）；EmpyreanCrucible 3 处 + 1 个调度改 lambda（净 −34 行，build 通过）；Sanctum/Pandaemonium/HarmonyArena 各 2 处同改（合计净 −55 行，build 通过）；Danuar 三版各 4 处同改（净 −123 行，build 通过）；B12 首个切片已合并 `PositionUtil` 正/背面角度容差逻辑并改为不可实例化工具类（build 通过）。B15 的 `doOnAllPlayers` 匿名访问者已清零（32 文件 141+/490−，Kisk 手工收尾，build + KiskServiceTest 1/1 + Drakenspire 10/10），剩余 B15 线程池 LS 副本，B12 `NpcMoveController` 参数对象/移动策略仍高风险待验证；B9（`SM_INSTANCE_SCORE` 注册表，需字节 golden）、B10（Crucible onDie）、B11（DataDrivenNativeRuntime）暂缓。

**复杂条件规则**：条件特别复杂（多级 `&&`/`||`、重复取值、深层否定、跨分支重复）时必须提取为独立判断方法，方法名说明“判断什么”（如 `shouldWriteLegionInfo`），方法体用 guard clause/早返回/`switch`；保持原短路顺序与副作用；不得只做 lambda 收敛而留下复杂条件。 已落地样本：`SM_PLAYER_INFO.java` 的 `shouldWriteLegionInfo(Player)`，先判断 `!isLegionMember()` 早返回，再返回 `!isBandit() || !isFFA() || getBattleground() == null`（build 通过，`PlayerInfoTimeTest` 2/2）。

**B15 访问者收尾（2026-12-02）**：`doOnAllPlayers(new Visitor<>(){...})` 从 54 处降至 **0**；本轮 32 文件 141+/490−（净 −349 行），覆盖 GeneralInstanceHandler、Aturam/Drakenspire 两版、Padmarashka/RightWing/SealedDanuar/CrucibleChallenge/HallOfTenacityReward/BattlefieldUnion，以及 21 个单点文件与 Kisk。Kisk 的 `visit(Player object)` 参数名特殊，手工改为 `object ->`。build 通过；`KiskServiceTest` 1/1、Drakenspire 三个测试 3/3+5/5+2/2。

**B12 巡逻移动（2026-12-02，聚焦验证通过）**

相对 `a931fd178`，`NpcMoveController.moveToLocation(float, float, float, float, float[][])` 从 209 行缩至 154 行。朝向更新、贴地短段目标计算、地表采样条件和单步高度修正各自独立。控制器的 public/protected 声明逐项比对一致。

`walkerKeepsTurningOnSuccessiveStepsTowardTheSameWaypoint` 连续两次走向同一航点，验证世界中的朝向字节依次为 4、8，第二个移动包从当前步位置指向前视点。`groundHeightCorrectionLimitsEachStepInBothDirections` 验证上下坡均按步长限幅，小落差一次贴地。IDEA 编译通过，`NpcMoveControllerPathTest` 69/69、`NpcMoveControllerWalkStreamTest` 11/11 通过。两类测试均无跳过。

## 2026-12-02 重复代码与行为基线

- 计分包的 37 份完整载荷摘要来自提取前的生产实现。`SMInstanceScoreMapTest` 额外用 18 组输入独立断言门槛前一分及恰好达标时的物品 ID、数量、空槽和总长度。首个空奖励占 5 个整数，第二个占 3 个整数，实际获奖长度由玩法决定。
- 天界熔炉的 143 个死亡 ID 与原分派逐项匹配，144 个 NPC 的分值与旧表一致。NPC 217507 保留阶段判定及查询短路顺序。第七阶段的 8 名教官中仅 3 名在切换回合前额外直接发清场消息。
- 两张活动防御地图保留原公开类型和 `@InstanceID` 注册。对照合并前的两个实现，所有 91 条刷怪记录的 NPC、坐标、朝向、延迟、路线及所在调度批次完全一致。每次调度后仍更新该阶段持有的取消句柄。
- 登录服按 scheduled、instant、long-running 顺序发起关闭，游戏服额外处理 work-stealing。复用前后都保留首次 5 秒、第二次 10 秒的等待及中断恢复，网络服的两次 2 秒等待单独保留。
- 全量构建检出军团权限入口遗漏。恢复原公开签名后，更新任务放弃源码检查，分别验证公开门面转发和实际元数据、动作路由。判空审计遍历全部生产 Java 文件，光之柱删去两处无用读取、活动地图合并一处调用后，消费点数量从 79 变为 76，允许未判空的清单仍为空。

- 7 个阵营战场共用 `FactionBattlefieldInstance`。准备阶段最后一毫秒显示 1，90 秒时切换到比赛时长，比赛截止前一毫秒显示 90,001，截止时显示 0。开场按单个收件人依次发送类型 7、3、7、11。入场与开场测试检查实际玩家连接队列，另覆盖同一对象 ID 的两个不同玩家实例。和谐竞技场按队伍分组并使用类型 10，单独实现。
- 11 个个人奖励类的领奖状态已集中到 `ClaimableInstancePlayerReward`，其中 8 个从 `AbyssPointPlayerReward` 取得深渊点数访问器。与提取前的 class 文件逐类核对，可访问方法及其 JVM 描述符一致。
- 命名检查覆盖类、方法、字段、参数和局部变量。熔炉用 `SpawnedWave` 和 `findSpawnedWave` 表示已生成的一波 NPC 及其查找。活动地图的 `scheduleFirstDefenseWave`、`firstWaveVampireKills`、`PREPARATION_DELAY_MS` 分别表示调度、击杀计数和以毫秒计的准备期。计分包的 `playerStatus` 与 `playerRaceId` 遵循字段和参数命名，地图注册以及协议格式由现有注册与完整包测试核对。

- 12 个副本实现共用 `TimedScoreInstance`。原名 `prepareTimerSeconds` 的字段实际传给毫秒调度器和计分包，统一为 `PREPARATION_DELAY_MS`。9 个实现为 60,000 毫秒，黑暗普埃塔与秘密军需工厂为 120,000 毫秒，污染地下通道普通版为 180,000 毫秒。准备任务正常完成后仍可从门开始正赛，取消后则不可。
- 31 个副本类的 35 份私有取消方法合并为 `GeneralInstanceHandler.cancelScheduledTasks`，75 个调用点仍传入各自原有的任务集合。专项测试验证依登记顺序跳过 null，对已完成及重复登记的句柄仍调用 `cancel(true)`。天塔独有的 `!isDone()` 条件保留在其处理器中。
- 最终版本经 IDEA MCP 检查 93 个改动的 Java 文件，error 级诊断为 0。34 个文件仍有 204 个疑似重复标记，计数含重叠位置。Maven 离线全量打包 `mvn -o -B package` 成功，当次 1,094 份 Surefire 报告共 4,452 项测试，失败 0、错误 0、跳过 9。产物为 `target/AionEmu.jar`。

## 2026-12-07 收尾批次与最终验证

上面的 4,452 项测试是 2026-12-02 的历史快照。当前分支从 `a931fd178` 累计 16 个提交，132 个 Java 文件发生变化，净减少 9,237 行（+8,651 / −17,888）。提交顺序如下。

| 提交 | 范围 |
|---|---|
| `6afe2f7` | 共享线程池关闭、准备计时、任务取消与判空闸门 |
| `a224b11` | `SM_INSTANCE_SCORE` writer、战场/阵营/评级/领奖奖励模型 |
| `3acb492` | 11 个副本奖励与 11 个玩家奖励类共用基类 |
| `8421a93` | `FactionBattlefieldInstance`、`FactionScoreInstance`、`DredgionInstance`、`EventDefenseInstance` |
| `92ea0cf` | 7 个战场、4 个德雷得奇安及多张副本脚本的数据化 |
| `8eea593` | 原生任务运行时、奖励窗口与放弃流程 |
| `f9302a3` | `NpcMoveController` 巡逻朝向与地形修正拆分 |
| `e11218d` | 全局 Java 优化规则 |
| `000082c` | `AbstractShugoEmperorVaultInstance`，两个地图子类缩至 19/20 行 |
| `1b73fcc` | 删除无引用字段、重复覆写与无用击杀者读取 |
| `3b48127` | 防御战共享战利品表、活动奖励共享、局部 rank 与空回调清理 |
| `a01cec4` | 遗忘裂隙两版共用生命周期、数据表与刷怪序列 |
| `a081558` | 遗忘裂隙重构结果文档 |
| `4f5655e` | 副本冲锋调度共享与石矛高地轮次收敛 |
| `6a24968` | 阿图拉姆天空要塞两版共用生命周期与坐标助手 |

### 奖励与地图脚本

- 阿图拉姆天空要塞普通版与活动版共用 `AbstractAturamSkyFortressInstance`。三个首领仍随机装备；普通版随后按 `Rnd.get(1,5)` 追加随从契约或 `190200000`，活动版在 `dropsMinionContracts()` 返回 `false` 时跳过第二次随机。两个入口类分别只剩 17 和 18 行。
- `AbstractAturamSkyFortressInstance` 保留两版原共有的首领掉落、死亡分派、三个飞行环、离场与登出清理、物品使用和过场动画。原 `onEnterInstance` 先调用 `super.onInstanceCreate(instance)` 再重新取门的历史顺序没有改动。两版各自只写不读的任务字段和 `trackScheduledTask` 覆写已删除，销毁回调仍只设置销毁标记并清空 movies、doors。
- `GeneralInstanceHandler.positionOf(Player, Npc)` 在玩家可归属时返回玩家坐标，否则回退 NPC 坐标。阿图拉姆基类和镜像庇护所共用该方法；镜像庇护所删除了未使用的箱子索引和恒为 `false` 的 `despawn` 参数。
- 判空守卫 `GetMostPlayerDamageNullGateTest` 把 `positionOf` 登记为可空容忍方法。因两版阿图拉姆合并为一份死亡处理，`getMostPlayerDamage` 消费点从 68 降至 67，最低扫描数同步下调并在注释中记录原因。
- 7 个阵营战场和 4 个德雷得奇安共用得分规则。击杀者的分数先于死亡者扣除，同地图、同副本且距离小于 `GROUP_MAX_DISTANCE` 的存活小队成员参与按人数整数平分。追分倍率在 1000 与 3000 分差处变为 1.5 与 10。常青峡谷的基础击杀分为 10，其余十张地图为 60。
- 5 个战场在更新包后按分数封顶。常青峡谷与地标地图不封顶。德雷得奇安保留龙族个人击杀、仅个人 PvP 击杀、死亡动画与弹框、60 秒准备及 60 分钟结束。
- `DredgionDefenseRewards` 用五档数据表替代伏魔殿与圣所各 50 行的奖励分支。普通补给箱依次为 `188055689..188055693`。主模块 `220866` 已摧毁时，五档分别追加 `188055699`×3 + `188055700`×2、`188055701`、`188055702`、`188055703`、`188055703`。两张地图仍使用各自的 950 与 949 过场。
- `EventDefenseInstance` 的 S/A/B 档奖励统一为 25,000 / 15,000 / 10,000 点及 `188058265..188058267`，没有新增或删除等级。
- 术古金库与皇帝保险箱共用 `AbstractShugoEmperorVaultInstance`。皇帝保险箱减少 `162002031..036`、查询 `162002079..084` 的历史映射被原样保留，没有按直觉修正。
- 7 个副本中只服务单次计算的 `private int rank` 字段改为 `checkRank` 局部变量。石矛高地的空 `onDropRegistered` 与 12 个地图的空掉落回调一并删除。

### 静态与动态验证

- 最终源码用 IDEA MCP 复检 115 个此前改动的 Java 文件及本批新增文件。error 级诊断为 0。剩余 warning 主要是未使用告警的假阳性（`@InstanceID` 反射注册）、只读历史 API、单参数常量提醒，以及一定数量的弱重复标记。数量没有清零，不能把“无 error”表述为“无告警”。
- 阿图拉姆批次专项命令 `mvn -o -B -Dtest=AturamSkyFortressRegistrationTest,SharedRushToPlayersTest,InstanceTaskCancellationTest,TimedScoreInstanceTest,IlluminaryObeliskRegistrationTest,ModelCollectionImplementationTest,FissureOfOblivionInstanceTest,FactionScoreInstanceTest,FactionBattlefieldInstanceTest,SMInstanceScoreMapTest test` 通过 105 项，无失败、错误或跳过。
- 阿图拉姆批次全量命令 `mvn -o -B package` 为 `Tests run: 4470, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`。产物为 `target/AionEmu.jar`，大小 64,649,588 字节。
- 未启动或停止服务端进程，未创建 worktree。

### 保留项

- `FissureOfOblivionInstance` 与 `Opportunity_FissureOfOblivionInstance` 已共用 `AbstractFissureOfOblivionInstance` 的生命周期、结算、房间进度、奖励怪刷新与 warp。两版奖励怪 ID 表形状、等级越界策略、主副本 Boss_Base 召唤链、消耗品掉落范围和最终 Boss 控制器清理范围仍按原样分开。IDEA 对这组四个文件复检为 0 条 warning/error。
- `StonespearReachInstance` 的四段波次已完成参数化，四个入口共用 `startRaidSchedule`，第一轮开门、倒计时、删门与守护石消息顺序保持不变；六段调度延迟使用具名常量。该文件从 918 行降至 692 行。
- 13 个副本的“延迟一秒冲向副本内每名玩家”已上移为 `GeneralInstanceHandler.scheduleRushToPlayers`，各调用点保留自己的空值守卫。`SharedRushToPlayersTest` 锁定 `protected final` 契约并审计 13 个调用点不再直接操作 `setTarget` 或 `moveToTargetObject`。
- `BastionOfSoulsInstance` 的巡逻推进、`TheEternalBastionInstance` 的连续 `moveToForward` 行，以及 `Simple*Handler` 中的索引构建仍有弱重复或可继续收敛处。
- `PandaemoniumInstance` / `SanctumInstance` 的长行与 1,000 分以下历史注释、以及 `DataDrivenNativeRuntime` 的若干接口约定参数，没有为追求零告警而删除。

## 2026-12-08 副本脚本复查与神性之塔共享基类

2026-12-08 的批次从 `a931fd178` 后的 `dev` 分支继续，累计 54 个提交、281 个 Java 文件，`git diff --shortstat` 为 +14,452 / −28,779。最近八个提交聚焦副本处理器。

| 提交 | 验证与行为 |
|---|---|
| `2c2c4f093` | 两版遗忘裂隙删除重复的按模板删除 NPC 覆写，统一走共享删除助手 |
| `5e729d80c` | 伦图斯基地两版共用倒地战斗员的延迟替换，2 秒刷新、1 秒清理和坐标守卫保持不变 |
| `48e0387e1` | 14 个入场钩子删除重复的 `super.onInstanceCreate(instance)` 调用，其中 Esoterrace 的空钩子一并删除 |
| `af17aca0d` | 23 个副本脚本把 `movies` 字段与 `sendMovie` 实现交给 `GeneralInstanceHandler`，保留各文件原有的清理时机 |
| `2d52c7632` | 删除钢耙号、乌达斯神殿、以太矿脉、空裂谷、火焰神殿、神性之塔两版、深渊碎片两版等未使用击杀者读取；删除三个只写不读的任务集合；火焰神殿掉落改为数据表 |
| `f205e0299` | 新增 `addPlayerDrop` 契约检查 |
| `fdae9844e` | 修正神性之塔首领包的所有权，首个 `188058413` 仍为无归属登记 |
| `aac188169` | 抽取 `AbstractDivineTowerInstance` |

### 神性之塔共享基类

`DivineTowerInstanceL` 与 `DivineTowerInstanceD` 在抽象前逐行差异只有实例 ID、类名和最终首领 NPC。新基类承载：

- 入场触发 `248024` 与四只突击舱怪的 1,000–2,500 毫秒延迟。
- 四道门 `248440..248443` 的触发计数与对应女巫 `248437` 刷新位置。
- 四波舱门怪、墙壁删除与首领 `248025` 的最终 NPC（光明 `806731`、黑暗 `806732`）。
- 首领掉落的 `188058413` 无归属包、`152012758`×3、两档 `168300002/168300005`、四档护甲和两档武器。
- 销毁时设置 `isInstanceDestroyed`。

两个入口类现在各 12 行，只保留 `@InstanceID` 和 `bossNpcId()`。`DivineTowerInstanceTest` 4 项覆盖实例 ID、基类抽象状态与无注册、首领 ID、四道门计数，以及两个入口不再声明 `onDie` 和 `onDropRegistered`。

### 验证与剩余项

- 神性之塔批次专项 `DivineTowerInstanceTest,SharedRandomDropTest,SharedDeleteNpcTest,ModelCollectionImplementationTest` 为 28 项通过。
- 入口共享批次专项 52 项和后续批次 54 项均通过，0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package` 为 4,518 项测试、0 失败、0 错误、9 跳过，`BUILD SUCCESS`。产物 `target/AionEmu.jar` 61 MB，包含 `AbstractDivineTowerInstance`、`DivineTowerInstanceL` 和 `DivineTowerInstanceD`。
- IDEA MCP 对 138 个副本处理器分批复检，error 级诊断为 0。剩余 warning 仍包括 `@InstanceID` 反射注册导致的“类从未使用”假阳性、单参数常量提醒，以及 `DrakenspireDepths`、`ShugoImperialTomb`、`RentusBase` 等双胞胎或长波次文件中的弱重复标记，数量没有清零。
- `GetMostPlayerDamageNullGateTest` 的最低扫描数从 57 调到 47，原因是本批删除了 10 处未使用击杀者读取；`addPlayerDrop` 不在扫描范围内。

### 本轮编辑方式披露

`af17aca0d` 批次中的部分 `movies` 字段删除与 `sendMovie` 调用替换，以及更早 Dredgion 批次的四个子类结构清理，曾使用临时 Python 脚本直接改写 Java 文件，违反了“只用 `apply_patch` 或 IDEA 原生编辑”的仓库约束。后续批次已经回到 `apply_patch`。最终回复也需要披露这一点。

## 2026-12-08 第二批：计分时钟、击杀广播与储藏室

第二轮从 `9cf272da7` 继续到 `5a8d569`，共 16 个提交，60 个 Java 文件变更（+2,100 / −2,696）。本批没有启动或停止服务端，也没有创建 worktree。

### 计分副本公共时钟

`TimedScoreInstance` 现在持有唯一的开战时刻字段 `battleStartedAtMs`，并提供：

- `beginBattleClock()`：取消准备任务、记录开战时刻并切换到 `START_PROGRESS`。
- `elapsedSinceBattleStart()` 与 `remainingTime(int)`：统一的已过时长和剩余时长算术。
- `hasBattleStarted()`：供污染暗道和秘密军需工厂保留“只开始一次”的入口。
- `sendKillScore(int, int, int)`：统一的 `1400237` 击杀提示与实例分数广播。

黑暗波埃塔、封印银之庄园、术古皇帝宝库、燃烧神殿、石矛高地、永恒堡垒、污染暗道、秘密军需工厂、遗忘裂隙两版和活动防御都删除了本地 `startTime`/`battleStartedAtMs` 及重复的 `sendPacket`，保留各自的总时长和结算顺序。`TimedScoreInstanceTest` 3 项覆盖开战时取消准备、总分时长和剩余时间；`RetailLunaPatternSupportTest` 的反射读取改到基类字段，7/7 通过。

### PVP 与掉落共享

PVP 竞技场的三套奖励循环保留原系数、名次折扣和奖章档位，破坏性重复的遍历、参与率、玩家倍率和得分占比收进 `forEachUnrewardedReward`。欧比斯、荣耀、坩埚、勇气和无限五类写入各保留一个静态助手；`taperedRanking` 负责“名次大于零才扣减”的历史公式。专项 `PvPArenaRewardFormulaTest,HarmonyArenaSettlementTest` 8 项通过。

机遇包裹的四件无归属掉落统一由 `GeneralInstanceHandler.addOpportunityBundleDrops` 登记，覆盖苦难与普通龙主避难所、提亚马特要塞、永恒堡垒、无限碎片、索罗补给基地、达努亚尔圣物室与两版奥菲丹桥。`SharedRandomDropTest` 新增源码扫描，禁止调用方再次内联 `186000051, 30`。

### 储藏室共享流程

`AbstractRingStartedStoreroomInstance` 承接卡普斯岛与哈马特岛储藏室的飞行环启动、三只宝箱的十五分钟清理、`STR_MSG_INSTANCE_START_IDABRE` 结界提示、按守卫表发放钥匙以及离场和登出清理。两个具体类只实现 `flyingRingName()`、`flyingRing()`、`treasureChests()`、`guardKeyDrops()` 和 `removedKeyItemIds()`；哈马特岛额外保留三组随机守卫刷新。实例 ID、宝箱 NPC、守卫 ID 与三类钥匙 ID 全部按原值保留。

`RingStartedStoreroomTest` 4 项覆盖继承关系、两个 `@InstanceID`、三只宝箱的 NPC 列表、六个守卫钥匙映射、900 秒计时与 `1400244` 清理提示；`SharedInstanceNpcDeletionTest` 改为同时审计共享基类。

### 验证与剩余诊断

- `TimedScoreInstanceTest,FactionBattlefieldInstanceTest,FactionScoreInstanceTest,SMInstanceScoreMapTest`：75 项通过。
- `PvPArenaRewardFormulaTest,HarmonyArenaSettlementTest`：8 项通过。
- `RingStartedStoreroomTest,SharedInstanceNpcDeletionTest,ModelCollectionImplementationTest`：23 项通过。
- 最终全量 `mvn -o -B package`：4,563 项测试、0 失败、0 错误、9 跳过，`BUILD SUCCESS`，`target/AionEmu.jar` 已重新生成。
- IDEA MCP 对副本处理器分批运行诊断和告警复核；error 为 0。剩余提示主要是 `@InstanceID` 反射注册造成的“类从未使用”假阳性，以及 `PvPArenaInstance` 公式循环中系数不同带来的弱重复标记，重复诊断没有全部清零。

本批所有 Java 编辑均通过 `apply_patch` 完成。此前 `af17aca0d` 和更早 Dredgion 批次使用 Python 直接改写 Java 的问题仍然存在，没有回填修正。共享 `killNpcs` 在销毁期把 `null` 集合当作空集合处理，这是有意的安全性归一。

## 2026-12-15 AI 阶段与召唤流程基线

相对 `8631789cf`，当前累计 17 个提交，173 个现存 Java 文件涉及改动，源码差异 +5,723 / −12,876 行。本轮继续以 IDEA MCP 的编译、诊断和原生重命名为准，提交按共享基础设施和独立行为分批落地。

### 阶段和召唤配置

- `AbstractPeriodicSummonBossAI2` 增加阶段启动、死亡清理前、退场和返回出生点的扩展点，仍负责 20 秒初始延迟、40 秒周期的任务和存活玩家随机召唤。炼狱恶魔保留 95% 阈值、1000 毫秒双召唤与 `856597`；两种迪纳图姆保留 85% 阈值、85%/55%/35% 表中的首档触发语义、4 条倒计时通告、360 秒删除首领和 `284861` 维护装置。
- 波普钦、达莉亚·查兰兹、夏斯塔、克罗班领主与迦内什都保留旧共享标志的首档触发语义。波普钦保留门 `126` 和 `1..N` 随机炸弹；达莉亚保留 `<6` 全员、`>=6` 随机 1..N 的观察者与死亡警报 `282178`；夏斯塔保留先清理后取消的顺序；克罗班保留 `244038 + 856597` 同批延迟生成；迦内什保留 4 个能量节点的坐标和实体 ID。
- `AbstractBalaureaBossAI2` 固定 22 个阈值及动作顺序：90/70/44/23 为打断，其余为阶段。阈值用迭代器按顺序消费并每轮只处理第一项命中的条目。完整延迟链为 12 秒施放 `20223`，随后 1.5 秒和 3.5 秒施放 `20224`；当前血量不高于 63% 时再等 21 秒施放 `20480` 并发送 `1500502`。只有奥瑞利安·达达尔在出生时追加 `22664`。

### 公共助手与城门

- `AbstractAI.spawnNpcAtPlayerWithDelay`、`spawnRandomNpcAtPlayerWithDelay` 与 `spawnNpcGroupAtPlayerWithDelay` 共用正坐标守卫、存活检查、零朝向和延迟任务。`AggressiveNpcAI2.forEachRandomLivingPlayer` 保留允许重复命中的随机选择语义，供法师、游侠、祭司与黑鳍萨满使用。
- `AggressiveNpcAI2.resumeAttackAgainst` 统一中止移动、重设目标、续期四项战斗时间、切换 `FIGHT` 并校验移动；`resumeAttackAfterEvent` 保留黄金眼曼图图不中止移动的旧行为。此法替换 8 处逐行相同的恢复序列。
- `AbstractPassableGateAI2` 的配置为：城堡门 45 级/10 米/广播摧毁，外门 65 级/10 米/广播摧毁，灵魂锚点屏障 65 级/35 米/广播摧毁，神殿门 65 级/18 米/不广播。确认请求仍使用 10 秒超时和每个请求独立的防重复接受标志。

### 命名与验证

- IDEA 原生重命名 13 个类，去掉实现类名中的下划线，`@AIName` 值不变。涉及四个炼狱恶魔/迪纳图姆类、达莉亚、克罗班领主、四个城门、奥瑞利安·达达尔、熔岩巨臂克鲁戈和塔塔尔烈焰。
- 新增 `RandomPlayerSummonBossAiTest`、`PassableGateAiTest`、`ClassAiPhaseTest` 和 `BalaureaBossAiTest`，锁定继承关系、阈值、技能、通告、节点坐标、城门参数和配置值。阶段与助手相关定向测试最终 20 项通过；单独运行 `BalaureaBossAiTest,RandomPlayerSummonBossAiTest,PassableGateAiTest` 为 6 项通过。
- 最终全量 `mvn -o -B package`：`Tests run: 4596, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`。本次 surefire XML 汇总同为 4,596 / 0 / 0 / 9；产物 `target/AionEmu.jar` 为 61.1 MB。
- IDEA 对本轮修改文件复检无 error；剩余提示是 `@AIName` 反射注册导致的未使用类假阳性，以及未纳入本批的既有弱重复。没有宣称全仓诊断归零。
- 本批 Java 编辑均通过 `apply_patch` 和 IDEA 原生重命名完成。更早 Dredgion 等批次曾使用 Python 直接改写 Java，违反编辑规则，该披露继续有效。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-15 第二批：共享助手、Evergale 与 AI 触发器

本批从 `9b477dd98` 继续到 `948a3e2`，共 6 个提交，138 个 Java 文件变更（+2,992 / −5,068）。全部 Java 编辑采用 `apply_patch`，类名调整保留原 `@AIName` 与 `@InstanceID` 字符串。

| 提交 | 内容 |
|---|---|
| `6d8cf64` | 共享玩家坐标延迟召唤、随机存活玩家选择和 Balaurea/副本首领调用迁移 |
| `4f912f5` | Evergale 12 个传送节点共用基类与四处固定配置；`ActionItemNpcAI2.usesActionItemDialog()` |
| `3959e96` | 忘却之裂缝四间房间按等级刷怪表，目录由 `IDTransformTransRoom*` 改为 `TransformRoom*` |
| `68037a5` | 接近触发/传送点基类与 19 个实现迁入，`AbstractDayshadeAI2` 合并两种 Dayshade |
| `8915d6f` | 8 个 RvR 奖励运输载具共用 `AbstractRewardTransportAI2` |
| `948a3e2` | 10 个阈值变身 AI 共用 `AbstractThresholdTransformAI2` 与 `afterAttack` 扩展点 |

关键合同如下：

- 延迟召唤保留正坐标守卫、死亡检查、零朝向和调用方可读的延迟参数；随机选择在人数不足阈值时处理全员，否则从存活玩家中随机抽取至少 N 个并允许重复命中。
- Evergale 节点统一 despawn 对方阵营节点与标记物，再刷新目标节点。中立节点来源保持普通 NPC 对话框行为，只有激活的阵营节点使用交互道具流程。
- 忘却之裂缝前三间房间立即刷新两个控制器，延迟 2 秒刷新四只连续模板 ID 的暗影单位；第四间延迟 2 秒刷新单只暗影首领。等级步进 41，覆盖 66–75 级。
- 绑定点和传送点保留原距离、公告时机、固定坐标或激活物坐标、entity ID；Archives 的四选一随机传送器和 `AtomicBoolean` 单次触发保持不变。
- RvR 运输载具保留 `220110001..220110004` 与 `210100001..210100004` 路线、`246463..246466` 与 `246481..246484` 模板、全部攻击/摧毁公告和 17774 技能。
- 阈值变身保留 Betrayer Icaronix 的 40 米支援仇恨传播，以及 Fountless 两个变体在 30% 阈值后的 `scheduleRespawn`。

新增或更新的测试包括 `SharedPlayerSpawnHelpersTest`、`EvergaleTeleportAiTest`、`TransformRoomAiTest`、`ProximityTriggerAiTest`、`DayshadeAiTest`、`RewardTransportAiTest`、`ThresholdTransformDeathFallbackGateTest`、`BetrayerIcaronixAI2Test` 与 `ImmortalOrissanAI2Test`。逐批定向测试通过 12、7、6、10、7、13 项；最终全量 `mvn -o -B package` 为 **4,609 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，`target/AionEmu.jar` 已重新生成（61.1 MB）。

IDEA 编译和 lint 无 error；仍有 `@AIName`/`@InstanceID` 反射注册假阳性和既有弱重复。历史 `docs/quest` 记录中的旧类名属于当时修复证据，未回写改写。更早 Dredgion 批次违规使用 Python 直接改写 Java 的披露、共享 `killNpcs` 在销毁期将 `null` 集合按空处理的披露继续有效。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 AI 共享流程、命名与全量验收

本轮从 `9f6079cff` 继续到 `93e4592`，共 13 个提交。相对起点共有 138 个 Java 路径变更，其中 102 个现存文件、36 个已删除或重命名的旧路径，源码差异为 +3,953 / −4,238 行。所有 Java 编辑通过 `apply_patch` 完成，IDEA MCP 用于构建、诊断和导入整理。

| 提交 | 内容 |
|---|---|
| `b126d8f` | 5 个毒系首领、2 个提尔洪召唤者和 4 个独立阶段首领共用阶段基类，类名去下划线 |
| `7cc8793` | 4 个深渊降临设施与 3 个纪念碑共用奖励基类，保留八档积分与纪念碑映射 |
| `ba71d5a` | 6 个低阶战舰首领与 6 个指挥官共用基类，保留两阵营坐标、公告和四段喊话 |
| `1551f9f` | `NpcAI2` 新增 `spawnAtRandomDirection`，收敛 12 个调用方的随机坐标计算 |
| `6915331` | 守卫将军、3 个解封世界首领与攻城宝箱共用宝箱基类，解封类改用驼峰命名 |
| `6adea48` | 永恒档案两位向导共用对话和随机开门基类 |
| `7c2d00c` | 普通与隐藏复活石共用受击、销毁、离场和登记申请流程 |
| `e50aeb9` | 两阵营试炼祭司共用阶段技能、召唤与清理流程，`PriestAsmodianPreceptorAI2` 去掉复数拼写 |
| `c599450` | 四个奥菲丹桥后援合并为一个实现和四个 `@AIName` 别名 |
| `59fd306` | `NpcAI2` 新增两个 `killNpcs` 重载，收敛 13 个调用方的静默击杀循环 |
| `baeee3e` | 两位灵魂堡垒调查官共用对话、接近行走和延迟释放监狱门流程 |
| `e5e2630` | 两个征服供奉首领共用防御增益、指南、随机传送门和清理流程 |
| `93e4592` | `GeneralNpcAI2` 新增 `useSpawnedSkill`，两种优先技能 AI 删除六份重复施放块 |

### 行为与命名约束

- 阶段首领保留 90/50/20、85 或 80 等各自阈值，毒系 `21135`、`18158` 后 4 秒 `18160`、提尔洪 3 秒后生成两只 `284455`，以及原死亡和复位顺序。
- 深渊降临设施保留 8 档模板与 6,000/10,000/16,000/30,000 积分，三个纪念碑保留全部 16 个 NPC 到纪念碑编号和积分的映射。
- 战舰入侵保留 75% 刷新阈值、15 米接近触发、833766 次元漩涡、天族 RvR 4 与魔族 RvR 3，以及两套 3/9/15/21 秒喊话。
- 守卫将军保留 7 条 0 到 480 秒的进阶走廊公告和 480 秒传送门生成，解封首领保留三张地图的公告与 10/20/30 秒延迟。
- 随机刷新助手保留 `Rnd.get(0, 199) / 100f` 的方向弧度和传入半径。静默击杀对空集合执行空操作。
- 四个奥菲丹桥后援原本仅行为相同的 `@AIName` 注册名继续全部存在，现在由一个 `EngulfedOphidanRearguardAI2` 同时声明。
- `@AIName` 的值均未改变。公开类名去下划线或复数拼写调整后的旧源码引用已经清零，AI2 注册校验测试通过。

### 测试与验收

- 新增 13 个测试类，共新增 38 项用例，分别锁定阶段首领配置、深渊降临积分、战舰指挥官配置、随机刷新助手、宝箱与掉落表、永恒档案开门、复活石隐藏延迟、祭司召唤表、奥菲丹桥传送表、静默击杀助手、调查官释放流程、征服首领传送门和优先技能施放。
- 本轮各批次定向测试分别为 10、10、9、8、14、8、8、9、9、8、11、8、8 项，全部为 0 失败、0 错误、0 跳过。
- 最终全量命令 `mvn -o -B package` 为 `Tests run: 4647, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 2 分 47 秒。产物 `target/AionEmu.jar` 为 61.1 MB，`git diff --check` 通过。
- IDEA MCP 对今日全部现存改动 Java 文件执行 error 级复查，结果为 0。IDEA 完整项目构建通过。逐批检查中残余的 warning 包含现有长行、未使用的历史参数和局部检查建议，弱重复诊断没有全仓清零。

### 编辑方式与安全归一

本轮及后续修复均使用 `apply_patch`。更早 Dredgion 等批次曾使用 Python 直接改写 Java，违反仓库编辑约束，该披露继续有效。`NpcAI2.killNpcs` 新增的集合重载把 `null` 集合与 `null` 元素当作空操作，这是销毁期的有意安全归一。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第二批：术古皇陵纪念碑、防御炮塔与逃亡者

本批相对 `a5074e56b` 新增 3 个提交、26 个 Java 路径变更（+1,198 / −1,375），包含 3 个测试类。三个家族均以配置表替换同构实现，类名改为驼峰命名时保留原 `@AIName` 字符串。

| 提交 | 共享基类 | 覆盖实现 |
|---|---|---|
| `8c1649c` | `AbstractShugoImperialTombAdmirerAI2` | `EmperorAdmirerAI2`、`CrownPrinceAdmirerAI2`、`EmpressAdmirerAI2` |
| `2ff19a4` | `AbstractDredgionDefenseTowerAI2` | 圣所与伏魔殿各两座 `DefenseTowerAI2` |
| `291a0cb` | `AbstractOphidanBridgeFugitiveAI2` | `EscapeeAsachinAI2`、`RunawayHirakikiAI2`、`FugitiveMazikinAI2` |

### 术古皇陵纪念碑

基类承接对话窗口 `1011`、开战对话 `10000`、触发 NPC 校验、变身队伍校验、重复请求保护、系统消息、纪念碑守军刷新、攻击状态与停留限制。波次仍通过副本的 `scheduleTask` 调度，因此删除纪念碑不会取消后续波次，副本销毁仍会取消。

- 皇帝纪念碑：触发 `831112`，消息 `1401584`，守军 `831130/831250/831251`，6 波、每波 3 只，延迟 `10/30/50/70/90/110` 秒，模板按 `219521/219522/219523` 循环。
- 皇太子纪念碑：触发 `831110`，消息 `1401582`，在公告前删除变身装置 `831095`，7 波、每波 2 只，最终追加一波 `219508`。
- 女皇纪念碑：触发 `831111`，消息 `1401583`，3 波混合模板，每波 6 只；最后一处重复路线与原始刷怪序列保持相同。

### 防御炮塔

共享流程保留冷却剂每次扣除 1 个、首次攻击延迟 4 秒、周期 10 秒、技能 `18311`、300 秒过热、死亡后清理任务，以及系统消息 `1403692/1403951/1403709/1403710/1403947`。四个实现只配置：

| 实现 | 注册名 | 冷却剂 | 自动攻击目标 | 受击广播炮塔 |
|---|---|---|---|---|
| `SanctumDefenseTower1AI2` | `Defence_Tower_Of_Sanctum_1` | `185000284` | `220966` | `220816` |
| `SanctumDefenseTower2AI2` | `Defence_Tower_Of_Sanctum_2` | `185000284` | `220967` | `221137` |
| `PandaemoniumDefenseTower1AI2` | `Defence_Tower_Of_Pandaemonium_1` | `185000285` | `220966` | `220818` |
| `PandaemoniumDefenseTower2AI2` | `Defence_Tower_Of_Pandaemonium_2` | `185000285` | `220967` | `221139` |

### 奥菲丹桥逃亡者

`FugitiveProfile` 保存初始 NPC、第一哨所、两条分岔、汇合哨所和最终首领共 6 个模板，以及 Start/Point_01/Point_02/Point_03 四条消息。基类保留 15 米触发、首次触发保护、随机二选一、6 秒后删除当前阶段、0/240/420 秒喊话与 480 秒逃脱删除，并保留所有刷怪坐标、朝向和移动点。

第二次分岔后的汇合阶段在改造前对三名逃亡者都发送 `As_Point_02`。本次通过共享常量原样保留这一历史差异，并为三个配置分别锁定阿萨钦、希拉基基和 FugitiveMazikinAI2 的历史消息。

### 验证与剩余诊断

- 新增 `ShugoImperialTombAdmirerAiTest` 5 项、`DredgionDefenseTowerAiTest` 2 项、`OphidanBridgeFugitiveAiTest` 3 项。
- 三次定向运行分别为 17、8、9 项，均 0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package`：`Tests run: 4657, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 01 秒。1163 份本次 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 64,032,531 字节，`git diff --check` 通过，工作区在文档改动前保持干净。
- IDEA MCP 最终复检三个家族全部 16 个现存生产与测试文件，0 条告警；此结果不外推到整个仓库。既有弱重复和反射注册假阳性仍可能存在。
- 全部 Java 编辑通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效；共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第三批：灵魂堡垒队长与永恒神域法师

本批从 `684efbd` 继续到 `1d21842`，共 2 个提交、10 个 Java 路径变更（+392 / −356）。两组共同实现均先逐项核对行为差异，再只保留配置差异。

### 灵魂堡垒队长

`AbstractDetachmentCaptainAI2` 承接以下共享行为：

- 玩家达到 66 级后打开对话 `1011`，对话选项 `10000` 触发保护并始终关闭窗口 `0`。
- 将配置的队长 NPC 设为不可攻击并指向所有者，对 50 米内的玩家刷新效果图标和已知列表。
- 出生后将所有者生命设为 5%。
- 在 1 秒和 30 秒后各生成同一组四只 NPC：`246520..246523`，坐标分别为 `(260.62317, 753.64874, 421.74033, 67)`、`(229.63022, 773.9174, 421.83142, 94)`、`(220.49199, 743.5425, 421.625, 14)`、`(244.47363, 733.99384, 421.38748, 33)`，然后移动到 `(238.8924, 748.75555, 421.254)` 并切换行走状态。

`DetachmentCaptainBastielAI2` 的受保护队长为 `806702`，`DetachmentCaptainBastikanAI2` 为 `806703`。旧类名中的下划线已去掉，`@AIName` 值 `Bastiel_Terrarium` 和 `Vatiskhan_Terrarium` 保持原样。两个类都没有读取 `isInstanceDestroyed`，没有使用 `despawn` 参数，也没有调用 `onInstanceDestroy`，已连同恒定的坐标参数删除。

### 永恒神域精英战斗法师

两个原法师实现的行为逐项相同，只有 NPC ID 不同。`EliteCombatMageAI2` 通过 `@AIName("Asmodian_Elite_Combat_Mage, Elyos_Elite_Combat_Mage")` 注册两个别名，并使用八个映射：

- `220574/220575` 发送 `MSG_01`。
- `220576/220577` 发送 `MSG_02`。
- `220578/220579` 发送 `MSG_03`。
- `220580/220581` 发送 `MSG_04`。

每道防线的首条公告延迟 0 毫秒，随后在 5,000 毫秒发送 `MSG_34`。守护者对话窗口仍为 `1011`，非守护者为 `27`，战斗对话仍为 `10000`，删除所有者在关闭窗口之前执行。

### 验证与剩余诊断

- 新增 `DetachmentCaptainAiTest` 3 项和 `EliteCombatMageAiTest` 3 项。
- 两次定向运行均包含 `AI2EngineRegistrationValidationTest`，各执行 9 项，0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package`：`Tests run: 4663, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 2 分 49 秒。1,165 份本次 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 64,030,913 字节，`git diff --check` 通过，工作区在文档改动前保持干净。
- IDEA MCP 最终复检本批全部 6 个现存生产与测试文件，0 条告警。此结果不外推到整个仓库，反射注册假阳性与既有弱重复仍可能存在。
- Java 编辑全部通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-17 第十五批：天界熔炉波次与 AI 共用助手

本批从 `9d064fc1c` 继续到 `3fb84bfab`，共 10 个提交、43 个 Java 路径变更（+1,176 / −688），新增 8 个测试类共 19 项用例。所有原 `@AIName` 注册字符串保持原样。

- `f0496af14`：`EmpyreanCrucibleInstance` 以 17 项 `WAVE_TRANSITIONS` 替换同构死亡处理器，保留两阵营路线、灵体波次、阶段 NPC、坐标、朝向与延迟；恢复 `217525` 原坐标精度 `96.090935f`，`EmpyreanCrucibleWaveTableTest` 与原 `EmpyreanCrucibleDeathTest` 合计 7 项通过。
- `339ea43c9`：`NpcAI2` 新增随机方向刷新重载、模板生成与 `RandomOffset`，`SummonerAI2` 加上 9 个 AI 调用方删除手写三角函数偏移，`NpcAiRandomSpawnTest` 覆盖完整调用方与重载契约。
- `742cfbcab`：`AggressiveNpcAI2` 新增受保护 `HealthThresholdActions`，复制阈值数组并用 `AtomicBoolean` 保证每个阈值只触发一次；`TualiAI2` 保留 `65/45/25`，`Destoyer_FeldAI2` 保留 `85/65/45/25`。
- `ede8eeed3`：`ResurrectAI2` 两条绑定路径共用 `requestBinding`，保留来源坐标选择与 `10/15` 距离，Kaldor 和 Levinshor 仍触发两次请求。
- `ff8b2bff6`：`NpcAI2.sendMsg` 统一 14 个 AI 的世界实例喊话私有副本。
- `7dc5dd600`：`Warden_SuramaAI2` 改名为 `WardenSuramaAI2`，保留 `wardensurama` 注册名，合并重复 10% 分支并复用死亡与回城清理表。
- `f044f5a3e`：`GuardPostGeneratorAI2` 用 `GENERATOR_SITES` 保存两处生成点、坐标及损坏/恢复实体 ID，删除只写不读的集合，保留技能顺序、300 秒恢复和禁止移动。
- `d2819a154`：新增 `AbstractF6WindStreamAI2`，统一 LF6/DF6 的 5 秒切换、状态广播、旧实体清理与生成流程，保留 LF6 路径入侵公告的先后顺序与注册名。
- `4dc4c0204`：`Boss_WindstreamAI2` 用 `WIND_BOX_SPAWNS` 保存六个风箱坐标和实体 ID，删除只写不读的集合，未知 NPC 仍走原死亡与重生流程。
- `3fb84bfab`：简化 `Akhal_PhantasmAI2`、`RestoredHetgolemAI2`、`Captain_MuruganAI2` 与 `Watcher_Silikor_Of_MemoryAI2` 的单分支和重复目标施法逻辑。

验证与剩余诊断：

- 新增 `EmpyreanCrucibleWaveTableTest` 4 项、`HealthThresholdActionsTest` 3 项，以及 `ResurrectAiTest`、`NpcAiShoutHelperTest`、`WardenSuramaAiTest`、`GuardPostGeneratorAiTest`、`F6WindStreamAiTest`、`BossWindstreamAiTest` 各 2 项，共 19 项。
- 最终全量 `mvn -o -B package` 为 `Tests run: 4775, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 03 秒；本次 1,210 份 surefire XML 汇总一致。
- `target/AionEmu.jar` 为 63,950,561 字节，`git diff --check` 通过，全量构建后未再修改 Java。
- IDEA MCP 最终复检本批全部 43 个 Java 文件，仅剩 `@AIName` 反射注册造成的“类从未使用”假阳性；各改动文件的 IDEA 构建均通过。全仓历史弱重复与 `@InstanceID` 反射注册假阳性仍未宣称清零。
- Java 编辑全部使用 `apply_patch` 或 IDEA 原生编辑。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-17 第十四批：竞技场共享生命周期

提交 `5e6ca6a89 refactor(arena): share pvp and harmony lifecycle` 与 `5fb32d906 test(guards): update arena damage call-site baseline` 修改 6 个 Java 路径（+797 / −768），新增 `AbstractPvPArenaInstance` 与 `PvPArenaSharedFlowTest`。共享基类统一 `PvPArenaInstance` 与 `HarmonyArenaInstance` 的 120,000 毫秒准备期、少于 2 人结束、开门和 `1401181` 公告、三轮 180,000 毫秒计分、第二与第三轮随机换区和 `1401491` 公告、1,000 毫秒换区延迟、入场与离场、复活、NPC 与玩家死亡计分、物品使用计分、技能施放以及奖励结束后的离场注销。

- 和谐竞技场保留队伍积分、`10/2/3/6/4/5` 分组包、队伍存在性判定、离场前复活和原有奖励表；`finishReward(true)` 在删除 NPC 后延时离场。
- PvP 竞技场保留玩家积分、通用奖励包、初始祝福/诅咒遗物、`30_000` 毫秒死亡后刷新、专属物品交互表和五座竞技场的三种奖励公式；`finishReward(false)` 保持原先“发奖时复活、离场前不再复活”的差异。
- `playerReward(Integer)` 保留原有登记边界：PvP 调用 `getPlayerReward` 按需补登记，和谐直接读取奖励记录。`PvPArenaSharedFlowTest` 用不触发数据加载的探针锁定该差异。

验证与剩余诊断：

- 定向 `PvPArenaSharedFlowTest,HarmonyArenaSettlementTest,PvPArenaRewardFormulaTest,HarmonyTrainingGroundRingTest,SMInstanceScoreMapTest` 通过 69 项，0 失败、0 错误、0 跳过。
- 首次全量发现 `GetMostPlayerDamageNullGateTest` 的扫描下限仍为 38；合并重复死亡处理后实际为 37，剩余调用均满足判空规则，因此把下限同步为 37。第二次全量 `mvn -o -B package` 为 `Tests run: 4756, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 02 秒；`target/AionEmu.jar` 为 63,945,757 字节，`git diff --check` 通过。
- IDEA MCP 最终 lint 本批 6 个 Java 文件为 0 条告警，构建通过。全仓历史弱重复与 `@InstanceID` 反射注册假阳性仍未宣称清零。
- Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-17 第十三批：阵营战场共享生命周期

提交 `32693b89e refactor(battlefield): share faction battle lifecycle` 修改 12 个 Java 路径（+715 / −1,352），新增 `FactionBattlefieldSharedLifecycleTest`。`FactionBattlefieldInstance` 统一 7 个阵营战场处理器的创建、奖励初始化、门映射、任务取消、入场、登录、退出、离场、结算和销毁流程，子类保留地图数据与差异钩子。

- 共享抽象入口为 `createInstanceReward()`、`initialDoorIds()`、`startInstanceTask()` 和 `awardPlayer(Player)`，局部钩子保留卡玛尔与永风峡谷开场随机生成、铁壁活动实例登记、伊吉尔穹顶入场电影、各地图离场清理和销毁收尾。
- 7 张地图的初始门表保持 `Kamar 4/5/8/10/11/144`、`Evergale 352/507`、`IronWall 2/17/26/35`、`Engulfed 176/177`、`Warpath 176/177`、`IdgelDome 1/99`、`Landmark 180/181`。淹没的奥菲丹桥与奥菲丹战径仍分别发放额外物品 `188052681` / `188055394`。
- 奥菲丹战径的 18 段遗物刷新由一张循环表调度，起始 `150000`、间隔 `60000`、交替阵营、截止 `1200000` 毫秒，消息 `1403561/1403560` 与所有 NPC 生成表保持原样。
- `BattlefieldReward` 声明抽象 `regPlayerReward(Player)`，6 个具体奖励类保持原实现。共享基类接管此前后代重复的公开与受保护生命周期方法，调用仍可经继承解析。

验证与剩余诊断：

- 定向 `FactionBattlefieldSharedLifecycleTest,FactionBattlefieldInstanceTest,FactionScoreInstanceTest,SMInstanceScoreMapTest,ModelCollectionImplementationTest,SharedDeleteNpcTest` 通过 95 项，0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package` 为 `Tests run: 4752, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 4 分 12 秒，`target/AionEmu.jar` 为 63,962,539 字节，`git diff --check` 通过。
- IDEA MCP 构建通过，最终 lint 仅保留历史 `AbyssReward`/`GloryReward`/`ExpReward` 及未使用旧 getter 的 warning 和测试验证其兼容性的 deprecation warning，无 error。全仓历史弱重复与反射注册假阳性未宣称清零。
- Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-17 第十二批：欧比斯碎片共享基类

提交 `4a70f712d refactor(instance): share abyssal splinter flow` 修改 4 个 Java 路径（+520 / −426），新增 `AbstractAbyssalSplinterInstance` 与 `AbyssalSplinterSharedBaseTest`。欧比斯碎片 `300220000` 与不稳定欧比斯碎片 `300600000` 的具体处理器只保留 `@InstanceID` 和 `SplinterProfile` 配置，共享流程统一在基类。

- 基类保存门映射，处理入场祝福 `19283`、恩奥斯看守者掉落 `185000104`、怪物死亡分发、奖励箱与出口 `730317` 生成、巨大奥德碎片 `700955` 刷新与 `1400689/1400690/1400691` 公告、五个发光水虫移除 `19291`、离场与登出的物品和效果清理，以及销毁清空门表。
- 共用宝箱与出口坐标集中在基类，并由测试锁定两版原有朝向和位置。两版各自的怪物 ID、宝箱 ID 和原有顺序保持原样。
- 普通版帕祖祖奖励继续为三个创世宝箱 `700934`、专属箱 `700860`，并以 12% 概率追加实体 `67` 的宝箱 `700861`；不稳定版继续先生成专属箱 `701575`，再生成三个创世宝箱 `701576`，且没有 12% 追加宝箱。
- 两个地图入口仍为 `AbyssalSplinterInstance`（`300220000`）与 `UnstableAbyssalSplinterInstance`（`300600000`），公共生命周期方法由基类继承提供。

### 验证与剩余诊断

- 新增 `AbyssalSplinterSharedBaseTest` 3 项，加上 `ModelCollectionImplementationTest` 18 项，定向运行共 21 项通过，0 失败、0 错误、0 跳过。
- IDEA MCP 复检 4 个生产与测试文件为 0 条告警，IDEA 构建通过。
- 全量 `mvn -o -B package`：`Tests run: 4749, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 4 分 23 秒。按本次运行时间筛选的 1,200 份 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 63,989,941 字节，`git diff --check` 通过。
- Java 编辑全部通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对反射注册类的假阳性与全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第十一批：背景战场奖励表

提交 `5ef0f621d refactor(battleground): share reward tables` 修改 4 个背景战场并新增 1 个奖励表和 1 个测试类，共 6 个 Java 路径（+279 / −302）。`DeathmatchBg`、`SoloSurvivorBg`、`TwoTeamBg` 与 `TwoTeamSmallBg` 均改用 `BattlegroundReward`；普通胜利、平局、单人失败和双队失败由该表选择对应奖励档。

- 三个等级段为 10–50、51–65、66–83，物品与 AP/GP 发放顺序逐档对齐原实现。
- 小型双队低等级平局 GP 为 2，普通平局 GP 为 3；双队 51–65 失败 GP 为 7，单人失败 GP 为 5。
- 双队 66–83 失败保留血之印记 `186000236` 与血之徽章 `186000414` 各 2 个。
- `SoloSurvivorBg.isInBg(Player)` 是既有公开 API，本批保留；IDEA MCP 仍提示仓库内没有调用。

### 验证与剩余诊断

- IDEA MCP 复检 5 个生产文件，除上述公开方法的未使用提示外为 0 条告警；IDEA 构建通过。
- 新增 `BattlegroundRewardTest` 4 项；与 `BattlegroundCollectionsTest` 合计 5 项定向运行通过，0 失败、0 错误、0 跳过。
- 全量 `mvn -o -B package`：`Tests run: 4746, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 03 秒。按本次运行时间筛选的 1,199 份 surefire XML 汇总与 Maven 输出一致；目录另有 7 份过期报告，不计入本次验收。
- `target/AionEmu.jar` 为 63,983,009 字节，`git diff --check` 通过。
- Java 编辑全部通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效；共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对反射注册类的假阳性与全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第十批：周期技能调度、英灵祭坛、风道与探索旗帜

本批从 `882c06a` 继续到 `2e157b9`，共 5 个提交、23 个 Java 路径变更（+796 / −770），包含 5 个新增测试类与 9 个新增用例。所有原 `@AIName` 注册字符串保持原样。

### 副本 Venge Full Orb

三个副本的 `Venge_Full_OrbAI2` 保留 `danuar_reliquary_venge_full_orb`、`venge_full_orb`、`infernal_danuar_reliquary_venge_full_orb` 注册名及各自父类；前二者继承 `AggressiveNpcAI2`，后者继承 `NpcAI2`。共享 `PeriodicOwnerSkillSchedule` 对 NPC `284443` 立即开始每 2,000 毫秒施放技能 `21178`，并在 1,000 毫秒后删除持有者；反生成时取消未完成任务。

### 术古皇陵灵魂祭坛

`ShugoVaultSoulAI2` 注册 `templarerk, gladiatorerk, sorcererk`，六个 NPC `833491..833496` 的阵营要求与效果表完整保留。天族三组分别移除另外两种效果后施加 `21829/21830/21831`，魔族三组对应 `21832/21833/21834`，效果持续 1,200,000 毫秒，对话 `1011/10000/0` 保持不变。

### 埃索塔拉克风道

`EsoterraceWindStreamAI2` 注册 `Esoterrace_WindStream_1..4`，`703052/703054/703056/703058` 分别映射到生成 NPC `703053/703055/703057/703059`、风道 `160/159/161/160` 与激活状态 `1/0/1/0`。世界 `300250000`、坐标 `(392.27563, 543.89026, 318.3265)`、朝向 `18` 和 5,000 毫秒切换延迟均保持不变。

### 分裂造物

`DivisiveCreationAI2` 注册 `divisive_creation, anguished_dragon_lord_refuge_divisive_creation`，保留出生后 1,000 毫秒开始生命周期、20,000 毫秒后删除以及死亡时删除自身。

### RvR 探索区域旗帜

`ExplorationAreaFlagAI2` 注册 `battlefield_trigger_asmodians, battlefield_trigger_elyos`。魔族的 12 面旗帜各自生成对应 NPC 与实体 ID，天族的 12 面旗帜除对应生成物外还生成各自据点的一组 3 个 NPC；据点表的 36 个生成物坐标与朝向逐项保留。四段 `STR_MSG_F6_Invasion_3rd_Bonus_01..04` 继续按 `0/300000/540000/600000` 毫秒发送，旗帜使用后删除且保持禁止移动。

### 验证与剩余诊断

- 新增 `VengeFullOrbAiTest`、`ShugoVaultSoulAiTest`、`EsoterraceWindStreamAiTest`、`ExplorationAreaFlagAiTest` 各 2 项，`DivisiveCreationAiTest` 1 项，共 9 项。
- 含 `AI2EngineRegistrationValidationTest` 与 `AI2ProductionRegistrationContractTest` 的定向运行通过 16 项，均为 0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package`：`Tests run: 4742, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 05 秒。1,198 份本次 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 63,980,314 字节，`git diff --check` 通过，工作区在文档改动前保持干净。
- IDEA MCP 复检本批 13 个新增或修改的 Java 文件，仅剩三个 `@AIName` 反射注册类的“从未使用”假阳性，IDEA 构建通过。此结果不外推到整个仓库，反射注册假阳性与既有弱重复仍可能存在。
- Java 编辑全部通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第七批：延迟删除 NPC 与 Panesterra 神器

本批从 `82af326` 继续到 `a25eb40`，共 2 个提交、13 个 Java 路径变更（+301 / −171），包含 2 个新增测试类。两个 `@AIName` 注册字符串保持原样。

### 延迟删除 NPC 生命周期

`AbstractDelayedDespawnAI2` 继承 `AggressiveNpcAI2`，统一 `handleSpawned` 的延迟调度、存活计时、禁止移动与可选的死亡删除。`initialDelayMillis()` 为 0 时立即开始存活计时，否则先延迟再开始计时。五个实现保留原配置：

| 实现 | 注册名 | 初始延迟 | 存活时间 | 禁止移动 | 死亡删除 |
|---|---|---|---|---|---|
| `TimeAcceleratorAI2` | `timeaccelerator` | `0` | NPC `283086` 20 秒，其余 10 秒 | 是 | 否 |
| `TimeSlowAI2` | `timeslow` | `0` | NPC `283088` 20 秒，其余 10 秒 | 是 | 否 |
| `IsbariyaServantsAI2` | `isbariyaServants` | `0` | NPC `281659` 20 秒，其余 10 秒 | 否 | 否 |
| `TornadoAI2` | `tornado` | 1 秒 | 20 秒 | 否 | 否 |
| `LaksyakaOfferingAI2` | `laksyakaoffering` | 1 秒 | 30 秒 | 是 | 是 |

### Panesterra 神器对话与施法

`AbstractPanesterraArtifactAI2` 统一发送对话窗口 `1011`，在对话 `10000` 时调用 `handleUseItemStart(player)`，随后发送窗口 `0` 并返回 `true`。使用完成时向全世界在线玩家发送 `STR_Gab1_ARTIFACT_CASTING`，再对自身施放 1 级无动画技能。`ChaosWindAI2` 保留 `chaos_wind` 注册名并使用技能 `21747`，`MirageDanceAI2` 保留 `mirage_dance` 注册名并使用技能 `21746`。原 `Chaos_WindAI2` 与 `Mirage_DanceAI2` 已删除，类名改为驼峰式，注册值保持不变。

### 验证与剩余诊断

- 新增 `DelayedDespawnAiTest` 5 项与 `PanesterraArtifactAiTest` 1 项。含 `AI2EngineRegistrationValidationTest` 的两次定向运行分别通过 11 项和 7 项，均为 0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package`：`Tests run: 4714, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 05 秒。1,183 份本次 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 64,009,749 字节，`git diff --check` 通过，工作区在文档改动前保持干净。
- IDEA MCP 最终复检本批全部 11 个现存生产与测试文件，0 条告警，IDEA 构建通过。此结果不外推到整个仓库，反射注册假阳性与既有弱重复仍可能存在。
- Java 编辑全部通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第五批：自施法生命周期、对话传送与活动交互

本批从 `97da9a71f` 继续到 `16307a847`，共 10 个提交、98 个 Java 路径变更（+2,231 / −2,499），其中 7 个为新增测试类。所有 `@AIName` 注册字符串保持不变，类名中原有的下划线只有在没有外部引用时才移除。

### 周期自施法与 Kontesius 巡逻

`AbstractPeriodicSelfSkillAI2` 统一 6 个周期自施法 NPC：四个 PvP 竞技场机关、`ExplodingFlameAI2` 与 `IdgelDomeFireAI2`。前五个保留 `1,000/1,000` 毫秒的首次延迟和周期，爆炸火焰保留 `3,000/8,000`，Idgel Dome 火焰继续在存活 30 秒后删除。旧 `Exploding_FlameAI2` 类名改为 `ExplodingFlameAI2`，注册名 `exploding_flame` 保持原样。

`AbstractKontesiusGamptAI2` 统一三名永恒试炼巡逻守卫的 10 米接近触发、单次启动保护、行走状态广播和延迟删除。三个实现保留各自路径 `3015600001/3015600002/3015600003` 与删除延迟 `10,000/9,500/20,000` 毫秒，类名去掉下划线。

### 一次性自施法 NPC

`AbstractOneShotSelfSkillAI2` 将出生施法、施法延迟、存活时间、禁止移动、死亡删除和可选删除后处理收为公共流程。40 个实现类只保留配置与必要的收尾钩子：

- 龙主避难所普通版与苦痛版共 16 个 NPC 保留各自注册名、技能 ID、等级、施法延迟、存活时间、移动及死亡清理差异。`anguishedDragonLordRefuge` 的 `Rockslam` 继续使用技能 `20969`，普通版继续使用 `20968`。
- 永恒摇篮、灵魂堡垒与龙脊深渊的 7 个危害 NPC 中，`JotunGruntAI2` 继续在删除前发送延迟 10 秒的 `STR_IDEternity_02_Nepilim_Summon_MSG_02`，其他 NPC 保留立即施法、延迟施法及死亡删除差异。
- 阿图拉姆空中要塞、巴什蒙迪尔神殿、试炼挑战、德雷得奇安防御战、被吞没的奥菲丹桥、火之神殿与伦图斯基地的 10 个炸弹或机关中，`ExplosiveRootAI2`、`EresukigalBombAI2` 和 `RvrBombAI2` 在删除后调用 `scheduleRespawn`；`OphidanBombAI2` 保留先启动存活计时再施法的顺序。
- 提亚马特要塞、RvR、维尔索要塞、赛格尼亚与卡尔多的最后 7 个实现中，`ExplodingPearlAI2` 保留 `pollInstance` 对 `SHOULD_DECAY/SHOULD_RESPAWN/SHOULD_REWARD` 的否定回答；`RvrBombAI2` 保留删除后的重生调度。其余实现按原值配置技能、计时、移动与死亡清理。

### 秘密图书馆传送、Anikiki 巡逻、彩虹蛇节与 PvP 遗物

`AbstractSecretLibraryTeleportAI2` 统一 `OublietteAI2` 与 `LatriAI2` 的对话窗口 `1011`、任务选择 `10000`、2 米接近检测、任务完成检查和阵营传送。Oubliette 保留玩家阵营 `ASMODIANS`、任务 `2938` 与 `120010000 (1403.8525, 1063.2379, 206.02371, 89)`；Latri 保留 `ELYOS`、任务 `1926` 与 `110010000 (2034.6422, 1473.8812, 592.22534, 1)`。原先未使用的 `NpcAI2 ai` 参数与单分支 switch 已删除。

`AbstractAnikikiAI2` 统一两次钢铁耙号遭遇的 8 米触发、一次性行走启动、四只 `700553` 随从生成、8 号点表情、12 号点停止并删除，以及非主 NPC 在 5 秒后获得技能 `18189/20` 并回满生命。主甲板实现保留主 NPC `215412`、路径 `3001000001`、任务倒计时 300 秒和伤害固定为 1 的覆写；船舱实现保留主 NPC `219040`、路径 `3004600001` 与任务倒计时 900 秒。

`AbstractRainbowSnakeFestivalAI2` 统一两个彩虹蛇节 NPC 的活动对话、任务引擎转发、随机二选一增益和四效果清理流程。`DapplieAI2` 保留对话 NPC `832964/832975` 与奖励技能 `10978/10979`，`MotlieAI2` 保留 `832963/832974` 与 `10976/10977`；两者都保留 `10976..10979` 的管理顺序和各自原有的效果清理顺序。

`AbstractRelicsAI2` 统一 PvP 竞技场遗物的对话门槛、单次奖励、删除和按 NPC 重新刷新。`BlessedRelicsAI2` 保留 `701173/701187/701201/701834`，`CursedRelicsAI2` 保留 `701174/701188/701202/701835`。

### 验证与剩余诊断

- 新增 `PeriodicSelfSkillAiTest` 1 项、`KontesiusGamptAiTest` 2 项、`OneShotSelfSkillAiTest` 18 项、`SecretLibraryTeleportAiTest` 2 项、`AnikikiAiTest` 2 项、`RainbowSnakeFestivalAiTest` 2 项与 `RelicsAiTest` 2 项，共 29 项；各批定向运行均包含 `AI2EngineRegistrationValidationTest`，全部为 0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package`：`Tests run: 4699, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 10 秒。本次运行的 1,176 份 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 64,012,695 字节，`git diff --check` 通过。
- IDEA MCP 对 `97da9a71f` 之后全部 70 个现存生产与测试文件做最终告警复检，结果为 0 条；IDEA 逐批构建也全部通过。该结果只覆盖本批文件，不宣称清理整个仓库的历史弱重复或 `@AIName`/`@InstanceID` 反射注册假阳性。
- 本轮 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效；共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第六批：Panesterra 传送门、交互物与克洛梅德斯对话 NPC

本批从 `0316e03` 继续到 `ea1938083`，共 5 个提交、43 个 Java 路径变更（+664 / −731），包含 5 个新增测试类。全部 `@AIName` 注册字符串保持原样，15 个实现类去除类名中的下划线，两个阿比斯降临图标合并为一个多别名实现。

### Panesterra 晋升走廊

`AbstractPanesterraPortalAI2` 统一四个传送门的 65 级门槛、等级达标后的窗口 `10`、对话 `105` 的自动组队查询与 `SM_FIND_GROUP(0x1A, mapId)` 发送，以及对话 `10` 的重复打开行为。

- `WalkOfHonorAI2` 保留 NPC `731193/731194`，低于 65 级时发送窗口 `27` 与 `STR_MSG_Telepoter_GAb1_User07`。
- `PanesterraCommandersAI2` 保留 NPC `730940/730941` 与 `STR_MSG_Telepoter_GAb1_User05`。
- `PanesterraContributorsAI2` 保留 NPC `730942/730943` 与 `STR_MSG_Telepoter_GAb1_User03`。
- `AdvanceCorridorForDistinguishedServiceAI2` 保留 NPC `730967/730968`，等级不足时保持静默。

### 卡马尔交互物与奥菲丹战线部件

`AbstractKamarBattlefieldInteractableAI2` 统一 Reian Prisoner、Reian Supply、Reian Guardian Statue 与 Fuel Barrel 四个交互物。它们继续在对话开始时调用 `handleUseItemStart`、检查实例是否已开始，并只在首次使用时调用 `handleUseItemFinish` 后删除自身，均禁止移动。四个类名改为 `ReianPrisonerAI2`、`ReianSupplyAI2`、`ReianGuardianStatueAI2` 与 `FuelBarrelAI2`。

`AbstractMechanicalWeaponTestPartAI2` 统一奥菲丹战线两个武器测试部件。与原实现一致，它们不在对话开始时调用 `handleUseItemStart`，仅在首次使用后触发完成并删除，同时在出生 59 秒后自动删除。类名改为 `MechanicalWeaponTestPartAI2` 与 `MechanicalWeaponTestPartBoxAI2`。

### 阿比斯降临图标与克洛梅德斯试炼

`AbyssLandingProtectionIconAI2` 以 `@AIName("harbinger_protection_icon, redemption_protection_icon")` 保留两个注册名，继续在出生时依次施放技能 `22781/1` 与 `22783/1`，死亡后删除自身并禁止移动。

克洛梅德斯试炼的 3 个门共用 `AbstractKromedesDoorAI2`，继续以 `1011` 打开对话，确认 `1012` 时删除自身并发送关闭窗口 `0`。2 个受折磨囚徒共用 `AbstractKromedesCaptiveAI2`，继续在 `10000` 时删除自身，在 `1012` 时重新发送 `1012`。五个实现类都只保留 `@AIName` 注册值和驼峰式类名。

### 验证与剩余诊断

- 新增 `PanesterraPortalAiTest` 4 项、`KamarBattlefieldInteractableAiTest` 1 项、`MechanicalWeaponTestPartAiTest` 1 项、`AbyssLandingProtectionIconAiTest` 1 项、`KromedesDialogNpcAiTest` 2 项，共 9 项。五次定向运行均包含 `AI2EngineRegistrationValidationTest`，全部 0 失败、0 错误、0 跳过。
- 全量 `mvn -o -B package`：`Tests run: 4708, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 2 分 54 秒。1,181 份本次 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 64,010,433 字节，`git diff --check` 通过。
- IDEA MCP 最终复检本批全部 26 个现存 Java 文件为 0 条告警，五次 IDEA 构建均通过。该结果只覆盖本批文件，不宣称清理全仓历史弱重复与 `@AIName`/`@InstanceID` 反射注册假阳性。
- 本轮 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效；共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第四批：内部通道、Transidium 防御物、IDF6 与 IDF5

本批从 `1dccbf3` 继续到 `627a668`，共 4 个提交、17 个 Java 路径变更（+564 / −837），包含 4 个新增测试类。四组均保留所有原有 `@AIName` 字符串，使用逗号多别名将同构实现合并到单个类。

### 龙主避难所内部通道

`InternalPassageAI2` 注册 `internal_passage_in` 和 `internal_passage_out`。传送仅在玩家当前世界为 `300520000` 或 `300630000` 时发生，目标世界仍是玩家当前世界，坐标与朝向如下：

| 世界内 NPC | 目的地 | 朝向 |
|---|---|---|
| `730673` | `(217.144, 195.616, 246.071)` | `0` |
| `730674` | `(785.866, 197.713, 246.071)` | `0` |
| `730675` | `(217.947, 832.552, 246.071)` | `0` |
| `730676` | `(779.178, 833.055, 246.071)` | `0` |
| `730633` | `(530.0911, 480.24875, 417.40436)` | `103` |
| `730634` | `(477.32306, 549.42285, 417.40436)` | `43` |
| `730635` | `(530.8401, 549.626, 417.40436)` | `17` |
| `730636` | `(504.3792, 520.4297, 417.40436)` | `61` |

### Transidium Annex 护盾与机库控制器

`TransidiumAnnexDefenseAI2` 注册 `advance_corridor_shield` 和 `hangar_controller`，使用 `AtomicBoolean` 保证首次受击只处理一次。`297306..297309` 依次发送 `STR_MSG_GAB1_SUB_PORTAL_DEST_69..72_ATTACKED`，`297310..297313` 依次发送 `STR_MSG_GAB1_SUB_TANK_A..D_ATTACKED`。广播仅发给当前世界地图实例中的在线玩家，`isMoveSupported()` 继续返回 `false`。

### 龙识者巢穴神器强化装置

`DragonArtifactBoostAI2` 注册三个别名 `IDF6_Dragon_Artifact_Boost_A/B/C`，并按 NPC `857974/857975/857976` 选择配置：

| NPC | 护盾门 `703159` | 六只增援的刷新点 | 冲锋目标 | 增援模板顺序 |
|---|---|---|---|---|
| `857974` | `(238.9179, 292.35995, 318.56708, 111)` | `(243.8898, 288.99213, 318.18826, 115)` | `(272.1099, 271.96097, 318.85516)` | `220432,220433,220432,220434,220435,220438` |
| `857975` | `(271.6446, 200.95601, 318.28824, 18)` | `(274.73267, 204.81718, 318.10443, 18)` | `(292.63412, 227.10744, 318.7312)` | `220432,220433,220432,220435,220436,220439` |
| `857976` | `(335.19684, 323.7957, 319.2191, 82)` | `(333.3891, 319.6643, 318.8283, 82)` | `(312.16144, 285.48962, 318.85556)` | `220432,220433,220432,220435,220436,220440` |

阶段仍仅在生命百分比严格等于 `99/80/60/40/8` 时按 1 至 5 递增，不会因为跳过一个阈值而补发。每次触发发送 `STR_MSG_IDF6_Dragon_Attack_Tower`，随后在 10 秒、20 秒、30 秒发送 `1402785`、`1402833`、`1402834`。原实现中从不影响分支的 `canThink`、`isAggred` 和无外部作用的 `handleBackHome` 覆写已清理，未使用的 `despawn` 和恒定坐标参数不再传递。

### 铁壁战场战地族长

`IronWallWarfrontChiefAI2` 注册 `IDF5TDWar_chief_d` 与 `IDF5TDWar_chief_l`，两条首次受击路径共享一个 `AtomicBoolean`。20 个 NPC 的映射完整保留：

- `233498..233507` 对应 `STR_MSG_IDF5_TD_War_Officer_Da_01..10`。
- `233518..233527` 对应 `STR_MSG_IDF5_TD_War_Officer_Li_01..10`。

### 验证与剩余诊断

- 新增 `InternalPassageAiTest`、`TransidiumAnnexDefenseAiTest`、`DragonArtifactBoostAiTest` 各 2 项，`IronWallWarfrontChiefAiTest` 1 项，共 7 项。
- 四次定向运行均包含 `AI2EngineRegistrationValidationTest`，分别通过 8、8、8、7 项，全部 0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package`：`Tests run: 4670, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 2 分 52 秒。1,169 份本次 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 64,027,625 字节，`git diff --check` 通过，工作区在文档改动前保持干净。
- IDEA MCP 最终复检本批全部 8 个现存生产与测试文件，0 条告警。此结果不外推到整个仓库，反射注册假阳性与既有弱重复仍可能存在。
- Java 编辑全部通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第八批：风道控制器、区域传送与解封装置数据表

本批从 `5a6ad7f` 继续到 `5765323`，共 4 个提交、25 个 Java 路径变更（+631 / −1,056），包含 4 个新增测试类。四组实现均由按 NPC ID 查找的数据表驱动，合计删除 17 个同构实现类，所有原有 `@AIName` 注册字符串保持原样。

### 红鬃防御战风道控制器

`WindStreamAI2` 注册十个别名 `WindStream_01_Da`、`WindStream_01_Li` 至 `WindStream_05_Da`、`WindStream_05_Li`，并删除原十个 `WindStream_0X_*AI2` 类。表内保存每个控制器的世界 ID（`302300000` 或 `302200000`）、坐标、风道 ID（`359..370`）和第二生成物的实体 ID（`563..1284`）。行为保留出生时状态 `0` 广播、5 秒后向全世界广播状态 `1`、使用 `220970` 生成风道对象、按控制器 NPC ID 清理旧实体，以及删除生成物与持有者。原实现里 `windStream != null` 检查位于已调用 `windStreamAnnounce` 之后而不可达，随统一流程删除。

### 恩斯哈尔黑暗军团传送门开启者

`DarkLegionPortalOpenerAI2` 注册 `draidog, grimreoff, negarton`，删除原三个类。`804839` 使用钥匙 `185000233` 和坐标 `(1818.7255, 2550.4365, 300.012, 71)`，`804840` 使用 `185000234` 和 `(1474.6984, 1796.5096, 330.69998, 103)`，`804841` 使用 `185000235` 和 `(803.0243, 1260.2048, 252.79918, 63)`。持有钥匙时打开对话 `10`，否则打开 `27`；在对话 `10000` 消耗钥匙后广播 `STR_MSG_DARK_SIDE_LEGION_DIRECT_PORTAL_OPEN`、生成 `702721` 并在 300 秒后清理，最后关闭窗口 `0` 并返回 `true`。

### 天空岛裂隙传送石

`SkyIslandRiftAI2` 注册 `sky_island_rift_E, sky_island_rift_A`，删除伊鲁玛与诺斯沃德的原两个类。表内保留伊鲁玛 `805897..805906` 到世界 `210100000` 与诺斯沃德 `805862..805871` 到世界 `220110000` 的 20 组坐标和朝向。出生时对表内 NPC 安排 `3_600_000` 毫秒后删除，对话窗口保持 `1011`、`10000`、`0`。

### 伊德格尔地标解封装置

`UnsealingDeviceAI2` 继承 `ActionItemNpcAI2`，注册 `Unsealing_Device_Elyos, Unsealing_Device_Asmodians`，删除原两个类。天族 NPC `806343..806346` 与魔族 NPC `806375..806378` 的解封生成物逐项保留，包括每个生成物的模板、坐标与实体 ID。首次使用仍按原顺序执行 `AI2Actions.deleteOwner` 与 `AI2Actions.handleUseItemFinish`，且 `isMoveSupported` 继续返回 `false`。

### 验证与剩余诊断

- 新增 `WindStreamAiTest`、`DarkLegionPortalOpenerAiTest`、`SkyIslandRiftAiTest` 各 2 项，`UnsealingDeviceAiTest` 1 项，共 7 项。
- 含 `AI2EngineRegistrationValidationTest` 与 `AI2ProductionRegistrationContractTest` 的定向运行通过 14 项，均为 0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package`：`Tests run: 4721, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 07 秒。1,187 份本次 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 63,989,330 字节，`git diff --check` 通过，工作区在文档改动前保持干净。
- IDEA MCP 复检本批新增 8 个生产与测试文件为 0 条告警，定向构建通过。此结果不外推到整个仓库，反射注册假阳性与既有弱重复仍可能存在。
- Java 编辑全部通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

## 2026-12-16 第九批：代理人战争、区域传送与 RvR 公告数据表

本批从 `c213ea2` 继续到 `9b657b5`，共 6 个提交、25 个 Java 路径变更（+816 / −906），包含 6 个新增测试类与 12 个新增用例。六组实现均由按 NPC ID 查找的数据表驱动，合计删除 12 个同构实现类，所有原有 `@AIName` 注册字符串保持原样。

### 强化代理人

`EmpoweredAgentAI2` 注册 `empowered_mastarius, empowered_veille`。表内为 `235065` 与 `235064` 分别保留受击公告、击杀消息 `1400323/1400324`、奥德集中器 `296913/296914` 与 `296907/296908`、能量技能 `12119/12120`、作用阵营及据点占领阵营。两套流程继续在 50% 与 10% 血量阶段发送原公告，死亡时向 15 米内玩家发送 `Agent_Fight` 指南并奖励 500 点 GP，分别调用 `stopAgentFight(1)` 与据点 `90` 占领。

### 海洛恩孵化卵

`HeironEggSpawnerAI2` 注册 `GojiraEgg, klawspawn`，替换原两个类。`700192` 在受击且 `212142` 不存在时按 `Rnd.get(0, 100) < 10` 生成 `212142`，`700209` 以相同规则生成 `212120`。继续禁止思考、固定 1 点伤害、静默死亡并在死亡后删除自身。

### 恩斯哈尔石化巨人

`PetrifiedJotunAI2` 注册 `nepilim_1, nepilim_2`。玩家进入 10 米范围后仅触发一次，`219774 → 219776`、`219775 → 219777` 生成替换 NPC，随后删除自身、安排重生并在 300,000 毫秒后清理替换 NPC，继续保持禁止移动。

### 学院与修道院传送门

`AcademyToCapitalPortalAI2` 注册 `kats, mptp`。达到 10 级时发送对话 `1011`，对话 `10000` 传送到主城，对话 `10001` 在任务 `10521/20521` 完成时传送到房产区。四个传送世界、坐标、朝向和 `TeleportAnimation.BEAM_ANIMATION` 均按原值保存。

### 裂隙逃亡侦察兵

`RiftEscapeScoutAI2` 注册 `tunes_of_splendor_scout, archon_shadow_scout`。`806236 → 701132`、`806237 → 701131` 的裂隙生成在 2,500 毫秒后执行并在 12,500 毫秒后清理，侦察兵自身 10,000 毫秒后删除，呼喊 `1501533/1501532` 继续在 5,000 与 8,000 毫秒发送。随机出生门禁 `NpcAiRandomSpawnTest` 的调用方路径同步更新。

### RvR 将军与军官

`RvrBossAI2` 注册 `rvr_general, rvr_officer`，保留 3,540,000 毫秒存活计时和 15 米范围 `Rvr_Guide` 指南。12 个 NPC 继续映射到对应公告，`857733..857735` 与 `857740..857742` 为 `STR_MSG_RVR_LF3/DF3_BOSS_HEAL_NOTICE_01..03`，`857737..857739` 与 `857744..857746` 为 `STR_MSG_RVR_LF3/DF3_BOSS_KILL_NOTICE_01..03`。

### 验证与剩余诊断

- 新增 `EmpoweredAgentAiTest`、`HeironEggSpawnerAiTest`、`PetrifiedJotunAiTest`、`AcademyToCapitalPortalAiTest`、`RiftEscapeScoutAiTest`、`RvrBossAiTest` 各 2 项，共 12 项。
- 含 `NpcAiRandomSpawnTest`、`AI2EngineRegistrationValidationTest` 与 `AI2ProductionRegistrationContractTest` 的定向运行通过 21 项，均为 0 失败、0 错误、0 跳过。
- 最终全量 `mvn -o -B package`：`Tests run: 4733, Failures: 0, Errors: 0, Skipped: 9`，`BUILD SUCCESS`，用时 3 分 03 秒。1,193 份本次 surefire XML 汇总与 Maven 输出一致。
- `target/AionEmu.jar` 为 63,984,531 字节，`git diff --check` 通过，工作区在文档改动前保持干净。
- IDEA MCP 复检本批 13 个新增或修改的 Java 文件，修复 1 个 `SameParameterValue` 后为 0 条告警，IDEA 构建通过。此结果不外推到整个仓库，反射注册假阳性与既有弱重复仍可能存在。
- Java 编辑全部通过 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。
