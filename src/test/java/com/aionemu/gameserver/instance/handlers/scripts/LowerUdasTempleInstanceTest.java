package com.aionemu.gameserver.instance.handlers.scripts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * 核对下乌达斯神殿的十二个宝箱点位与共享逐段删除配置。
 * Verifies the twelve Lower Udas chest positions and the shared staged-removal setup.
 */
class LowerUdasTempleInstanceTest {
	@Test
	void twelveChestPositionsKeepSixSpawnsPerNpc() throws Exception {
		List<?> spawns = chestSpawns();
		int[] npcIds = (int[]) staticField(LowerUdasTempleInstance.class, "CHEST_NPC_IDS");
		int chestsPerNpc = (int) staticField(LowerUdasTempleInstance.class, "CHESTS_PER_NPC");

		assertEquals(12, spawns.size());
		assertEquals(2, npcIds.length);
		assertEquals(216149, npcIds[0]);
		assertEquals(216150, npcIds[1]);
		assertEquals(6, chestsPerNpc);
		assertEquals(npcIds.length * chestsPerNpc, spawns.size());
	}

	@Test
	void chestPositionsAreDistinct() throws Exception {
		List<?> spawns = chestSpawns();
		Set<List<Object>> positions = new HashSet<>();
		for (Object spawn : spawns) {
			positions.add(List.of(invoke(spawn, "x"), invoke(spawn, "y"), invoke(spawn, "z")));
		}

		assertEquals(spawns.size(), positions.size());
	}

	@Test
	void sharedCountdownUsesFiveMinuteStages() throws Exception {
		Class<?> base = AbstractStagedNpcRemovalInstance.class;

		assertTrue(Modifier.isAbstract(base.getModifiers()));
		assertEquals(300_000, staticField(base, "STAGE_INTERVAL_MS"));
		assertEquals(300, staticField(base, "QUEST_TIMER_SECONDS"));
		assertEquals(1400245, staticField(base, "STAGE_MESSAGE"));
		assertEquals(1400244, staticField(base, "FINAL_MESSAGE"));
	}

	private static List<?> chestSpawns() throws ReflectiveOperationException {
		return (List<?>) staticField(LowerUdasTempleInstance.class, "CHEST_SPAWNS");
	}

	private static Object staticField(Class<?> owner, String name) throws ReflectiveOperationException {
		Field field = owner.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static Object invoke(Object target, String methodName) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(methodName);
		method.setAccessible(true);
		return method.invoke(target);
	}
}
