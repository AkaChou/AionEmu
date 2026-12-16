package com.aionemu.gameserver.ai.worlds.enshar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Field;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对恩斯哈尔两处石化巨人的注册别名、替换目标和触发常量。
 * Verifies registration aliases, replacement targets and trigger constants for the two Enshar petrified Jotun NPCs.
 */
class PetrifiedJotunAiTest {

	@Test
	void bothPetrifiedJotunsKeepTheirRegistrationAndReplacementTable() throws ReflectiveOperationException {
		assertEquals("nepilim_1, nepilim_2", PetrifiedJotunAI2.class.getAnnotation(AIName.class).value());
		assertEquals(AggressiveNpcAI2.class, PetrifiedJotunAI2.class.getSuperclass());
		assertEquals(Map.of(219774, 219776, 219775, 219777), constant("REPLACEMENT_NPC_IDS"));
		assertFalse(new PetrifiedJotunAI2().isMoveSupported());
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(10, constant("TRIGGER_DISTANCE"));
		assertEquals(300_000L, constant("REPLACEMENT_LIFETIME_MILLIS"));
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = PetrifiedJotunAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
