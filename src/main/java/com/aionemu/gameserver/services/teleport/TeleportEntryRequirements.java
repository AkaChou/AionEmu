package com.aionemu.gameserver.services.teleport;

import java.util.Set;

import com.aionemu.gameserver.dataholders.DataManager;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.templates.portal.InstanceExit;
import com.aionemu.gameserver.questEngine.model.QuestState;
import com.aionemu.gameserver.questEngine.model.QuestStatus;

/**
 * 传送入口资格策略：欧比斯、巴劳雷亚、哥尔哈、锡兰泰拉回廊与高阶守护者大陆的准入判定。
 * Teleport entry policy: admission rules for the Abyss, Balaurea, Kahrun, Silentera Corridor and ArchDaeva continents.
 * <p>从 {@link TeleportService2} 拆出的纯判定逻辑；不持有服务状态，任务/世界常量集中在本类，
 * 传送流程与数据包仍由 {@link TeleportService2} 负责。</p>
 * <p>Pure admission logic split out of {@link TeleportService2}; it holds no service state, keeps the
 * quest/world constants together, and leaves the travel flow and packets to {@link TeleportService2}.</p>
 */
public final class TeleportEntryRequirements {

	private TeleportEntryRequirements() {
	}

	private static final int ABYSS_ENTRY_WORLD_ID = 400010000;
	// 入场资格取决于系列任务终点：天族 1920->1921->1922->1044，魔族 2945->2946->2947->2042。
	// Entry qualification is the terminal quest of each chain: 1920->1921->1922->1044 and 2945->2946->2947->2042.
	private static final int ELYOS_ABYSS_ENTRY_QUEST_ID = 1044;
	private static final int ASMODIAN_ABYSS_ENTRY_QUEST_ID = 2042;
	private static final int ELYOS_INGGISON_WORLD_ID = 210050000;
	private static final int ELYOS_INGGISON_MASTER_WORLD_ID = 210130000;
	private static final int ASMODIAN_GELKMAROS_WORLD_ID = 220070000;
	private static final int ASMODIAN_GELKMAROS_MASTER_WORLD_ID = 220140000;
	private static final int ELYOS_BALAUREA_ENTRY_QUEST_ID = 10031;
	private static final int ASMODIAN_BALAUREA_ENTRY_QUEST_ID = 20031;
	private static final int ELYOS_BALAUREA_ENTRY_QUEST_STEP = 3;
	private static final int ASMODIAN_BALAUREA_ENTRY_QUEST_STEP = 3;
	private static final int KAHRUN_WORLD_ID = 600100000;
	// 任务推进到传送到哥尔哈的步骤后即永久开放常规交通。
	// Reaching the quest step that teleports the player to Kahrun permanently unlocks regular travel there.
	private static final int ELYOS_KAHRUN_ENTRY_QUEST_ID = 10100;
	private static final int ASMODIAN_KAHRUN_ENTRY_QUEST_ID = 20100;
	private static final int KAHRUN_ENTRY_QUEST_STEP = 1;
	/**
	 * 锡兰泰拉峡谷（回廊）世界。 / Silentera Canyon (the corridor) world.
	 */
	private static final int SILENTERA_CANYON_WORLD_ID = 600010000;
	// 回廊入口的硬门禁：须完成本族「回廊进军准备」使命（10035/20035）后开放。
	// Hard gate for the corridor entry: the racial "corridor advance preparation" mission (10035/20035) must be complete.
	private static final int ELYOS_SILENTERA_ENTRY_QUEST_ID = 10035;
	private static final int ASMODIAN_SILENTERA_ENTRY_QUEST_ID = 20035;
	static final int ELYOS_ILUMA_WORLD_ID = 210100000;
	static final int ASMODIAN_NORSVOLD_WORLD_ID = 220110000;
	// 任务推进到传送到伊鲁玛/诺斯珀德的步骤后即开放本阵营新大陆交通。
	// Reaching the teleport step of the level-65 ArchDaeva mission unlocks the racial continent.
	private static final int ELYOS_ARCHDAEVA_ENTRY_QUEST_ID = 10520;
	private static final int ASMODIAN_ARCHDAEVA_ENTRY_QUEST_ID = 20520;
	private static final int ARCHDAEVA_ENTRY_QUEST_STEP = 4;
	/**
	 * 配置出口不在欧比斯、但副本内部传送 NPC 直达欧比斯的世界 ID。
	 * Instance worlds whose configured exit points elsewhere while an in-instance portal NPC leads into the Abyss.
	 */
	private static final Set<Integer> ABYSS_PORTAL_INSTANCE_WORLD_IDS = Set.of(300040000);

