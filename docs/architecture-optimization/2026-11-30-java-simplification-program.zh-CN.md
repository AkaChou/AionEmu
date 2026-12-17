# AionEmu Java 类/方法大规模简化重构方案 (2026-11-30)

## AionEmu Java Class/Method Simplification Program

> **English summary**: This document defines the second architecture-optimization round for AionEmu. It targets 67 classes over 1,000 lines, five methods over 900 lines, and large clusters of duplicated instance/DAO/XML helpers. The program is organized into 15 batches across four waves, with a hard bias toward behavior-preserving refactoring, golden diffs, and focused verification. Public API evolution is allowed only when strict tests or golden evidence prove identical observable results; otherwise strict equivalence and compatibility bridges are required. Mandatory Spring dependencies use `private final` plus `@RequiredArgsConstructor`; optional/lifecycle dependencies keep `ObjectProvider` or optional setters; no new `@Data`. Build and test execution remain subject to explicit user authorization.
>
> 状态：方案已定稿（Agent 1/2/3 调研完成；用户已确认全案 15 批、800/60 行、公共 API 可演进但须严格测试兜底、每批聚焦 + 每 3 批全量、前后一致硬门槛、Lombok 构造器注入）。下一步：B0 基线。
>
> 定位：这是继 2026-10-10 架构优化之后的**第二轮**，不做全库重写，而是以“行为等价 + 可验证”为前提，按评分滚动清理长类、长方法与重复实现。

## 目录

