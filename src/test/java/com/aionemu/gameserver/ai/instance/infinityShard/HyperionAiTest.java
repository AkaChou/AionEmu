package com.aionemu.gameserver.ai.instance.infinityShard;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对希佩里安的血量阈值、施法序列、谐振器轮转波次和清理表。
 * Verifies Hyperion's health thresholds, cast sequences, resonator rotations, waves and cleanup tables.
 */
class HyperionAiTest {

	@Test
	void castSequencesAndWaveTablesStayFixed() throws ReflectiveOperationException {
		assertArrayEquals(new int[] {21250, 21251}, (int[]) constant("SECOND_CAST_SKILL_IDS"));
		assertArrayEquals(new int[] {21250, 21251, 21245, 21253}, (int[]) constant("THIRD_CAST_SKILL_IDS"));
		assertArrayEquals(new int[] {21250, 21251, 21253}, (int[]) constant("FOURTH_CAST_SKILL_IDS"));
		assertArrayEquals(new int[] {21241, 21245}, (int[]) constant("FIFTH_CAST_SKILL_IDS"));
		assertEquals(List.of(99, 85, 80, 70, 60, 55, 54, 50, 46, 45, 40, 35, 25, 23, 20, 18, 10, 8, 5, 3),
			constant("HEALTH_THRESHOLDS"));
		assertArrayEquals(new int[] {276519, 231093, 231094, 231095},
			(int[]) constant("RESONATOR_NPC_IDS"));
		assertArrayEquals(new int[] {3000, 9000, 15000, 21000}, (int[]) constant("RESONATOR_DELAYS"));
		assertArrayEquals(new int[] {0, 3, 2, 1}, (int[]) constant("RESONATOR_ROTATIONS"));
		assertEquals(4, ((List<?>) constant("RESONATOR_SPAWN_POINTS")).size());
		assertEquals(List.of(231103, 231103, 231103), npcIds("FIRST_WAVE"));
		assertEquals(List.of(231096, 231097, 231098, 233297, 233298), npcIds("SECOND_WAVE"));
		assertEquals(List.of(231103, 231103, 231096, 233297, 233298), npcIds("THIRD_WAVE"));
		assertEquals(List.of(231093, 231094, 231095, 276519), constant("RESONATOR_CLEANUP_NPC_IDS"));
		assertEquals(List.of(231096, 231097, 231098, 233297, 233298, 233299, 231103),
			constant("DEFENDER_CLEANUP_NPC_IDS"));
	}

	private static List<Integer> npcIds(String waveField) throws ReflectiveOperationException {
		List<?> wave = (List<?>) constant(waveField);
		return wave.stream().map(spawn -> {
			try {
				return npcId(spawn);
			} catch (ReflectiveOperationException e) {
				throw new AssertionError(e);
			}
		}).toList();
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = HyperionAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static Integer npcId(Object spawn) throws ReflectiveOperationException {
		Method method = spawn.getClass().getDeclaredMethod("npcId");
		method.setAccessible(true);
		return (Integer) method.invoke(spawn);
	}
}
