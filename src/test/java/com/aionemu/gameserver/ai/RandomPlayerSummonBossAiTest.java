package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.darkPoeta.EnragedInfernoDemonAI2;
import com.aionemu.gameserver.ai.instance.darkPoeta.InfernoDemonAI2;
import com.aionemu.gameserver.ai.instance.illuminaryObelisk.AbstractDynatoumAI2;
import com.aionemu.gameserver.ai.instance.illuminaryObelisk.RemodeledDynatoumAI2;
import com.aionemu.gameserver.ai.instance.illuminaryObelisk.TestWeaponDynatoumAI2;

/**
 * 核对炼狱恶魔与两种迪纳图姆复用的阈值、倒计时通告和增援配置。
 * Verifies the shared thresholds, countdown notices and helper configuration of Inferno and Dynatoum variants.
 */
class RandomPlayerSummonBossAiTest {

	@Test
	void variantsKeepTheirSharedBaseAndHealthThresholds() throws ReflectiveOperationException {
		assertEquals(AbstractPeriodicSummonBossAI2.class, InfernoDemonAI2.class.getSuperclass());
		assertEquals(InfernoDemonAI2.class, EnragedInfernoDemonAI2.class.getSuperclass());
		assertEquals(AbstractDynatoumAI2.class, RemodeledDynatoumAI2.class.getSuperclass());
		assertEquals(AbstractDynatoumAI2.class, TestWeaponDynatoumAI2.class.getSuperclass());

		assertEquals(95, invoke(InfernoDemonAI2.class, "phaseHealthPercent"));
		assertEquals(85, invoke(RemodeledDynatoumAI2.class, "phaseHealthPercent"));
		assertEquals(true, invoke(InfernoDemonAI2.class, "resetsFirstAggroOnBackHome"));
		assertEquals(true, invoke(RemodeledDynatoumAI2.class, "resetsFirstAggroOnBackHome"));
	}

	@Test
	void infernoAndDynatoumKeepTheirHelperAndNoticeConfiguration() throws ReflectiveOperationException {
		assertEquals(237374, constant(InfernoDemonAI2.class, "MUTATED_INTRUDER_NPC_ID"));
		assertEquals(237381, constant(InfernoDemonAI2.class, "WARY_INTRUDER_NPC_ID"));
		assertEquals(856597, constant(InfernoDemonAI2.class, "INTRUDER_SUMMON_NPC_ID"));
		assertEquals(19567, constant(InfernoDemonAI2.class, "GRAVITATIONAL_SHIFT_SKILL_ID"));
		assertEquals(46, constant(InfernoDemonAI2.class, "GRAVITATIONAL_SHIFT_SKILL_LEVEL"));
		assertEquals(1000, constant(InfernoDemonAI2.class, "INTRUDER_SPAWN_DELAY_MILLIS"));
		assertEquals(284861, constant(AbstractDynatoumAI2.class, "MAINTENANCE_DEVICE_NPC_ID"));
		assertEquals(List.of(new Notice(1402425, 0), new Notice(1402426, 60000),
			new Notice(1402427, 300000), new Notice(1402428, 360000)),
			countdownNotices(RemodeledDynatoumAI2.class));
		assertEquals(List.of(new Notice(1402143, 0), new Notice(1402144, 60000),
			new Notice(1402145, 300000), new Notice(1402146, 360000)),
			countdownNotices(TestWeaponDynatoumAI2.class));
		assertEquals(360000, invoke(RemodeledDynatoumAI2.class, "detonationDelayMillis"));
		assertEquals(360000, invoke(TestWeaponDynatoumAI2.class, "detonationDelayMillis"));
	}

	private static Object constant(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private static Object invoke(Class<?> type, String name) throws ReflectiveOperationException {
		Object instance = type.getDeclaredConstructor().newInstance();
		Class<?> declaringType = type;
		while (declaringType != null) {
			try {
				Method method = declaringType.getDeclaredMethod(name);
				method.setAccessible(true);
				return method.invoke(instance);
			} catch (NoSuchMethodException ignored) {
				declaringType = declaringType.getSuperclass();
			}
		}
		throw new NoSuchMethodException(name);
	}

	private static List<Notice> countdownNotices(Class<?> type) throws ReflectiveOperationException {
		List<?> notices = (List<?>) invoke(type, "countdownNotices");
		List<Notice> result = new ArrayList<>();
		for (Object notice : notices) {
			Method messageId = notice.getClass().getDeclaredMethod("messageId");
			Method elapsedMillis = notice.getClass().getDeclaredMethod("elapsedMillis");
			messageId.setAccessible(true);
			elapsedMillis.setAccessible(true);
			result.add(new Notice((Integer) messageId.invoke(notice), (Integer) elapsedMillis.invoke(notice)));
		}
		return result;
	}

	private record Notice(int messageId, int elapsedMillis) {
	}
}
