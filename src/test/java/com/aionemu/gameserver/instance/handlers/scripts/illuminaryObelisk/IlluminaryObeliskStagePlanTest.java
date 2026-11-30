package com.aionemu.gameserver.instance.handlers.scripts.illuminaryObelisk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 锁定护盾区域的四阶段时间轴。
 * Locks the four-stage timeline of a shield area.
 */
class IlluminaryObeliskStagePlanTest {

	@Test
	void stagesKeepRetailDelaysAndCharges() throws Exception {
		List<?> stages = stages();

		assertEquals(4, stages.size());
		assertStage(stages.get(0), 120000L, 2, 0, true, false);
		assertStage(stages.get(1), 240000L, 3, 1, true, false);
		assertStage(stages.get(2), 360000L, 4, -1, true, false);
		assertStage(stages.get(3), 480000L, 0, 2, false, true);
	}

	private static void assertStage(Object stage, long delay, int shieldPhase, int chargeIndex, boolean announce,
		boolean seal) throws Exception {
		assertEquals(delay, value(stage, "delayMillis"));
		assertEquals(shieldPhase, value(stage, "shieldPhase"));
		assertEquals(chargeIndex, value(stage, "chargeIndex"));
		assertEquals(announce, value(stage, "announce"));
		assertEquals(seal, value(stage, "seal"));
	}

	private static Object value(Object stage, String accessor) throws Exception {
		Method method = stage.getClass().getDeclaredMethod(accessor);
		method.setAccessible(true);
		return method.invoke(stage);
	}

	private static List<?> stages() throws Exception {
		Field field = AbstractIlluminaryObeliskInstance.class.getDeclaredField("STAGES");
		field.setAccessible(true);
		return (List<?>) field.get(null);
	}
}
