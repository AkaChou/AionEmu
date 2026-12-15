package com.aionemu.gameserver.ai.instance.fireTemple;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对腐化克罗梅德的五阶段阈值与技能动作组合。
 * Verifies the five-stage thresholds and combined skill actions for Kromede the Corrupt.
 */
class KromedeTheCorruptAiTest {

	@Test
	void stagesKeepTheirThresholdsAndActions() throws ReflectiveOperationException {
		List<?> stages = (List<?>) stages();
		assertEquals(5, stages.size());

		List<Integer> hpPercents = new ArrayList<>();
		List<String> actions = new ArrayList<>();
		for (Object stage : stages) {
			hpPercents.add((Integer) access(stage, "hpPercent"));
			actions.add(access(stage, "action").toString());
		}
		assertEquals(List.of(95, 75, 55, 25, 15), hpPercents);
		assertEquals(List.of("GUILTY_VERDICT", "GUILTY_VERDICT_AND_STRUGGLE", "GUILTY_VERDICT",
			"GUILTY_VERDICT_AND_STRUGGLE", "GUILTY_VERDICT"), actions);
	}

	private static Object stages() throws ReflectiveOperationException {
		Field field = KromedeTheCorruptAI2.class.getDeclaredField("STAGES");
		field.setAccessible(true);
		return field.get(null);
	}

	private static Object access(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}
}
