package com.aionemu.gameserver.ai.instance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对龙主避难所两版分裂造物的注册别名、父类和延迟删除常量。
 * Verifies registration aliases, superclass and delayed-removal constants for both Dragon Lord Refuge
 * Divisible Creation variants.
 */
class DivisiveCreationAiTest {

	@Test
	void bothAliasesAndSharedTimingsStayFixed() throws ReflectiveOperationException {
		assertEquals("divisive_creation, anguished_dragon_lord_refuge_divisive_creation",
			DivisiveCreationAI2.class.getAnnotation(AIName.class).value());
		assertEquals(AggressiveNpcAI2.class, DivisiveCreationAI2.class.getSuperclass());
		assertEquals(1_000, constant("INITIAL_DELAY_MILLIS"));
		assertEquals(20_000, constant("LIFETIME_MILLIS"));
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = DivisiveCreationAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
