package com.aionemu.gameserver.ai.instance.padmarashkaCave;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 核对帕德玛拉什卡的五阶段阈值、动作和阶段生成物清理表。
 * Verifies Padmarashka's five-stage thresholds, actions and phase-helper cleanup table.
 */
class PadmarashkaAiTest {

	@Test
	void stagesKeepTheirThresholdsActionsAndMessages() throws ReflectiveOperationException {
		List<?> stages = (List<?>) constant("STAGES");
		assertEquals(5, stages.size());

		List<Integer> hpPercents = new ArrayList<>();
		List<String> actions = new ArrayList<>();
		List<Integer> messageIds = new ArrayList<>();
		for (Object stage : stages) {
			hpPercents.add((Integer) access(stage, "hpPercent"));
			messageIds.add((Integer) access(stage, "firstMessageId"));
			actions.add(access(stage, "action").toString());
		}
		assertEquals(List.of(95, 75, 55, 35, 15), hpPercents);
		assertEquals(List.of("PADMARASHKA_EGGS", "HUGE_PADMARASHKA_EGGS", "ROCKSLAMS", "PERIODIC_COLUMNS",
			"PERIODIC_COLUMNS"), actions);
		assertEquals(List.of(1400527, 1400537, 1400539, 1400541, 1400541), messageIds);
	}

	@Test
	void phaseTablesKeepEverySpawnPoint() throws ReflectiveOperationException {
		assertEquals(7, ((List<?>) constant("EGG_SPAWNS")).size());
		assertEquals(18, ((List<?>) constant("ROCKSLAM_SPAWNS")).size());
		assertEquals(List.of(281829, 283137, 282613, 282614), constant("PHASE_NPC_IDS"));
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = PadmarashkaAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static Object access(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}
}
