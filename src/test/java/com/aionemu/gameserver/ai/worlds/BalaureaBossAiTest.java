package com.aionemu.gameserver.ai.worlds;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.worlds.cygnea.AurelianDadarAI2;
import com.aionemu.gameserver.ai.worlds.enshar.TatarBlazeAI2;
import com.aionemu.gameserver.ai.worlds.levinshor.LavaArmCruegoAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对 Balaurea 野外首领的阈值顺序、动作和实现配置。
 * Verifies threshold order, actions and implementation configuration for Balaurea field bosses.
 */
class BalaureaBossAiTest {

	@Test
	void thresholdsKeepTheirOrderAndActions() throws ReflectiveOperationException {
		List<?> thresholds = (List<?>) constant(AbstractBalaureaBossAI2.class, "THRESHOLDS");
		List<Integer> percentages = new ArrayList<>();
		List<String> actions = new ArrayList<>();
		for (Object threshold : thresholds) {
			percentages.add((Integer) access(threshold, "hpPercent"));
			actions.add(access(threshold, "action").toString());
		}
		assertEquals(List.of(90, 84, 79, 75, 72, 70, 67, 63, 59, 53, 47, 44, 43, 39, 35, 30, 26, 23, 21, 16, 11, 6),
			percentages);
		assertEquals(List.of("INTERRUPT", "PHASE", "PHASE", "PHASE", "PHASE", "INTERRUPT", "PHASE", "PHASE",
			"PHASE", "PHASE", "PHASE", "INTERRUPT", "PHASE", "PHASE", "PHASE", "PHASE", "PHASE", "INTERRUPT",
			"PHASE", "PHASE", "PHASE", "PHASE"), actions);
	}

	@Test
	void variantsShareTheBaseAndKeepTheirRegistrationConfiguration() throws ReflectiveOperationException {
		List<Class<? extends AbstractBalaureaBossAI2>> types = List.of(AurelianDadarAI2.class,
			LavaArmCruegoAI2.class, TatarBlazeAI2.class);
		List<String> names = List.of("aurelian_dadar", "lava_arm_cruego", "tatar_blaze");
		for (int i = 0; i < types.size(); i++) {
			assertEquals(AbstractBalaureaBossAI2.class, types.get(i).getSuperclass());
			assertEquals(names.get(i), types.get(i).getAnnotation(AIName.class).value());
		}
		assertEquals(22664, constant(AurelianDadarAI2.class, "DARK_LORD_BLESSING_SKILL_ID"));
		assertEquals(20483, constant(AbstractBalaureaBossAI2.class, "CRUSH_SKILL_ID"));
		assertEquals(20223, constant(AbstractBalaureaBossAI2.class, "SPECIAL_FIRST_SKILL_ID"));
		assertEquals(20224, constant(AbstractBalaureaBossAI2.class, "SPECIAL_REPEAT_SKILL_ID"));
		assertEquals(20480, constant(AbstractBalaureaBossAI2.class, "SPECIAL_FINISH_SKILL_ID"));
	}

	private static Object constant(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static Object access(Object target, String name) throws ReflectiveOperationException {
		Method method = target.getClass().getDeclaredMethod(name);
		method.setAccessible(true);
		return method.invoke(target);
	}
}
