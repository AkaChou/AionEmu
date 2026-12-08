package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 核对堕落波埃塔四道铁栅的替换 NPC 与结束标记。
 * Verifies the replacement NPCs and completion flag for Fallen Poeta's four fences.
 */
class FallenPoetaInstanceTest {
	private static final Path SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/FallenPoetaInstance.java");

	@Test
	void fourFencesKeepTheirRemovedAndReplacementNpcs() throws IOException {
		String source = Files.readString(SOURCE);

		assertTrue(source.contains(
			"new FenceChain(703293, 833843, 833844, 833854, 833858, false, this::seaOfFlames1)"));
		assertTrue(source.contains(
			"new FenceChain(703292, 833854, 833858, 833855, 833859, false, this::seaOfFlames2)"));
		assertTrue(source.contains(
			"new FenceChain(703291, 833855, 833859, 833856, 833860, false, this::seaOfFlames3)"));
		assertTrue(source.contains(
			"new FenceChain(703290, 833856, 833860, 833857, 833861, true, this::seaOfFlames4)"));
		assertEquals(4, countOccurrences(source, "new FenceChain("));
	}

	@Test
	void fenceBranchesShareOneHandler() throws IOException {
		String source = Files.readString(SOURCE);

		assertEquals(1, countOccurrences(source, "handleFenceDestruction(npc);"));
		assertTrue(source.contains("private void handleFenceDestruction(Npc npc)"));
		assertEquals(0, countOccurrences(source, "Kantil_Animar1"));
		assertEquals(0, countOccurrences(source, "spawn(Kantil_Animar1"));
	}

	@Test
	void cancelledAnuhartTaskToleratesAnUnstartedSchedule() throws IOException {
		String source = Files.readString(SOURCE);

		assertTrue(source.contains("if (anuhartTask != null)"));
		assertEquals(0, countOccurrences(source, "anuhartTaskA1"));
	}

	private static int countOccurrences(String source, String needle) {
		int count = 0;
		int index = source.indexOf(needle);
		while (index >= 0) {
			count++;
			index = source.indexOf(needle, index + needle.length());
		}
		return count;
	}
}
