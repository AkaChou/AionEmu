package com.aionemu.gameserver.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.instance.drakenspireDepths.ExplodingFlameAI2;
import com.aionemu.gameserver.ai.instance.idgelDome.IdgelDomeFireAI2;
import com.aionemu.gameserver.ai.instance.pvpArenas.AcidSprayerAI2;
import com.aionemu.gameserver.ai.instance.pvpArenas.AetherVortexAI2;
import com.aionemu.gameserver.ai.instance.pvpArenas.CraterAI2;
import com.aionemu.gameserver.ai.instance.pvpArenas.LavaFloorAI2;
import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对周期自施法 NPC 的注册名、技能、等级、首次延迟和周期。
 * Verifies registration names, skills, levels, initial delays and periods for periodic self-skill NPCs.
 */
class PeriodicSelfSkillAiTest {

	@Test
	void periodicSkillNpcSettingsStayFixed() throws ReflectiveOperationException {
		assertNpc(CraterAI2.class, "crater", new SkillConfig(20070, 1, 1_000, 1_000));
		assertNpc(LavaFloorAI2.class, "lava_floor", new SkillConfig(20069, 1, 1_000, 1_000));
		assertNpc(AetherVortexAI2.class, "aether_vortex", new SkillConfig(20059, 60, 1_000, 1_000));
		assertNpc(AcidSprayerAI2.class, "acid_sprayer", new SkillConfig(20400, 1, 1_000, 1_000));
		assertNpc(ExplodingFlameAI2.class, "exploding_flame", new SkillConfig(21516, 46, 3_000, 8_000));
		assertNpc(IdgelDomeFireAI2.class, "fire", new SkillConfig(20070, 1, 1_000, 1_000));
		assertEquals(30_000, constant(IdgelDomeFireAI2.class, "LIFETIME_MILLIS"));
		assertEquals(1_000, constant(AbstractPeriodicSelfSkillAI2.class, "DEFAULT_INITIAL_DELAY_MILLIS"));
		assertEquals(1_000, constant(AbstractPeriodicSelfSkillAI2.class, "DEFAULT_PERIOD_MILLIS"));
	}

	private static void assertNpc(Class<? extends AbstractPeriodicSelfSkillAI2> type, String registrationName,
		SkillConfig expected) throws ReflectiveOperationException {
		AbstractPeriodicSelfSkillAI2 ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractPeriodicSelfSkillAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(expected.skillId(), ai.skillId());
		assertEquals(expected.skillLevel(), ai.skillLevel());
		assertEquals(expected.initialDelayMillis(), ai.initialDelayMillis());
		assertEquals(expected.periodMillis(), ai.periodMillis());
	}

	private static Object constant(Class<?> type, String name) throws ReflectiveOperationException {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}

	private record SkillConfig(int skillId, int skillLevel, int initialDelayMillis, int periodMillis) {
	}
}
