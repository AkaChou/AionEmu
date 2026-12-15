package com.aionemu.gameserver.ai.classAi;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

/**
 * 核对法师与游侠的阶段阈值、任务周期和召唤物配置。
 * Verifies phase thresholds, task periods and summon configuration for Mage and Ranger class AI.
 */
class ClassAiPhaseTest {

	@Test
	void classAiKeepsItsThresholdsAndSummonConfiguration() throws ReflectiveOperationException {
		assertEquals(95, constant(MageAI2.class, "HIGH_HEALTH_THRESHOLD"));
		assertEquals(15, constant(MageAI2.class, "LOW_HEALTH_THRESHOLD"));
		assertEquals(3000, constant(MageAI2.class, "PHASE_INITIAL_DELAY_MILLIS"));
		assertEquals(15000, constant(MageAI2.class, "PHASE_PERIOD_MILLIS"));
		assertEquals(1000, constant(MageAI2.class, "SPIRIT_SPAWN_DELAY_MILLIS"));
		assertEquals(285470, constant(MageAI2.class, "WATER_SPIRIT_NPC_ID"));
		assertEquals(285473, constant(MageAI2.class, "FIRE_SPIRIT_NPC_ID"));
		assertEquals(285469, constant(MageAI2.class, "EARTH_SPIRIT_NPC_ID"));
		assertEquals(285471, constant(MageAI2.class, "WIND_SPIRIT_NPC_ID"));

		assertEquals(95, constant(RangerAI2.class, "HIGH_HEALTH_THRESHOLD"));
		assertEquals(15, constant(RangerAI2.class, "LOW_HEALTH_THRESHOLD"));
		assertEquals(3000, constant(RangerAI2.class, "PHASE_INITIAL_DELAY_MILLIS"));
		assertEquals(15000, constant(RangerAI2.class, "PHASE_PERIOD_MILLIS"));
		assertEquals(1000, constant(RangerAI2.class, "TRAP_SPAWN_DELAY_MILLIS"));
		assertEquals(282372, constant(RangerAI2.class, "SPIKE_BITE_TRAP_NPC_ID"));
		assertEquals(294706, constant(RangerAI2.class, "SLOWING_TRAP_NPC_ID"));
		assertEquals(294707, constant(RangerAI2.class, "SLEEP_TRAP_NPC_ID"));
		assertEquals(294708, constant(RangerAI2.class, "EXPLOSIVE_TRAP_NPC_ID"));
	}

	private static Object constant(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
