package com.aionemu.gameserver.instance.handlers.scripts.ophidanBridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

/**
 * 核对奥菲丹桥普通版与幸运版共用数据表及唯一玩法差异。
 * Verifies the shared Ophidan Bridge tables and the single gameplay difference of the Lucky map.
 */
class OphidanBridgeInstanceTest {
	@Test
	void spawnTablesKeepEveryOriginalCandidate() throws Exception {
		assertEquals(Set.of(235780, 235781, 235782), npcIds("FUGITIVE_LEADERS"));
		assertEquals(Set.of(235768, 235769, 235770, 235771), npcIds("VELKURS"));
		assertEquals(Set.of(235721, 235726, 235727), npcIds("POST_DEFENDERS"));
		assertEquals(Set.of(235728, 235730, 235731), npcIds("NORTH_DEFENDERS"));
		assertEquals(Set.of(235735, 235736, 235737, 235738, 235740), npcIds("SOUTH_DEFENDERS"));
		assertEquals(Set.of(235742, 235743, 235745, 235746, 235747, 235748), npcIds("WEST_DEFENDERS"));
		assertEquals(Set.of(235772, 235773, 235774, 235775), npcIds("POST_GUARDS"));
		assertEquals(Set.of(235776, 235777, 235778, 235779), npcIds("BRIDGE_GUARDS"));
	}

	@Test
	void luckyMapOnlyOverridesTheAbbeyBoxReward() throws IOException {
		String regular = Files.readString(Path.of(
			"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/ophidanBridge/OphidanBridgeInstance.java"));
		String lucky = Files.readString(Path.of(
			"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/ophidanBridge/Lucky_OphidanBridgeInstance.java"));

		assertTrue(regular.contains("extends AbstractOphidanBridgeInstance"));
		assertTrue(lucky.contains("extends AbstractOphidanBridgeInstance"));
		assertTrue(lucky.contains("spawnBonusReward"));
		assertTrue(lucky.contains("702658") && lucky.contains("702659"));
		assertFalse(regular.contains("spawnBonusReward"));
	}

	private static Set<Integer> npcIds(String fieldName) throws Exception {
		Field field = AbstractOphidanBridgeInstance.class.getDeclaredField(fieldName);
		field.setAccessible(true);
		@SuppressWarnings("unchecked")
		List<AbstractOphidanBridgeInstance.OphidanSpawnPoint> points =
			(List<AbstractOphidanBridgeInstance.OphidanSpawnPoint>) field.get(null);
		return points.stream()
			.map(AbstractOphidanBridgeInstance.OphidanSpawnPoint::npcId)
			.collect(Collectors.toSet());
	}
}