	static boolean meetsQuestRequirement(QuestState questState, int requiredQuestStep) {
		if (questState == null) {
			return false;
		}
		if (questState.getStatus() == QuestStatus.COMPLETE) {
			return true;
		}
		return requiredQuestStep > 0
			&& (questState.getStatus() == QuestStatus.START || questState.getStatus() == QuestStatus.REWARD)
			&& questState.getQuestVarById(0) >= requiredQuestStep;
	}

	/**
	 * 判断目标世界是否为欧比斯入口世界。
	 * Returns whether the target world is the Abyss entry world.
	 *
	 * @param worldId 世界 ID / World id
	 * @return 是否为欧比斯 / whether it is the Abyss
	 */
	public static boolean isAbyssEntryWorld(int worldId) {
		return worldId == ABYSS_ENTRY_WORLD_ID;
	}

	/**
	 * 检查玩家是否已完成本阵营的欧比斯入场任务。
	 * Checks whether the player completed the racial Abyss entry quest.
	 *
	 * @param player 玩家 / Player
	 * @return 是否允许进入欧比斯 / whether Abyss entry is allowed
	 */
	public static boolean meetsAbyssEntryRequirement(Player player) {
		int questId = getAbyssEntryQuestId(player.getRace());
		return questId != 0 && meetsQuestRequirement(player.getQuestStateList().getQuestState(questId), 0);
	}

	static boolean meetsAbyssEntryRequirement(Race race, QuestState questState) {
		int questId = getAbyssEntryQuestId(race);
		return questId != 0 && questState != null && questState.getQuestId() == questId
			&& meetsQuestRequirement(questState, 0);
	}

	static int getAbyssEntryQuestId(Race race) {
		return switch (race) {
			case ELYOS -> ELYOS_ABYSS_ENTRY_QUEST_ID;
			case ASMODIANS -> ASMODIAN_ABYSS_ENTRY_QUEST_ID;
			default -> 0;
		};
	}

	public static boolean isInggisonEntryWorld(int worldId) {
		return worldId == ELYOS_INGGISON_WORLD_ID || worldId == ELYOS_INGGISON_MASTER_WORLD_ID;
	}

	public static boolean isGelkmarosEntryWorld(int worldId) {
		return worldId == ASMODIAN_GELKMAROS_WORLD_ID || worldId == ASMODIAN_GELKMAROS_MASTER_WORLD_ID;
	}

	public static boolean isBalaureaEntryWorld(int worldId) {
		return isInggisonEntryWorld(worldId) || isGelkmarosEntryWorld(worldId);
	}

	/**
	 * 将英吉斯温镜像服世界 ID 归一为实际可玩的英吉斯温世界。
	 * Normalizes the Inggison mirror-server world id to the live Inggison world.
	 *
	 * @param worldId 目标世界 ID / Target world id
	 * @return 实际可玩世界 ID / Live world id
	 */
	static int resolveInggisonWorldId(int worldId) {
		return worldId == ELYOS_INGGISON_MASTER_WORLD_ID ? ELYOS_INGGISON_WORLD_ID : worldId;
	}

	public static boolean meetsBalaureaEntryRequirement(Player player, int targetWorldId) {
		if (isInggisonEntryWorld(targetWorldId)) {
			return meetsBalaureaEntryRequirement(Race.ELYOS, player.getRace(),
				player.getQuestStateList().getQuestState(ELYOS_BALAUREA_ENTRY_QUEST_ID));
		}
		if (isGelkmarosEntryWorld(targetWorldId)) {
			return meetsBalaureaEntryRequirement(Race.ASMODIANS, player.getRace(),
				player.getQuestStateList().getQuestState(ASMODIAN_BALAUREA_ENTRY_QUEST_ID));
		}
		return false;
	}