- [1. 目标与非目标](#1-目标与非目标)
- [2. 现状基线（只读统计）](#2-现状基线只读统计)
- [3. 重构原则与红线](#3-重构原则与红线)
- [4. 设计模式目录](#4-设计模式目录按适用性排序)
- [5. JDK 25 使用规则](#5-jdk-25-使用规则)
- [6. 候选清单与评分](#6-候选清单与评分)
- [7. 单批工作流（SOP）](#7-单批工作流sop)
- [8. 验证矩阵](#8-验证矩阵)
- [9. 指标与验收](#9-指标与验收)
- [10. 风险与回滚](#10-风险与回滚)
- [11. 交付物](#11-交付物)
- [12. 已确认决策与下一步](#12-已确认决策与下一步)
- [13. 方案审批记录](#13-方案审批记录)

## 1. 目标与非目标

### 1.1 目标

1. **类更短、职责更单一**：优先处理 B0 实测的 66 个 >1000 行的类，尤其是 `instance`（22 个）、`services`（9 个）、`questEngine`（8 个）。
2. **方法更短、参数更少**：拆解 7,259 / 1,384 / 1,201 / 1,155 / 993 行级巨型方法；长参数列表改为参数对象。
3. **抽取公共方法**：把副本脚本中 83 份 `sendMsgByRace`（67 份匿名类同体 + 3 份 lambda + 13 份带 Future 跟踪）、146 份 `despawnNpc`（76 份 `Npc` 同体 + 63 份 `int` 同体 + 3 份 `killSilently` + 4 个单例组）、119 份 `sp`（28+28 份包装器 + 9 参模板 + 28 份 walker 变体 + 63 份任务字段差异变体）、21 份 `getNpcs`（16 份同体）等重复实现收敛到基类/工具类；同时清理 DAO、网络写包、XML 加载中的跨模块样板。
4. **用设计模式消除结构性重复**：模板方法、策略 + 注册表、门面、参数对象、值对象；不为模式而模式。
5. **符合 JDK 25 语法基线**：record、sealed、模式匹配、switch 表达式等只在提升清晰度且不改变行为时使用。
6. **功能不变**：公共 API、日志、协议字节、任务/副本时序、随机数顺序、锁语义全部保持等价。
7. **Lombok 与构造器注入**：Spring 强制依赖统一 `private final` + `@RequiredArgsConstructor`；可选/生命周期依赖保留 `ObjectProvider`/optional setter；不新增 `@Data`。

### 1.2 非目标

- 不做纯格式化、纯改名、纯 import 排序的全库扰动。
- 不重写稳定且职责清晰的小类。
- 不修改配置键、数据库 schema、任务 XML 语义、网络协议语义。
- 不引入新框架、新依赖、预览特性、虚拟线程改造。
- 不为了缩短行数把内聚类强行切碎；行数是诊断指标，不是唯一目标。

## 2. 现状基线（只读统计）

### 2.1 规模

- `src/main/java`：4,892 个 Java 文件、637,689 行（含注释/空行）。
- 95% 行数在 `gameserver`：`model 86,155`、`ai 80,128`、`services 76,314`、`instance 70,032`、`network 69,401`、`questEngine 45,838`。
- 文件长度分布：`>=2000` 行 8 个；`1500–1999` 行 9 个；`1000–1499` 行 49 个；`800–999` 行 37 个；`500–799` 行 110 个；`<500` 行 4,679 个。
- 67 个文件 >1000 行；其中 `instance` 22、`services` 9、`questEngine` 8、`model` 5、`controllers` 4、`configs` 4。

### 2.2 最大类与结构问题（Agent 1）

| 类（仓库相对路径） | 行数/方法数 | 结构问题 |
|---|---:|---|
| `src/main/java/com/aionemu/gameserver/network/aion/serverpackets/SM_SYSTEM_MESSAGE.java` | 24,950 / 2,066 | 消息码静态工厂目录；**排除** |
| `src/main/java/com/aionemu/gameserver/ai/AggressiveNpcAI2.java` | 7,463 / 33 | `handleSpawned` **91–7349 行（7,259 行）**，24 个顺序 switch 共 7,182 个 case，实质是数据表 |
| `src/main/java/com/aionemu/gameserver/ai/RetailPatternAI2.java` | 3,989 / 238 | `supports` 143 行/32 if、`matches` 176 行、`execute` 174 行字符串 switch |
| `src/main/java/com/aionemu/gameserver/questEngine/tablelane/DataDrivenNativeRuntime.java` | 3,243 / 109 | `create` 13 参并调用 35 参构造；`ActionPlan` 12 组件、`RowPlan` 11 组件；`scanFacedActions` 228 行 |
| `src/main/java/com/aionemu/gameserver/controllers/movement/NpcMoveController.java` | 2,850 / 155 | `moveToLocation` 209 行、`moveToDestination` 173 行；14/11/10/9 参长参数 |
| `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/crucible/EmpyreanCrucibleInstance.java` | 2,312 / 53 | `onDie` **173–1556 行（1,384 行）**，380 case，depth 10 |
| `src/main/java/com/aionemu/gameserver/model/gameobjects/player/Player.java` | 2,138 / 244 | 已有 `@Getter/@Setter`，仍手写 73 个 getter + 66 个 setter；其中 81 个是纯直读/直写（43 getter/38 setter）；PvP 关系规则混杂 |
| `src/main/java/com/aionemu/gameserver/configs/main/CustomConfig.java` | 2,030 / 218 | 配置访问器；**排除** |
| `src/main/java/com/aionemu/gameserver/world/geo/path/PathData.java` | 1,910 / 110 | 二进制加载 + A* + workspace 缓存混杂 |
| `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/BastionOfSoulsInstance.java` | 1,762 / 107 | `startInstanceTask` 349 行、42 个匿名 Runnable |
| `src/main/java/com/aionemu/gameserver/questEngine/QuestEngine.java` | 1,695 / 84 | 事件分发器，无超长方法；**低优先** |
| `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/DrakenspireDepthsInstance.java` | 1,688 / 106 | `onDie` **145–1299 行（1,155 行）**，62 个 Runnable，12 处重复种族 switch |
| `src/main/java/com/aionemu/gameserver/questEngine/definition/QuestXmlBlockExpander.java` | 1,668 / 72 | `expandEquipmentExchange` 208 行；71 个私有静态方法；子块 switch 重复 |
| `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/DrakenspireDepthsQInstance.java` | 1,649 / 101 | `onDie` **184–1176 行（993 行）**；与上者同构 |
| `src/main/java/com/aionemu/gameserver/network/aion/serverpackets/SM_INSTANCE_SCORE.java` | 1,598 / 8 | `writeImpl` **220–1420 行（1,201 行）**，38 个 mapId case，622 次 write |
| `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/illuminaryObelisk/IlluminaryObeliskInstance.java` | 1,442 / 114 | 原与 `Infernal_IlluminaryObeliskInstance` 同构；已抽基类，现为 18 行数据子类 |
| `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/illuminaryObelisk/Infernal_IlluminaryObeliskInstance.java` | 1,442 / 114 | 同上，现为 18 行数据子类 |
| `src/main/java/com/aionemu/gameserver/services/LegionService.java` | 1,461 / 70 | `:511–623` 网络请求 + 持久化 + 权限混杂 |
| `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/FissureOfOblivionInstance.java` | 1,454 / 136 | 与 `event/Opportunity_FissureOfOblivionInstance` 同构，diff 542 行 |
| `src/main/java/com/aionemu/gameserver/services/events/bg/Battleground.java` | 1,376 | 战场状态与奖励 |
| `src/main/java/com/aionemu/gameserver/services/QuestService.java` | 1,374 | 任务接取/完成/奖励聚合 |
| `src/main/java/com/aionemu/gameserver/dataholders/loadingutils/XmlDataLoader.java` | 1,371 | 反射式 XML 加载 |
| `src/main/java/com/aionemu/gameserver/controllers/PlayerController.java` | 1,361 | 受源码切片断言保护；**保守** |
| `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/ShugoImperialTombInstance.java` | 1,349 | 阶段脚本 |
| `src/main/java/com/aionemu/gameserver/services/teleport/TeleportService2.java` | 1,331 | 传送校验/费用/目标混杂 |
| `src/main/java/com/aionemu/gameserver/world/geo/path/PathService.java` | 1,198 | 路径服务与缓存（形状压缩已拆 `PathShaping`） |
| `src/main/java/com/aionemu/gameserver/model/gameobjects/player/Equipment.java` | 1,321 | 装备聚合；2026-10-10 已重构过 |
| `src/main/java/com/aionemu/gameserver/skillengine/model/Effect.java` | 1,309 | 效果模型；2026-10-10 已重构过 |
| `src/main/java/com/aionemu/gameserver/questEngine/tablelane/NativeQuestTableLoader.java` | 1,307 | 任务表加载 |

### 2.3 重复实现（Agent 1 + Agent 2 证据）

- **副本脚本辅助方法**：`sendMsgByRace(int,Race,int)` 有 **83 个定义/15 种方法体、1 个限定调用 + 1,367 个裸调用**（67 份匿名类同体 `ea586ea7be`、3 份 lambda `941a8285b8`、13 份 `xxxTask.add(...)` 变体；如 `OccupiedRentusBaseInstance.java:377`、`TheShugoEmperorVaultInstance.java:643`、`AshunatalDredgionInstance.java:776`、`BastionOfSoulsInstance.java:1649`）；`despawnNpc` **146 个定义/7 种方法体**（76 份 `Npc` 同体 `aab020775d`：73 个副本处理器 + 3 个 AI；63 份 `int` 同体 `51a7aaf9e4`；3 份 `killSilently`）；`sp` **119 个定义/55 种方法体**（28 份 6 参包装器 `cd25c7554e`、28 份 8 参包装器 `a1077c5272`、9 参模板、28 份 walker、63 份任务字段差异变体）；`getNpcs` **21 个定义/6 种方法体**（16 份同体 `0ae31ad781`）。另有 28 份 `sendMsg(String)`、14 份 `sendMessage(int,long)`、397 处 `doOnAllPlayers(new Visitor<Player>(){...})` 匿名类。
- **通道差异**：`GeneralInstanceHandler.sendMsg` 走 `NpcShoutsService`，与脚本里的 `new SM_SYSTEM_MESSAGE(msg)` **不是同一通道**，只能新增方法、不能替换；`AshunatalDredgionInstance:776` 变体把 `Future` 收进 list 用于取消，必须保留可拿到 `ScheduledFuture` 的钩子；`instance` 在 `onInstanceCreate` 前为 null。
- **DAO 样板**：`catch (DataAccessException)` 固定形态 **317 处/74 个文件**（如 `AccountDataDaoImpl.java:32-39`、`:43-49`、`MailDaoImpl.java:74-90`、`PlayerDaoImpl.java` 893 行/14 处 `QueryWrapper.create()`）；另有 176 处 `QueryWrapper.create()`、118 处 `UpdateChain`。
- **DAO 空值归一化**：**24 个定义/16 个文件**；真正成组的是 `intValue(Integer)` 10 份同体（`PlayerDaoImpl.java:846`、`InventoryDaoImpl.java:596`、`PlayerSettingDaoImpl.java:158`、`LadderPlayerDaoImpl.java:218`、`PlayerSkillDaoImpl.java:221`、`BrokerDaoImpl.java:290`、`PlayerRegisteredItemDaoImpl.java:508`、`PlayerSkillSkinDaoImpl.java:99`、`MailDaoImpl.java:338`、`ItemStoneDaoImpl.java:373`）与 `toInt(Object)` 2 份（`LegionMemberDaoImpl.java:214`、`CompetitionRankingDaoImpl.java:298`）；其余是单例/不同契约（`longValue`/`floatValue`/`byteValue`/`booleanValue`/`BigInteger`）。`CompetitionRankingDaoImpl.java:298` 的 `intValue(Object)` 与 `AbyssRankDaoImpl.java:389/398` 的 `(Map,String)` 版本语义不同，不能并成一个重载。
- **网络写样板**：`writeS` 4 份但 **3 种 null 契约，禁止合并**：`AionServerPacket.java:99` 写定长全零字段；`PacketWriteHelper.java:85` 与 chatserver `BaseServerPacket.java:85` 写单个 `\0`；commons `BaseServerPacket.java:105` 写 `\u0000`。`PacketWriteHelper.java:25-113` 与 commons `BaseServerPacket` 的写 API 平行，只有 3 个 extenders（`ItemInfoBlob`、`ItemBlobEntry`、`UseableItemObject`），本轮不动。
- **长度前缀帧**：6 份实现（`LsServerPacket.java:31-35`、`CsServerPacket.java:29-33`、loginserver `GsServerPacket.java:30-33`、chatserver `GsServerPacket.java:30-33`、gameserver `AionServerPacket.java:65-69`、loginserver `AionServerPacket.java:28-36`）。差异必须逐个保留：GS Aion 包要 `Crypt.encodeOpcodec` 混淆 opcode 并加密整段；LS Aion 包是“先加密再回填 size 到 index 0”：`short size = (short)(con.encrypt(b)+2); buf.putShort(0,size); buf.position(0).limit(size);`；opcode 有 byte/short 两种宽度。
- **线程池**：`gameserver/utils/ThreadPoolManager.java` 496 行/697 个 import；`loginserver/utils/ThreadPoolManager.java` 364 行/13 个 import；`commons/network/util/ThreadPoolManager.java` 202 行/2 个 import；GS vs LS 归一化 diff 748 行。线程数、ForkJoin、purge 周期、关闭顺序/await 全不同，**禁止合并**；本轮只评估“删 LS 副本 + 显式注入”，并保留 LS 的 `2+4*cores`/无 ForkJoin/150,000ms purge/3 池关闭与 GS 的 `ThreadConfig`/ForkJoin/1,000,000ms purge/4 池关闭。
- **随机数**：`gameserver/utils/RndArray.java:20` 是 `commons/utils/Rnd.java:34-47/55-57` 的整类复制；两者是**两个独立 MTRandom 实例**，合并会改变随机序列，影响掉落/刷怪。本轮不替换，只禁止新代码使用 `RndArray`。
- **角度/距离**：`PositionUtil.java:20-37/40-57/83-97` 三次写同一段 wrap；`NpcMoveController.java:779-792`、`FortressAssault.java:99`、`SiegeWeaponMoveController.java:91` 内联 `MathUtil.convertDegreeToHeading`（`MathUtil.java:355-357`）的等价逻辑；3D 距离公式 8–10 处（`BoundingSphere.java:244`、`SpatialPathfinder.java:134/178`、`PathService.java:913/958/971/1218`、`WaterVolumeStore.java:230`、`GeomUtil.java:93`、`Point3D.java:39`）。热路径用 `FastMath`，精度差异会改变寻路采样，不能无差别替换。
- **吞异常/丢 cause**：98 个空 catch、56 个 `catch (Exception ignored)`（`AbstractCronTask.java:127/140/156/170`、`QuestTemplate.java:602/612/625/683`）；明确丢 cause 的 error 日志 5 处（`ShutdownHook.java:110/139`、`AionConnection.java:230`、`JAXBUtil.java:188`、`SpawnsData2.java:943/1037`）。空 catch 多为清理/取消任务，改成打日志会显著增加日志量，只修 5 处明确丢 cause 的。
- **XML 加载样板**：`RetailAiDefinitionLoader.java:187-217/219/266/294/319-387/389/422/442/604` 单文件内 10 份 open/parse；`NpcDropData.java:156/360`、`NpcCombatElementsDefinitionLoader.java:65` 同类。异常文本 `"Failed to load <what> from " + file.getPath()` 属诊断契约，保留原串。
- **已收敛/不动**：配置读取只剩 10 处手写 `properties.getProperty(...)`，62 个 config 类共 727 个 `@Property`，`ConfigurableProcessor` 已统一；AI 状态 OR 链仅 3 处；`Math.max(a, Math.min(...))` 仅 10 处且 `FastMath.clamp` 已存在；ByteBuffer 池化仅 15 处，无必要；model 层无放错的公共静态工具方法。`PacketSendUtility` 的 13 个消息包装可折成 1 个私有方法，但 `sendSys2Message:109` **故意忽略 sender**（传 null/WHITE），不能顺手修正；`new SM_SYSTEM_MESSAGE(...)` 5,239 处、2,656 个 `STR_*` 工厂属生成代码，`broadcast*` 740 处已统一，不再硬抽。

### 2.3.1 同构副本

- `IlluminaryObeliskInstance` vs `Infernal_IlluminaryObeliskInstance`：原各 1,442 行，43 hunks、247+/247−、1,195 行相同（约 83% 同构）；已抽 `AbstractIlluminaryObeliskInstance`，两个具体类各 18 行。
- `FissureOfOblivionInstance`（1,454） vs `event/Opportunity_FissureOfOblivionInstance`（1,326）：diff 542 行。
- `DrakenspireDepthsInstance`（1,688） vs `DrakenspireDepthsQInstance`（1,649）：diff 1,057 行。
- XML 属性/子节点读取逻辑重复：`QuestXmlBlockExpander.java:1522/1538/1542`、`QuestDefinitionXmlCompiler.java:977/992`、`QuestDefinitionCatalogManifest.java:379`。

### 2.4 排除项与不可动物

| 对象 | 原因 |
|---|---|
| `SM_SYSTEM_MESSAGE` | 手工维护的消息码静态工厂（2,066 个短方法）；拆分类会破坏 static API；lint 超时；应从消息表生成而非手拆 |
| `CustomConfig`、`RateConfig`、`LegionConfig`、`AutoGroupConfig` | 配置字段 + 访问器；拆分破坏 `@ConfigurationProperties`/属性绑定 |
| `TribeClass` | 常量表 |
| `QuestDsl` | 流式 DSL，172 个短方法属于 API 表面 |
| JAXB/XML 模板 | 约 880 个文件含 `@Xml`、4,815 处注解；字段名、getter/setter、静态工厂、`merge(SelfType)` 都是 `StreamingXmlBinder`/`XmlDataLoader` 的反射契约 |
| MyBatis-Flex Po/Mapper | 88 个 Mapper、88 个 `@Table` 实体；`@Table`/`@Id`/字段名/无参构造/TableDef 都是契约，禁止改 record |
| 动态加载 handler | `AI2Engine` 扫描 `com.aionemu.gameserver.ai` 并反射构造；`InstanceEngine`、`ZoneService`、`ChatCommandsLoader`、`TaskManagerFromDB` 等同样依赖 FQCN/无参构造；不得随意移动/改名 |
| Spring 扫描入口 | `AionBootApplication` 的 `@MapperScan` 包列表、`@EnableConfigurationProperties`、`spring.factories` 中的类名 |
| 静态单例 provider 桥 | `instanceProvider`/`resolvedInstance`/`getInstance()`/`setInstanceProvider()` 名称与语义；约 7,244 处 `getInstance()`；`LegacySingletonFallbackAuditTest` 冻结 131 个退役类 |
| 可选生命周期依赖 | 123 处 `@Autowired` 分布在 33 个类，几乎全是 `required = false` 的可选 setter/方法注入（字段级为 0）；改成构造器必需参数可能导致启动失败/循环依赖 |
| `QuestEngine` | 五守则保护（门面 API、日志类别、调用图、锁语义、迁移行逐字）；只做低风险局部整理 |
| `ProductionQuestDefinitions` 反射字段 | `catalog/overlayView/startupPreload/startupCatalog` 被测试反射；不得改名/删字段 |
| `PlayerController`、`Skill` | 源码切片/字节码断言保护；方法签名与合成类必须保持 |

### 2.5 验证基线与盲区（Agent 3）

- `src/test/java`：1,121 个文件、160,542 行；1,081 个含 `@Test`；全部普通 JUnit 5。
- **无 `@SpringBootTest`、无 `ApplicationContextRunner`、无 `@Tag`**；构造器/可选装配/扫描失败不一定被现有测试捕获。
- 无 `.idea/runConfigurations` 入库；无 CI test job；实际验证入口是 IDEA MCP（静态诊断、`build_project`、聚焦 JUnit），Maven 为备选。
- `ServiceConstructorInjectionTest` 只覆盖约 50/89 个服务；`LegacySingletonFallbackAuditTest` 冻结 131 个退役类；`LocalizedLogCallsTest` 要求 `I18n.get` 调用点 ≥1,000。
- 生产任务目录基线：OK=707、失败 0、白名单违规 0；任何 quest 编译器/引擎改动都必须复跑该门禁。
- 历史测试基线约 40–41 个既有失败类；旧快照不可信。2026-11-30 B0 实测：1,089 个测试类、4,392 个测试、0 failure、0 error、9 skipped（`mvn -q test`，198.039s），后续以 B0 为干净基线。
- IDEA 增量编译可能产生陈旧 class 假红灯；先显式 build，再跑测试。

## 3. 重构原则与红线

### 3.1 行为等价清单（每批逐项核对）

- **前后一致是硬门槛**：每批必须产出“前后一致证据包”（见 §3.3）；没有证据视为未完成，不得进入下一批，也不得以“编译通过/人工检查”替代。
- 公共/受保护方法签名、可见性、返回类型不变；除非单独获批。
- **公共 API 演进闸门（用户决策）**：允许演进，但每个被改/删的 public/protected 成员必须同时具备“旧可观察行为”的严格测试或 golden（返回值、异常、协议字节、日志、时序至少覆盖其一），且新旧结果逐项一致；没有测试兜底的，退回严格等价，保留旧签名/桥接方法。禁止“先改 API、测试以后补”。
  - 可接受的兜底：现有聚焦单测、新增回归单测、协议/映射/XML golden、源码切片/字节码断言、可重复的实机脚本记录。
  - 不可接受的兜底：“编译通过”“IDE 没报错”“人工看了一遍”“服务端能启动”这类无法逐项比对的证据。
- 返回值语义不变：`null` vs 空集合、`0` vs 缺省、异常类型与消息。
- 异常必须保留 cause；不得新增空 catch 或吞异常。异常类型、消息、cause 链是契约；堆栈行号变化不算契约（除非测试显式断言）。
- 日志 key、级别、类别、输出顺序不变；新增日志必须走 `I18n.get(...)` 且中英 properties 同步。
- 网络协议字节序、opcode、字段顺序、长度计算不变。
- 集合迭代顺序、`HashMap`→`LinkedHashMap`/`EnumMap` 等替换必须逐处确认。
- 随机数调用次数与顺序不变（`Rnd` 序列不可重排）。
- 调度器延迟、任务提交顺序、线程边界、锁范围不变。
- 反射/JAXB/MyBatis/Netty 依赖的类名、字段名、注解、无参构造不变。
- 任务 XML 元素顺序、XSD 校验、错误码与报错顺序不变。
- 配置键、默认值、绑定方式不变。
- 静态初始化顺序与副作用不变。

### 3.2 工程红线

- 所有 Java 优化均执行[项目 Java 通用规则](../../.agents/rules/java_general.md)中的 IDEA MCP 前后检查、类名、方法名和变量名审查、魔法值命名和同义匹配提取。覆盖 B1–B15、各子切片、后续滚动优化，以及复查已交付代码时发现的同类问题。经核对确认语义相同的重复实现必须在本次优化中合并，覆盖所有匹配点。每次记录实际检查范围、修复与验证结果。
- Apply the Java naming, inspection and extraction rules to every batch, follow-up optimization and review of previously delivered changes. Consolidate all confirmed equivalent implementations in the same optimization.

- 禁止机械批量套模板；每批先完整阅读目标类及其调用方/子类。
- 构建、测试、服务端启停必须用户显式授权；未授权时状态记为 `PENDING`。
- 测试优先走 IDEA MCP；只跑聚焦测试，不默认全量；禁止 shell 跑 `mvn`（除非用户明确要求）。
- 提交需授权；message 英文；禁止 AI 署名；禁止 `git add -A`；显式路径暂存。
- 禁止新建 worktree，除非主工作树无法验证且用户批准，用完立即清理。
- 临时脚本/中间数据用后删除，不放 `scripts/`、`src/` 或生产目录。
- 持久化文档放 `docs/architecture-optimization/`；知识沉淀走 Hindsight（Bank `AionEmu`）。

### 3.3 前后一致证据包（每批强制）

每个批次必须在执行日志中附一份“前后一致证据包”，至少包含：

1. **API diff**：变更前后 `public/protected` 方法、构造器、字段的签名/可见性/参数顺序对比；Lombok 生成的构造器/访问器用 `javap -p -s` 对比。
2. **行为证据**：聚焦测试、golden（协议字节/映射表/XML 产物/消息顺序）或可重复的实机记录；每条证据必须能逐项比对“旧结果 = 新结果”。
3. **差异清单**：列出所有有意的可观察差异（例如异常消息、日志文本、构造器参数顺序），并附用户批准记录；未列入清单的差异一律视为回归。
4. **例外清单**：无法证明等价的类/方法，保留旧实现或标记阻塞，不得“先改后补测试”。
5. **装配证据**：涉及 Spring Bean 时，列出构造器参数、`@Qualifier`/`Optional`/`ObjectProvider` 处理方式，并做启动级冒烟或明确标注“未验证”。

**判定规则**：证据包不完整 = 批次未完成；任何未解释的行为差异 = 回滚；Lombok/构造器注入不得改变字段初始化顺序、空值校验、异常类型/消息、Bean 解析顺序。

## 4. 设计模式目录（按适用性排序）

| 模式 | 适用场景 | 本仓库落点 | 禁忌 |
|---|---|---|---|
| **模板方法** | 生命周期顺序固定、变体只覆盖钩子 | 副本基类、XML 加载器、任务阶段 | 变体需要不同顺序时不要硬套 |
| **策略 + 注册表** | `key → 行为` 分派，分支巨大 | `SM_INSTANCE_SCORE` 的 mapId writer、副本 npcId handler、`QuestXmlBlockExpander` 子块、AI operation | 注册表不要引入运行期动态扫描；静态 map 足够 |
| **门面（Facade）** | 保留公共 API，内部拆协作者 | `Player`、`LegionService`、`QuestService`、`TeleportService2` | 门面不要变成第二个上帝类 |
| **提取类 / 移动方法** | 一个类混杂多个职责 | `PathData`、`NpcMoveController`、`Player` PvP 规则 | 只移动内聚簇，不按行数切 |
| **参数对象 / Builder** | 长参数列表、可选参数多 | `DataDrivenNativeRuntime` 的 13 参 `create`、35 参构造、`ActionPlan`/`RowPlan` | 不要造 12 字段的“大 record”；按语义分组 |
| **值对象（record）** | 不可变载体、坐标/奖励/范围/ID 组合 | 副本奖励、刷怪点、传送目标、任务动作描述 | JAXB/MyBatis/需要无参构造的类不能用 |
| **状态** | 明确的阶段与转移 | `EmpyreanCrucible`、`Drakenspire` 多阶段副本 | 只有 if/else 分支、没有状态语义时不要用 |
| **命令** | 可排队/可重放的动作 | 任务动作、副本步骤 | 没有撤销/重放需求时不要引入 |
| **适配器** | 外部/真端端口隔离 | `Native*Port`、`Retail*` 运行时 | 不要为已有简单调用加一层 |
| **组合** | 树形奖励/掉落 | 奖励组、掉落组 | 线性列表不要用组合 |

**模式使用判据**：引入后必须至少满足一项——删除重复实现、缩短最长方法、降低扇出、让变体只写差异；否则回退。

**服务拆分的装配约束**：本轮优先使用“既有服务内部 `new` 普通协作者 / 构造器注入普通对象”，不新增 `@Service` Bean。原因：项目无 Spring 上下文测试，新增 Bean/扫描/可选装配的失败无法被现有测试捕获；`ServiceConstructorInjectionTest` 只覆盖约 50/89 个服务。若确需新 Bean，必须单列装配验证并请求授权。Spring 托管的**强制依赖**统一 `private final` + `@RequiredArgsConstructor`；**可选/生命周期依赖**保留 `ObjectProvider`/optional setter；`LegionService` 等已有双构造器（含 `safeWorld()` 回退）的类先核对调用方，不盲目替换。

**历史范本**：优先复用 `d441f05c4`（`TwoTeamRoundBg` 抽象骨架，先证明相同、只抽稳定骨架、保留 3 个语义钩子）的粒度；死代码参考 `2059e7cc2`、`18f7a6d49`。`933ad0601`/`a1393f0af` 级千文件迁移不在本轮默认范围。

## 5. JDK 25 使用规则

> 现状：record 323 处/138 文件、sealed 38、`case ... ->` 2,218、`yield` 109、record 解构 32、`instanceof` 模式 562、text blocks 60、`ScopedValue` 0。JDK 25 语法已广泛使用，本轮不是“全面现代化”，只在改动点提升清晰度。

### 5.1 推荐使用

- `record`：内部不可变参数对象、值对象、返回载体；构造器内做校验（fail-fast）。
- `sealed interface` + 模式匹配 `switch`：封闭的事件/结果/处理器层次；编译期穷尽检查。
- `switch` 表达式：纯映射；必须保留 `default` 与副作用顺序。
- 模式匹配 `instanceof`：消除显式强转与重复 `instanceof`。
- `List/Deque.getFirst()/getLast()`：仅当**非空不变量**成立；空列表时异常类型会从 `IndexOutOfBoundsException` 变为 `NoSuchElementException`。
- `Math.clamp(x, min, max)`：仅当 `min <= max` 恒成立；否则语义与 `Math.min/Math.max` 不同。
- `EnumMap`/`EnumSet`：仅当迭代顺序变化不影响行为。
- `Map.of`/`List.of`：仅当不需要 `null`、不依赖迭代顺序、不需要可变。

### 5.2 禁止或慎用

- `var`：项目规范禁止。
- 预览特性：禁止。
- 紧凑源文件：Spring/反射/序列化敏感类禁用。
- 文本块：SQL/XML 等对空白敏感的字符串禁用，除非逐字比对。
- 虚拟线程/线程模型改造：不属于本轮语法优化，禁止顺带改。
- 合成内部类/`$SwitchMap`：`Skill` 等有字节码断言保护的类禁止。

### 5.3 Lombok 与 `@RequiredArgsConstructor` 规约

> 现状：119 个文件已使用 `@RequiredArgsConstructor`；870 个文件用 `@Getter`、261 个用 `@Setter`、103 个用 `@Data`；33 个类共 123 处 `@Autowired`，几乎全是可选 setter/方法注入，字段级为 0；仓库根目录无 `lombok.config`；Lombok 1.18.46。

**强制采用**

- Spring 托管 Bean 的**强制依赖**统一声明为 `private final`，类级 `@RequiredArgsConstructor` 生成构造器；删除字段 `@Autowired` 与“仅赋值”的手写构造器。
- 新增/修改代码禁止字段注入；构造器注入是默认方式。可选依赖继续 `ObjectProvider<>` 或 `@Autowired(required = false)` 的 setter/方法注入，不得为了“全是 final”而改变可缺省语义。
- 旧构造器使用 `Objects.requireNonNull(x, "msg")` 的，优先保留显式构造器；若改用 `@NonNull`，必须确认 NPE 类型/消息没有测试或调用方依赖（Lombok 的消息不同）。
- 旧构造器可见性不是 `public` 时，用 `@RequiredArgsConstructor(access = AccessLevel.PACKAGE/PRIVATE)` 保持等价。
- 字段声明顺序即生成构造器参数顺序；不得为“看起来整齐”重排，除非同时证明 Spring 按类型/名称解析结果不变。
- 声明时已初始化的 `final` 字段不会进入生成构造器；需要注入的依赖必须保持未初始化。
- 多构造器、`super(...)` 带参、构造器内有校验/归一化/副作用/缓存/事件发布时，保留显式构造器，不强行 Lombok 化。
- 同一类型多个 Bean、需要 `@Qualifier` 时，保留显式构造器；当前无 `lombok.config`，`@RequiredArgsConstructor` 不会自动复制 `@Qualifier`。新增 `lombok.config` 属全局构建变更，须单独批准。
- JAXB/MyBatis-Flex/`@ConfigurationProperties`/反射实例化/需要无参构造的类，不使用 `@RequiredArgsConstructor` 替代无参构造。
- `@Data` 仅通过 `.agents/rules/lombok.md` 的 5 项排查；实体、可变身份对象、循环引用、敏感字段一律用 `@Getter/@Setter` 或显式实现。`@Value`/record 仅用于真正不可变载体；本轮不新增 `@Data`。
- 日志仍走 `I18n.get(...)`；`@Slf4j` 只用于非本地化诊断，不得绕过 i18n 门禁。
- Lombok 对同名同参数数量的方法会静默跳过生成；删除手写方法前先确认没有重载冲突，必要时用 `javap`/`delombok` 验证。

**验证**

- 每个 Lombok 化的类用 `javap -p -s` 对比构造器/访问器签名、可见性、参数顺序；必要时 `delombok` 抽查。
- 全量检索新增字段注入（`@Autowired` 直接标注字段）；`ServiceConstructorInjectionTest`、`RemainingServiceBindingsTest` 按需复跑。
- 构造器注入改动必须做启动级冒烟（用户执行或明确标注未验证），重点检查循环依赖、可选 Bean 缺失、lifecycle 顺序。

## 6. 候选清单与评分

评分维度：收益（行数/方法数/重复数）、风险（扇入、协议/时序敏感、测试覆盖）、可验证性（能否 golden diff）。优先级 = 收益 × 可验证性 ÷ 风险。

| 批次 | 目标 | 证据 | 模式 | 风险 | 验收方式 |
|---|---|---|---|---|---|
| **B0** | 基线、重复哈希、golden 工具、测试基线 | 66 个 >1000 行类（B0 实测）；B0 实测 1,089 测试类/4,392 测试/0 failure/0 error/9 skipped | — | 低 | 指标表 + 基线报告 |
| **B1** | 副本辅助方法去重：`sendMsgByRace`/`despawnNpc`/`sp`/`getNpcs`，以及 `sendMsg(String)`/`sendMessage(int,long)`/`doOnAllPlayers` 匿名类 | 83/146/119/21 个定义；67/76/56/16 份同体；1,368 次 `sendMsgByRace` 调用、1,096 次 `despawnNpc(Npc)` 调用、1,872 次 `sp` 调用 | 模板方法 / 提取超类 / 钩子 | 中 | **拆 B1a/B1b/B1c/B1d**：B1a 迁 67 个 `isInstanceDestroyed` 字段、instance 的 73 个 `despawnNpc(Npc)`、`getNpcs(int)` 16；B1b 收 AI 的 63 个 `despawnNpc(int)` 与 3 个 `despawnNpc(Npc)` 到 `NpcAI2`；B1c 收 `sendMsgByRace`/`sp` 并加 `trackScheduledTask(Future<?>)` 钩子；B1d 处理 `sendMsg(String)`/`sendMessage(int,long)`；302 处 `doOnAllPlayers(new Visitor<>(){...})` 与 Hall/Arena 两个无调用的 `sendMsg(int,Race,int)` 留到 B15 局部 lambda/死代码清理。**新增方法不替换** `GeneralInstanceHandler.sendMsg` 的 NpcShouts 通道；保留 `AshunatalDredgionInstance:776` 等 Future 取消；`getNpcs` 保留 Crucible 空列表变体；`instance` 可能在 `onInstanceCreate` 前为 null |
| **B2** | `Player` 冗余手写 getter/setter 清理与分类 | 手写 getter 73/setter 66；纯直读/直写 81（43/38）；已有类型级 `@Getter/@Setter` | 删除可被 Lombok 完全替代者；不新增 `@Data` | 低 | 方法名与字段名匹配才删；命名不匹配、委派、有逻辑/校验的显式保留；`javap` 对比 + 编译 + 聚焦测试 |
| **B3** | XML 工具去重：`QuestXmlBlockExpander` 子块读取、`QuestDefinitionXmlCompiler`/`QuestDefinitionCatalogManifest` 属性读取、`RetailAiDefinitionLoader` 的 12 份 open/parse | 16 个近重复 helper/3 文件（11 个合为 5 个，5 个专用 helper 保留）；6 个相同 SAX override；`RetailAiDefinitionLoader.java` 12 个方法而非旧估 10 个；`QuestXmlBlockExpander.java:1522-1552`、`QuestDefinitionXmlCompiler.java:952-1003`、`QuestDefinitionCatalogManifest.java:379-398` | 提取类 / 移动方法 / 模板 | 低-中 | 任务 XML 编译前后对比 + 生产目录 OK=707/失败 0/白名单 0；异常文本逐字保留（fail code 不同：`MISSING_ATTRIBUTE`/`MISSING_CATALOG_ATTRIBUTE`/`INVALID_INTEGER` 等） |
| **B4** | commons/persistence 去重：DAO `catch(DataAccessException)` 样板、空值归一化、`DaoSupport` | 317 处/74 文件；10 份 `intValue(Integer)` 同体（83 调用点）合并；`toInt(Object)` 实际仅 1 份单例（`LegionMemberDaoImpl:214`），不合并；`writeS` 4 份但 3 种契约（禁止合并）；247 `QueryWrapper`/69 文件、132 `UpdateChain`/46 文件 | 模板方法 / 委托 / 提取类 | 低-中 | 只做 `intValue(Integer)` 与 LS 精确重复 catch；`writeS` 3 种 null 契约、`CompetitionRankingDaoImpl:298` 与 `AbyssRankDaoImpl:389/398` 语义不同，均不合并；先 1 个 DAO 验证 I18n key/参数/fallback/cause/log level |
| **B5** | `IlluminaryObeliskInstance` 同构对抽基类 | 各 1,442 行；43 hunks、247+/247−、1,195 行相同；独立数值 18 个 | 模板方法 + 数据表 | 中 | 差异清单 + 刷怪/消息 fixture |
| **B6** | `FissureOfOblivionInstance` 同构对抽基类 | 1,454/1,326；已提取生命周期与共用数据表 | 模板方法 + 数据表 | 中 | 已完成（2026-12-07） |
| **B7** | `DrakenspireDepths` 同构对抽基类 | 1,630/1,591，diff 65 hunks；评估后跳过（Q 版有种族入场/任务 NPC/onDie 分支差异） | 模板方法 + 策略 | 中-高 | 不同构，保留现状 |
| **B8** | `AggressiveNpcAI2` 7,182 case 外置为数据表 | `handleSpawned:91–7349`，24 个顺序 switch；尾部 24 个 buff 方法各硬编码一个 skillId | 静态区间表 + `IntConsumer` 查询 | 中（机械但量大） | 解析覆盖率报告（机械匹配率 100% 才继续）+ 全量 npcId→skillId golden + 例外清单；**保留类 FQCN 与无参构造**（`AI2Engine` 反射扫描 `com.aionemu.gameserver.ai`） |
| **B8b** | 职业 AI 生成技能表外置 | Invisible 6 组/Mage 7 组+Ranger 4 组+Priest 6 组，约 600 个 npcId；全部单技能 `useNoAnimationSkill` | 枚举 `Kind` + `SkillGroup` 记录 + 静态表 | 中（机械） | 全量 npcId→skillId 多重集与顺序 golden；保留类 FQCN、无参构造与 Mage/Priest 特例顺序 |
| **B9** | `SM_INSTANCE_SCORE` writer 注册表 | `writeImpl:220–1420`；36 个唯一 mapId/22 个 case 组；6 个同构 `*Table` helper | 策略 + 注册表 | 中-高 | 逐 mapId 字节级 golden；按奖励族分组为 4–6 个 writer 类，避免 36 个单方法类；`fillTableWithGroup` 保持独立 |
| **B10** | `EmpyreanCrucibleInstance.onDie` 拆 handler 表 | 1,384 行，380 case | 策略 + 提取方法 | 高 | 分两步：①case 体机械抽方法（保留 switch）②替换为 npcId→handler 表；计时/消息顺序 fixture |
| **B11** | `DataDrivenNativeRuntime` 参数对象/Builder | 13 参/35 参、12/11 组件 | 参数对象 + Builder | 中 | 构造回归测试 + 任务表解析对比 |
| **B12** | `NpcMoveController` 移动策略/参数对象；角度/距离工具同文件合并 | 209/173 行，14/11/10/9 参；`PositionUtil.java:20-37/40-57/83-97`；8–10 处 3D 距离 | 策略 + 参数对象 + 移动方法 | 高 | 需要回放/实机验证；`FastMath` 热路径与浮点边界不动；无验证手段则只做同文件合并 + 单测 |
| **B13** | `Player` PvP 关系规则提取 | `isEnemyFrom:895`、`isAggroIconTo(Player):923`、`isAggroIconTo(Npc):988`、`checkSiegeRelations:1031`；已提取到 `PlayerPvpRules` 并委托 | 提取类 / 门面 | 中-高 | 已完成：`PlayerPvpRulesTest` 10/10 + `PlayerAggroLevelTest` 3/3；保留 `FFAService`/Battleground/duel 行为与现有 PvP zone 判断 |
| **B14** | 核心服务拆分：`LegionService`、`QuestService`、`TeleportService2`、`PathService` | 1,461/1,374/1,331/1,321 行；Legion 已拆出 `LegionMembers`/`LegionAnnouncements`/`LegionSettings`/`LegionLifecycle`/`LegionWarehouseOperations`/`LegionRequests`/`LegionCache`/`LegionProfile`（1,031 行）；Teleport 入口策略已拆出 `TeleportEntryRequirements`（1,037 行）；QuestService 奖励结算已拆出 `QuestRewards`、接取条件已拆出 `QuestStartConditions`、启动流程已拆出 `QuestStartFlow`、放弃流程已拆出 `QuestAbandonService`、掉落装配已拆出 `QuestDrops`、道具检查已拆出 `QuestItemChecks`（519 行）；PathService 形状压缩已拆出 `PathShaping`（1,198 行） | 门面 + 提取类 + @RequiredArgsConstructor | 中 | 聚焦测试 + 调用方编译；不新增 `@Service` Bean；强制依赖 `private final` + Lombok 构造器，可选依赖保留 `ObjectProvider`/optional setter |
| **B15** | 剩余长类滚动清理；线程池 LS 副本；5 处明确丢 cause 的 error 日志 | 697 个 GS import/364 行 LS 副本；`ShutdownHook.java:110/139`、`SpawnsData2.java:943/1037`、`AionConnection.java:230` | 按需 + 构造器注入/Lombok 收敛 | 中-高 | 只删 LS 副本、不动 GS 内部；保留 LS `2+4*cores`/无 ForkJoin/150,000ms purge/3 池关闭与 GS `ThreadConfig`/ForkJoin/1,000,000ms purge/4 池关闭；`waitTermination`/关闭顺序逐项对齐；聚焦测试 + 全量相对 B0 |

> **B1a 执行状态（2026-11-30）**：已完成。`GeneralInstanceHandler` 新增 `protected boolean isInstanceDestroyed`、`despawnNpc(Npc)`、`getNpcs(int)`；删除 67 个字段声明与 73 个 `despawnNpc(Npc)`，共 85 个文件、+38/−689 行。IDEA build 通过；`DrakenspireDepthsInstanceTeardownGuardTest` 3/3、`ShugoImperialTombInstanceTest` 6/6 通过。反射审计仅 `ShugoImperialTombInstanceTest` 的 `setField` 会沿父类查找，仍可用；`HallOfTenacityInstance` 的悬挂 `@Getter` 已删除。

> **B1b 执行状态（2026-11-30）**：已完成并提交 `744866439 refactor(ai): hoist shared NPC despawn helpers`。`NpcAI2` 新增 `protected void despawnNpc(int)` 与 `protected void despawnNpc(Npc)`；删除 AI 侧 63 个 `despawnNpc(int)` 与 3 个 `despawnNpc(Npc)`，并清理 106 个未使用的 `List`/`Npc` import。3 个使用 `AI2Actions.killSilently(this, npc)` 的同名方法语义不同，保留并改名为 `despawnNpcSilently`（3 个调用点同步），避免与基类 protected 方法冲突；2 个无参硬编码 ID 方法保留。共 72 个文件、+63/−758 行（含 2 个 docs）。IDEA build 通过；`PriestAI2Test` 1/1、`RetailWindstreamEngineTest` 1/1 通过。

> **B1c 执行状态（2026-11-30）**：已完成并提交 `3b2e47f2e refactor(instance): hoist shared delayed-spawn helpers`。`GeneralInstanceHandler` 新增 6 个 `protected` 成员：4 个 `sp(...)` 重载（6/8/9 参 + walker）、`sendMsgByRace(int,Race,int)` 与 `trackScheduledTask(Future<?>)` 钩子；4 个 `sp` 与占位方法均返回 `Future<?>`，默认钩子原样返回，任务列表子类覆写钩子完成 `xxxTask.add(task); return task;`。删除 113 个 `sp` 与 82 个占位方法（共 195 个），29 个任务列表类新增钩子，52 个文件清理未使用 import；`ShugoImperialTombInstance` 保留自定义生命周期但改为 `@Override` 返回 `Future<?>`，`CrucibleChallengeInstance`/`EmpyreanCrucibleInstance` 的 3 个 private `sp` 改名 `scheduleSpawn`（73+281 个调用点同步）。共 86 个文件、+806/−4,984 行。IDEA build 通过；`ArenaOfTenacityInstanceTest` 1/1、`BeshmundirTempleInstanceTest` 1/1、`FissureOfOblivionInstanceTest` 4/4、`TalocsHollowInstanceTest` 3/3、`ShugoImperialTombInstanceTest` 6/6 通过；全量测试 4,392/0 failures/0 errors/9 skipped，与 B0 基线一致。

> **B1d 执行状态（2026-11-30）**：已完成并提交 `5d6eb47c2 refactor(instance): hoist shared instance message helpers`。`GeneralInstanceHandler` 新增 `protected void sendMsg(String)`（副本内居中白色文本）与 `protected void sendMessage(int,long)`（延迟系统消息，0 延迟立即发送）；删除 28 个 `sendMsg(String)` 与 14 个 `sendMessage(int,long)`，共 42 个方法、30 个文件、+70/−556 行。`LinkgateFoundryInstance` 的 lambda 版与其余类的匿名 `Visitor` 版语义一致，一并收敛。IDEA build 通过；`TalocsHollowInstanceTest` 3/3 通过。302 处 `doOnAllPlayers(new Visitor<>(){...})` 与 Hall/Arena 两个无调用的 `sendMsg(int,Race,int)` 不在本批硬做，留到 B15 局部 lambda/死代码清理。提交共 32 个文件、+86/−568 行（含 2 个 docs）。

> **B2 执行状态（2026-11-30）**：已完成并提交 `6d51ba7d3 refactor(player): normalize accessors through lombok`。Player 的 202 个访问器样式方法中识别 78 个纯直读/直写；采用“字段改名使 Lombok 生成名与现有公共方法同名”的 API 归一化路线，删除 62 个手写访问器、重命名 26 行字段声明，并同步 `VisibleObjectSpawner.java:957`、`PetSpawnService.java:137` 的 `setToyPet` 调用。为保护反射/测试契约，`playerCommonData`/`regularWarehouse` 及其 `getCommonData()`/`getWarehouse()` 保留；`getAdminTeleportation`、`getResStatus`/`setPlayerResActivate`、`getIsFlyingBeforeDeath`/`setIsFlyingBeforeDeath`、`isInEditMode`/`setEditMode`、`isInResPostState`/`setResPosState`、`setUnWispable`/`setWispable`、`setIsThieves`、`setSprintMode`、`setBonus` 保留为非标准 API。共 3 个文件、+38/−325 行；IDEA build 通过；全量测试 4,392/0 failures/0 errors/9 skipped，与 B0 基线一致。

> **B3 执行状态（2026-11-30）**：已完成并提交 `f7713e3 refactor(quest): extract shared quest XML DOM helpers`。B3A 新增 `src/main/java/com/aionemu/gameserver/questEngine/definition/QuestXmlDom.java`，把 16 个近重复 helper 中的 11 个收敛为 5 个（`child`/`children`/`requiredAttribute`/`requiredInt`/`fail`），5 个专用 helper 保留；`QuestDefinitionXmlCompiler`/`QuestDefinitionCatalogManifest` 的 parser 与 6 个 SAX override 收敛到 `QuestXmlDom.documentBuilder(Schema)`，`QuestXmlBlockExpander` 仅委托 `child`/`children`。B3B 把 `RetailAiDefinitionLoader` 实际 12 个 open/parse 方法（不是旧估 10 个）统一为嵌套 `XmlBody<T>` + 两个 `readXml`，保留 factory 在 try 外创建、`reader.close()` 在 body 后而非 finally、12 个失败前缀逐字不变。验证：IDEA build 通过；`RetailAiDefinitionLoaderTest` 6/6、`QuestDefinitionCatalogManifestTest`、`QuestDefinitionCompilerTest`、`QuestXmlDomainBlocksTest` 均通过；`ProductionCatalogWhitelistVerificationTest#verifyProductionCatalogWhitelist` 输出 707/0/0/0。提交 5 个文件、+206/−208。

> **B4 执行状态（2026-11-30）**：已完成并提交 `bbacbe0 refactor(dao): centralize nullable ints and data access logging`。新增 `gameserver/persistence/dao/impl/DaoValues.java` 的 `static int intValue(Integer)`，替换 10 个 DAO 的私有同体方法（83 个调用点），静态 import 集中到 import 组末尾；新增 `loginserver/persistence/dao/impl/DaoErrors.java` 的 `static void logDataAccessFailure(Logger,DataAccessException)`，替换登录服 5 个 DAO 的 9 处精确 G1 catch（`BannedIpDaoImpl` 2、`BannedMacDaoImpl` 2、`SvstatDaoImpl` 3、`GameserverDaoImpl` 1、`AccountDataDaoImpl` 1）。`writeS` 4 变体/3 种 null 契约、`toInt(Object)` 单例、事务边界与查询链均未合并。IDEA build 通过；提交 19 个文件、+95/−117。

> **B5 执行状态（2026-11-30）**：已完成并提交（见 `git log`）。新建 `src/main/java/com/aionemu/gameserver/instance/handlers/scripts/illuminaryObelisk/AbstractIlluminaryObeliskInstance.java`（510 行），承载原两个 1,442 行同构类的全部逻辑；只保留 `protected ObeliskVariant variant()` 钩子，`shieldAreas()` 默认返回静态四区域。嵌套 `SpawnPoint`/`ObeliskVariant`/`ShieldArea`/`Stage` records；区域按 East/West/South/North，`STAGES` 保持 120/240/360/480s 与 charge 索引；`startRegionTask`/`startShieldWave`/`spawnWave` 用循环与 offset 表替代 4 个 task + 16 个 shield 方法；`onDie`、`handleUseItemFinish`、`shieldControl` 均按区域表收敛。两个具体类缩为 18 行数据子类，仅保留各自 `@InstanceID` 与 `variant()`：A `(233720,233740,1402236,1402212)`，B `(234720,234686,1402424,1402429)`。保留 `onEnterInstance` 再调 `super.onInstanceCreate`、`videoRace` null、1s Future 被 30s 覆盖、`onInstanceDestroy` 不取消 wave Future、`onDie` 用模板 ID、`onExitInstance` 原缺 `@Override` 等 quirk。验证：IDEA build 通过；`IlluminaryObeliskInstanceDataTest` 3/3、`IlluminaryObeliskStagePlanTest` 1/1、`IlluminaryObeliskRegistrationTest` 3/3、`IlluminaryObeliskPairParityTest` 2/2、`ModelCollectionImplementationTest` 类级通过。相对原 2,884 行，两个子类 + 基类合计 546 行；新增 4 个测试与 `ModelCollectionImplementationTest.java:232` 的基类路径。

> **B6 执行状态（2026-12-07 重开完成）**：初版评估曾因差异较多而跳过，但逐项核对后确认生命周期、结算、4/8/12 房间进度、共用的 NPC/坐标表、warp 刷新和按等级刷怪序列完全同义，已提取 `AbstractFissureOfOblivionInstance`。两个具体类只保留地图 ID、奖励怪表形状（主副本 40 个 `int`，机遇副本 10×4 `int[][]`）、等级越界策略（主副本超出 66–75 直接不刷，机遇副本钳制）、主副本 Boss_Base 召唤链、消耗品掉落范围与最终 Boss 控制器清理范围。`killNpc` 的 null/死亡判定按两版原样保留；主副本 4/8/12 清理先击杀再删除全部同模板控制器，机遇副本只击杀。`FissureOfOblivionInstance` 从 1,454 缩到 273 行，`Opportunity_FissureOfOblivionInstance` 从 1,326 缩到 116 行，基类 1,079 行。

> **B7 执行状态（2026-12-01）**：评估后跳过。`DrakenspireDepthsInstance` 1,630 行、`DrakenspireDepthsQInstance` 1,591 行，`diff -u` 65 hunks；Q 版增加种族分支入场刷怪（Kaisinel/Marchutan 两套 20+ NPC）、任务专用 NPC `237230/237231`、不同 `onDie` 模板 ID 与 `deathCharQ/sealSceneRaceQ` 状态，且入场计时从 20000ms 改为 0ms。不是纯常量/表差异，抽基类会改变任务副本行为；保留两文件现状。

> **B8 执行状态（2026-11-30）**：已完成并提交（见 `git log`）。`AggressiveNpcAI2` 的 24 个顺序 switch / 7,182 个 case / 7,152 个唯一 npcId / 24 个 skillId 解析为 2,011 个闭区间；新建 `src/main/java/com/aionemu/gameserver/ai/AggressiveSpawnSkills.java`（1,082 行）承载 `SpawnSkill(firstNpcId,lastNpcId,skillId)` 区间表与 `forEachSkill(int,IntConsumer)`，`AggressiveNpcAI2` 缩到 136 行，`handleSpawned` 只保留 `super.handleSpawned()` + 一次区间查询。10 个 Boss 的 4 个 buff 按原 switch 顺序叠加，`typeB→typeC→typeD→typeA` 顺序由区间声明顺序保留。解析脚本逐 ID 校验 7,182 个 case → 区间映射，0 mismatch/0 extra；IDEA build 通过；`AggressiveSpawnSkillsTest` 4/4 通过。原 7,463 行 → 1,218 行（AI + 数据表），净减 6,245 行。

> **B8b 执行状态（2026-12-01）**：已完成并提交（见 `git log`）。新建 `src/main/java/com/aionemu/gameserver/ai/classAi/ClassAiSpawnSkills.java`：`public final class` + `public enum Kind` + `private record SkillGroup(int skillId,int[] npcIds)`，按原 switch 顺序保存职业 AI 的生成技能组；`InvisibleNpcAI2`/`MageAI2`/`RangerAI2`/`PriestAI2` 的 `handleSpawned` 只保留 `super.handleSpawned()` 与一次 `ClassAiSpawnSkills.apply(...)`，删除各自 6/8/4/6 个技能 helper。全量对照：Invisible 169/169、Ranger 195/195 完全一致；Mage 178 vs 解析 176、Priest 160 vs 158，差额为源码 `if` 特例 `211596/212734 mistShade` 与 `230804/230805 midnightRobe`，已补入，交集 `orderdiff=0`。验证：IDEA build 通过；`ClassAiSpawnSkillsTest` 4/4、`PriestAI2Test#servantsAreLevelMatchedCreatorScopedAndRaceSafe` 1/1 通过。

> **B13 执行状态（2026-12-01）**：已完成。`Player.java` 的 `isEnemyFrom(Player)`、`isAggroIconTo(Player)`、`isAggroIconTo(Npc)`、`checkSiegeRelations(Npc)` 改为委托 `PlayerPvpRules` 的四个 package-private static 方法；逻辑逐字搬运，保留 `FFAService`/Battleground/duel、`adminEnmity`、bandit、USEALL、PEACE/INVULNERABLE、攻城门/将军/传送者与 `AbyssNpcType.ARTIFACT` 分支。删除 `Player` 的 `FFAService`/`NpcType` import；`AbyssNpcType` 仍用于 `isAggroFrom`。新增 `PlayerPvpRulesTest` 10 个测试（admin enmity、bandit、异族、USEALL、PEACE/INVULNERABLE、攻城关系、ARTIFACT、友好龙族），并复用 `PlayerAggroLevelTest` 的 Objenesis 模式；测试中 `TestNpcTemplate` 需同时提供 `getNpcType()` 与 `getAbyssNpcType()`。验证：IDEA build 通过；`PlayerPvpRulesTest` 10/10、`PlayerAggroLevelTest` 3/3 通过。

> **B14 执行状态（2026-12-01，进行中）**：第一刀 rank/appointment 完成。`LegionService` 删除 `appointBrigadeGeneral`、两个 `appointRank` 与 `getRankChangeMessageId` 共 108 行，`handleLegionRequest` 三处调用改为 `legionMembers().appoint...`；`LegionMembers` 新增同名 package-private 方法（逻辑逐字搬运，仍走 `service.restrictions()`/`service.legionMemberDAO()`/`service.addHistory()`）。`LegionService` 1,461→1,353 行。第二刀把 `invitePlayerToLegion` 移入 `LegionMembers`（49 行），`LegionService` 1,353→1,304 行；邀请确认/拒绝、离线判断、成员加入与 JOIN 历史语义不变。第三刀把公告域移入 `LegionAnnouncements`（展示、变更、写入、保留 7 条），`LegionService` 1,304→1,276 行。第四刀把设置域（自我介绍、昵称、军团升级）移入 `LegionSettings`，`LegionService` 1,276→1,210 行；`changeLevel` 公开门面保留并委托。第五刀把生命周期（创建、解散申请、恢复、解散后清理）移入 `LegionLifecycle`，`LegionService` 1,210→1,132 行。验证：IDEA build 通过；`LegionServiceTest` 3/3 通过。

> **B14 传送入口策略（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/teleport/TeleportEntryRequirements.java`（318 行），集中世界/任务常量与深渊、Balaurea（Inggison/Gelkmaros）、Kahrun、Silentera 走廊、ArchDaeva 五组入口判定及 `isAbyssExitInstance`/`grantsAbyssAccess`；`TeleportService2` 从 1,331 行降至 1,037 行，入口方法块删除，`sendLoc`/`teleport`/`moveToInstanceExit`/`onLogOutOppositeMap` 改调新类，`getInstanceExit` 等非入口逻辑保留。调用方 `CM_USE_ITEM`、`MultiReturnAction`、`PortalService` 与 6 个传送测试同步改引用；`ELYOS_ILUMA_WORLD_ID`/`ASMODIAN_NORSVOLD_WORLD_ID` 保持 package-private 供同包 switch 使用。验证：IDEA build 通过；`AbyssInstanceEntryRequirementTest` 3/3、`ArchDaevaEntryRequirementTest` 5/5、`BalaureaTeleporterQuestRequirementTest` 6/6、`KahrunEntryRequirementTest` 4/4、`SilenteraCorridorEntryRequirementTest` 4/4、`TeleportServiceQuestRequirementTest` 全部通过。剩余 B14：LegionService 请求/仓库流域、QuestService、PathService。

> **B14 任务奖励结算（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/QuestRewards.java`（320 行），把原 `QuestService.finishQuest(QuestEnv,int,QuestTemplate)` 及其 `getRewardItems`/`getClassRewardItem`/`getClassSelectableRewards`/`giveReward`/`setFinishingState`/`notifyQuestFinished`/`countNextRepeatTime` 逐字搬入，作为 package-private 结算协作者；`QuestService` 三个 public `finishQuest` 重载全部保留，3 参版本只委托 `QuestRewards.settle`，1 参/2 参仍负责模板取数与 fail-closed；`notifyQuestFinished` 保留 package-private 门面供测试调用。`QuestService` 1,374→1,099 行（−275），并清理 19 个不再使用的 import。奖励物品/金币/经验/光环/欧比斯/DP/称号/AP/GP/背包扩展、完成 action2+action3+已完成列表、重复周期与 NPC 完成通知均逐字保留。验证：IDEA build 通过；`QuestServiceRetailEventTest` 2/2、`QuestServiceCanonicalMetadataTest` 2/2、`QuestServiceManagedTimerTest` 5/5 通过。剩余 B14：QuestService 其余块、LegionService 请求/仓库流域、PathService。

> **B14 任务接取条件（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/QuestStartConditions.java`（157 行），把 `checkStartConditionsImpl` 与 `checkCombineSkill` 及制作技能 ID 表逐字搬入；`QuestService.checkStartConditions` 保留 public 门面，只委托 `QuestStartConditions.check(env, warn, questsData)`；`startQuest`/nearby 提示等调用点不变。`QuestService` 1,099→963 行（−136），并清理 `PlayerSkillEntry`/`XMLStartCondition`/`CraftSkillUpdateService`/`AbyssRankEnum` 4 个未用 import。原生/typed 分流、等级/种族/职业/性别/军衔/头衔/前置任务/XML 起始条件/制作技能/军团阵营判定及所有 warn 提示文本逐字保留。验证：IDEA build 通过；`QuestServiceCanonicalMetadataTest` 2/2、`SimpleCombineTaskNativeFamilyGateTest` 14/14、`NativeNearbyQuestAxisGateTest` 6/6 通过。剩余 B14：QuestService 其余块、LegionService 请求/仓库流域、PathService。

> **B14 任务启动流程（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/QuestStartFlow.java`（199 行），把三参 `startQuest`、`startEventQuest`、`normalizeEventQuestStatus`、`checkQuestListSize` 逐字搬入；`QuestService` 保留 3 个 public `startQuest` 重载、`startEventQuest` 与 package-private `normalizeEventQuestStatus` 门面，只委托新类。`QuestService` 963→833 行（−130），并清理 `CustomConfig`/`NpcFaction`/`QuestStateList`/`QuestCategory`/`NativeQuestStartPort` 5 个未用 import。native 表车道 `startTraced`、`LimitedQuestService` 配额、任务列表上限、NpcFaction 检查、`SM_QUEST_ACTION`、活动任务的模板/metadata 双轴、重复预算与 `LOCKED→START` 归一化均逐字保留。验证：IDEA build 通过；`EventQuestNativeMaintenanceTest` 6/6、`QuestServiceRetailEventTest` 2/2、`NativeQuestStartPortTest` 11/11 通过。剩余 B14：QuestService 其余块、LegionService 请求/仓库流域、PathService。

> **B14 任务放弃流程（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/QuestAbandonService.java`（116 行），把 `abandonQuest`、两个 `canAbandon` 重载与 `finishAbandon` 逐字搬入；`QuestService` 保留 public `abandonQuest`/`canAbandon(Player,int)` 与 package-private `canAbandon(QuestMetadata,QuestState)` 门面，只委托新类。`QuestService` 833→772 行（−61）。typed/native 元数据回退、`cannot_giveup`、原生放弃路由、生产放弃路由、工作物品全量回收、NpcFaction abort、计时器清理与 `SM_QUEST_ACTION` 双包均逐字保留。验证：IDEA build 通过；`QuestServiceCanonicalMetadataTest` 2/2、`QuestMutationPlannerTest` 全部通过。剩余 B14：QuestService 掉落/道具块、LegionService 请求/仓库流域、PathService。
> **B14 任务掉落装配（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/QuestDrops.java`（251 行，package-private final），把 `getQuestDrop(Set,int,Npc,Collection,Player)`、`isQuestDrop(Player,QuestCatalogDrop)`、`getQuestDrop(int)`、`getEachDropMembersGroup`、`getEachDropMembersAlliance` 及私有 `processTeamQuestDrop`/`regQuestDropItem` 逐字搬入；`QuestService` 保留同名 public/package-private 门面，只委托新类。`QuestService` 772→597 行（−175），并清理 `DropRegistrationService`/`Rnd`/`GroupConfig`/`Drop`/`DropNpc`/`LootRuleType`/`SM_LOOT_STATUS`/`Status`/`QuestItemRequirement`/`MathUtil`/`ArrayList` 11 个未用 import。掉落概率、队伍/联盟分配、`dropEach*Member`、`setAllowedLooter`、`SM_LOOT_STATUS(LOOT_ENABLE)`、任务步骤/工作物品/导师距离/联盟 UNION 限制均逐字保留。验证：IDEA build 通过；`QuestServiceCanonicalMetadataTest` 2/2、`Quest18501InteractionObjectTest` 2/2、`QuestMetadataFieldMappingTest` 1/1、`DataDrivenNativeRuntimeGateTest` 50/50、`SimpleUseItemNativeFamilyGateTest` 15/15 通过。剩余 B14：QuestService 道具检查块、LegionService 请求/仓库流域、PathService。
> **B14 任务道具检查（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/QuestItemChecks.java`（120 行，package-private final），把 `collectItemCheck(QuestEnv,boolean)` 与 `inventoryItemCheck(QuestEnv,boolean)` 逐字搬入；`QuestService` 保留两个 public 门面，只委托新类。`QuestService` 597→519 行（−78），并清理 `DescriptionId`/`Item`/`ItemId`/`CollectItem`/`CollectItems`/`InventoryItem`/`InventoryItems`/`SM_SYSTEM_MESSAGE`/`PacketSendUtility` 9 个未用 import。金币/普通收集物、`CollectItems` 缺失时回退 `InventoryItems`、可选扣除、背包缺失物品名称提示与“提示面不是接取门”的 2026-10-19 约定均逐字保留。验证：IDEA build 通过；`Quest1006InventoryGuardTest` 2/2、`QuestServiceCanonicalMetadataTest` 2/2 通过。剩余 B14：LegionService 请求/仓库流域、PathService。



**横切 L 轨（不单独计批，随所有批次执行）**：

- **L1 新改代码**：Spring 强制依赖一律 `private final` + `@RequiredArgsConstructor`；禁止新增字段注入。
- **L2 B14 集中收敛**：核心服务的强制协作者改为 Lombok 构造器注入；可选/生命周期依赖保留 `ObjectProvider`/optional setter，不改变可缺省语义。
- **L3 B15 残余清理**：逐类判定 33 个类中的 123 处 `@Autowired`（其中 119 处 `required = false`）是“必需/可选/循环/Qualifier”；可安全转换的强制依赖改为 `@RequiredArgsConstructor`，不能安全转换的列入例外并保留。当前字段级 `@Autowired` 为 0，重点是手写构造器与可选 setter 的边界，不是“把 setter 全部删掉”。
- 每批触及的 Lombok/DI 变更都走 §3.3 证据包与 §5.3 验证。

**四波推进（全部 15 批，不跳过）**：

1. **Wave 1（B0–B4，低风险）**：先建立基线与 golden 工具，再做副本辅助方法、`Player` 访问器、XML 工具、DAO/commons 去重。这一波用来跑通“行为等价 + 可验证”的流程。
2. **Wave 2（B5–B7，同构副本）**：三对副本按 diff 从小到大做；每对先证明相同，再抽基类，差异保留为显式钩子。
3. **Wave 3（B8–B11，数据表/协议/任务运行时）**：`AggressiveNpcAI2`、`SM_INSTANCE_SCORE`、`EmpyreanCrucible`、`DataDrivenNativeRuntime`；每批必须先有 golden，再做替换。
4. **Wave 4（B12–B15，控制器/PvP/服务/残余）**：`NpcMoveController`、`Player` PvP、核心服务、线程池 LS 副本；高风险项允许拆子批，但不从计划中删除。

**排序原则**：先做“低风险、可静态验证、收益明确”的 B1–B4，验证流程；再做同构副本与数据表 B5–B8；协议/复杂脚本 B9–B11 在 golden 工具成熟后做；核心高扇入类 B12–B14 最后做；B15 收尾并按指标滚动。允许根据基线结果调整批次内部顺序，但不跳过任何一批；若某批被证明不可安全重构，必须在执行日志中记录原因和替代方案，而不是静默删除。

## 7. 单批工作流（SOP）

### 7.0 B0 基线交付（开工第一步）

- **静态指标**：文件/类/方法计数、最长方法、>800/>1000 行清单、每个类的 `public/protected` 签名清单；输出到临时文件，不提交。
- **重复哈希**：按“方法名 + 参数签名 + 归一化方法体”分组，产出 83/76/119/21 等重复组的精确文件/行号/差异；同名不同实现的显式标注。
- **golden 工具**：协议字节 hex 对比器、`AggressiveNpcAI2` 的 npcId→skillId 提取器、任务 XML 编译产物/错误码快照、副本消息/刷怪顺序记录器。
- **测试基线**：干净工作树跑一次全量（需授权），记录失败类清单与耗时；不把旧快照当基线。
- **交付**：`docs/architecture-optimization/2026-11-30-refactor-baseline.zh-CN.md`（中英双语标题/术语），并生成 B1 的 refactor card。
- **禁止**：B0 不改生产代码、不提交临时脚本、不把基线文件放进 `src/` 或 `scripts/`。

### 7.1 常规批次

执行 §3.2 的全案检查，并在交付时附上 §9 的验收证据。

1. **选批**：从候选表取一个类家族；写 refactor card（行数、方法数、最长方法、重复数、扇入、风险、目标结构、验收）。
2. **读全**：完整阅读目标类、父类、所有子类/实现、主要调用方；用 codegraph 追动态分派；**列出所有构造器、字段初始化、`new` 调用点与 Spring 注入点**；禁止只看片段。
3. **冻结基线**：能 golden 的先 golden（映射表、协议字节、XML 编译产物、消息/刷怪顺序）；不能 golden 的列行为不变量清单。
4. **分组**：重复方法先按方法体 hash 分组；同名但实现不同的，保留差异版本，不强行合并。
5. **小步改**：一次只做一种变换（移动 → 提取 → 改调用 → 删旧），每步 lint/编译；禁止“移动 + 改逻辑”同一提交。
6. **等价核对**：逐项过 §3.1 清单；重点检查异常、日志、顺序、锁、随机数、反射契约。涉及 public/protected 变更时，先通过“公共 API 演进闸门”：列出旧可观察行为 + 对应测试/golden；没有兜底就保留旧签名/桥接。**Lombok/构造器注入改动额外核对**：生成构造器参数顺序、可见性、空值校验、可选依赖与 `@Qualifier`。
7. **验证**：改动文件 lint；编译；聚焦测试；golden diff；`javap -p -s`/API diff（涉及 Lombok 或 public/protected 时）；架构测试（`LocalizedLogCallsTest`、`SkillBytecodeTest`、`PlayerController` 源码断言、QuestEngine 五守则）；**每 3 批跑一次全量并与干净基线对比**。
8. **评审 diff**：确认无无关格式化、无通配符 import、无遗留死代码、无新增字段注入、Lombok 未绕过校验、新类双语 Javadoc 完整。
9. **提交**：用户授权后，显式路径暂存；英文 message；一个批次一个提交；记录批次号与指标。
10. **沉淀**：更新执行日志；里程碑写 Hindsight；不写本地总结文档。

## 8. 验证矩阵

| 层级 | 手段 | 频率 | 授权 |
|---|---|---|---|
| 静态 | IDEA `lint_files`（批 ≤10，失败逐文件回退）、`get_file_problems`；`git diff --check` | 每批 | 只读，无需构建授权 |
| 编译 | IDEA `build_project` 或 `mvn -q -DskipTests compile` | 每批 | 需用户授权 |
| 聚焦测试 | IDEA `execute_run_configuration` 运行相关测试类/方法 | 每批 | 需用户授权 |
| i18n | `LocalizedLogCallsTest`、`LocalizedLogArgumentsTest`（≥1,000 调用点；异常作末参） | 涉及日志/注释 | 需用户授权 |
| 装配审计 | `LegacySingletonFallbackAuditTest`、`ServiceConstructorInjectionTest`、`RemainingServiceBindingsTest` | 涉及服务/provider | 需用户授权 |
| 生产任务目录 | `ProductionCatalogWhitelistVerificationTest`、`ProductionQuestDefinitionsTest`、`QuestDefinitionCompilerTest` | 涉及 quest 编译器/引擎/XML | 需用户授权 |
| 配置绑定 | `*BindingsTest`、`ConfigurationPropertiesBindingTest`、`ConfigBindingTest` | 涉及配置类 | 需用户授权 |
| 子系统测试 | 相关包测试集 | 每 3 批 | 需用户授权 |
| 全量测试 | 全量套件 + 与干净基线对比 | 里程碑/收尾 | 需用户授权 |
| 协议 golden | `SM_INSTANCE_SCORE` 逐 mapId 字节对比 | B9 | 本地测试 |
| 映射 golden | `AggressiveNpcAI2` 全量 npcId→skillId 对比 | B8 | 本地测试 |
| XML golden | 任务 XML 编译产物/错误码对比 | B3/B10 | 本地测试 |
| API diff | 变更前后 `public/protected` 签名清单对比 | 每批 | 本地脚本 |
| Lombok 生成契约 | `javap -p -s` 对比构造器/访问器签名、可见性、参数顺序；`delombok` 抽查；检查未初始化 final 字段与重载冲突 | 涉及 Lombok | 只读 |
| 构造器注入/装配 | 全量检索字段注入；`ServiceConstructorInjectionTest`、`RemainingServiceBindingsTest`；启动冒烟（用户执行） | 涉及 Spring Bean/DI | 需用户授权 |
| 前后一致证据包 | API diff + golden/聚焦测试 + 差异清单 | 每批 | 本地/授权 |
| 公共 API 兜底 | 旧可观察行为测试/golden；反射/源码切片断言；无兜底则保留旧签名 | 涉及 public/protected 变更 | 需用户授权 |
| 指标 | LOC、方法数、最长方法、重复组数 | 每批/里程碑 | 本地脚本 |

**已知测试基线**：历史约 40–41 个失败测试类的快照已过时。2026-11-30 B0 干净基线为 **1,089 个测试类、4,392 个测试、0 failure、0 error、9 skipped、198.039s**（`mvn -q test`，退出码 0）；后续全量测试必须写成“相对 B0 的增量”，任何新增 failure/error 都是回归。无 Spring 上下文测试，涉及 `@Service`/扫描/可选装配的改动必须额外做启动级验证或明确标为未验证。

## 9. 指标与验收

每项 Java 优化须给出 IDEA MCP 的前后诊断、类、方法和变量命名的核对结果、业务裸值和重复项的匹配范围、实际提取或保留的理由，以及相应的测试或 golden 对照结果。历史批次补查时记录实际覆盖的文件。

### 9.1 程序级目标（用户已选：800 行 / 60 行）

- **类软上限 800 行、方法软上限 60 行**；数据表、配置绑定、JAXB/MyBatis/反射契约、`SM_SYSTEM_MESSAGE` 等受保护类除外。
- 可重构类中，>1000 行类减少 **≥80%**；800–1000 行类减少 **≥50%**；剩余 >800 行的类必须逐条记录例外原因。
- 最长方法（非数据表）：**7,259 / 1,384 / 1,201 / 1,155 / 993 行 → 全部 ≤60 行**；数据表类（`SM_SYSTEM_MESSAGE`、外置后的 `AggressiveNpcAI2`）不受方法长度目标约束，但必须外置为资源/注册表。
- 副本重复辅助方法：83/76/119/21 个定义（副本内同体 67/76/56/16）→ **基类 1 份 + 差异版本显式命名**（`sendMsg` 通道不混用）。
- 三对同构副本：→ **3 个基类 + 3 个薄变体**。
- `Player` 手写访问器：73 getter/66 setter；其中 **81 个纯直读/直写 → 实际删除 62 个**（其余因命名不匹配、非标准 API、反射契约或委派语义保留）。
- 公共 API 演进必须有严格测试/golden 兜底；没有兜底的保持旧签名或桥接。
- Spring 强制依赖：本轮触及的 Bean 中 `private final` + `@RequiredArgsConstructor` 覆盖率 **100%**；新增/修改代码字段注入 **0**；可选/生命周期依赖例外逐条记录。
- Lombok：不新增 `@Data`；现有 `@Data` 文件若被批次触及，按 5 项排查决定是否收窄为 `@Getter/@Setter`。
- 新增/修改代码：JDK 25 合规、双语 Javadoc、I18n 日志、Tab/120 列。
- 聚焦测试与 golden：无回归；全量测试相对基线无新增失败。

### 9.2 单批 Definition of Done

- refactor card 完成；行为不变量清单逐项打勾。
- §3.3 前后一致证据包完整（API diff + 行为证据 + 差异/例外清单 + 装配证据）。
- 改动文件 lint 无新增问题；编译通过。
- 聚焦测试/golden 通过；无证据缺口。
- 公共 API 变更均通过“演进闸门”（测试/golden 兜底）；日志/协议/时序不变。
- Lombok/构造器注入：`javap` 对比通过；无新增字段注入；可选依赖语义未变。
- 指标有前后对比；diff 可评审；文档/执行日志已更新。
- 提交已获授权且只含本批文件。

## 10. 风险与回滚

| 风险 | 触发点 | 缓解 |
|---|---|---|
| 7,182 case 漏映射 | B8 | 解析器生成表 + 全量 ID 对照 + 例外清单；不一致即停止 |
| 协议字节变化 | B9 | 逐 mapId golden；任何字节差异即回退 |
| 副本时序/消息顺序变化 | B5–B7、B10 | 保留调度调用顺序；阶段 fixture；不做“顺手优化” |
| 随机数顺序变化 | 所有战斗/掉落/副本 | 禁止重排 `Rnd` 调用；diff 审查 |
| 锁/线程边界变化 | 服务/控制器 | 保留 `synchronized` 范围与线程池；单独评审 |
| 反射/JAXB/MyBatis 契约破坏 | 实体/加载器 | 排除清单；检查注解/字段/无构造器；`StreamingXmlBinder`/`XmlDataLoader` 路径不动 |
| 动态加载 FQCN/构造器破坏 | AI/instance/zone/command/task handler | 保留类名、包名、public 无参构造；`AI2Engine`/`InstanceEngine` 扫描路径不改 |
| 公共 API 扇出 | `Player`/服务 | 门面保留旧签名；先加新、后改调用、最后删旧；公共 API 演进必须有测试/golden 兜底，否则桥接 |
| Lombok 构造器语义变化 | `@RequiredArgsConstructor` 替换手写构造器 | 保持字段顺序/可见性；`@NonNull` 与 `Objects.requireNonNull` 的消息差异；初始化 final 字段/多构造器/`@Qualifier` 例外；`javap` 对比 |
| 构造器注入改变启动 | 强制依赖改构造器、lifecycle 顺序 | 逐类判定必需/可选；可选保留 `ObjectProvider`/setter；启动冒烟；循环依赖回退原注入方式 |
| `@Data` 误用 | 触及可变身份/循环引用/敏感字段的类 | 5 项排查；不新增 `@Data`；必要时收窄为 `@Getter/@Setter` |
| 测试兜底不足 | 公共 API 演进 | 每个被改/删的 public/protected 成员先列出可观察行为与对应测试；无测试则不改签名 |
| Spring 装配不可见 | 新增/移动 `@Service`、可选依赖 | 本轮不新增 Bean；必须改时单列启动验证 |
| 日志调用点低于门禁 | 删除日志 | `LocalizedLogCallsTest` 要求 ≥1,000；不删无替代的日志 |
| 测试基线噪声 | 全量测试 | 干净基线；只比较增量；不把既有失败算作回归 |
| 大 diff 不可评审 | 巨型类 | 一个类家族一批；先机械移动，再清理；必要时拆提交 |
| IDE/lint 超时 | 大文件 | 批 ≤10；逐文件回退；`SM_SYSTEM_MESSAGE` 排除 |
| 构建授权阻塞 | 每批 | 明确列出待执行命令；未授权保持 `PENDING` |

**回滚**：一轮一批一提交；分支开发；`git revert <sha>` 可独立回退；批次之间不共享未提交改动；大重构不引入运行期开关（避免配置分支）。

## 11. 交付物

- 本方案定稿：`docs/architecture-optimization/2026-11-30-java-simplification-program.zh-CN.md`
- 基线报告：`docs/architecture-optimization/2026-11-30-refactor-baseline.zh-CN.md`
- 执行日志：`docs/architecture-optimization/2026-11-30-refactor-execution-log.zh-CN.md`（滚动更新，不按批建文件）
- Hindsight：每个里程碑沉淀“模式 + 验收证据 + 避坑”。
- 最终报告：指标前后对比、批次清单、遗留项、未执行命令。

## 12. 已确认决策与下一步

### 12.1 用户决策（2026-11-30）

1. **范围**：直接全案 15 批（B1–B15，B0 为基线），不先做试点后停；按四波推进，不跳过批次。
2. **长度目标**：类软上限 **800 行**、方法软上限 **60 行**；数据表与受保护类除外。
3. **行为边界**：**允许公共 API 演进**，但必须有严格测试/golden 兜底并证明前后结果一致；没有兜底的按严格等价处理，保留旧签名或桥接。
4. **验证节奏**：功能分支；每批 lint/编译/聚焦测试；每 3 批全量并与干净基线对比；每批一个提交。
5. **前后一致与 Lombok/注入（2026-11-30 追加）**：所有批次以“可观察行为前后一致”为硬门槛，证据包见 §3.3；Spring 强制依赖优先 `private final` + `@RequiredArgsConstructor` 构造器注入；可选/生命周期依赖保留 `ObjectProvider`/optional setter；不新增 `@Data`。

### 12.2 执行前置

- 先做 B0：生成基线指标、重复方法 hash、golden 工具、干净测试基线；B0 只读统计，不改生产代码。
- 每批开工前写 refactor card；构建/测试命令逐批列出并请求授权（用户选择的是节奏，不等于预授权具体命令）。
- 第一个提交前确认分支名与暂存范围；不使用 `git add -A`；不把 B0 统计脚本提交进仓库。
- 若某批无法满足“行为等价或测试兜底”，暂停该批并在执行日志记录阻塞原因，不静默降级。

### 12.3 首批（Wave 1）建议顺序

1. **B0 基线**：已完成（2026-11-30，1,089 测试类/4,392 测试/0 failure/0 error/9 skipped；静态/重复/golden/Lombok 均已入库）。
2. **B1 副本辅助方法**：B1a 已完成（`isInstanceDestroyed`、`despawnNpc(Npc)`、`getNpcs(int)`，build + 聚焦测试通过）；B1b 已完成并提交（AI 的 `despawnNpc(int)`/`despawnNpc(Npc)` 上移 `NpcAI2`）；B1c 已完成并提交（`sp` 4 个重载与 `sendMsgByRace` 上移，195 个方法删除、29 个任务钩子、build + 5 个聚焦测试 + 全量 4,392/0/0/9 通过，`3b2e47f2e`）；B1d 已完成并提交（`sendMsg(String)`/`sendMessage(int,long)` 上移，42 个方法删除、build + `TalocsHollowInstanceTest` 3/3 通过，`5d6eb47c2`）；B15 再处理 302 处 `doOnAllPlayers` 匿名类与 Hall/Arena 两个无调用方法。
3. **B2 Player 访问器**：按“无逻辑/有逻辑/反射语义”三类逐方法核对；实际删除 62 个可被 Lombok 完全替代者（78 个纯访问器中其余因命名不匹配/非标准 API 保留），并重命名 26 行字段声明。
4. **B3 XML 工具**：先 `QuestXmlBlockExpander` 的 16 个 helper/3 文件，再 6 个 SAX override；异常文本/fail code 参数化。
5. **B4 DAO/commons**：只做 `intValue(Integer)`/`toInt(Object)` 与 LS 精确 catch；`writeS` 三种 null 契约、`CompetitionRanking`/`AbyssRank` 语义不同，保持现状。

> L 轨从 B1 起随批执行；B14 是强制依赖构造器注入的集中收敛点，不额外增加批次。

> 构建/测试授权说明：方案批准不等于构建授权。每批需要编译/测试时，会列出具体命令、范围与原因，等待用户逐次授权；若用户希望预授权本轮所有编译与聚焦测试，请在开工时明确说明。B0 为建立干净基线额外需要一次全量测试，同样单独申请授权。

## 13. 方案审批记录

- 2026-11-30：用户确认全案 15 批（B1–B15，B0 基线）、类 800 行/方法 60 行、公共 API 可在严格测试兜底下演进（否则严格等价）、每批聚焦 + 每 3 批全量。
- 2026-11-30：用户追加“必须保证前后一致；多使用 Lombok；使用 `@RequiredArgsConstructor` 注入”。已写入 §3.3、§4、§5.3、§9、§10、§12.1；强制依赖构造器注入，可选依赖保留原语义。
- 本方案为定稿版；执行前从 B0 基线开始，构建/测试命令逐批申请授权。

> **B14 路径形状压缩（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/world/geo/path/PathShaping.java`（173 行，package-private final），把 `waypoints`、`simplifyPath`、`simplifyGroundPath`、`waypointSkipIndex`、两个 `preservesGroundHeight`、`matchesGroundHeight`、`prependWaypoint`、`directGroundPath`、`partialGroundPath`、`boundedGroundSegments` 与 `SegmentAllowed` 逐字搬入；`MAX_GROUND_GEO_SEGMENT`/`MAX_GROUND_SMOOTH_LOOKAHEAD`/`MAX_GROUND_HEIGHT_DEVIATION` 随之迁移。`PathService` 保留同名 package-private 门面，`canPass`/`hasTerrainClearance`/`compress`/`obstacleKey`/`comparePriority`/`square` 留在原类；`PathService` 1,321→1,198 行（−123）。数组别名、`simplifyGroundPath` 预分配、metrics 调用方与 `PathServiceCompressionTest` 源文本锚点均未改动。验证：IDEA build 通过；`PathServiceCompressionTest` 与 `PathServiceConcurrencyTest` 均 exit 0。剩余 B14：LegionService 请求/仓库流域。

> **B14 军团仓库域（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/LegionWarehouseOperations.java`（116 行，package-private final + `@Slf4j`），把 `openLegionWarehouse` 与 `LegionWhUpdate` 逐字搬入；`LegionService` 保留两个 public 门面，只委托 `warehouse()`，并新增 package-private `inventoryDAO()`/`itemStoneListDAO()` 供新类访问。`LegionService` 1,132→1,131 行，删除 `Item`/`StorageType`/`SM_DIALOG_WINDOW`/`SM_WAREHOUSE_INFO`/`ListSplitter` 5 个 import。仓库打开包序 `SM_LEGION_EDIT(0x04)` → 每 10 条 `SM_WAREHOUSE_INFO` → terminal `SM_WAREHOUSE_INFO(null,…)` → `SM_DIALOG_WINDOW(npcId,25)`、`canOpenWarehouse` 静默拒绝、DAO 先 inventory 后 itemStone 与 `log.ea0f9e89569d` 均逐字保留。验证：IDEA build 通过；`LegionServiceTest` 3/3 通过。

> **B14 军团请求分发（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/LegionRequests.java`（141 行，package-private final），把 `handleCharNameRequest`、带文本/无文本两个 `handleLegionRequest` 逐字搬入；`LegionService` 保留三个 public 门面，只委托 `requests()`，新增懒 getter 与 nullable 字段。`LegionService` 1,131→1,077 行（−54），删除 `DeniedStatus`/`SM_ICON_INFO`/`SM_LEGION_LEAVE_MEMBER`/`SM_SYSTEM_MESSAGE`/`Util` 5 个 import。邀请/拒绝 GUILD/踢人/任命旅长/职级/改昵称、公告/自我介绍、退团/升级的分支与包序均逐字保留；`LEGION_ACTION_KICK` 仍为宿主 public 常量。验证：IDEA build 通过；`LegionServiceTest` 3/3 通过。
> **B14 军团缓存与资料域（2026-12-01）**：新建 `src/main/java/com/aionemu/gameserver/services/LegionCache.java`（约 200 行，package-private final），把两个缓存容器、按名称/ID 读库回填、成员缓存、军团删除与 `loadInfo`（成员/公告/徽章/仓库/排名/历史）集中；`LegionService` 删除 `allCachedLegions`/`allCachedLegionMembers` 字段及 `addCachedLegion`/`deleteLegionFromDB`/`loadLegionInfo`，改为 `cache()` 懒域，新增 package-private `legionRanking()`。再新建 `src/main/java/com/aionemu/gameserver/services/LegionProfile.java`（约 120 行，package-private final），把 `getBrigadeGeneralName`、`getBrigadeGeneral`、`updateMemberInfo`、`setContributionPoints`、`setLegionName` 逐字搬入；宿主保留五个 public 门面，只委托 `profile()`。`LegionService` 1,077→1,031 行（−46），删除 `LegionContainer`/`SM_LEGION_INFO`/`SM_LEGION_UPDATE_MEMBER`/`SM_LEGION_UPDATE_TITLE` 4 个 import。缓存回填顺序、解散清理、排名遍历、旅长 ERROR 占位串、贡献点/改名广播与可选落库均逐字保留。验证：IDEA build 通过；`LegionServiceTest` 3/3 通过。
> **B15 丢失 cause 日志（2026-12-01）**：修复 5 处 `log.error(e.getMessage())` 型日志，统一保留异常对象供堆栈输出：`src/main/java/com/aionemu/gameserver/ShutdownHook.java:110`、`:139`、`src/main/java/com/aionemu/gameserver/dataholders/SpawnsData2.java:943`、`:1037` 改为 `log.error(e.getMessage(), e)`；`src/main/java/com/aionemu/gameserver/network/aion/AionConnection.java:230` 改为 `log.error(I18n.get("log.885daea16916", ex.getMessage()), ex)`。消息文本、返回路径与后续提示不变。验证：IDEA build 通过。
> **B15 副本调度匿名类收敛（2026-12-01）**：`src/main/java/com/aionemu/gameserver/instance/handlers/scripts/ShugoImperialTombInstance.java` 的 41 处 `new Runnable() { public void run() { ... } }` 改为 `scheduleTask(..., () -> { ... }, delay)`，仅去掉单方法匿名类骨架，任务体、延时、`scheduleTask` 取消语义与线程绑定均不变；1350→1064 行（−286）。转换前逐个检查 lambda 体内无 `this`/`super` 引用，避免匿名类 `this` 语义漂移。验证：IDEA build 通过；`ShugoImperialTombInstanceTest` 6/6 通过。未触碰 `doOnAllPlayers` 的 `Visitor`，因其常与外层 `player` 参数遮蔽冲突，需逐方法判定。
> **B15 小副本调度匿名类收敛（2026-12-01）**：把 7 个小副本的 28 处单方法 `Runnable` 改为 `schedule`/`scheduleAtFixedRate` 的 lambda：`TiamatStrongholdInstance`（5 处）、`KumukiCaveInstance`（5）、`DraupnirCaveInstance`（5）、`RentusBaseInstance`（4）、`CradleOfEternityInstance`（3）、`HallOfTenacityInstance`（3）、`ArenaOfTenacityInstance`（3）；`HallOfTenacityInstance` 另有 1 处含 `this` 引用，按规则保留匿名类。7 文件 243+/411−，净 −168 行；任务体、延时、取消语义与线程绑定不变。验证：IDEA build 通过；`ArenaOfTenacityInstanceTest` 1/1 通过。
> **B15 `doOnAllPlayers` 访问者收敛（2026-12-01）**：`src/main/java/com/aionemu/gameserver/instance/handlers/scripts/BastionOfSoulsInstance.java` 的 15 处 `doOnAllPlayers(new Visitor<>() { public void visit(Player player) { ... } })` 改为 `doOnAllPlayers(member -> { ... })`，并把访问者参数统一改名为 `member`，避免与外层 `Player player` 参数遮蔽；访问者体、回调时序与在线判断不变。类 1,674→1,554 行（−120），48+/168−；IDEA build 通过（该类无专属测试，按构造等价与编译验证）。
> **B15 储藏室访问者收敛（2026-12-01）**：`TwilightBattlefieldStoreroomInstance`、`LowerUdasTempleInstance`、`IsleOfRootsStoreroomInstance`、`GraveOfSteelStoreroomInstance` 各 13 处 `doOnAllPlayers(new Visitor<>() { visit(Player player) })` 改为 `doOnAllPlayers(member -> ...)`，参数统一改名 `member` 以避开外层 `player`；访问者体与回调时序不变。4 文件 158+/574−，净 −416 行；IDEA build 通过（均无专属测试）。
> **B15 副本访问者第二批（2026-12-01）**：`TheHexwayInstance`、`LeftWingChamberInstance`（各 12 处），`DragonLordRefugeInstance`、`AnguishedDragonLordRefugeInstance`（各 6），`TransidiumAnnexInstance`、`StonespearReachInstance`（各 5）共 46 处 `Visitor` 改为 `member ->` lambda；访问者体与回调时序不变。6 文件 143+/511−，净 −368 行；IDEA build 通过（均无专属测试）。
> **B15 巨龙/事件副本访问者第三批（2026-12-01）**：`DrakenspireDepthsInstance`（5 处，另 1 处含 `this` 保留）、`DrakenspireDepthsQInstance`（3，1 保留）、`Opportunity_FissureOfOblivionInstance`/`IDEvent_Def_HInstance`/`Event_ContaminatedUnderpathInstance`/`SecretMunitionsFactoryInstance`/`IdgelDomeInstance`/`IdgelDomeLandmarkInstance`（各 4）共 32 处 `Visitor` 改为 `member ->` lambda；`SecretMunitionsFactoryInstance` 嵌套在 `schedule(() -> instance.doOnAllPlayers(...))` 中，修正多余右括号。8 文件 116+/350−，净 −234 行；IDEA build 通过；`DrakenspireDepthsInstanceTeardownGuardTest` 3/3、`DrakenspireDepthsQOrissanSceneTest` 5/5、`DrakenspireDepthsQTwinSceneTest` 2/2。
> **B15 试炼/裂隙/帝王宝库访问者（2026-12-02）**：`TrialsOfEternityInstance` 4 处、`FissureOfOblivionInstance` 4 处、`TheShugoEmperorVaultInstance` 4 处 `Visitor` 改为 `member ->` lambda；后者 `sendPacket` 公告/分数广播与外层无同名变量，统一用 `member` 避免遮蔽。3 文件 30+/141−，净 −111 行；IDEA build 通过；`FissureOfOblivionInstanceTest` 4/4、`SMInstanceScoreFissureTest` 1/1。
> **B15 永恒堡垒访问者（2026-12-02）**：`TheEternalBastionInstance` 4 处 `Visitor` 改为 `member ->` lambda（两处 `stopInstance`、公告/分数广播、准备计时分数广播）；`1,026→987` 行，净 −39；IDEA build 通过（无专属测试）。
> **B15 燃烧神殿访问者（2026-12-02）**：`SmolderingFireTempleInstance` 5 处 `Visitor` 改为 `member ->` lambda（4 处 `stopInstance`、公告/分数广播；`startInstanceTask` 内缩进不同的 1 处也一并收敛）；`613→560` 行，净 −53；IDEA build 通过（无专属测试）。
> **B15 封印银之庄园访问者（2026-12-02）**：`SealedArgentManorInstance` 5 处 `Visitor` 改为 `member ->` lambda（常规 4 处 + `startInstanceTask` 内 1 处）；`591→538` 行，净 −53；IDEA build 通过（无专属测试）。
> **B15 欧菲丹/卡玛尔/铁壁/常青战场访问者（2026-12-02）**：`OphidanWarpathInstance`、`KamarBattlefieldInstance`、`IronWallWarfrontInstance`、`EvergaleCanyonInstance` 各 4 处 `Visitor` 改 lambda（对手比较访问者保留 `opponent` 参数，其余统一 `member`）；4 文件 64+/212−，净 −148；IDEA build 通过（无专属测试）。
> **B15 EngulfedOphidanBridge / EmperorTrillirunerkSafe 访问者（2026-12-02）**：`EngulfedOphidanBridgeInstance`、`EmperorTrillirunerkSafeInstance` 各 4 处 `Visitor` 改 lambda（对手比较保留 `opponent`，其余 `member`）；2 文件 23+/99−，净 −76；IDEA build 通过（无专属测试）。
> **B15 DarkPoeta 访问者（2026-12-02）**：`DarkPoetaInstance` 4 处 `Visitor` 改 `member ->`（两处 `stopInstance`、公告/分数广播、计时分数）；`873→834` 行，净 −39；IDEA build 通过（无专属测试）。
> **B15 FireTemple 访问者与公共方法（2026-12-02）**：`FireTempleInstance` 三个 Kromede 公告方法抽为 `announceKromede(int messageId)`，3 处 `Visitor` 改 `member ->`；`231→204` 行，净 −27；IDEA build 通过（无专属测试）。
> **B15 SulfurTreeNest 访问者与调度（2026-12-02）**：`SulfurTreeNestInstance` 3 处 `Visitor` 改 lambda，并把 910000ms 的 `Runnable` 改 `schedule(() -> ...)`；`140→106` 行，净 −34；IDEA build 通过（无专属测试）。
> **B15 KumukiCave 访问者（2026-12-02）**：`KumukiCaveInstance` 3 处 `Visitor` 改 `member ->`（含在线过滤、停止+公告、退出公告）；`452→427` 行，净 −25；IDEA build 通过（无专属测试）。
> **B15 DrakenseerLair 访问者与调度（2026-12-02）**：`DrakenseerLairInstance` 3 处 `Visitor` 改 lambda，600000ms 的匿名 `Runnable` 改 `schedule(() -> ...)`；`291→244` 行，净 −47；IDEA build 通过（无专属测试）。
> **B15 HallOfTenacity 访问者（2026-12-02）**：`HallOfTenacityInstance` 3 处 `Visitor` 改 `member ->`（分数广播、请求、按阵营公告）；`267→239` 行，净 −28；IDEA build 通过（无专属测试）。
> **B15 ContaminatedUnderpath 访问者（2026-12-02）**：`ContaminatedUnderpathInstance` 3 处 `Visitor` 改 lambda（`schedule` 内停止、击杀公告、计时分数）；`410→396` 行，净 −14；IDEA build 通过（无专属测试）。
> **B15 Aturam 天空要塞访问者（2026-12-02）**：`Event_AturamSkyFortressInstance` 的 `ATURAM_SKY_FORTRESS_1/2` 相同分支合并，3 处 `Visitor` 改 `member ->`；`559→528` 行，净 −31；IDEA build 通过（无专属测试）。
> **B15 EmpyreanCrucible 访问者（2026-12-02）**：`EmpyreanCrucibleInstance` 3 处 `Visitor` 改 lambda，`sendEventPacket` 的匿名 `Runnable` 改 lambda；`2312→2278` 行，净 −34；IDEA build 通过（无专属测试）。
> **B15 Sanctum/Pandaemonium/HarmonyArena 访问者（2026-12-02）**：`SanctumInstance`、`PandaemoniumInstance` 各 2 处、`HarmonyArenaInstance` 2 处 `Visitor` 改 lambda；HarmonyArena 同时删除未使用的 `Integer NullObject`；三文件净 −55 行（`974→957`、`988→971`、`501→480`），IDEA build 通过（无专属测试）。
> **B15 达努亚圣物匣三版访问者（2026-12-02）**：`DanuarReliquaryInstance`、`Lucky_DanuarReliquaryInstance`、`Infernal_DanuarReliquaryInstance` 各 4 处 `Visitor` 改 lambda；外层调度访问者参数改名 `member`，内层退出访问者保留 `player`，`schedule` 的匿名 `Runnable` 一并改 `() ->`。三文件 42+/165−，净 −123 行（各 205→164/156/156）；IDEA build 通过（无专属测试）。
> **复杂条件优化规则（2026-12-02）**：凡条件特别复杂（多级 `&&`/`||`、重复取值、深层否定、同一条件跨多分支重复）的代码，必须提取为**独立判断方法**（不是只加括号），方法名直接说明“判断什么”（如 `shouldWriteLegionInfo`、`canEnter`、`isEligibleForReward`），方法体用 guard clause/早返回/`switch` 表达；保持原短路顺序与副作用。不得只做 lambda 收敛而留下复杂条件。
> **复杂条件样本：SM_PLAYER_INFO（2026-12-02）**：`src/main/java/com/aionemu/gameserver/network/aion/serverpackets/SM_PLAYER_INFO.java:149` 原 `isLegionMember() && !isBandit() || isLegionMember() && !isFFA() || isLegionMember() && getBattleground() == null` 三次重复取 `isLegionMember()`，提取为 `shouldWriteLegionInfo(Player)` 独立判断方法：先 `if (!isLegionMember()) return false;`，再 `return !isBandit() || !isFFA() || getBattleground() == null;`；短路顺序与副作用不变。build 通过；`PlayerInfoTimeTest` 2/2（该测试不覆盖此分支，仅作回归底线）。
> **B12 方位工具同文件合并（2026-12-01）**：`src/main/java/com/aionemu/gameserver/utils/PositionUtil.java` 的 `isBehindTarget` 与 `isInFrontOfTarget` 共用同一段角度差折回逻辑，抽为 private `isWithinAngleTolerance(float)`；类改为 `final` 并加私有构造器，禁止无意义实例化。折回顺序、`MAX_ANGLE_DIFF=90f` 与浮点比较完全不变。验证：IDEA build 通过。`NpcMoveController` 的参数对象/移动策略仍属高风险，保持原样。
> **B15 访问者收尾（2026-12-02）**：剩余 54 处 `doOnAllPlayers(new Visitor<>(){...})` 已全部收敛：GeneralInstanceHandler 2、Aturam/Drakenspire 两版各 2、Padmarashka/RightWing/SealedDanuar/CrucibleChallenge/HallOfTenacityReward/BattlefieldUnion 各 2、21 个单点文件各 1（含 8 个 reward 类、4 个 Dredgion、Town/SiegeAutoRace/PvPArena 等），以及最后手工处理的 `Kisk` 1 处（`visit(Player object)` 参数名非 `player`，改用 `object ->`）。共 32 文件 141+/490−，净 −349 行；`grep -R 'doOnAllPlayers(new Visitor' src/main/java` = 0。IDEA build 通过；`KiskServiceTest` 1/1、Drakenspire 三个测试 3/3+5/5+2/2。转换脚本仅用于结构一致的匿名访问者，遇到 `this`/嵌套 Visitor 会跳过，最终 Kisk 手工核对。
> **B12 巡逻移动（2026-12-02）**。`NpcMoveController.moveToLocation` 已拆出朝向更新、地表高度修正和短段目标计算，209 行缩至 154 行。IDEA 编译和两个移动测试类共 80 项通过。用例和行为边界见[重构基线](2026-11-30-refactor-baseline.zh-CN.md)。

### 2026-12-02 计分、任务路由和线程池

| 范围 | 已落地的公共实现 | 验证 |
|---|---|---|
| B9 计分协议 | 36 个地图 ID 登记到 4 个按玩法组织的 writer，共用战场名单、成员行、状态包和个人奖励字段。10 个副本奖励类共用积分、击杀数及评级模型。11 个个人奖励类共用领奖状态，其中 8 个共用深渊点数。 | 36 个地图与 1 个未知地图完整载荷逐字节摘要一致，另覆盖五类奖励门槛的 18 个边界样本。 |
| B9 阵营战场 | 7 张地图共用入场同步、开场广播及计分倒计时。 | 5 项用例覆盖己方、敌方、相同对象 ID 及 20、30、40 分钟时限。 |
| B10 天界熔炉 | 144 个 NPC 分值归入计分表，143 个死亡事件 ID 登记到不可变处理表。第七阶段的 8 名教官共用下一回合调度，保留各自的清场公告。 | 前后逐 ID 对照计分和分派，复活消息及最终首领的计分、公告、刷怪顺序有专项测试。 |
| B11 任务运行时 | 路由索引在装载阶段集中构建，私有构造器从 36 个参数缩至 4 个，5 类事件共用 NPC 索引写入。领奖窗口和选项下标复用领域方法。 | 生产白名单核对 707 个任务，任务编译、路由、领奖与放弃专项通过。 |
| B14 军团门面 | 恢复拆分设置域时遗漏的 `LegionService.changePermissions`，按原四个参数顺序写入权限，成功后广播权限编辑包。 | `CM_LEGION` 调用点通过源码诊断和 Maven 编译。 |
| B15 副本计时与取消 | 12 个计分副本实现共用准备计时，逐地图保留 1、2、3 分钟配置。31 个副本类的 75 个调用点共用取消方法，删除 35 份私有实现。 | 覆盖准备任务正常完成、取消后开门、空任务、重复登记及逐个请求中断的顺序。 |
| B15 重复实现 | 登录服和游戏服共用线程池统计与两阶段关闭，网络服复用单池关闭。两张活动防御地图共用事件实现和刷怪阵型。 | 线程池专项 12 项通过。两张地图分别注册，16 次调度及 91 条刷怪记录逐项一致。 |

历史补查覆盖 `59e20d886..a931fd178` 改过的 261 个 Java 文件。IDEA 在 98 个文件标出 540 处疑似重复，其中同一组可能在多处被标记。已修复 8 处战场或竞技场入场同步和 1 处石矛复活公告中的装箱 ID 比较，天界熔炉的复活路径同步修复。此数字保留为历史检查快照。后续滚动复查按 §3.2 核实语义并合并。

### 2026-12-07 分批提交与验收

本轮在 `dev` 分支按 16 个提交推进，没有合并成单个超大提交。132 个 Java 文件相对 `a931fd178` 变化，净减少 9,237 行。测试数字以本节为最新基线，4,452 / 1,094 报告是上一轮历史快照。

| 提交 | 内容 |
|---|---|
| `6afe2f7` | 线程池关闭、准备计时、任务取消、判空闸门 |
| `a224b11` | 计分包 writer 与奖励状态模型 |
| `3acb492` | 副本奖励与玩家奖励的共享基类 |
| `8421a93` | 战场、阵营积分、德雷得奇安与活动防御基类 |
| `92ea0cf` | 战场与副本脚本数据表 |
| `8eea593` | 原生任务运行时与奖励窗口 |
| `f9302a3` | NPC 巡逻移动拆分 |
| `e11218d` | Java 优化规则文档 |
| `000082c` | 术古金库抽象基类 |
| `1b73fcc` | 死字段、重复覆写与无用读取清理 |
| `3b48127` | 防御战奖励共享与最后一轮脚本清理 |
| `a01cec45` | 遗忘裂隙生命周期、共用数据表与按等级刷怪序列 |
| `a0815580` | 遗忘裂隙重构基线文档 |
| `4f5655e5` | 副本冲锋调度共享与石矛高地四轮计划收敛 |
| `6a24968` | 阿图拉姆天空要塞两版共用生命周期与坐标助手 |

计分方面，7 个战场、4 个德雷得奇安、11 个奖励模型和 11 个玩家奖励模型已经有公共实现。`DredgionDefenseRewards` 用五档表替代伏魔殿和圣所的两份 50 行分支，`EventDefenseInstance` 统一了两张活动地图的 S/A/B 领奖流程。`AbstractShugoEmperorVaultInstance` 保留皇帝保险箱“减少一套物品、查询另一套物品”的历史映射。

`StonespearReachInstance` 删除了空的 `onDropRegistered`，把三处延迟回合任务改为方法引用，内联 60 秒常量，并把只在一个方法里使用的 rank 字段收为局部变量。封印银之庄园、燃烧神殿、永恒堡垒、污染地下通道和秘密军需工厂同样收掉 rank 字段。伏魔殿与圣所删除了空的掉落回调、未使用的 `npcId` 读取和单个参数恒定的 `sendMovie` 参数。

遗忘裂隙两版现共用 `AbstractFissureOfOblivionInstance`：准备计时、战斗计时、入场奖励登记、4/8/12 房间清理、warp 刷新、最终 Boss 结算、冻结记忆碎片发放和退出清理都已上移。两版完全相同的 NPC 表与坐标表、奖励怪随机掉落、主副本额外消耗品掉落、按等级刷怪序列也进入基类。两个子类共 389 行，基类 1,079 行，原两份脚本合计 2,780 行。

遗忘裂隙专项 `FissureOfOblivionInstanceTest,SMInstanceScoreFissureTest,ModelCollectionImplementationTest` 为 23 项通过，当时全量 `mvn -o -B package` 为 4,464 项测试、0 失败、0 错误、9 跳过。IDEA 对遗忘裂隙三个生产文件及测试复检为 0 条 warning/error。

石矛高地作为下一批继续收敛。四个 `startInstanceTask1..4` 保留为入口，共用一个按 `RaidType` 参数化的五步调度。第一步仍先处理开门与倒计时，再刷新守护石并广播；第二轮清理两种阵营守护石，第三轮刷新 Kebabit，第四轮刷出当轮 Blaststone，第五轮前三场刷 Boss、终场刷 `855843`，顺序与原实现一致。六段延迟改为具名常量，文件从 918 行降至 692 行。

“延迟一秒冲向副本内每名玩家”的 13 份同构实现已上移到 `GeneralInstanceHandler.scheduleRushToPlayers`，覆盖苦难/普通龙主避难所、阿图拉姆活动与普通版、灵魂堡垒、龙脊深渊两版、德劳普尼尔洞穴、拉坎废墟、封印达努亚尔秘术馆、石矛高地、永恒试炼和辉耀方尖碑基类。各调用点只保留原有空值守卫，公共方法保持 `protected final`。新增 `SharedRushToPlayersTest` 锁定方法签名并审计全部 13 个调用点，防止再次复制。

阿图拉姆普通版和活动版共用 `AbstractAturamSkyFortressInstance`，覆盖首领掉落、死亡分派、三个飞行环、离场与登出清理、物品使用和过场动画。三个首领仍随机装备，普通版随后按 `Rnd.get(1,5)` 追加随从契约或 `190200000`，活动版通过 `dropsMinionContracts()` 返回 `false` 跳过第二次随机。原先两版各自只写不读的任务字段与 `trackScheduledTask` 覆写已删除，`onEnterInstance` 调用 `super.onInstanceCreate(instance)` 后重新取门的既有顺序保持不变。两个入口类分别只剩 17 和 18 行。

`GeneralInstanceHandler.positionOf(Player, Npc)` 集中处理“有玩家归属时取玩家坐标，否则回退 NPC 坐标”，阿图拉姆基类和镜像庇护所共用。镜像庇护所同时删除未使用的箱子索引和恒为 `false` 的 `despawn` 参数。判空守卫识别到这两个文件通过 `positionOf` 安全接收可能为空的玩家，消费点总数因两版阿图拉姆合并从 68 降至 67。

当前 16 个提交相对 `a931fd178` 改变 135 个文件（含文档），其中 132 个 Java 文件，净减少 9,237 行（+8,651 / −17,888）。本批专项 `AturamSkyFortressRegistrationTest,SharedRushToPlayersTest,InstanceTaskCancellationTest,TimedScoreInstanceTest,IlluminaryObeliskRegistrationTest,ModelCollectionImplementationTest,FissureOfOblivionInstanceTest,FactionScoreInstanceTest,FactionBattlefieldInstanceTest,SMInstanceScoreMapTest` 为 105 项通过。最终全量 `mvn -o -B package` 为 4,470 项测试、0 失败、0 错误、9 跳过，`BUILD SUCCESS`，并生成 `target/AionEmu.jar`。

### 2026-12-08 全目录复查与后续批次

这一轮对 `src/main/java/com/aionemu/gameserver/instance/handlers` 下 138 个 Java 文件分批运行 IDEA 诊断，处理了诊断中确认可安全收敛的重复、死字段、死读取和命名问题。以下提交按顺序落在 `dev`。

| 提交 | 内容 |
|---|---|
| `2c2c4f093` | 遗忘裂隙两版共享按模板删除 NPC，删除重复覆写 |
| `5e729d80c` | 伦图斯基地两版共用倒地战斗员替换 |
| `48e0387e1` | 14 个入场钩子删除重复的 `onInstanceCreate` 调用 |
| `af17aca0d` | 23 个副本脚本共用 `GeneralInstanceHandler` 的动画去重与空值守卫 |
| `2d52c7632` | 清理 8 处未使用击杀者读取、死任务字段，并引入 `addPlayerDrop` 顺序索引 |
| `f205e0299` | 锁定 `addPlayerDrop` 契约和两版神性之塔的调用点 |
| `fdae9844e` | 保留神性之塔首领包的共享、无归属登记语义 |
| `aac188169` | 抽取 `AbstractDivineTowerInstance`，两版入口缩至 12 行 |

神性之塔光明版与黑暗版在重构前的差异只有实例 ID、类名和最终首领 NPC。四波突击舱、女巫刷新、四道门计数、首领掉落和销毁清理全部进入 `AbstractDivineTowerInstance`，两版只实现 `bossNpcId()`。新增 `DivineTowerInstanceTest` 覆盖注册、基类抽象状态、两个首领 ID、四个门计数以及两个入口不再声明死亡与掉落回调。

`addPlayerDrop` 统一登记玩家归属掉落并返回下一个索引。神性之塔原先 5 段重复的掉落登记改为连续调用，并保留首个 `188058413` 的无归属登记。`GetMostPlayerDamageNullGateTest` 的最低扫描数从 57 调到 47，同时在注释中记录本批清理的文件。

全目录复查还确认以下重复不属于可直接合并的语义：
- `DrakenspireDepthsInstance` 与 `DrakenspireDepthsQInstance` 的入场流程、种族场景、任务怪与 NPC ID 均不同，抽公共基类会重新引入条件分支，本轮保留。
- `RentusBaseInstance` 与 `OccupiedRentusBaseInstance` 的首领掉落、清理范围和部分 NPC ID 不同，只保留了已经共享的 NPC 替换助手。
- `ShugoImperialTombInstance` 的 40 余处弱重复集中在按轮次错开的调度任务，合并会改变取消语义；`BastionOfSoulsInstance` 的波次已由 `BASTION_WAVES` 表驱动。

本批专项测试包含 `DivineTowerInstanceTest`、`SharedRandomDropTest`、`SharedDeleteNpcTest`、`ModelCollectionImplementationTest`、`FissureOfOblivionInstanceTest`、`DredgionDefenseInstanceTest`、`FallenPoetaInstanceTest`、`BastionOfSoulsInstanceTest`、`HaramelInstanceTest`、`InstanceMovieNullGuardTest`、`KromedesTrialInstanceTest` 与 `GetMostPlayerDamageNullGateTest`。最终全量 `mvn -o -B package` 为 4,518 项测试、0 失败、0 错误、9 跳过，`BUILD SUCCESS`，产物 `target/AionEmu.jar`。

### 2026-12-08 第二批：计分时钟、击杀广播与储藏室

这一批从 `9cf272da7` 继续，共 16 个提交，60 个 Java 文件变更（+2,100 / −2,696）。所有改动继续使用 IDEA MCP 做编译、诊断和告警复核。

| 提交 | 内容 |
|---|---|
| `4af5c159d` | PVP 竞技场共用奖励结算入口 |
| `31e8dec80` | 保留被占领的伦图斯基地离场场景顺序 |
| `7036594ea` | 删除试炼塔死塔与竞技场状态 |
| `401c3e341` | 和谐竞技场共用分组结算与飞行环 |
| `9ec7090a2` | 为瓦沙提击杀者读取补空值守卫 |
| `b0cfd50fb` | 共享避难所到达场景 |
| `1c2500303` | 德雷得奇安共用苏卡纳与奖励掉落流程 |
| `285d418e4` | 八个副本共用“机遇包裹”四件掉落助手 |
| `12a84dbe9` | 计分副本的 `startTime` 与开战登记上移到 `TimedScoreInstance` |
| `957a18918` | 孤独竞技场消息调度改为表达式 lambda |
| `e3a7f087a` | 九个计分副本共用击杀提示与剩余时长广播 |
| `de356170d` | PVP 竞技场共用未领奖遍历、名次折扣和分类奖励写入 |
| `a3aa0b4ef` | 永恒试炼匿名任务改为具名回调，种族刷怪局部按 NPC 角色命名 |
| `4e2fd16cc` | 堕落波埃塔具名刷怪回调，修正安努哈特任务未创建时的取消空指针 |
| `baaa6b3a2` | 卢娜反射测试改读基类 `battleStartedAtMs` |
| `5a8d569` | 卡普斯岛与哈马特岛共用 `AbstractRingStartedStoreroomInstance` |

`TimedScoreInstance` 现在集中保存开战时刻，提供 `beginBattleClock()`、`elapsedSinceBattleStart()`、`remainingTime(int)` 与 `sendKillScore(...)`。黑暗波埃塔、封印银之庄园、术古皇帝宝库、燃烧神殿、石矛高地、永恒堡垒、污染暗道、秘密军需工厂、遗忘裂隙两版和活动防御都保留各自的总时长与结算顺序。黑暗波埃塔、秘密军需工厂与污染暗道的“只开始一次”守卫改用 `hasBattleStarted()`；`cancelRunningPreparation()` 同时容忍尚未登记准备任务的情况，测试覆盖了这条入口。

PVP 竞技场三套公式仍保留原系数与奖章档位，只把共同部分收为 `forEachUnrewardedReward`、`taperedRanking` 和按类别写入的五个静态助手。机遇包裹四件 `186000051×30`、`186000052×30`、`186000236×50`、`186000237×50` 统一由 `GeneralInstanceHandler.addOpportunityBundleDrops` 登记，八个调用点不再各自复制四行掉落。

卡普斯岛与哈马特岛储藏室共用飞行环保留、十五分钟宝箱清理、结界提示、守卫钥匙掉落和离场清理；两图仍使用各自的飞行环几何、宝箱 NPC 与坐标、守卫随机刷新和钥匙 ID。`RingStartedStoreroomTest` 4 项锁定共享继承、实例 ID、宝箱与守卫掉落表以及 900 秒常量。

验证方面，专项 `TimedScoreInstanceTest,FactionBattlefieldInstanceTest,FactionScoreInstanceTest,SMInstanceScoreMapTest` 为 75 项通过；`PvPArenaRewardFormulaTest,HarmonyArenaSettlementTest` 为 8 项；`RingStartedStoreroomTest,SharedInstanceNpcDeletionTest,ModelCollectionImplementationTest` 为 23 项。最终全量 `mvn -o -B package` 为 4,563 项测试、0 失败、0 错误、9 跳过，`BUILD SUCCESS`，产物 `target/AionEmu.jar`。IDEA 全目录复检的 error 为 0，剩余弱重复和 `@InstanceID` 反射注册假阳性没有清零。

### 2026-12-15 AI 阶段、召唤与城门共享

相对 `8631789cf` 当前累计 17 个提交，173 个现存 Java 文件涉及改动，源码差异 +5,723 / −12,876 行。阶段表与共享流程覆盖以下范围。

| 提交组 | 已落地内容 |
|---|---|
| `8631789cf..a3716019c` | 龙主避难所、德雷得奇安防御战车、NPC 使用物品进度、首领存活玩家选择、湮灭之影形态转换和周期召唤首领流程 |
| `83573dbbe..332b950bb` | 六种莫多尔、七种短周期召唤首领、伊夫利特与变体、库哈拉、帕德玛拉什卡、腐化克罗梅德和许珀里翁的共享阶段或数据表 |
| `d734a1f1d..a3a454f80` | 两种炼狱恶魔和两种迪纳图姆改用 `AbstractPeriodicSummonBossAI2`；波普钦、达莉亚、夏斯塔、克罗班领主和迦内什保留各自阈值、技能、通告、门、警报和能量节点差异 |
| `1074f0ed5..046453c46` | 延迟召唤与恢复战斗助手、四类城门公共基类、三种 Balaurea 野外首领公共基类，以及单分支 `switch` 清理 |

`AbstractAI` 新增玩家坐标延迟生成，并统一随机候选与固定组生成；`AbstractPeriodicSummonBossAI2` 与其调用方只保留 NPC 配置。`AggressiveNpcAI2` 的 `resumeAttackAgainst` 和 `resumeAttackAfterEvent` 承接 8 处恢复战斗序列，其中黄金眼曼图图的既有行为保留为不主动中止移动。

`AbstractPassableGateAI2` 统一 4 个城门的等级门槛、确认框、十米/十八米/三十五米前进距离、效果图标与传送包，以及 3 个城门原有的死亡摧毁广播。`TempleGateAI2` 明确返回不广播，继续调用默认死亡处理。`AbstractBalaureaBossAI2` 将 22 个按顺序消费的血量阈值数据化，并统一打断攻击、延迟技能链与恢复思考；只有 `AurelianDadarAI2` 在出生时施放 `22664`。

IDEA 原生重命名去掉 13 个实现类名中的下划线：`InfernoDemonAI2`、`EnragedInfernoDemonAI2`、`RemodeledDynatoumAI2`、`TestWeaponDynatoumAI2`、`DaliaCharlandsAI2`、`ArtifactOverlordKrobanAI2`、`CastleGateAI2`、`ExteriorGateAI2`、`SoulAnchorBarrierAI2`、`TempleGateAI2`、`AurelianDadarAI2`、`LavaArmCruegoAI2`、`TatarBlazeAI2`。各 `@AIName` 注册值保持原样。

新增 `RandomPlayerSummonBossAiTest`、`PassableGateAiTest`、`ClassAiPhaseTest` 与 `BalaureaBossAiTest`，覆盖继承关系、阈值顺序、倒计时表、能量节点、城门距离和技能/召唤物配置。本批定向组合最终共 20 项通过；随后全量 `mvn -o -B package` 为 **4,596 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，重新生成 `target/AionEmu.jar`（约 61.1 MB）。

IDEA MCP 对改动文件分批执行编译与诊断，error 为 0。剩余 warning 主要是 `@AIName` 反射注册造成的“类从未使用”假阳性。`PvPArenaInstance` 等既有不同公式循环的弱重复没有为了凑零而强行合并。此前批次违规使用 Python 直接改写 Java，以及共享 `killNpcs` 在销毁期把 `null` 集合按空处理的披露继续有效。

### 2026-12-15 第二批：Evergale、房间触发、传送点、运输载具与阈值变身

这一批从 `9b477dd98` 继续到 `948a3e2`，共 6 个提交，138 个 Java 文件变更（+2,992 / −5,068）。所有 Java 编辑均通过 `apply_patch` 完成，类名重命名通过 `apply_patch` 或 IDEA 原生工具完成，`@AIName` 与 `@InstanceID` 注册值保持原样。

| 提交 | 内容 |
|---|---|
| `6d8cf64` | 抽取共享玩家位置延迟召唤与存活玩家随机选择助手，迁移 11 个调用方 |
| `4f912f5` | 12 个 Evergale Canyon 传送节点共用抽象基类与四处固定配置表 |
| `3959e96` | 忘却之裂缝四个房间的 40 份等级分支收敛为共享房间基类与配置 |
| `68037a5` | 14 个绑定点/传送点与 5 个接近触发器共用检测、公告和替换 NPC 流程 |
| `8915d6f` | 8 个 RvR 奖励运输载具共用 `AbstractRewardTransportAI2` |
| `948a3e2` | 10 个阈值变身 AI 共用 `AbstractThresholdTransformAI2` |

`6d8cf64` 在 `AbstractAI` 中保留 `spawnNpcAtPlayerWithDelay`、`spawnNpcGroupAtPlayerWithDelay`，在 `AggressiveNpcAI2` 中统一 `forEachLivingPlayerOrRandomSubset`。人数不足阈值时全体处理、达到阈值时随机抽取且允许重复命中的旧选择语义保持不变。`AbstractPeriodicSummonBossAI2`、Tahabata、熔岩与热风守卫、Orissan、Balaurea 首领、龙主避难所、Omega 和 Ragnarok 都切换到共享助手；`InvincibleShabokanAI2` 与 `TraitorKumbandaAI2` 删除了恒真的 `canThink` 字段。`SharedPlayerSpawnHelpersTest` 锁定方法签名与调用点。

`4f912f5` 删除 12 个 Evergale 传送节点的重复接近检测、节点切换、公告与传送代码，改为 `AbstractEvergaleTeleportAI2` 与 `EvergaleTeleportSites` 数据表。节点切换统一移除对方阵营节点与标记物，再按激活阵营刷新目标节点，固定坐标、entity ID、朝向、公告文本和天族/魔族目的地均保持原值。为保留中立节点原先普通 NPC 的对话框行为，`ActionItemNpcAI2` 新增 `usesActionItemDialog()`，`DialogService` 只在返回 `true` 时按交互道具处理。`EvergaleTeleportAiTest` 覆盖 12 个注册名、状态、四处配置、目的地与交互方式。

`3959e96` 将忘却之裂缝四个房间中 66–75 级共 40 份重复方法替换为 `AbstractTransformRoomAI2`。每间房保留 8 个清理 NPC、立即刷新的控制器、2 秒延迟刷新的四只暗影单位（前三间共 4 个连续模板 ID，步骤为 41）或第四间的单只暗影首领（`244490 + 41 × (level − 66)`）。`TransformRoom01AI2..TransformRoom04AI2` 只提供配置表；`TransformRoomAiTest` 覆盖全部 10 个等级，原有控制器与首领刷新顺序的测试同步更新。

`68037a5` 提取 `AbstractProximityTriggerAI2` 与 `AbstractProximitySpawnAI2`。它统一存活玩家、固定距离、公告时机、删除自身和替换 NPC 的流程，覆盖 cradles 四个绑定点、fissure 四块传送石/绑定点、trials 五个 Kisk 点、archives 随机四选一传送器和观察室通道，并迁入 Dayshade/Unstable Dayshade、Blood Wing、Celestial Observation Chamber Passage 与 Panesterra District Group Teleport。触发距离保持原值：默认 10 米、Kisk 15 米、Dayshade 30 米、Blood Wing 15 米、District 5 米、观察室通道 15 米。Archives 保留 `AtomicBoolean` 单次触发和四种传送器随机选择；`AbstractDayshadeAI2` 合并两种形态的双首领刷新与公告。`ProximityTriggerAiTest`、`DayshadeAiTest` 与 `AI2EngineRegistrationValidationTest` 锁定注册、配置和继承关系。仍保留的 3 个带额外阵营、任务或队伍条件的 `checkDistance` 实现未强行并入通用基类。

`8915d6f` 把基诺维坎四辆装甲运输与泰特兰四辆轻甲运输统一到 `AbstractRewardTransportAI2`。每辆载具保留原路线 `walkerId`、NPC 模板 ID、首次受击公告、摧毁公告、17774 级技能、100 米启动距离和 `canThink` 随启动状态关闭的语义。`RewardTransportAiTest` 覆盖八辆载具的全部配置。

`948a3e2` 把 10 个阈值变身 AI 的阈值路径、死亡兜底和一次性生成收敛到 `AbstractThresholdTransformAI2`。各子类保留原目标 NPC 与阈值：Betrayer Icaronix 75%、Crazy Scar 75%、Fountless 热风/熔岩守卫 30% 且安排原 NPC 重生、Immortal Orissan 80%、Unfaithful Ntuamu 与 Tiamaranta Eye 四类 50%。Betrayer Icaronix 通过 `afterAttack` 扩展点继续在阈值检查前向附近 NPC 传播仇恨。`ThresholdTransformDeathFallbackGateTest`、`BetrayerIcaronixAI2Test` 与 `ImmortalOrissanAI2Test` 已同步更新。

本批逐批定向测试分别通过 12、7、6、10、7、13 项。最终全量 `mvn -o -B package` 为 **4,609 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，重新生成 `target/AionEmu.jar`（61.1 MB）。IDEA 编译与改动文件 lint 无 error；剩余 warning 仍包括 `@AIName`/`@InstanceID` 反射注册的“类从未使用”假阳性以及未纳入本批的既有弱重复，重复诊断没有清零。

### 2026-12-16 AI 共享流程、命名与全量验收

这一轮从 `9f6079cff` 继续到 `93e4592`，共 13 个提交，138 个 Java 路径变更（+3,953 / −4,238），其中 102 个现存文件、36 个被删除或重命名的旧路径。改动分为共享基类、共享助手和类名整理三类，所有 `@AIName` 注册值均保持原样。

| 提交组 | 已落地内容 |
|---|---|
| `b126d8f`、`7cc8793` | 阶段首领生命周期、5 个毒系首领、2 个提尔洪召唤者、4 个独立首领、4 个深渊降临设施和 3 个纪念碑 |
| `ba71d5a`、`6915331` | 两阵营 12 个战舰入侵 AI、守卫将军、3 个解封世界首领、攻城宝箱与掉落表 |
| `1551f9f`、`59fd306`、`93e4592` | `NpcAI2` 的随机方向刷新和两个静默击杀重载、`GeneralNpcAI2` 的出生技能施放助手，覆盖 14 个调用方 |
| `6adea48`、`7c2d00c`、`e50aeb9` | 永恒档案向导、普通与隐藏复活石、两阵营试炼祭司 |
| `c599450`、`baeee3e`、`e5e2630` | 四个奥菲丹桥后援合并为单类多别名、灵魂堡垒调查官与征服供奉首领 |

共享流程保留了每个地图或模式的历史差异。例如阶段首领的阈值与技能延迟、深渊降临的八档积分与纪念碑编号、战舰指挥官的坐标与四段喊话、解封宝箱和守卫将军的延迟、祭司召唤 NPC 表、奥菲丹桥四个传送目的地和宝箱装备掉落概率都按原值保留。`NpcAI2.spawnAtRandomDirection` 维持原随机方向公式，`killNpcs` 对空列表和空元素执行空操作。

命名整理去掉了多个 AI 实现类名中的下划线，并把 `PriestAsmodiansPreceptorAI2` 统一为 `PriestAsmodianPreceptorAI2`。四个奥菲丹桥后援原本行为完全相同，现已由一个 `EngulfedOphidanRearguardAI2` 声明四个 `@AIName` 值。所有旧注册字符串仍由 `AI2EngineRegistrationValidationTest` 与新增测试覆盖。

新增 13 个测试类、38 项用例，覆盖继承关系、注册值、配置表、阈值、技能、召唤物、坐标、公告延迟、宝箱掉落、静默击杀的空集合行为和执行顺序。逐批定向测试共 13 组，均为 0 失败、0 错误、0 跳过。最终全量 `mvn -o -B package` 为 **4,647 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，`target/AionEmu.jar` 为 61.1 MB，`git diff --check` 通过。

IDEA MCP 对今日全部现存改动 Java 文件执行 error 级复查，结果为 0，完整项目构建通过。残余 warning 仍包含现有长行、历史未使用参数和弱重复标记，重复诊断没有全仓清零。本轮 Java 编辑全部通过 `apply_patch`，更早 Dredgion 等批次使用 Python 的直接改写违规披露继续有效。共享 `killNpcs` 对 `null` 集合与元素的空操作归一也已记录。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第二批：纪念碑、防御炮塔与逃亡者共享流程

本批从 `a5074e56b` 继续到 `291a0cb`，共 3 个提交、26 个 Java 路径变更（+1,198 / −1,375），其中 3 个为新增测试类。三个家族都按“子类只保留配置、共享行为由抽象基类持有”的方式收敛，原 `@AIName` 注册值保持不变。

| 提交 | 内容 |
|---|---|
| `8c1649c` | 术古皇陵三座纪念碑共用 `AbstractShugoImperialTombAdmirerAI2`，配置化 3 套开场守军与 16 条波次 |
| `2ff19a4` | 红鬃防御战四座防御炮塔共用 `AbstractDredgionDefenseTowerAI2`，配置化炮塔、冷却剂与目标 |
| `291a0cb` | 奥菲丹桥三名逃亡者共用 `AbstractOphidanBridgeFugitiveAI2`，统一追逐链、分岔与倒计时 |

术古皇陵基类统一对话校验、变身检查、开战只触发一次、波次交给副本调度、守军刷新和行走广播。皇帝纪念碑保留 6 波、皇太子纪念碑保留 7 波且开战前删除 `831095`、女皇纪念碑保留 3 个混合模板波次。三个实现类去掉类名下划线，公共循环删除始终为 `false` 的 `despawn` 参数。

红鬃防御战基类统一冷却剂扣除、4 秒后开始的 10 秒周期攻击、300 秒过热、受击/过热/摧毁广播和死亡任务清理。圣所两座炮塔使用 `185000284` 冷却剂，伏魔殿两座使用 `185000285`；两座一号炮塔攻击 `220966`，两座二号炮塔攻击 `220967`。四个实现类改为驼峰命名，只保留各自 NPC、物品和目标 ID。

奥菲丹桥基类以 `FugitiveProfile` 保存六段 NPC 链和四条阶段消息，并共享 15 米触发、随机二选一路线、6 秒后离开、0/240/420 秒脱逃喊话及 480 秒删除。阿萨钦、希拉基基与 `FugitiveMazikinAI2` 的历史消息差异逐项保留，三条线路在第二条分岔后的 `As_Point_02` 兼容行为也原样保留。

三个新增测试类 `ShugoImperialTombAdmirerAiTest`、`DredgionDefenseTowerAiTest` 与 `OphidanBridgeFugitiveAiTest` 共新增 10 项用例，锁定注册名、继承关系、配置表、固定坐标、消息 ID、时间常量与兼容行为。逐批定向测试三次分别为 17、8、9 项，全部通过；最终全量 `mvn -o -B package` 为 **4,657 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`。本次 surefire 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 64,032,531 字节，`git diff --check` 通过。

IDEA MCP 对三个家族的全部 16 个现存生产/测试文件执行最终告警复检，结果为 0 条；此前逐批复检和完整构建也已通过。此结果仅覆盖本轮文件，历史弱重复、反射注册假阳性和其他目录的诊断仍未被宣称清零。本轮 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次曾用 Python 直接改写 Java 的披露继续有效；共享 `killNpcs` 将 `null` 集合和元素按空操作处理仍是有意的销毁期安全归一。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第三批：灵魂堡垒队长与永恒神域法师

本批从 `684efbd` 继续到 `1d21842`，共 2 个提交、10 个 Java 路径变更（+392 / −356）。两组实现都先确认行为完全相同，再把差异限制在注册名或 NPC ID 配置中。

| 提交 | 内容 |
|---|---|
| `fe7158b` | 灵魂堡垒两位队长共用 `AbstractDetachmentCaptainAI2`，去掉类名中的下划线 |
| `1d21842` | 永恒神域两阵营精英战斗法师合并为 `EliteCombatMageAI2`，两个原注册名保留为多别名 |

灵魂堡垒基类保留 66 级对话门槛、`1011/10000/0` 对话窗口值、50 米无敌刷新、5% 初始生命、1 秒和 30 秒增援波次，以及同一条冲锋路线和三只坐标。两位队长分别把 `806702` 与 `806703` 作为受保护目标。已删除从未读取的 `isInstanceDestroyed`、恒为 `false` 的 `despawn` 参数和恒定坐标参数。

永恒神域合并类保留非守护者使用 `27`、守护者使用 `1011` 的对话差异，以及八个 NPC ID 到四道防线消息的映射。公告仍先发送对应 `MSG_01..04`，再在 5 秒后发送 `MSG_34`，并保持先删除所有者再关闭窗口的顺序。两个原类名中的下划线已经去掉，原 `@AIName` 字符串仍由注册校验覆盖。

新增 `DetachmentCaptainAiTest` 和 `EliteCombatMageAiTest`，各 3 项，共 6 项。两次定向运行（含注册校验）均为 9 项通过，0 失败、0 错误、0 跳过。最终全量 `mvn -o -B package` 为 **4,663 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 2 分 49 秒；1,165 份本次 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 64,030,913 字节。IDEA MCP 最终复检本批全部 6 个现存 Java 文件为 0 条告警，`git diff --check` 通过。

本轮及后续修复的 Java 编辑均使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对反射注册类的“从未使用”假阳性以及全仓既有弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第四批：内部通道、Transidium 防御物、IDF6 与 IDF5

本批从 `1dccbf3` 继续到 `627a668`，共 4 个提交、17 个 Java 路径变更（+564 / −837）。四组实现都通过多别名或配置表消除重复，注册字符串保持原样。

| 提交 | 内容 |
|---|---|
| `0186690` | 龙主避难所内外内部通道合并为 `InternalPassageAI2`，八个 NPC 使用一张传送表 |
| `602bbdd` | Transidium Annex 四座护盾与四座机库控制器合并为 `TransidiumAnnexDefenseAI2` |
| `61d8053` | 龙识者巢穴三座神器强化装置合并为 `DragonArtifactBoostAI2`，配置化三套冲刺数据 |
| `627a668` | 铁壁战场两位战地族长合并为 `IronWallWarfrontChiefAI2`，配置化二十条军官受击公告 |

内部通道只在 `300520000` 和 `300630000` 世界内传送，目标世界仍取玩家当前世界，八个目的地和朝向全部保持原值；不在有效世界或 NPC 未登记时不做传送。Transidium 防御物只在首次受击时向当前副本内在线玩家广播一次，护盾使用 `PORTAL_DEST_69..72`，机库使用 `TANK_A..D`，两者继续禁止移动。

`IDF6` 三座装置继续在生命恰好为 `99/80/60/40/8` 时依次触发第 1 至第 5 阶段。每阶段仍先发送护盾公告和 `10/20/30` 秒三条喊话，再生成各自六个增援并按各自坐标冲锋。三份实现中从未读取的 `canThink`、`isAggred` 与无外部作用的 `handleBackHome` 覆写已删除，`despawn` 参数和恒定坐标参数同时收敛为配置。

`IDF5` 两位族长仍按首次受击保护广播军官位置，魔族 `233498..233507` 对应 `Da_01..Da_10`，天族 `233518..233527` 对应 `Li_01..Li_10`。二十份重复公告方法已收为一个带消息参数的在线玩家广播方法。

新增 `InternalPassageAiTest` 2 项、`TransidiumAnnexDefenseAiTest` 2 项、`DragonArtifactBoostAiTest` 2 项、`IronWallWarfrontChiefAiTest` 1 项，共 7 项。四次定向运行（均含注册校验）分别通过 8、8、8、7 项。最终全量 `mvn -o -B package` 为 **4,670 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 2 分 52 秒；1,169 份本次 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 64,027,625 字节。IDEA MCP 最终复检本批全部 8 个现存 Java 文件为 0 条告警，`git diff --check` 通过。

本批 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对反射注册类的“从未使用”假阳性和全仓既有弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第五批：自施法生命周期、对话传送与活动交互

本批从 `97da9a71f` 继续到 `16307a847`，共 10 个提交、98 个 Java 路径变更（+2,231 / −2,499），其中 7 个为新增测试类。所有 `@AIName` 注册字符串保持原样，公共基类覆盖 57 个具体实现。

| 提交 | 内容 |
|---|---|
| `1c4ccfa2c` | 6 个周期自施法 NPC 共用 `AbstractPeriodicSelfSkillAI2`，保留 `1000/1000` 与 `3000/8000` 两套周期及 Idgel Dome 的 30 秒生命周期 |
| `8e7a9a950` | 3 个 Kontesius 巡逻守卫共用 `AbstractKontesiusGamptAI2`，配置路径与删除延迟 |
| `87f96156a`、`f696270b3` | 龙主避难所两版 16 个 NPC 与 7 个副本危害 NPC 共用一次性自施法基类，保留 `JotunGruntAI2` 的延迟支援提示 |
| `2f73f9771`、`57f057ed3` | 其余 17 个一次性自施法 NPC 接入公共基类，保留重生调度、奥菲丹炸弹的计时优先顺序及 `ExplodingPearlAI2` 的否定查询回答 |
| `609fdd0fd` | Oubliette 与 Latri 共用秘密图书馆任务检查和传送流程 |
| `3c2a7873b` | 钢铁耙号两种 Anikiki 共用接近触发、巡逻、随从生成和撤退流程 |
| `72a114481` | Dapplie 与 Motlie 共用彩虹蛇节对话、随机二选一增益与效果清理流程 |
| `16307a847` | PvP 竞技场祝福与诅咒遗物共用单次奖励、使用门槛和重新刷新流程 |

`AbstractOneShotSelfSkillAI2` 以 `OneShotEffect` 保存技能 ID/等级、施法延迟、存活时间、禁止移动和死亡删除策略，并保留 `deleteAfterLifetime()` 与 `castAndScheduleLifetime()` 扩展点。因此 `ExplosiveRootAI2`、`EresukigalBombAI2`、`RvrBombAI2` 的生命周期后重生，`JotunGruntAI2` 的延迟消息，以及 `OphidanBombAI2` 的“先安排生命周期、再施法”顺序都没有被合并成新的统一语义。40 个实现类中 23 个原名带下划线的类改为驼峰式命名，所有注册值仍由注册校验覆盖。

`AbstractAnikikiAI2` 保留 215412 与 219040 两套主 NPC、行走路径、任务倒计时和随从配置，`TamerAnikikiAI2` 继续保留伤害与所有者伤害固定为 1 的覆写。`AbstractRainbowSnakeFestivalAI2` 以有序列表保存受管效果与清理顺序，Dapplie 与 Motlie 的奖励技能仍然分别落在高位和低位两组。`AbstractSecretLibraryTeleportAI2` 与 `AbstractRelicsAI2` 则消除了两处未使用参数或单分支 `switch` 外的完整重复流程。

新增 `PeriodicSelfSkillAiTest` 1 项、`KontesiusGamptAiTest` 2 项、`OneShotSelfSkillAiTest` 18 项、`SecretLibraryTeleportAiTest` 2 项、`AnikikiAiTest` 2 项、`RainbowSnakeFestivalAiTest` 2 项与 `RelicsAiTest` 2 项，共 29 项。各批定向运行均含 `AI2EngineRegistrationValidationTest`，全部通过；最终 `mvn -o -B package` 为 **4,699 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 3 分 10 秒。1,176 份本次 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 64,012,695 字节，`git diff --check` 通过。

IDEA MCP 最终对 `97da9a71f` 之后全部 70 个现存 Java 文件执行告警复检，结果为 0 条；逐批 IDEA 构建全部通过。该结果只针对本批文件，全仓历史弱重复与 `@AIName`/`@InstanceID` 反射注册假阳性仍未宣称清零。本轮 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第六批：Panesterra 传送门、交互物与克洛梅德斯对话 NPC

本批从 `0316e03` 继续到 `ea1938083`，共 5 个提交、43 个 Java 路径变更（+664 / −731），包含 5 个新增测试类。所有 `@AIName` 注册值保持不变，15 个实现类去除类名下划线，两个阿比斯降临图标合并为一个多别名实现。

| 提交 | 内容 |
|---|---|
| `20b71706a` | 四个 Panesterra 晋升走廊共用 `AbstractPanesterraPortalAI2`，保留 65 级门槛、三组拒绝消息和战功走廊静默分支 |
| `71face405` | 卡马尔战场四个单次交互物共用 `AbstractKamarBattlefieldInteractableAI2` |
| `0ae7abe88` | 奥菲丹战线两个武器测试部件共用 `AbstractMechanicalWeaponTestPartAI2`，保留 59 秒存活时间 |
| `7c6b2fab8` | 两个阿比斯降临守护图标合并为 `AbyssLandingProtectionIconAI2`，保留双别名注册和出生技能顺序 |
| `ea1938083` | 克洛梅德斯试炼三个门和两个囚徒分别共用 `AbstractKromedesDoorAI2` 与 `AbstractKromedesCaptiveAI2` |

Panesterra 基类把等级不足的反馈表示为可为空的 `SM_SYSTEM_MESSAGE`，因为 IDEA 会警告把 `Optional` 用作字段或参数；三个有提示的走廊分别返回原系统消息，`AdvanceCorridorForDistinguishedServiceAI2` 返回 `null` 保持静默。卡马尔交互物按原先顺序调用 `handleUseItemFinish` 后删除，奥菲丹部件则保留“不调用 `handleUseItemStart`、使用后删除、59 秒自动删除”的差异。克洛梅德斯门在确认 `1012` 后删除并发送 `0`，囚徒在释放 `10000` 后删除并在 `1012` 时回发 `1012`。

新增 `PanesterraPortalAiTest` 4 项、`KamarBattlefieldInteractableAiTest` 1 项、`MechanicalWeaponTestPartAiTest` 1 项、`AbyssLandingProtectionIconAiTest` 1 项与 `KromedesDialogNpcAiTest` 2 项，共 9 项。每次定向运行均含 `AI2EngineRegistrationValidationTest`，全部通过。最终 `mvn -o -B package` 为 **4,708 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 2 分 54 秒；1,181 份本次 XML 汇总一致，`target/AionEmu.jar` 为 64,010,433 字节。IDEA MCP 最终复检本批全部 26 个现存 Java 文件为 0 条告警，`git diff --check` 通过。

本轮 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 反射注册假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第七批：延迟删除 NPC 与 Panesterra 神器

本批从 `82af326` 继续到 `a25eb40`，共 2 个提交、13 个 Java 路径变更（+301 / −171），包含 2 个新增测试类。两个 `@AIName` 注册字符串保持原样。

| 提交 | 内容 |
|---|---|
| `c9c1b0d` | 五个延迟删除 NPC 共用 `AbstractDelayedDespawnAI2`，统一出生后延迟删除、存活时间、禁止移动和死亡删除配置 |
| `a25eb40` | 两个 Panesterra 神器共用 `AbstractPanesterraArtifactAI2`，类名去掉下划线并保留 `chaos_wind`、`mirage_dance` 注册值 |

`AbstractDelayedDespawnAI2` 在 `handleSpawned` 中按 `initialDelayMillis()` 决定立即还是延迟开始存活计时，存活毫秒数由 `lifetimeMillis(int)` 提供。五个实现保留原配置：`TimeAcceleratorAI2` NPC `283086` 存活 20 秒其余 10 秒并禁止移动；`TimeSlowAI2` NPC `283088` 存活 20 秒其余 10 秒并禁止移动；`IsbariyaServantsAI2` NPC `281659` 存活 20 秒其余 10 秒并保持原移动语义；`TornadoAI2` 先等待 1 秒再存活 20 秒；`LaksyakaOfferingAI2` 先等待 1 秒、存活 30 秒、禁止移动且死亡时删除。

`AbstractPanesterraArtifactAI2` 统一发送对话窗口 `1011`，在对话 `10000` 时调用 `handleUseItemStart(player)`，随后发送窗口 `0` 并返回 `true`。使用完成时向全世界在线玩家发送 `STR_Gab1_ARTIFACT_CASTING`，再对自身施放 1 级无动画技能：`ChaosWindAI2` 使用 `21747`，`MirageDanceAI2` 使用 `21746`，两者继续禁止移动。

新增 `DelayedDespawnAiTest` 5 项与 `PanesterraArtifactAiTest` 1 项。含 `AI2EngineRegistrationValidationTest` 的两次定向运行分别通过 11 项和 7 项，均为 0 失败、0 错误、0 跳过。最终全量 `mvn -o -B package` 为 **4,714 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 3 分 05 秒；1,183 份本次 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 64,009,749 字节。IDEA MCP 最终复检本批全部 11 个现存 Java 文件为 0 条告警，IDEA 构建通过，`git diff --check` 通过。

本批 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对 `@AIName`/`@InstanceID` 反射注册类的“从未使用”假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第八批：风道控制器、区域传送与解封装置数据表

本批从 `5a6ad7f` 继续到 `5765323`，共 4 个提交、25 个 Java 路径变更（+631 / −1,056），包含 4 个新增测试类。四组实现均由按 NPC ID 查找的数据表驱动，合计删除 17 个同构实现类，所有原有 `@AIName` 注册字符串保持原样。

| 提交 | 内容 |
|---|---|
| `ae6bfb1` | 红鬃防御战 10 个风道控制器合并为 `WindStreamAI2`，保存世界、坐标、风道 ID 与实体 ID 表 |
| `363f120` | 恩斯哈尔 3 个黑暗军团传送门开启者合并为 `DarkLegionPortalOpenerAI2`，保存钥匙与传送门位置表 |
| `08b576d` | 伊鲁玛与诺斯沃德 20 个天空岛裂隙传送石合并为 `SkyIslandRiftAI2`，保存 20 个传送目的地 |
| `5765323` | 伊德格尔地标两阵营 8 个解封装置 NPC 合并为 `UnsealingDeviceAI2`，保存解封生成物表 |

`WindStreamAI2` 注册十个别名 `WindStream_01_Da..WindStream_05_Li`，保留 5 秒切换延迟、初始状态 `0`、切换后状态 `1` 与 `SM_WINDSTREAM_ANNOUNCE` 广播。原实现里 `windStream != null` 检查位于已调用 `windStreamAnnounce` 之后而不可达，随统一流程删除。`DarkLegionPortalOpenerAI2` 注册 `draidog, grimreoff, negarton`，保留钥匙物品 `185000235/185000234/185000233`、对话 `10/27/10000/0`、全场公告以及传送门 `702721` 生成后 300 秒清理。`SkyIslandRiftAI2` 注册 `sky_island_rift_E, sky_island_rift_A`，保留对话 `1011/10000/0`、20 个目的地坐标与朝向以及 1 小时存活删除。`UnsealingDeviceAI2` 注册 `Unsealing_Device_Elyos, Unsealing_Device_Asmodians`，保留首次使用判定、`AI2Actions.deleteOwner` 与 `AI2Actions.handleUseItemFinish` 顺序、八组生成物和禁止移动。

新增 `WindStreamAiTest`、`DarkLegionPortalOpenerAiTest`、`SkyIslandRiftAiTest` 各 2 项与 `UnsealingDeviceAiTest` 1 项，共 7 项。含 `AI2EngineRegistrationValidationTest` 与 `AI2ProductionRegistrationContractTest` 的定向运行通过 14 项，0 失败、0 错误、0 跳过。最终全量 `mvn -o -B package` 为 **4,721 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 3 分 07 秒；1,187 份本次 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 63,989,330 字节。IDEA MCP 最终复检本批新增 8 个生产与测试文件为 0 条告警，定向构建通过，`git diff --check` 通过。

本批 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对 `@AIName`/`@InstanceID` 反射注册类的假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-17 第十五批：天界熔炉波次与 AI 共用助手

本批从 `9d064fc1c` 继续到 `3fb84bfab`，共 10 个提交、43 个 Java 路径变更（+1,176 / −688），包含 8 个新增测试类和 19 项新增用例。所有原 `@AIName` 注册字符串保持原样。

| 提交 | 内容 |
|---|---|
| `f0496af14` | 天界熔炉副本用 17 项 `WAVE_TRANSITIONS` 表替换同构死亡处理器，保留两阵营路线、灵体波次、NPC、坐标、朝向与延迟 |
| `339ea43c9` | `NpcAI2` 收拢随机方向刷新坐标计算，`SummonerAI2` 与 9 个 AI 调用方删除手写三角函数偏移 |
| `742cfbcab` | `AggressiveNpcAI2` 新增 `HealthThresholdActions`，统一血量阈值单次触发与复位 |
| `ede8eeed3` | `ResurrectAI2` 的两条复活点绑定路径共用 `requestBinding`，保留当前坐标与 NPC 坐标来源及 `10/15` 距离 |
| `ff8b2bff6` | `NpcAI2.sendMsg` 统一 14 个 AI 中的世界实例喊话私有副本 |
| `7dc5dd600` | `Warden_SuramaAI2` 改名为 `WardenSuramaAI2`，合并重复的 10% 分支并集中清理表 |
| `f044f5a3e` | `GuardPostGeneratorAI2` 用 `GENERATOR_SITES` 保存两处生成点、坐标及损坏/恢复实体 ID，并删除只写不读的集合 |
| `d2819a154` | 新增 `AbstractF6WindStreamAI2`，统一 LF6 与 DF6 的 5 秒切换、状态广播、旧实体清理与生成流程 |
| `4dc4c0204` | `Boss_WindstreamAI2` 用 `WIND_BOX_SPAWNS` 保存六个风箱坐标和实体 ID，删除只写不读的集合 |
| `3fb84bfab` | 四个单分支 AI 改为更直接的判断与目标施法流程，删除已被父类或 `instanceof` 覆盖的冗余代码 |

天界熔炉的 `WAVE_TRANSITIONS` 逐项保留原死亡处理器的 17 个转换，包括两阵营各自的路线、灵体波次、阶段 NPC、坐标、朝向和延迟。测试曾发现 `217525` 的坐标精度被误改为 `96.09093f`，已恢复原值 `96.090935f`；`EmpyreanCrucibleWaveTableTest` 4 项锁定该表，连同原 `EmpyreanCrucibleDeathTest` 共 7 项通过。

随机方向刷新在 `NpcAI2` 中新增重载、模板生成和 `RandomOffset` 记录，10 个调用方（含 `SummonerAI2`）不再各自维护 `Math.cos/Math.sin` 偏移。`HealthThresholdActions` 会复制阈值数组，并以 `AtomicBoolean` 保证每个阈值只触发一次；`TualiAI2` 保留 `65/45/25`，`Destoyer_FeldAI2` 保留 `85/65/45/25`。复活点绑定继续按来源选择玩家或 NPC 坐标，Kaldor 与 Levinshor 仍同时触发原 NPC 坐标与当前坐标两次请求。`NpcAI2.sendMsg` 统一 14 个 AI 的世界实例喊话入口。

`WardenSuramaAI2` 保留 `wardensurama` 注册名，合并重复的 10% 分支，并让死亡与回城清理共用同一张清理表。`GuardPostGeneratorAI2` 的两处生成点及损坏/恢复实体 ID 均进入 `GENERATOR_SITES`，保留出生技能顺序、300 秒恢复延迟和禁止移动。`AbstractF6WindStreamAI2` 保留 LF6 路径入侵公告在初始广播之前的顺序，以及 `@AIName` 注册值。`Boss_WindstreamAI2` 的六个风箱坐标和实体 ID 进入 `WIND_BOX_SPAWNS`，未知 NPC 仍走原死亡与重生流程。单分支处理器清理包括 `Akhal_PhantasmAI2`、`RestoredHetgolemAI2`、`Captain_MuruganAI2` 与 `Watcher_Silikor_Of_MemoryAI2` 的等价简化。

新增 `EmpyreanCrucibleWaveTableTest` 4 项、`HealthThresholdActionsTest` 3 项，以及 `ResurrectAiTest`、`NpcAiShoutHelperTest`、`WardenSuramaAiTest`、`GuardPostGeneratorAiTest`、`F6WindStreamAiTest`、`BossWindstreamAiTest` 各 2 项，共 19 项；`NpcAiRandomSpawnTest` 扩充为完整调用方与重载检查。最终全量 `mvn -o -B package` 为 **4,775 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 3 分 03 秒；本次 1,210 份 surefire XML 汇总一致，`target/AionEmu.jar` 为 63,950,561 字节，`git diff --check` 通过。IDEA MCP 最终复检本批全部 43 个 Java 文件，仅剩 `@AIName` 反射注册造成的“类从未使用”假阳性；各改动文件的 IDEA 构建均通过。

本批 Java 编辑全部使用 `apply_patch` 或 IDEA 原生编辑。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 反射注册假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-17 第十四批：竞技场共享生命周期

本批提交 `5e6ca6a89 refactor(arena): share pvp and harmony lifecycle` 与 `5fb32d906 test(guards): update arena damage call-site baseline`，6 个 Java 路径变更（+797 / −768），新增 `PvPArenaSharedFlowTest`。`AbstractPvPArenaInstance<R>` 统一五座 PvP 竞技场与三座和谐竞技场共用的开赛和生命周期流程：120,000 毫秒准备期、少于 2 人时结束比赛、全部门开启、`1401181` 公告、三轮各 180,000 毫秒的计分、第二与第三轮随机换区及 `1401491` 公告、1,000 毫秒换区延迟、入场登记、士气效果、复活、离场、技能施放和奖励结算后的清理。原两个处理器中的重复匿名调度、开门、计分遍历、复活和销毁代码已删除。

共享流程通过奖励对象创建、计分发包、换区传送、死亡扣分、伤害贡献者发奖、物品使用发奖和奖励清理等抽象方法或钩子适配差异。和谐竞技场继续使用队伍积分与 `10/2/3/6/4/5` 分组包，要求存在对应队伍才能按物品计分，并在离场前复活死亡玩家；PvP 竞技场继续使用玩家积分与通用奖励包，保留初始祝福/诅咒遗物、30,000 毫秒死亡后刷新以及完整火焰装置和遗物交互表。五座 PvP 竞技场和三座和谐竞技场的奖励公式、击杀奖励、死亡扣分和生成物均未合并。

新增 `PvPArenaSharedFlowTest` 4 项，验证继承归属、共享时间线与消息常量、两类竞技场的发包和奖励清理差异，以及 PvP 按需登记玩家奖励而和谐不登记的原有区别。`HarmonyArenaSettlementTest` 调整为其继承字段的反射位置后仍覆盖三座和谐竞技场。定向 `PvPArenaSharedFlowTest,HarmonyArenaSettlementTest,PvPArenaRewardFormulaTest,HarmonyTrainingGroundRingTest,SMInstanceScoreMapTest` 通过 69 项，0 失败、0 错误、0 跳过；IDEA MCP 构建本批 6 个 Java 文件通过，最终 lint 为 0 条告警。

首次全量打包暴露 `GetMostPlayerDamageNullGateTest` 的调用点下限仍为 38，而两个重复死亡处理合并后实际为 37。核实剩余调用点均有空值保护后，同步门禁说明和下限并单独提交；第二次 `mvn -o -B package` 为 **4,756 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 3 分 02 秒，`target/AionEmu.jar` 为 63,945,757 字节，`git diff --check` 通过。

本批 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一继续保留。IDEA 对 `@InstanceID` 反射注册类的假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-17 第十三批：阵营战场共享生命周期

本批提交 `32693b89e refactor(battlefield): share faction battle lifecycle`，12 个 Java 路径变更（+715 / −1,352），包含 1 个新增测试类。`FactionBattlefieldInstance` 现在统一 7 个阵营战场处理器的副本创建、奖励对象初始化、门映射保存、定时任务登记与取消、入场登记、登录、退出、离场消息与士气清理、结算发奖、结束状态包以及销毁清理。卡玛尔、永风峡谷、铁壁前线、淹没的奥菲丹桥、奥菲丹战径、伊吉尔穹顶和伊吉尔穹顶地标分别只保留地图奖励、初始门表、刷新任务、奖励发放和必要的差异钩子。

共享流程通过 `createInstanceReward()`、`initialDoorIds()`、`startInstanceTask()`、`awardPlayer(Player)` 与明确的创建前后、离场清理和销毁收尾钩子扩展。卡玛尔 `801903` 与永风峡谷封闭门的随机生成继续在任务启动后执行；铁壁仍在启动任务前设置活动实例；伊吉尔穹顶继续先发送种族电影再发送入场计分；各地图的 `removeItems`、Kamar `removeEffects`、Ophidan Warpath 的 NPC 计分支持，以及淹没的奥菲丹桥和奥菲丹战径各自不同的奖励物品 `188052681` / `188055394` 均保持原样。`BattlefieldReward` 增加抽象 `regPlayerReward(Player)` 声明，6 个现有奖励子类的实现已直接满足该契约。

奥菲丹战径原有 18 段交替刷新封印遗物的匿名任务合并为一张循环调度表，保持从 `150,000` 毫秒开始、每 `60,000` 毫秒一次、天族与魔族交替，并在 `1,200,000` 毫秒结算。新常量 `RELIC_WAVE_COUNT=18`、`RELIC_WAVE_START_DELAY_MS=150000`、`RELIC_WAVE_INTERVAL_MS=60000` 与 `BATTLE_DEADLINE_MS=1200000` 保留原先 18 个时间点和两条系统消息 `1403561` / `1403560`。原先未登记的即时任务保持原有登记边界，只有原来纳入地图任务列表的调度改由基类统一取消。

新增 `FactionBattlefieldSharedLifecycleTest` 3 项，验证共享创建、入场、登录、离场、结算、销毁与任务取消顺序，检查 7 个处理器都调用同一生命周期且门表保持 `4/5/8/10/11/144`、`352/507`、`2/17/26/35`、`176/177`、`176/177`、`1/99`、`180/181`，并锁定奥菲丹战径 18 段刷新表结构。定向运行 `FactionBattlefieldSharedLifecycleTest,FactionBattlefieldInstanceTest,FactionScoreInstanceTest,SMInstanceScoreMapTest,ModelCollectionImplementationTest,SharedDeleteNpcTest` 通过 95 项，0 失败、0 错误、0 跳过。最终全量 `mvn -o -B package` 为 **4,752 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 4 分 12 秒；`target/AionEmu.jar` 为 63,962,539 字节，`git diff --check` 通过。

IDEA MCP 构建 12 个相关生产与测试文件通过，最终复检仅剩 `BattlefieldReward` 历史弃用访问器和测试中验证它们的弃用提示，0 个 error。全仓历史弱重复与 `@InstanceID` 反射注册假阳性仍未宣称清零。本批 Java 编辑全部使用 `apply_patch`；更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-17 第十二批：欧比斯碎片共享基类

本批提交 `4a70f712d refactor(instance): share abyssal splinter flow`，4 个 Java 路径变更（+520 / −426）。新增 `AbstractAbyssalSplinterInstance`，将欧比斯碎片 `300220000` 与不稳定欧比斯碎片 `300600000` 的共同流程收进基类，两个具体处理器只保留 `@InstanceID` 和配置表。

基类统一副本创建时的门映射保存、入场时对副本内玩家施加技能 `19283`（等级 `1`、时长档 `9`）、恩奥斯看守者死亡后的 `185000104` 掉落、全部怪物死亡分发、奖励箱与 `730317` 出口生成、巨大奥德碎片 `700955` 的延迟刷新与三次 `1400689/1400690/1400691` 公告、五个发光水虫移除 `19291` 效果、登出与离场时移除 `185000104` 和 `19283`，以及销毁时清空门表。基类同时集中九组共用的宝箱坐标表和一个出口坐标表。

两个地图子类通过 `SplinterProfile` 提供全部怪物与宝箱模板 ID。普通版保留创世宝箱优先于帕祖祖专属箱的顺序，并在提示后以 `Rnd.chance(12)` 生成实体 `67` 的额外宝箱 `700861`；不稳定版保留专属宝箱 `701575` 先于三个创世宝箱 `701576` 的顺序，且不生成额外宝箱。两版原有的 `216945/219548` 恩奥斯看守者、`216948/216949/219551/219552` 双 Boss、`216950/219553` 卡鲁瓦、`216951/219554` 帕祖祖、`216952/219555` 亚梅内斯盲目、`216960/219563` 亚梅内斯痛焰和 `281909/219570` 发光水虫 ID 均逐项保留。

新增 `AbyssalSplinterSharedBaseTest` 3 项，锁定两版 `@InstanceID`、配置记录、共享方法归属，以及全部 17 个宝箱与出口坐标、两版朝向、四扇门 `15/16/18/69` 和三条巨大碎片公告。指向 `AbyssalSplinterSharedBaseTest,ModelCollectionImplementationTest` 的定向运行通过 21 项，0 失败、0 错误、0 跳过。IDEA MCP 复检 4 个生产与测试文件为 0 条告警，IDEA 构建通过。最终全量 `mvn -o -B package` 为 **4,749 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 4 分 23 秒；按本次运行时间筛选的 1,200 份 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 63,989,941 字节，`git diff --check` 通过。

本批 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对反射注册类的假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第十一批：背景战场奖励表

本批提交 `5ef0f621d refactor(battleground): share reward tables`，6 个 Java 路径变更（+279 / −302），包含 1 个新增测试类。`DeathmatchBg`、`SoloSurvivorBg`、`TwoTeamBg` 与 `TwoTeamSmallBg` 的奖励分档统一到包内 `BattlegroundReward`，由 `grantWinner`、带 `smallMatch` 标记的 `grantDraw` 和带 `teamMatch` 标记的 `grantLoser` 选择奖励表；逐档对照原代码，发放物品 ID、数量、顺序、AP 与 GP 保持原样。

共享表用常量名标明物品与等级边界。五张奖励表覆盖 10–50、51–65 与 66–83 三个等级段。小型双队低等级平局保留 2 点 GP，普通平局保留 3 点；双队 51–65 失败保留 7 点 GP，单人失败保留 5 点；双队 66–83 失败仍额外发放血之印记 `186000236` 与血之徽章 `186000414` 各 2 个。四个战场已删除按等级段和结算结果重复的物品、AP 与 GP 分支。`SoloSurvivorBg.isInBg(Player)` 因属于既有公开 API 而保留。

新增 `BattlegroundRewardTest` 4 项，锁定五张表的全部等级边界、物品顺序、AP 与 GP，并检查四个战场均调用共享表、没有直接奖励分档和物品服务调用。IDEA MCP 复检 5 个生产文件后，`SoloSurvivorBg.isInBg(Player)` 仍报告仓库内无引用，其余为 0 条告警；IDEA 构建通过。定向 `BattlegroundRewardTest,BattlegroundCollectionsTest` 运行 5 项，0 失败、0 错误、0 跳过。最终全量 `mvn -o -B package` 为 **4,746 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 3 分 03 秒；按本次运行时间筛选的 1,199 份 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 63,983,009 字节，`git diff --check` 通过。

本批 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对反射注册类的假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第十批：周期技能调度、英灵祭坛、风道与探索旗帜

本批从 `882c06a` 继续到 `2e157b9`，共 5 个提交、23 个 Java 路径变更（+796 / −770），包含 5 个新增测试类与 9 个新增用例。所有原 `@AIName` 注册字符串保持原样。

| 提交 | 内容 |
|---|---|
| `737cca3` | 三个副本的 Venge Full Orb 共用 `PeriodicOwnerSkillSchedule`，继续分别继承 `AggressiveNpcAI2`、`AggressiveNpcAI2`、`NpcAI2` |
| `cc709bf` | 术古皇陵三座英灵祭坛合并为 `ShugoVaultSoulAI2`，以 `SoulEffect` 保存阵营、移除和施放效果 |
| `a7ce5a5` | 埃索塔拉克四座风道控制器合并为 `EsoterraceWindStreamAI2`，保存风道状态表和共享坐标 |
| `7af2c56` | 龙主避难所两版分裂造物合并为 `DivisiveCreationAI2`，保留双别名和 1 秒初始延迟、20 秒存活时间 |
| `2e157b9` | RvR 两阵营探索区域旗帜合并为 `ExplorationAreaFlagAI2`，保存 24 面旗帜、12 座防御据点生成物和公告节奏 |

`PeriodicOwnerSkillSchedule` 把立即开始、每 2 秒施放 `21178`、1 秒后删除持有者的重复调度收为一处，并通过空值保护取消任务；三个副本类仍保留各自的父类语义。`ShugoVaultSoulAI2` 注册 `templarerk, gladiatorerk, sorcererk`，六个 NPC 的 ELYOS/ASMODIANS 适用阵营、移除效果与施加效果逐项保留，效果时长继续为 1,200,000 毫秒。`EsoterraceWindStreamAI2` 注册 `Esoterrace_WindStream_1..4`，四组生成 NPC、风道 ID 和激活状态保持不变，包括第 2、4 组激活状态为 `0`。`DivisiveCreationAI2` 注册 `divisive_creation, anguished_dragon_lord_refuge_divisive_creation`，死亡和定时都会删除自身。`ExplorationAreaFlagAI2` 注册 `battlefield_trigger_asmodians, battlefield_trigger_elyos`，两类旗帜的生成 NPC、坐标、实体 ID 与天族独有据点生成物逐项保留，四段 `STR_MSG_F6_Invasion_3rd_Bonus_01..04` 仍在 `0/300000/540000/600000` 毫秒发送。

新增 `VengeFullOrbAiTest`、`ShugoVaultSoulAiTest`、`EsoterraceWindStreamAiTest`、`ExplorationAreaFlagAiTest` 各 2 项，`DivisiveCreationAiTest` 1 项，共 9 项。含 `AI2EngineRegistrationValidationTest` 与 `AI2ProductionRegistrationContractTest` 的定向运行通过 16 项，0 失败、0 错误、0 跳过。最终全量 `mvn -o -B package` 为 **4,742 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 3 分 05 秒；1,198 份本次 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 63,980,314 字节。IDEA MCP 复检本批 13 个新增或修改的 Java 文件，除反射注册假阳性外为 0 条告警，IDEA 构建通过，`git diff --check` 通过。

本批 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对 `@AIName`/`@InstanceID` 反射注册类的假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。

### 2026-12-16 第九批：代理人战争、区域传送与 RvR 公告数据表

本批从 `c213ea2` 继续到 `9b657b5`，共 6 个提交、25 个 Java 路径变更（+816 / −906），包含 6 个新增测试类与 12 个新增用例。六组实现均由按 NPC ID 查找的数据表驱动，合计删除 12 个同构实现类，所有原有 `@AIName` 注册字符串保持原样。

| 提交 | 内容 |
|---|---|
| `a60ac4d` | 强化玛斯塔里乌斯与维勒共用 `EmpoweredAgentAI2`，保存受击/击杀公告、奥德集中器、死亡能量和阵营表 |
| `2ffd88b` | 海洛恩 `GojiraEgg` 与 `klawspawn` 共用 `HeironEggSpawnerAI2`，保存孵化目标表 |
| `413e988` | 恩斯哈尔两处石化巨人共用 `PetrifiedJotunAI2`，保存替换 NPC 表 |
| `84fc1db` | 凯希内尔学院与玛尔库坦修道院传送门共用 `AcademyToCapitalPortalAI2`，保存主城与房产目的地及任务 ID |
| `57d638d` | 伊鲁玛与诺斯沃德裂隙逃亡侦察兵共用 `RiftEscapeScoutAI2`，保存裂隙 NPC 表并更新随机出生门禁路径 |
| `9b657b5` | RvR 十二位将军与军官共用 `RvrBossAI2`，保存死亡公告映射表 |

`EmpoweredAgentAI2` 为 `235065` 与 `235064` 保存受击公告、击杀消息 `1400323/1400324`、奥德集中器 `296913/296914` 与 `296907/296908`、能量技能 `12119/12120` 及其作用阵营，保留 50% 与 10% 血量阶段、15 米范围指南与 500 点 GP、20 秒延迟公告、`stopAgentFight(1)` 和据点 `90` 的阵营占领。`HeironEggSpawnerAI2` 保留 `canThink` 为假、固定 1 点伤害、`Rnd.get(0, 100) < 10` 概率和静默死亡，并按 `700192 → 212142`、`700209 → 212120` 孵化。`PetrifiedJotunAI2` 保留 10 米范围单次触发、`AI2Actions.scheduleRespawn`、300 秒后清理以及按 `219774 → 219776`、`219775 → 219777` 替换。`AcademyToCapitalPortalAI2` 保留 10 级门槛、对话 `1011/10000/10001`、任务 `10521/20521` 与四组传送目标。`RiftEscapeScoutAI2` 保留 10 秒删除自身、2.5 秒生成裂隙、12.5 秒清理裂隙、5 秒与 8 秒呼喊 `1501533/1501532`，表中 `806236 → 701132`、`806237 → 701131`。`RvrBossAI2` 保留 3,540,000 毫秒存活计时、15 米范围指南，以及 12 个 NPC 到 `STR_MSG_RVR_*_BOSS_KILL/HEAL_NOTICE_*` 的完整映射。

新增 `EmpoweredAgentAiTest`、`HeironEggSpawnerAiTest`、`PetrifiedJotunAiTest`、`AcademyToCapitalPortalAiTest`、`RiftEscapeScoutAiTest`、`RvrBossAiTest` 各 2 项，共 12 项。含 `NpcAiRandomSpawnTest`、`AI2EngineRegistrationValidationTest` 与 `AI2ProductionRegistrationContractTest` 的定向运行通过 21 项，0 失败、0 错误、0 跳过。最终全量 `mvn -o -B package` 为 **4,733 项测试、0 失败、0 错误、9 跳过**，`BUILD SUCCESS`，用时 3 分 03 秒；1,193 份本次 surefire XML 汇总与 Maven 输出一致，`target/AionEmu.jar` 为 63,984,531 字节。IDEA MCP 复检本批 13 个新增或修改的 Java 文件，修复 1 个 `SameParameterValue` 后为 0 条告警，IDEA 构建通过，`git diff --check` 通过。

本批 Java 编辑全部使用 `apply_patch`。更早 Dredgion 等批次用 Python 直接改写 Java 的违规披露继续有效，共享 `killNpcs` 对 `null` 集合与元素的空操作归一也继续保留。IDEA 对 `@AIName`/`@InstanceID` 反射注册类的假阳性和全仓历史弱重复仍未宣称清零。未启动、停止或重启服务端，未创建 worktree。
