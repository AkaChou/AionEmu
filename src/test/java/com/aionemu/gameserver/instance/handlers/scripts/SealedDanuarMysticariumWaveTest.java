package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * 核对封印达努亚尔秘术馆的数据表驱动波次与宝箱刷新。
 * Verifies the table-driven waves and chest spawns of Sealed Danuar Mysticarium.
 */
class SealedDanuarMysticariumWaveTest {
	private static final Path SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/SealedDanuarMysticariumInstance.java");

	@Test
	void raidWavesKeepEveryOriginalNpcOrder() throws IOException {
		List<List<Integer>> waves = raidWaves(Files.readString(SOURCE));

		assertEquals(20, waves.size());
		assertEquals(List.of(219985, 219983), waves.get(0));
		assertEquals(List.of(219985, 219983, 219983), waves.get(6));
		assertEquals(List.of(219985, 219984, 219984), waves.get(12));
		assertEquals(List.of(219981, 219982, 219984), waves.get(18));
		assertEquals(List.of(219985, 219986), waves.get(19));
	}

	@Test
	void spawnTablesKeepTheirOriginalCounts() throws IOException {
		String source = Files.readString(SOURCE);

		assertEquals(27, spawnCount(source, "ANCIENT_BOX_SPAWNS"));
		assertEquals(8, spawnCount(source, "TEST_SUBJECT_SPAWNS"));
		assertTrue(source.contains("ANCIENT_BOX_NPC_IDS = Set.of(702700, 702701, 702702)"));
		assertTrue(source.contains("PRISON_KEY_ITEM_IDS = {185000224, 185000225, 185000226}"));
	}

	@Test
	void timerAndRaidAnnouncementsKeepTheirOrder() throws IOException {
		String source = Files.readString(SOURCE);

		assertTrue(source.indexOf("startAncientBoxTimer();") < source.indexOf("spawnAll(ANCIENT_BOX_SPAWNS"));
		assertTrue(source.indexOf("startTestSubjectPrisonTimer();") < source.indexOf("spawnAll(TEST_SUBJECT_SPAWNS"));
		assertTrue(source.contains("REINFORCEMENT_RAID_INDICES = Set.of(4, 7, 10, 11, 13, 15, 16, 18)"));
		assertTrue(source.contains("RAID_CLEARED_ANNOUNCEMENT"));
		assertFalse(source.contains("startMysticariumRaid1()"));
	}

	private static List<List<Integer>> raidWaves(String source) {
		int tableStart = source.indexOf("RAID_WAVES = List.of(");
		assertTrue(tableStart >= 0);
		String table = source.substring(tableStart, source.indexOf(");", tableStart));
		Matcher matcher = Pattern.compile("new RaidWave\\(List\\.of\\(([^)]*)\\)\\)").matcher(table);
		List<List<Integer>> waves = new ArrayList<>();
		while (matcher.find()) {
			List<Integer> npcIds = new ArrayList<>();
			for (String value : matcher.group(1).split(",")) {
				npcIds.add(Integer.parseInt(value.trim()));
			}
			waves.add(npcIds);
		}
		return waves;
	}

	private static int spawnCount(String source, String tableName) {
		int start = source.indexOf(tableName + " = List.of(");
		assertTrue(start >= 0, tableName + " must exist");
		String table = source.substring(start, source.indexOf(");", start));
		Matcher matcher = Pattern.compile("new NpcSpawn\\(").matcher(table);
		int count = 0;
		while (matcher.find()) {
			count++;
		}
		return count;
	}
}