	static boolean meetsBalaureaEntryRequirement(Race targetRace, Race playerRace, QuestState questState) {
		if (playerRace != targetRace) {
			return false;
		}
		int questId = getBalaureaEntryQuestId(targetRace);
		int requiredStep = getBalaureaEntryQuestStep(targetRace);
		return questId != 0 && questState != null && questState.getQuestId() == questId
			&& meetsQuestRequirement(questState, requiredStep);
	}

	static int getBalaureaEntryQuestId(Race race) {
		return switch (race) {
			case ELYOS -> ELYOS_BALAUREA_ENTRY_QUEST_ID;
			case ASMODIANS -> ASMODIAN_BALAUREA_ENTRY_QUEST_ID;
			default -> 0;
		};
	}

	static int getBalaureaEntryQuestStep(Race race) {
		return switch (race) {
			case ELYOS -> ELYOS_BALAUREA_ENTRY_QUEST_STEP;
			case ASMODIANS -> ASMODIAN_BALAUREA_ENTRY_QUEST_STEP;
			default -> 0;
		};
	}

	/**
	 * 判断目标世界是否为哥尔哈。
	 * Returns whether the target world is Kahrun.
	 *
	 * @param worldId 世界 ID / World id
	 * @return 是否为哥尔哈 / whether it is Kahrun
	 */
	public static boolean isKahrunEntryWorld(int worldId) {
		return worldId == KAHRUN_WORLD_ID;
	}

	/**
	 * 检查玩家是否已通过本阵营 65 级使命抵达哥尔哈。
	 * Checks whether the player has reached Kahrun through the racial level-65 mission.
	 *
	 * @param player 玩家 / Player
	 * @return 是否允许前往哥尔哈 / whether Kahrun travel is allowed
	 */
	public static boolean meetsKahrunEntryRequirement(Player player) {
		int questId = getKahrunEntryQuestId(player.getRace());
		return questId != 0 && meetsQuestRequirement(player.getQuestStateList().getQuestState(questId),
			KAHRUN_ENTRY_QUEST_STEP);
	}

	static boolean meetsKahrunEntryRequirement(Race race, QuestState questState) {
		int questId = getKahrunEntryQuestId(race);
		return questId != 0 && questState != null && questState.getQuestId() == questId
			&& meetsQuestRequirement(questState, KAHRUN_ENTRY_QUEST_STEP);
	}

	static int getKahrunEntryQuestId(Race race) {
		return switch (race) {
			case ELYOS -> ELYOS_KAHRUN_ENTRY_QUEST_ID;
			case ASMODIANS -> ASMODIAN_KAHRUN_ENTRY_QUEST_ID;
			default -> 0;
		};
	}

	/**
	 * 判断目标世界是否为锡兰泰拉峡谷（回廊）。
	 * Returns whether the target world is Silentera Canyon (the corridor).
	 *
	 * @param worldId 世界 ID / World id
	 * @return 是否为回廊 / whether it is the corridor
	 */
	public static boolean isSilenteraCorridorEntryWorld(int worldId) {
		return worldId == SILENTERA_CANYON_WORLD_ID;
	}

	/**
	 * 回廊入口门禁：须完成本族「回廊进军准备」使命（天族 10035 / 魔族 20035）。
	 * The corridor entry requirement: the racial "corridor advance preparation" mission must be complete.
	 *
	 * @param player 玩家 / Player
	 * @return 是否允许进入回廊 / whether corridor entry is allowed
	 */
	public static boolean meetsSilenteraCorridorEntryRequirement(Player player) {
		int questId = getSilenteraCorridorEntryQuestId(player.getRace());
		return questId != 0 && meetsQuestRequirement(player.getQuestStateList().getQuestState(questId), 0);
	}

	static boolean meetsSilenteraCorridorEntryRequirement(Race race, QuestState questState) {
		int questId = getSilenteraCorridorEntryQuestId(race);
		return questId != 0 && questState != null && questState.getQuestId() == questId
			&& meetsQuestRequirement(questState, 0);
	}

