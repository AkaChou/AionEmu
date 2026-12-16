package com.aionemu.gameserver.ai.instance.steelRake;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对钢铁耙号两次 Anikiki 遭遇的主 NPC、行走路径、任务时长和伤害修正。
 * Verifies primary NPC, walker, quest duration and damage overrides for both Steel Rake Anikiki encounters.
 */
class AnikikiAiTest {

	@Test
	void tamerAnikikiUsesMainDeckSettings() throws ReflectiveOperationException {
		TamerAnikikiAI2 ai = assertNpc(TamerAnikikiAI2.class, "tamer_anikiki", 215412, "3001000001", 300);
		assertEquals(1, ai.modifyDamage(100));
		assertEquals(1, ai.modifyOwnerDamage(100));
	}

	@Test
	void cabinAnikikiUsesCabinSettings() throws ReflectiveOperationException {
		assertNpc(com.aionemu.gameserver.ai.instance.steelRakeCabin.AnikikiAI2.class, "anikiki", 219040,
			"3004600001", 900);
	}

	private static <T extends AbstractAnikikiAI2> T assertNpc(Class<T> type, String registrationName,
		int primaryNpcId, String walkerId, int questDurationSeconds) throws ReflectiveOperationException {
		T ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractAnikikiAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(primaryNpcId, ai.primaryNpcId());
		assertEquals(walkerId, ai.walkerId());
		assertEquals(questDurationSeconds, ai.questDurationSeconds());
		return ai;
	}
}
