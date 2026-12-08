package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 龙脊深渊两版共享场景基类的结构闸门。
 * Gate for the shared scene base of both Drakenspire Depths handlers.
 * <p>两版共享破壁双生首领、遗物倒计时、封印波次、攻城护卫、终点入口、魔影之门与结束场景。
 * 两张地图只允许在实例 ID、遗物入口 NPC 与突袭小队模板上不同，刷新坐标必须完全一致。
 * Both handlers share the breakwall twins, relic countdown, seal waves, siege guards, relic entrance, wave door
 * and ending scene. Only the instance id, relic-entrance NPC and raid-wave NPCs may differ; spawn coordinates
 * must be identical.</p>
 */
class DrakenspireDepthsSharedSceneTest {
	private static final Path SHARED_SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/AbstractDrakenspireDepthsInstance.java");
	private static final Path STORY_SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/DrakenspireDepthsInstance.java");
	private static final Path QUEST_SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/DrakenspireDepthsQInstance.java");

	@Test
	void sharedSceneKeepsRelicCountdownAndEndingTiming() throws IOException {
		String source = Files.readString(SHARED_SOURCE);

		assertTrue(source.contains("private static final long RELIC_COUNTDOWN_MILLIS = 420000L;"));
		assertTrue(source.contains("private static final int RELIC_COUNTDOWN_SECONDS = 420;"));
		assertTrue(source.contains("sendMsgByRace(1402721, Race.PC_ALL, 0);"));
		assertTrue(source.contains("sendMsgByRace(1402722, Race.PC_ALL, 10000);"));
		assertTrue(source.contains("sendMsgByRace(1402726, Race.PC_ALL, 390000);"));
		assertTrue(source.contains("sendMessage(1402724, 2 * 60 * 1000);"));
		assertTrue(source.contains("sendMessage(1402725, 6 * 60 * 1000);"));
		assertTrue(source.contains("sendMessage(1402720, 7 * 60 * 1000);"));
		assertTrue(source.contains("spawn(EXIT_NPC_ID, EXIT_X, EXIT_Y, EXIT_Z, (byte) 2);"));
		assertTrue(source.contains("1403008") && source.contains("1403012"));
	}

	@Test
	void sharedSceneKeepsEntityBoundSpawns() throws IOException {
		String source = Files.readString(SHARED_SOURCE);

		assertTrue(source.contains("private static final int BREAKWALL_TWIN_EAST_ENTITY_ID = 408;"));
		assertTrue(source.contains("private static final int BREAKWALL_TWIN_WEST_ENTITY_ID = 409;"));
		assertTrue(source.contains("private static final int RELIC_ENTRANCE_ENTITY_ID = 50;"));
		assertTrue(source.contains("private static final int WAVE_DOOR_ENTITY_ID = 548;"));
		assertTrue(source.contains("private static final int RELIC_CORE_ENTITY_ID = 211;"));
		assertFalse(source.contains("setEntityId("),
			"entity-bound spawns must go through the teardown-safe helper");
	}

	@Test
	void sharedSceneKeepsWaveDoorAndSceneCoordinates() throws IOException {
		String source = Files.readString(SHARED_SOURCE);

		assertTrue(source.contains("private static final float WAVE_DOOR_X = 635.3889f;"));
		assertTrue(source.contains("private static final float WAVE_DOOR_Y = 784.05261f;"));
		assertTrue(source.contains("private static final float WAVE_DOOR_Z = 1596.7184f;"));
		assertTrue(source.contains("private static final float RELIC_ENTRANCE_X = 635.69067f;"));
		assertTrue(source.contains("private static final float RELIC_ENTRANCE_Y = 959.46039f;"));
		assertTrue(source.contains("private static final float RELIC_ENTRANCE_Z = 1615.0714f;"));
		assertTrue(source.contains("private static final float SIEGE_WEAPON_X = 635.24457f;"));
		assertTrue(source.contains("private static final float SIEGE_WEAPON_Y = 890.4639f;"));
		assertTrue(source.contains("private static final float SIEGE_WEAPON_Z = 1600.5914f;"));
	}

	@Test
	void sharedSceneKeepsRaidWaveCadenceAndDoors() throws IOException {
		String source = Files.readString(SHARED_SOURCE);

		assertTrue(source.contains("private static final long RAID_WAVE_OPEN_MILLIS = 30000L;"));
		assertTrue(source.contains("private static final long RAID_WAVE_SECOND_MILLIS = 65000L;"));
		assertTrue(source.contains("private static final long RAID_WAVE_SECOND_BACKUP_MILLIS = 67000L;"));
		assertTrue(source.contains("private static final long RAID_WAVE_THIRD_MILLIS = 87000L;"));
		assertTrue(source.contains("protected static final long RAID_WAVE_FINAL_MILLIS = 15000L;"));
		assertTrue(source.contains("private static final int WAVE_ONE_DOOR_ID = 271;"));
		assertTrue(source.contains("private static final int WAVE_THREE_DOOR_ID = 267;"));
		assertTrue(source.contains("private static final int WAVE_FOUR_DOOR_EAST_ID = 7;"));
		assertTrue(source.contains("private static final int WAVE_FOUR_DOOR_WEST_ID = 310;"));
		assertTrue(source.contains("private static final int WAVE_FIVE_DOOR_EAST_ID = 210;"));
		assertTrue(source.contains("private static final int WAVE_FIVE_DOOR_WEST_ID = 312;"));
		assertEquals(6, countSharedDoorOpenings(source));
	}

	@Test
	void bothHandlersKeepOnlyTheirMapSpecificEntrances() throws IOException {
		String story = Files.readString(STORY_SOURCE);
		String quest = Files.readString(QUEST_SOURCE);

		assertTrue(story.contains("protected int relicEntranceNpcId() {"));
		assertTrue(story.contains("return 804697;"));
		assertTrue(quest.contains("protected int relicEntranceNpcId() {"));
		assertTrue(quest.contains("return 805377;"));
		for (String source : new String[] {story, quest}) {
			assertTrue(source.contains("spawnBreakwallTwinBosses();"));
			assertFalse(source.contains("SpawnEngine.addNewSingleTimeSpawn"),
				"manual spawn templates must stay in the shared base");
		}
	}

	@Test
	void bothHandlersStillUseTheirOwnRaidWaveNpcs() throws IOException {
		String story = Files.readString(STORY_SOURCE);
		String quest = Files.readString(QUEST_SOURCE);

		assertTrue(story.contains("spawn(236204,") && story.contains("spawn(236238,"));
		assertTrue(quest.contains("spawn(237217,") && quest.contains("spawn(237236,"));
		assertTrue(Files.readString(SHARED_SOURCE).contains("sendMsgByRace(1402707, race, 0);"));
	}

	private static int countSharedDoorOpenings(String source) {
		int count = 0;
		int index = 0;
		while ((index = source.indexOf("openDoor(WAVE_", index)) >= 0) {
			count++;
			index += "openDoor(WAVE_".length();
		}
		return count;
	}
}
