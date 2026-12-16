package com.aionemu.gameserver.ai.instance.trialsOfEternity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对永恒试炼三位 Kontesius 守卫的注册名、巡逻路径和离场延迟。
 * Verifies registrations, patrol paths and despawn delays for the three Trials of Eternity Kontesius guards.
 */
class KontesiusGamptAiTest {

	@Test
	void guardsKeepTheirRegistrationPathAndDespawnDelay() {
		assertGuard(new KontesiusGampt1AI2(), "IDEternity_03_Event_Guard_01", "3015600001", 10_000);
		assertGuard(new KontesiusGampt2AI2(), "IDEternity_03_Event_Guard_02", "3015600002", 9_500);
		assertGuard(new KontesiusGampt3AI2(), "IDEternity_03_Event_Guard_03", "3015600003", 20_000);
	}

	@Test
	void sharedPatrolConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(10, constant("TRIGGER_RANGE"));
		assertEquals(1, constant("WALKING_STATE"));
	}

	private static void assertGuard(AbstractKontesiusGamptAI2 guard, String registrationName,
		String walkerId, int despawnDelayMillis) {
		assertEquals(AbstractKontesiusGamptAI2.class, guard.getClass().getSuperclass());
		assertEquals(registrationName, guard.getClass().getAnnotation(AIName.class).value());
		assertEquals(walkerId, guard.walkerId());
		assertEquals(despawnDelayMillis, guard.despawnDelayMillis());
		assertTrue(guard.canThink());
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = AbstractKontesiusGamptAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
