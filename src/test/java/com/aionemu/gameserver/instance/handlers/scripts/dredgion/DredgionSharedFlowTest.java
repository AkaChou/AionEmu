package com.aionemu.gameserver.instance.handlers.scripts.dredgion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对四个德雷得奇安子类共用苏卡纳与通用掉落流程。
 * Verifies the surkana and common-drop flow shared by the four Dredgion subclasses.
 */
class DredgionSharedFlowTest {
	private static final Path DREDGIONS =
		Path.of("src/main/java/com/aionemu/gameserver/instance/handlers/scripts/dredgion");
	private static final Path BASE = DREDGIONS.resolve("DredgionInstance.java");
	private static final List<Path> SUBCLASSES = List.of(
		DREDGIONS.resolve("BaranathDredgion.java"),
		DREDGIONS.resolve("AshunatalDredgionInstance.java"),
		DREDGIONS.resolve("ChantraDredgionInstance.java"),
		DREDGIONS.resolve("TerathDredgionInstance.java"));

	@Test
	void surkanaFlowAndDropHelperLiveInTheBase() throws IOException {
		String base = Files.readString(BASE);

		assertTrue(base.contains("protected final void handleSurkanaDeath("));
		assertTrue(base.contains("protected final int addCommonRewardDrops("));
		assertTrue(base.contains("SURKANA_KILLS_TO_SUMMON_CAPTAIN = 5"));
		assertTrue(base.contains("188052582"));
		assertTrue(base.contains("188053083"));
	}

	@Test
	void subclassesKeepOnlyTheirOwnCaptainAndRoomOffset() throws IOException {
		List<String> expected = List.of(
			"handleSurkanaDeath(npc, mostPlayerDamage, points, 700498",
			"handleSurkanaDeath(npc, mostPlayerDamage, points, 801987",
			"handleSurkanaDeath(npc, mostPlayerDamage, points, 700851",
			"handleSurkanaDeath(npc, mostPlayerDamage, points, 701454");

		for (int index = 0; index < SUBCLASSES.size(); index++) {
			String source = Files.readString(SUBCLASSES.get(index));

			assertTrue(source.contains(expected.get(index)), SUBCLASSES.get(index).toString());
			assertTrue(source.contains("addCommonRewardDrops("), SUBCLASSES.get(index).toString());
			assertFalse(source.contains("private int surkanaKills;"), SUBCLASSES.get(index).toString());
			assertFalse(source.contains("new SM_SYSTEM_MESSAGE(1400199"), SUBCLASSES.get(index).toString());
			assertFalse(source.contains("188052582"), SUBCLASSES.get(index).toString());
		}
		assertEquals(4, SUBCLASSES.stream().map(path -> {
			try {
				return Files.readString(path);
			} catch (IOException exception) {
				throw new IllegalStateException(exception);
			}
		}).filter(source -> source.contains("handleSurkanaDeath(")).count());
	}
}
