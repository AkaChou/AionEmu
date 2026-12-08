package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * 核对拉克桑遗迹突袭波次表与公开入口。
 * Verifies the Raksang Ruins raid wave tables and public entry points.
 * <p>背景：A1/A1Bis、A2/A2Bis 与 B1–B6 的 {@code Bis} 原先是逐字复制的刷怪方法。合并后仍须保持
 * 六组 B 波次和四个 A 入口，避免后续修改只改到其中一个副本阶段。
 * Background: the A and B Bis methods used to duplicate their spawn bodies verbatim. After consolidation the
 * six B waves and four A entry points must remain intact so later edits cannot miss one phase.</p>
 */
class RaksangRuinsWaveTableTest {
	private static final Path SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/RaksangRuinsInstance.java");

	@Test
	void raidTablesKeepTheirSpawnCounts() throws IOException {
		String source = Files.readString(SOURCE);

		assertEquals(6, spawnCount(source, "RAID_A1"));
		assertEquals(6, spawnCount(source, "RAID_A2"));
		for (int wave = 1; wave <= 6; wave++) {
			assertEquals(3, spawnCount(source, "RAID_B" + wave));
		}
		assertTrue(source.contains("RAID_B_WAVES = List.of("));
	}

	@Test
	void publicRaidEntriesAndBisDelegatesRemain() throws IOException {
		String source = Files.readString(SOURCE);

		for (int wave = 1; wave <= 6; wave++) {
			assertTrue(source.contains("public void startRaksangRaidB" + wave + "()"));
			assertTrue(source.contains("public void startRaksangRaidB" + wave + "Bis()"));
		}
		assertTrue(source.contains("private void startRaksangRaidA1Bis()"));
		assertTrue(source.contains("private void startRaksangRaidA2Bis()"));
		assertFalse(source.contains("raksangRaid((Npc)spawn(236074,"),
			"B wave spawns must come from the shared table");
	}

	private static int spawnCount(String source, String tableName) {
		Matcher matcher = Pattern.compile("RAID_" + Pattern.quote(tableName.substring("RAID_".length()))
			+ " = List\\.of\\(([^;]*)\\);", Pattern.DOTALL).matcher(source);
		assertTrue(matcher.find(), tableName + " must exist");
		Matcher spawns = Pattern.compile("new RaidSpawn\\(").matcher(matcher.group(1));
		int count = 0;
		while (spawns.find()) {
			count++;
		}
		return count;
	}
}
