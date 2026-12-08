package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 核对勇气宝藏岛四种遗物奖励表和开门的单一延迟。
 * Verifies the four relic rewards and the single door-opening delay at Treasure Island of Courage.
 */
class TreasureIslandOfCourageRelicTest {
	private static final Path SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/TreasureIslandOfCourageInstance.java");

	@Test
	void relicTableKeepsBothFactionTemplates() throws IOException {
		String source = Files.readString(SOURCE);

		assertTrue(source.contains("new RelicReward(835544, 835592, 11277)"));
		assertTrue(source.contains("new RelicReward(835545, 835593, 11278)"));
		assertTrue(source.contains("new RelicReward(835546, 835594, 11279)"));
		assertTrue(source.contains("new RelicReward(835547, 835794, 11280)"));
		assertEquals(4, count(source, "new RelicReward("));
	}

	@Test
	void deadTimerStateAndCopiedRewardBranchesAreGone() throws IOException {
		String source = Files.readString(SOURCE);

		assertFalse(source.contains("startTime"));
		assertFalse(source.contains("applyEffectDirectly(11278, player, player, 4000)"));
		assertTrue(source.contains("DOOR_OPEN_DELAY_MS = 60_000"));
	}

	private static int count(String source, String needle) {
		int count = 0;
		int index = source.indexOf(needle);
		while (index >= 0) {
			count++;
			index = source.indexOf(needle, index + needle.length());
		}
		return count;
	}
}
