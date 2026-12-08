package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 核对贝斯蒙迪尔神殿的共享首领掉落与各自随机表。
 * Verifies the shared Beshmundir Temple boss drops and their separate random tables.
 */
class BeshmundirTempleDropTest {
	private static final Path SOURCE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/BeshmundirTempleInstance.java");

	@Test
	void everySharedBossUsesTheSameBaseDropHelper() throws IOException {
		String source = Files.readString(SOURCE);

		assertEquals(1, count(source, "private void registerBossDrops("));
		assertTrue(source.contains("registerBossDrops(dropItems, npcId, index, 188051387)"));
		assertTrue(source.contains("registerBossDrops(dropItems, npcId, index, 188051390)"));
		assertTrue(source.contains("registerBossDrops(dropItems, npcId, index, 188051391)"));
		assertTrue(source.contains("registerBossDrops(dropItems, npcId, index, 188051392)"));
		assertFalse(source.contains("case 216239: //Ahbana The Wicked.\n\t\t\t    for"));
	}

	@Test
	void randomTablesKeepTheirOriginalItemSets() throws IOException {
		String source = Files.readString(SOURCE);

		assertTrue(source.contains("FLARESTORM_BELTS = List.of("));
		assertTrue(source.contains("FLARESTORM_WEAPONS = List.of("));
		assertTrue(source.contains("VIRHANA_WEAPONS = List.of("));
		assertTrue(source.contains("ISBARIYA_ARMOR = List.of("));
		assertTrue(source.contains("STORMWING_ARMOR = List.of("));
		assertTrue(source.contains("STORMWING_SOUVENIRS = List.of("));
		assertTrue(source.contains("STORMWING_EGGS = List.of("));
		assertTrue(source.contains("STORMWING_SCROLL_PIECES = List.of("));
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
