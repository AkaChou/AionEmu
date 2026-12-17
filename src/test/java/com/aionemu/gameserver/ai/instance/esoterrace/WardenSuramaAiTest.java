package com.aionemu.gameserver.ai.instance.esoterrace;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对 Warden Surama 的注册名、继承关系与召唤物清理表。
 * Verifies Warden Surama's registration name, inheritance and summoned-NPC cleanup table.
 */
class WardenSuramaAiTest {

	@Test
	void keepsRegistrationAndInheritance() {
		assertEquals(AggressiveNpcAI2.class, WardenSuramaAI2.class.getSuperclass());
		assertEquals("wardensurama", WardenSuramaAI2.class.getAnnotation(AIName.class).value());
	}

	@Test
	void keepsTheCompleteSummonedNpcCleanupTable() throws ReflectiveOperationException {
		Field field = WardenSuramaAI2.class.getDeclaredField("SUMMONED_NPC_IDS");
		field.setAccessible(true);
		assertArrayEquals(new int[] { 282171, 282172, 282173, 282174, 282425, 282426, 282427, 282428, 283173 },
			(int[]) field.get(null));
	}
}
