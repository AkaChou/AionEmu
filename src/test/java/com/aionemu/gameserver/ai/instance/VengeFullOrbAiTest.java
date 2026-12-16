package com.aionemu.gameserver.ai.instance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai.PeriodicOwnerSkillSchedule;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;

/**
 * 核对三个副本的 Venge Full Orb 注册名、父类、共享调度器和常量。
 * Verifies registration names, superclasses, shared scheduler and constants for the three Venge Full Orb variants.
 */
class VengeFullOrbAiTest {

	private static final String DANUAR = "com.aionemu.gameserver.ai.instance.danuarReliquary.Venge_Full_OrbAI2";
	private static final String LUCKY = "com.aionemu.gameserver.ai.instance.luckyDanuarReliquary.Venge_Full_OrbAI2";
	private static final String INFERNAL =
		"com.aionemu.gameserver.ai.instance.infernalDanuarReliquary.Venge_Full_OrbAI2";

	@Test
	void orbImplementationsKeepTheirRegistrationAndSuperclass() throws ReflectiveOperationException {
		assertOrb(DANUAR, "danuar_reliquary_venge_full_orb", AggressiveNpcAI2.class, true);
		assertOrb(LUCKY, "venge_full_orb", AggressiveNpcAI2.class, true);
		assertOrb(INFERNAL, "infernal_danuar_reliquary_venge_full_orb", NpcAI2.class, false);
	}

	@Test
	void scheduleConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(0, constant(PeriodicOwnerSkillSchedule.class, "INITIAL_DELAY_MILLIS"));
		assertEquals(2_000, constant(PeriodicOwnerSkillSchedule.class, "PERIOD_MILLIS"));
		assertEquals(1_000, constant(PeriodicOwnerSkillSchedule.class, "LIFETIME_MILLIS"));
	}

	private static void assertOrb(String className, String registrationName, Class<?> superclass, boolean immobile)
		throws ReflectiveOperationException {
		Class<?> type = Class.forName(className);
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(superclass, type.getSuperclass());
		assertEquals(PeriodicOwnerSkillSchedule.class, type.getDeclaredField("skillSchedule").getType());
		assertEquals(284443, constant(type, "MODOR_NPC_ID"));
		assertEquals(21178, constant(type, "ORB_SKILL_ID"));
		if (immobile) {
			Object instance = type.getDeclaredConstructor().newInstance();
			assertFalse((Boolean) type.getDeclaredMethod("isMoveSupported").invoke(instance));
		}
	}

	private static Object constant(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
