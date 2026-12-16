package com.aionemu.gameserver.ai.agentFight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai.AggressiveNpcAI2;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;

/**
 * 核对强化玛斯塔里乌斯与维勒代理人的注册别名和配置表。
 * Verifies registration aliases and configuration tables for empowered Mastarius and Veille agents.
 */
class EmpoweredAgentAiTest {

	@Test
	void bothAgentsKeepTheirRegistrationAndProfiles() throws ReflectiveOperationException {
		assertEquals("empowered_mastarius, empowered_veille",
			EmpoweredAgentAI2.class.getAnnotation(AIName.class).value());
		assertEquals(AggressiveNpcAI2.class, EmpoweredAgentAI2.class.getSuperclass());

		Map<?, ?> profiles = (Map<?, ?>) constant("PROFILES");
		assertEquals(2, profiles.size());
		Object mastarius = profiles.get(235065);
		Object veille = profiles.get(235064);
		assertNotNull(mastarius);
		assertNotNull(veille);
		assertProfile(mastarius, SM_SYSTEM_MESSAGE.STR_FIELDABYSS_DARKBOSS_ATTACKED, 1400323,
			List.of(296913, 296914), 12119, Race.ELYOS, Race.ELYOS);
		assertProfile(veille, SM_SYSTEM_MESSAGE.STR_FIELDABYSS_LIGHTBOSS_ATTACKED, 1400324,
			List.of(296907, 296908), 12120, Race.ASMODIANS, Race.ASMODIANS);
	}

	@Test
	void sharedConstantsStayFixed() throws ReflectiveOperationException {
		assertEquals(50, constant("FIFTY_PERCENT_HP"));
		assertEquals(10, constant("TEN_PERCENT_HP"));
		assertEquals(1, constant("FIRST_PHASE"));
		assertEquals(2, constant("SECOND_PHASE"));
		assertEquals(20410, constant("VICTORY_SALUTE_SKILL_ID"));
		assertEquals(500, constant("GP_REWARD"));
		assertEquals(15, constant("GUIDE_RANGE"));
		assertEquals(1, constant("AGENT_FIGHT_ID"));
		assertEquals(90, constant("CAPTURE_BASE_ID"));
		assertEquals(20_000, constant("JUSIN_START_DELAY_MILLIS"));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_LDF4_Jusin_Hp50, constant("HP_FIFTY_MESSAGE"));
		assertSame(SM_SYSTEM_MESSAGE.STR_MSG_LDF4_Jusin_Hp10, constant("HP_TEN_MESSAGE"));
	}

	private static void assertProfile(Object profile, SM_SYSTEM_MESSAGE underAttackMessage, int killedMessageId,
		List<Integer> concentratorNpcIds, int energySkillId, Race energyRace, Race captureRace)
		throws ReflectiveOperationException {
		assertSame(underAttackMessage, property(profile, "underAttackMessage"));
		assertEquals(killedMessageId, property(profile, "killedMessageId"));
		assertEquals(concentratorNpcIds, property(profile, "concentratorNpcIds"));
		assertEquals(energySkillId, property(profile, "energySkillId"));
		assertSame(energyRace, property(profile, "energyRace"));
		assertSame(captureRace, property(profile, "captureRace"));
	}

	private static Object property(Object value, String name) throws ReflectiveOperationException {
		Method accessor = value.getClass().getDeclaredMethod(name);
		accessor.setAccessible(true);
		return accessor.invoke(value);
	}

	private static Object constant(String name) throws ReflectiveOperationException {
		Field field = EmpoweredAgentAI2.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(null);
	}
}
