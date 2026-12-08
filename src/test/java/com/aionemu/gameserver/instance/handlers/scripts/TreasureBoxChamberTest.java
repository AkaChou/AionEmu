package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 核对宝箱房共享计时链与各副本的宝箱配置。
 * Verifies the shared treasure-box countdown and each chamber's box configuration.
 */
class TreasureBoxChamberTest {
	private static final String SCRIPTS = "src/main/java/com/aionemu/gameserver/instance/handlers/scripts/";
	private static final Path ABSTRACT_CHAMBER = Path.of(SCRIPTS + "AbstractTreasureBoxChamberInstance.java");
	private static final Path LEFT_WING = Path.of(SCRIPTS + "LeftWingChamberInstance.java");
	private static final Path HEXWAY = Path.of(SCRIPTS + "TheHexwayInstance.java");
	private static final Path RIGHT_WING = Path.of(SCRIPTS + "RightWingChamberInstance.java");

	@Test
	void sharedCountdownKeepsTwelveStagesAndTheLastAnnouncement() throws IOException {
		String source = Files.readString(ABSTRACT_CHAMBER);

		assertTrue(source.contains("STAGE_INTERVAL_MS = 300_000"));
		assertTrue(source.contains("QUEST_TIMER_SECONDS = 300"));
		assertTrue(source.contains("BOX_MISSING_MESSAGE = 1400245"));
		assertTrue(source.contains("ALL_BOXES_MISSING_MESSAGE = 1400244"));
		assertTrue(source.contains("LAST_STAGE = 11"));
		assertEquals(12, countTreasureBoxPositions(source));
		assertTrue(source.indexOf("sendMsg(ALL_BOXES_MISSING_MESSAGE)") < source.indexOf("sendMsg(BOX_MISSING_MESSAGE)"));
	}

	@Test
	void bothWingChambersAndHexwayUseTheSharedCountdown() throws IOException {
		assertChamber(LEFT_WING, "TREASURE_BOX_NPC_ID = 700465", "COUNTDOWN_TRIGGER_NPC_ID = 215424");
		assertChamber(HEXWAY, "TREASURE_BOX_NPC_ID = 701664", "CAPTAIN_JARKA_NPC_ID = 219609");
	}

	@Test
	void rightWingKeepsAllAncientBoxCoordinatesAndTiming() throws IOException {
		String source = Files.readString(RIGHT_WING);

		assertEquals(134, countTreasureBoxPositions(source));
		assertTrue(source.contains("TREASURE_BOX_NPC_ID = 700471"));
		assertTrue(source.contains("BOX_TIMER_SECONDS = 900"));
		assertTrue(source.contains("EXIT_DELAY_MS = 910_000"));
		assertTrue(source.contains("BOX_REMOVAL_DELAY_MS = 900_000"));
		assertTrue(source.contains("ALL_BOXES_MISSING_DELAY_MS = 4_000"));
		assertTrue(source.contains("sendInstanceMessage(1400245)"));
		assertTrue(source.contains("sendInstanceMessage(1400244)"));
	}

	private static void assertChamber(Path path, String boxId, String triggerId) throws IOException {
		String source = Files.readString(path);

		assertTrue(source.contains("extends AbstractTreasureBoxChamberInstance"), path.toString());
		assertTrue(source.contains(boxId), path.toString());
		assertTrue(source.contains(triggerId), path.toString());
		assertFalse(source.contains("isStartTimer"), path.toString());
		assertFalse(source.contains("StartTimer"), path.toString());
	}

	private static int countTreasureBoxPositions(String source) {
		int matches = 0;
		String literal = "new TreasureBoxPosition(";
		int index = source.indexOf(literal);
		while (index >= 0) {
			matches++;
			index = source.indexOf(literal, index + literal.length());
		}
		return matches;
	}
}
