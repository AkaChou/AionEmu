package com.aionemu.gameserver.ai.worlds.heiron;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Field;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.GeneralNpcAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对海洛恩两处卵形出生点的注册别名、孵化目标和固定伤害。
 * Verifies registration aliases, hatch targets and fixed damage for the two Heiron egg spawners.
 */
class HeironEggSpawnerAiTest {

	@Test
	void bothEggSpawnersKeepTheirRegistrationAndHatchTable() throws ReflectiveOperationException {
		assertEquals("GojiraEgg, klawspawn", HeironEggSpawnerAI2.class.getAnnotation(AIName.class).value());
		assertEquals(GeneralNpcAI2.class, HeironEggSpawnerAI2.class.getSuperclass());
		assertEquals(Map.of(700192, 212142, 700209, 212120), constant("HATCHED_NPC_IDS"));

		HeironEggSpawnerAI2 ai = new HeironEggSpawnerAI2();
		assertFalse(ai.canThink());
		assertEquals(1, ai.modifyDamage(123));
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(0, constant("MIN_SPAWN_ROLL"));
		assertEquals(100, constant("MAX_SPAWN_ROLL"));
		assertEquals(10, constant("SPAWN_ROLL_THRESHOLD"));
		assertEquals(1, constant("FIXED_DAMAGE"));
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = HeironEggSpawnerAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
