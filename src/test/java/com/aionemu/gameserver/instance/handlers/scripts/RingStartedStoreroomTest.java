package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.instance.handlers.scripts.AbstractRingStartedStoreroomInstance.ChestSpawn;
import com.aionemu.gameserver.instance.handlers.scripts.AbstractRingStartedStoreroomInstance.GuardKeyDrop;

/**
 * 核对卡普斯岛与哈马特岛储藏室的共享环启动流程和各自地图数据。
 * Verifies the shared ring-start flow and per-map data of the Carpus and Hamate storerooms.
 */
class RingStartedStoreroomTest {
	private static final Path CARPUS = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/CarpusIsleStoreroomInstance.java");
	private static final Path HAMATE = Path.of(
		"src/main/java/com/aionemu/gameserver/instance/handlers/scripts/HamateIsleStoreroomInstance.java");

	@Test
	void bothStoreroomsShareTheAbstractFlow() throws IOException {
		for (Path path : List.of(CARPUS, HAMATE)) {
			String source = Files.readString(path);

			assertTrue(source.contains("extends AbstractRingStartedStoreroomInstance"), path.toString());
			assertFalse(source.contains("new FlyRing("), path.toString());
			assertFalse(source.contains("onPassFlyingRing"), path.toString());
			assertFalse(source.contains("decreaseByItemId"), path.toString());
		}
	}

	@Test
	void mapIdsRemainRegisteredOnTheConcreteHandlers() {
		assertEquals(300050000, CarpusIsleStoreroomInstance.class.getAnnotation(InstanceID.class).value());
		assertEquals(300070000, HamateIsleStoreroomInstance.class.getAnnotation(InstanceID.class).value());
		assertTrue(Modifier.isAbstract(AbstractRingStartedStoreroomInstance.class.getModifiers()));
	}

	@Test
	void chestsAndGuardsKeepTheirOriginalIds() {
		List<ChestSpawn> carpusChests = new CarpusIsleStoreroomInstance().treasureChests();
		assertEquals(List.of(700475, 700476, 700477),
			carpusChests.stream().map(ChestSpawn::npcId).toList());
		List<ChestSpawn> hamateChests = new HamateIsleStoreroomInstance().treasureChests();
		assertEquals(List.of(700472, 700473, 700474),
			hamateChests.stream().map(ChestSpawn::npcId).toList());

		assertGuardDrop(new CarpusIsleStoreroomInstance().guardKeyDrops(), Set.of(214762), 185000033);
		assertGuardDrop(new CarpusIsleStoreroomInstance().guardKeyDrops(), Set.of(214766), 185000034);
		assertGuardDrop(new CarpusIsleStoreroomInstance().guardKeyDrops(), Set.of(215444), 185000035);
		assertGuardDrop(new HamateIsleStoreroomInstance().guardKeyDrops(), Set.of(214780, 214781), 185000036);
		assertGuardDrop(new HamateIsleStoreroomInstance().guardKeyDrops(), Set.of(214782, 214784), 185000037);
		assertGuardDrop(new HamateIsleStoreroomInstance().guardKeyDrops(), Set.of(215449, 215450), 185000038);
	}

	@Test
	void sharedFlowKeepsTheFifteenMinuteCleanupAndWardNotice() throws NoSuchFieldException, IllegalAccessException {
		assertEquals(900, intConstant("QUEST_TIMER_SECONDS"));
		assertEquals(900_000, intConstant("CLEANUP_DELAY_MS"));
		assertEquals(1400244, intConstant("ALL_CHESTS_GONE_MESSAGE_ID"));
	}

	private static int intConstant(String name) throws NoSuchFieldException, IllegalAccessException {
		Field field = AbstractRingStartedStoreroomInstance.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.getInt(null);
	}

	private static void assertGuardDrop(List<GuardKeyDrop> drops, Set<Integer> guardIds, int keyItemId) {
		assertTrue(drops.stream().anyMatch(drop -> drop.guardNpcIds().equals(guardIds) && drop.keyItemId() == keyItemId));
	}
}