	static int getSilenteraCorridorEntryQuestId(Race race) {
		return switch (race) {
			case ELYOS -> ELYOS_SILENTERA_ENTRY_QUEST_ID;
			case ASMODIANS -> ASMODIAN_SILENTERA_ENTRY_QUEST_ID;
			default -> 0;
		};
	}

	/**
	 * 判断目标世界是否为本阵营高阶守护者新大陆（伊鲁玛/诺斯珀德）。
	 * Returns whether the target world is a racial ArchDaeva continent (Iluma/Norsvold).
	 *
	 * @param worldId 目标世界 ID / Target world id
	 * @return 是否为高阶守护者新大陆 / whether it is an ArchDaeva continent
	 */
	public static boolean isArchDaevaEntryWorld(int worldId) {
		return worldId == ELYOS_ILUMA_WORLD_ID || worldId == ASMODIAN_NORSVOLD_WORLD_ID;
	}

	/**
	 * 检查玩家能否进入目标高阶守护者新大陆。
	 * 本阵营世界必须由该阵营 10520/20520 的传送步骤解锁；敌对阵营沿用裂隙等既有规则。
	 * Checks whether the player may enter the target ArchDaeva continent. A race's home world requires
	 * that race's 10520/20520 teleport step; the opposite race keeps its existing rift rules.
	 *
	 * @param player        玩家 / Player
	 * @param targetWorldId 目标世界 ID / Target world id
	 * @return 是否允许进入 / whether entry is allowed
	 */
	public static boolean meetsArchDaevaEntryRequirement(Player player, int targetWorldId) {
		int questId = getArchDaevaEntryQuestId(player.getRace(), targetWorldId);
		return questId == 0 || meetsQuestRequirement(player.getQuestStateList().getQuestState(questId),
			ARCHDAEVA_ENTRY_QUEST_STEP);
	}

	static boolean meetsArchDaevaEntryRequirement(Race race, int targetWorldId, QuestState questState) {
		int questId = getArchDaevaEntryQuestId(race, targetWorldId);
		return questId == 0 || (questState != null && questState.getQuestId() == questId
			&& meetsQuestRequirement(questState, ARCHDAEVA_ENTRY_QUEST_STEP));
	}

	static int getArchDaevaEntryQuestId(Race race, int targetWorldId) {
		return switch (race) {
			case ELYOS -> targetWorldId == ELYOS_ILUMA_WORLD_ID ? ELYOS_ARCHDAEVA_ENTRY_QUEST_ID : 0;
			case ASMODIANS -> targetWorldId == ASMODIAN_NORSVOLD_WORLD_ID ? ASMODIAN_ARCHDAEVA_ENTRY_QUEST_ID : 0;
			default -> 0;
		};
	}

	/**
	 * 判断副本的配置出口是否位于欧比斯。
	 * Returns whether the instance's configured exit leads into the Abyss.
	 *
	 * @param worldId 副本世界 ID / Instance world id
	 * @param race    玩家种族 / Player race
	 * @return 是否出口通往欧比斯 / whether the exit leads into the Abyss
	 */
	public static boolean isAbyssExitInstance(int worldId, Race race) {
		if (DataManager.INSTANCE_EXIT_DATA == null) {
			return false;
		}
		InstanceExit exit = TeleportService2.getInstanceExit(worldId, race);
		return exit != null && isAbyssEntryWorld(exit.getExitWorld());
	}

	/**
	 * 判断进入该副本是否可能获得通往欧比斯的入口（配置出口或在副本内部传送门）。
	 * Returns whether entering the instance can grant a route into the Abyss, either by its exit data or an in-instance portal.
	 *
	 * @param worldId 副本世界 ID / Instance world id
	 * @param race    玩家种族 / Player race
	 * @return 是否需要欧比斯入场资格 / whether Abyss entry qualification is required
	 */
	public static boolean grantsAbyssAccess(int worldId, Race race) {
		return ABYSS_PORTAL_INSTANCE_WORLD_IDS.contains(worldId) || isAbyssExitInstance(worldId, race);
	}
}
