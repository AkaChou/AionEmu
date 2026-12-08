package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 核对灵魂堡垒的随机刷怪表与波次入口。
 * Verifies the Bastion of Souls random spawn tables and wave entries.
 */
class BastionOfSoulsInstanceTest {
	private static final Path SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/BastionOfSoulsInstance.java");

	@Test
	void randomHarvesterSpawnsUseTheirTables() throws IOException {
		String source = Files.readString(SOURCE);

		assertEquals(9, countSpawns(source, "BUTCHER_CAPTAIN_SPAWNS"));
		assertEquals(6, countSpawns(source, "FIRST_SLAUGHTERER_SPAWNS"));
		assertEquals(3, countSpawns(source, "SECOND_SLAUGHTERER_SPAWNS"));
		assertEquals(6, countSpawns(source, "THIRD_SLAUGHTERER_SPAWNS"));
		assertFalse(source.contains("switch (Rnd.get(1, 9))"));
		assertFalse(source.contains("spawn(246881,"));
		assertFalse(source.contains("spawn(246885,"));
		assertFalse(source.contains("spawn(246895,"));
		assertFalse(source.contains("spawn(246905,"));
	}

	@Test
	void waveEntriesKeepTheirBastionNpcs() throws IOException {
		String source = Files.readString(SOURCE);

		assertTrue(source.contains("new BastionWave(2, 246525, true)"));
		assertTrue(source.contains("new BastionWave(12, 246810, false)"));
		assertTrue(source.contains("spawnAtRandomPoint(246881, BUTCHER_CAPTAIN_SPAWNS)"));
		assertTrue(source.contains("spawnAtRandomPoint(246905, THIRD_SLAUGHTERER_SPAWNS)"));
	}

	private static int countSpawns(String source, String tableName) {
		int start = source.indexOf(tableName + " = List.of(");
		assertTrue(start >= 0, tableName + " must exist");
		int end = source.indexOf(");", start);
		int count = 0;
		int index = source.indexOf("new SpawnPoint(", start);
		while (index >= 0 && index < end) {
			count++;
			index = source.indexOf("new SpawnPoint(", index + 1);
		}
		return count;
	}
}
