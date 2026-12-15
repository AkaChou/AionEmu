package com.aionemu.gameserver.ai.instance.abyssalSplinter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import com.aionemu.gameserver.ai2.AIName;

/**
 * 核对深渊碎片 Dayshade 两种形态的注册名、触发距离和首领模板 ID。
 * Verifies registration names, trigger ranges and boss template IDs for both Dayshade variants in Abyssal Splinter.
 */
class DayshadeAiTest {

	@Test
	void dayshadeVariantsKeepTheirRegistrationAndBossIds() {
		assertVariant(new DayshadeAI2(), "Dayshade", 216948, 216949);
		assertVariant(new UnstableDayshadeAI2(), "Unstable_Dayshade", 219551, 219552);
	}

	private static void assertVariant(AbstractDayshadeAI2 ai, String registrationName, int firstNpcId,
		int secondNpcId) {
		assertEquals(registrationName, ai.getClass().getAnnotation(AIName.class).value());
		assertEquals(30f, ai.activationRange());
		assertEquals(firstNpcId, ai.firstSpawnNpcId());
		assertEquals(secondNpcId, ai.secondSpawnNpcId());
		assertFalse(ai.isMoveSupported());
	}
}
