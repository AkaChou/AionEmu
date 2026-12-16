package com.aionemu.gameserver.ai.worlds.panesterra;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对 Panesterra 神器的注册名、共享基类和激活技能。
 * Verifies registration names, shared base and activation skills for Panesterra artifacts.
 */
class PanesterraArtifactAiTest {

	@Test
	void artifactsKeepTheirRegistrationNamesAndSkills() throws ReflectiveOperationException {
		assertNpc(ChaosWindAI2.class, "chaos_wind", 21747);
		assertNpc(MirageDanceAI2.class, "mirage_dance", 21746);
	}

	private static <T extends AbstractPanesterraArtifactAI2> void assertNpc(Class<T> type,
		String registrationName, int skillId) throws ReflectiveOperationException {
		T ai = type.getDeclaredConstructor().newInstance();
		assertEquals(AbstractPanesterraArtifactAI2.class, type.getSuperclass());
		assertEquals(registrationName, type.getAnnotation(AIName.class).value());
		assertEquals(skillId, ai.skillId());
	}
}
